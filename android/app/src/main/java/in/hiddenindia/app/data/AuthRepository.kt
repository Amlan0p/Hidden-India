package `in`.hiddenindia.app.data

import android.content.Context
import `in`.hiddenindia.app.network.ApiClient
import `in`.hiddenindia.app.network.ApiResult
import `in`.hiddenindia.app.network.ApiService
import `in`.hiddenindia.app.network.AuthResponse
import `in`.hiddenindia.app.network.FavoritesResponse
import `in`.hiddenindia.app.network.ItinerariesResponse
import `in`.hiddenindia.app.network.LoginRequest
import `in`.hiddenindia.app.network.PasswordResetRequest
import `in`.hiddenindia.app.network.PasswordResetResponse
import `in`.hiddenindia.app.network.ProfileUpdateRequest
import `in`.hiddenindia.app.network.SignupRequest
import `in`.hiddenindia.app.network.SuccessResponse
import `in`.hiddenindia.app.network.TokenStorage
import `in`.hiddenindia.app.network.UserDto
import `in`.hiddenindia.app.network.UserEnvelopeResponse
import `in`.hiddenindia.app.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Talks to the real backend's /api/auth/ endpoints (backend/server/authRoutes.ts).
 * No local/fake authentication, no simulated delays — every call here is a real
 * network request. Error classification is shared via network/ApiCallUtils.safeApiCall
 * (also used by AiRepository) so every repository fails the same way.
 */
import `in`.hiddenindia.app.ui.theme.DEFAULT_AVATAR_SVG
import `in`.hiddenindia.app.ui.theme.defaultAvatarForAccount
import `in`.hiddenindia.app.ui.theme.demoRobotAvatarUrl
import `in`.hiddenindia.app.ui.theme.isDemoAccount
import `in`.hiddenindia.app.ui.theme.isDiceBearRobotAvatar
import `in`.hiddenindia.app.ui.theme.normalizeAvatarSvg
import `in`.hiddenindia.app.ui.theme.presetAvatarForAccount

class AuthRepository(context: Context) {

    private val appContext = context.applicationContext
    private val api: ApiService = ApiClient.create(appContext)
    private val tokenStorage = TokenStorage(appContext)

    fun hasStoredToken(): Boolean = tokenStorage.hasToken()

    /** Clears the local session without calling the backend. Used after a 401 during session restore. */
    fun clearLocalSession() = tokenStorage.clearToken()

    fun getCachedUser(): UserDto? = tokenStorage.getCachedUser()
    fun getCustomAvatar(): String? = tokenStorage.getAvatar()
    fun saveCustomAvatar(avatar: String) = tokenStorage.saveAvatar(avatar)

    /**
     * Resolves an account's avatar:
     * - Demo account defaults to the robot avatar when unset or using the old legacy default.
     * - Regular accounts deterministically get 1 of the 6 Cultural Explorer Presets when unset
     *   or when the backend still holds the old DiceBear robot URL.
     * - Any user-chosen preset or uploaded photo is always preserved.
     *
     * Returns (effectiveAvatar, shouldPersistToBackend).
     */
    private fun resolveAccountAvatar(user: UserDto, isNewSignup: Boolean = false): Pair<String, Boolean> {
        val rawAvatar = user.avatar
        if (isDemoAccount(user.email)) {
            val normalized = if (rawAvatar.isNullOrBlank()) "" else normalizeAvatarSvg(rawAvatar)
            return if (normalized.isBlank() || normalized == DEFAULT_AVATAR_SVG) {
                demoRobotAvatarUrl(user.email) to true
            } else {
                normalized to false
            }
        }
        val assignedPreset = presetAvatarForAccount(user.email.ifBlank { user.id }).svg
        if (isNewSignup || rawAvatar.isNullOrBlank() || isDiceBearRobotAvatar(rawAvatar)) {
            return assignedPreset to true
        }
        return normalizeAvatarSvg(rawAvatar) to false
    }

    suspend fun signup(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): ApiResult<AuthResponse> = withContext(Dispatchers.IO) {
        val result = safeApiCall { api.signup(SignupRequest(name, email, password, confirmPassword)) }
        if (result is ApiResult.Success) {
            tokenStorage.saveToken(result.data.token)
            val user = result.data.user
            val (effectiveAvatar, _) = resolveAccountAvatar(user, isNewSignup = true)
            val updatedUser = user.copy(avatar = effectiveAvatar)
            tokenStorage.saveUser(updatedUser)
            tokenStorage.saveAvatar(effectiveAvatar)
            ApiResult.Success(result.data.copy(user = updatedUser))
        } else {
            result
        }
    }

    suspend fun login(email: String, password: String): ApiResult<AuthResponse> = withContext(Dispatchers.IO) {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is ApiResult.Success) {
            tokenStorage.saveToken(result.data.token)
            val user = result.data.user
            val (effectiveAvatar, shouldPersist) = resolveAccountAvatar(user)
            val updatedUser = user.copy(avatar = effectiveAvatar)
            tokenStorage.saveUser(updatedUser)
            tokenStorage.saveAvatar(effectiveAvatar)
            if (shouldPersist) {
                safeApiCall { api.updateProfile(ProfileUpdateRequest(null, effectiveAvatar, null)) }
            }
            ApiResult.Success(result.data.copy(user = updatedUser))
        } else {
            result
        }
    }

    /** Calls the backend logout endpoint, then always clears the local token regardless of the result. */
    suspend fun logout(): ApiResult<SuccessResponse> = withContext(Dispatchers.IO) {
        val result = safeApiCall { api.logout() }
        tokenStorage.clearToken()
        result
    }

    suspend fun getCurrentUser(): ApiResult<UserEnvelopeResponse> = withContext(Dispatchers.IO) {
        val result = safeApiCall { api.getMe() }
        if (result is ApiResult.Success) {
            val user = result.data.user
            val (effectiveAvatar, shouldPersist) = resolveAccountAvatar(user)
            val updatedUser = user.copy(avatar = effectiveAvatar)
            tokenStorage.saveUser(updatedUser)
            tokenStorage.saveAvatar(effectiveAvatar)
            if (shouldPersist) {
                safeApiCall { api.updateProfile(ProfileUpdateRequest(null, effectiveAvatar, null)) }
            }
            ApiResult.Success(UserEnvelopeResponse(updatedUser))
        } else {
            result
        }
    }

    suspend fun updateProfile(
        name: String? = null,
        avatar: String? = null,
        role: String? = null
    ): ApiResult<UserEnvelopeResponse> = withContext(Dispatchers.IO) {
        val cached = tokenStorage.getCachedUser()
        val avatarToSave = avatar?.let {
            if (it.isBlank()) defaultAvatarForAccount(cached?.email, cached?.id)
            else normalizeAvatarSvg(it)
        }
        val result = safeApiCall { api.updateProfile(ProfileUpdateRequest(name, avatarToSave, role)) }
        if (result is ApiResult.Success) {
            val user = result.data.user
            val resolvedAvatar = avatarToSave ?: resolveAccountAvatar(user).first
            val updatedUser = user.copy(avatar = resolvedAvatar)
            tokenStorage.saveUser(updatedUser)
            tokenStorage.saveAvatar(resolvedAvatar)
            ApiResult.Success(UserEnvelopeResponse(updatedUser))
        } else {
            // Even if offline, save updated avatar and profile to local storage so user doesn't lose it!
            if (!avatarToSave.isNullOrBlank()) {
                tokenStorage.saveAvatar(avatarToSave)
            }
            if (cached != null) {
                val updatedCached = cached.copy(
                    name = name ?: cached.name,
                    role = role ?: cached.role,
                    avatar = avatarToSave ?: cached.avatar
                )
                tokenStorage.saveUser(updatedCached)
            }
            result
        }
    }

    suspend fun requestPasswordReset(
        email: String,
        newPassword: String? = null
    ): ApiResult<PasswordResetResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.requestPasswordReset(PasswordResetRequest(email, newPassword)) }
    }

    /** Toggles the favorite for [destinationId] on the authenticated account. */
    suspend fun toggleFavorite(destinationId: String): ApiResult<FavoritesResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.toggleFavorite(destinationId) }
    }

    /** Saves (or updates, if the id already exists) an itinerary on the authenticated account. */
    suspend fun saveItinerary(itinerary: GeneratedItinerary): ApiResult<ItinerariesResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.saveItinerary(itinerary) }
    }

    suspend fun deleteItinerary(itineraryId: String): ApiResult<ItinerariesResponse> = withContext(Dispatchers.IO) {
        safeApiCall { api.deleteItinerary(itineraryId) }
    }
}
