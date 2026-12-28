package `in`.hiddenindia.app.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import `in`.hiddenindia.app.ui.components.AvatarSize
import `in`.hiddenindia.app.ui.components.UserAvatar
import `in`.hiddenindia.app.ui.theme.AVATAR_PRESETS
import `in`.hiddenindia.app.ui.theme.GlassAmber
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.ThemeController
import `in`.hiddenindia.app.ui.theme.accentDiagonalBrush
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.defaultAvatarForAccount
import `in`.hiddenindia.app.ui.theme.glassBorderBrush
import `in`.hiddenindia.app.ui.theme.glassFillColor
import `in`.hiddenindia.app.ui.theme.normalizeAvatarSvg
import `in`.hiddenindia.app.ui.viewmodel.AuthFormState
import `in`.hiddenindia.app.ui.viewmodel.AuthViewModel
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel
import java.io.ByteArrayOutputStream

/**
 * Redesigned Settings & Profile screen matching the Midnight Glass reference mockups:
 * - Clean gear + Settings header with circular glass back button & SOS pill
 * - Sleek smoked-glass user banner card with luminous avatar halo ring & integrated stats row
 * - Unified crisp settings glass list panel matching the inspiration's clean rows & value hints
 * - Prominent glowing full-pill blue->violet Log Out CTA
 * - Preserves all Hidden India features, profile editing, avatar presets, upload, and theme toggle.
 */
@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    authViewModel: AuthViewModel,
    themeController: ThemeController,
    onOpenDestination: (String) -> Unit,
    onOpenItinerary: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenTranslator: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenResponsibleTourism: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val favoriteIds by authViewModel.favoriteIds.collectAsState()
    val savedItineraries by authViewModel.savedItineraries.collectAsState()
    val downloadedPackIds by viewModel.downloadedPackIds.collectAsState()
    var showEditModal by remember { mutableStateOf(false) }

    val isDark = LocalHiddenIndiaIsDark.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---- Reference-Style Header ----
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(glassFillColor(isDark, elevated = true))
                            .border(0.8.dp, glassBorderBrush(isDark, 0.9f), CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("btn_profile_back"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFB3C4FF) else GlassBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Settings",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE53935).copy(alpha = if (isDark) 0.18f else 0.12f))
                        .border(0.8.dp, Color(0xFFFF5A5F).copy(alpha = 0.50f), RoundedCornerShape(50))
                        .clickable(onClick = onOpenEmergency)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Emergency,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFFF6B6B) else Color(0xFFD32F2F),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "SOS",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = if (isDark) Color(0xFFFF9090) else Color(0xFFC62828)
                    )
                }
            }
        }

        // ---- Smoked-Glass Profile Hero Card (matching inspiration) ----
        item {
            val cardShape = RoundedCornerShape(26.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (isDark) 18.dp else 10.dp,
                        shape = cardShape,
                        ambientColor = GlassBlue.copy(alpha = if (isDark) 0.28f else 0.12f),
                        spotColor = GlassViolet.copy(alpha = if (isDark) 0.26f else 0.10f)
                    )
                    .clip(cardShape)
                    .background(if (isDark) Color(0xE80C1020) else Color(0xFAFFFFFF))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = if (isDark) listOf(
                                Color.White.copy(alpha = 0.26f),
                                GlassBlue.copy(alpha = 0.30f),
                                GlassViolet.copy(alpha = 0.20f)
                            ) else listOf(
                                Color.White,
                                Color(0xFFBAC8F4)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(900f, 500f)
                        ),
                        shape = cardShape
                    )
            ) {
                // Soft localized top-right indigo ambient light
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    GlassBlue.copy(alpha = if (isDark) 0.16f else 0.08f),
                                    Color.Transparent
                                ),
                                center = Offset(820f, 40f),
                                radius = 420f
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEditModal = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.padding(end = 14.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(accentDiagonalBrush())
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color(0xFF0A0D18) else Color.White)
                                    .padding(2.dp)
                            ) {
                                UserAvatar(
                                    src = currentUser?.avatar,
                                    name = currentUser?.name ?: "Explorer",
                                    size = AvatarSize.Lg
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(21.dp)
                                    .clip(CircleShape)
                                    .background(accentDiagonalBrush())
                                    .border(2.dp, if (isDark) Color(0xFF0C1020) else Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = currentUser?.name ?: "Explorer",
                                fontFamily = Inter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentUser?.email ?: "explorer@hiddenindia.in",
                                fontFamily = Inter,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(GlassBlue.copy(alpha = if (isDark) 0.16f else 0.10f))
                                    .border(0.7.dp, GlassBlue.copy(alpha = 0.35f), RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = (currentUser?.role ?: "Cultural Connoisseur").uppercase(),
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 8.5.sp,
                                    letterSpacing = 0.7.sp,
                                    color = if (isDark) Color(0xFFB3C4FF) else GlassBlue,
                                    maxLines = 1
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFEEF2FD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Edit profile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Compact glass stats strip with subtle vertical hairline dividers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isDark) Color(0xB8060811) else Color(0xFFF1F4FE))
                            .border(
                                0.8.dp,
                                if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD6DEF5),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatColumn(favoriteIds.size, "Saved", Modifier.weight(1f).clickable(onClick = onOpenFavorites))
                        Box(
                            modifier = Modifier
                                .width(0.8.dp)
                                .height(26.dp)
                                .background(if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFD0D9F2))
                        )
                        StatColumn(savedItineraries.size, "Trips", Modifier.weight(1f).clickable(onClick = onOpenFavorites))
                        Box(
                            modifier = Modifier
                                .width(0.8.dp)
                                .height(26.dp)
                                .background(if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFD0D9F2))
                        )
                        StatColumn(downloadedPackIds.size, "Offline", Modifier.weight(1f).clickable(onClick = onOpenVault))
                    }
                }
            }
        }

        // ---- Unified Sleek Settings Panel (matching inspiration bottom-right card) ----
        item {
            SettingsCard(isDark = isDark) {
                // Appearance / Theme Switch row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { themeController.toggle() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color.White.copy(alpha = 0.08f) else GlassBlue.copy(alpha = 0.12f))
                                .border(0.7.dp, if (isDark) Color.White.copy(alpha = 0.10f) else Color.Transparent, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (themeController.isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFEAF0FF) else GlassBlue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.padding(start = 13.dp)) {
                            Text(
                                text = "Appearance",
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (themeController.isDark) "Midnight Glass (Dark)" else "Cloud Frost (Light)",
                                fontFamily = Inter,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = themeController.isDark,
                        onCheckedChange = { themeController.toggle() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = GlassBlue,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color(0xFFBAC6E8),
                            uncheckedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("switch_theme")
                    )
                }

                SettingsDivider(isDark)

                SettingsRow(
                    icon = Icons.Filled.Translate,
                    iconTint = if (isDark) Color(0xFFEAF0FF) else GlassAmber,
                    title = "Language Assistant",
                    trailingValue = "17 languages",
                    isDark = isDark,
                    onClick = onOpenTranslator
                )

                SettingsDivider(isDark)

                SettingsRow(
                    icon = Icons.Filled.Download,
                    iconTint = if (isDark) Color(0xFFEAF0FF) else GlassBlue,
                    title = "Offline Downloads",
                    trailingValue = "${downloadedPackIds.size} saved",
                    isDark = isDark,
                    onClick = onOpenVault
                )

                SettingsDivider(isDark)

                SettingsRow(
                    icon = Icons.Filled.Bookmark,
                    iconTint = if (isDark) Color(0xFFEAF0FF) else GlassViolet,
                    title = "Saved Gems & Trips",
                    trailingValue = "${favoriteIds.size + savedItineraries.size}",
                    isDark = isDark,
                    onClick = onOpenFavorites
                )

                SettingsDivider(isDark)

                SettingsRow(
                    icon = Icons.Filled.Eco,
                    iconTint = if (isDark) GlassTeal else Color(0xFF0F766E),
                    title = "Responsible Tourism",
                    trailingValue = "Pledge",
                    isDark = isDark,
                    onClick = onOpenResponsibleTourism
                )

                SettingsDivider(isDark)

                SettingsRow(
                    icon = Icons.Filled.Emergency,
                    iconTint = if (isDark) Color(0xFFFF7B7B) else Color(0xFFD32F2F),
                    title = "Emergency SOS",
                    trailingValue = "100 • 108",
                    isDark = isDark,
                    onClick = onOpenEmergency
                )
            }
        }

        // ---- Glowing Full-Pill Log Out CTA (matching inspiration) ----
        item {
            val ctaShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(54.dp)
                    .shadow(
                        elevation = if (isDark) 16.dp else 10.dp,
                        shape = ctaShape,
                        ambientColor = GlassViolet.copy(alpha = 0.45f),
                        spotColor = GlassBlue.copy(alpha = 0.55f)
                    )
                    .clip(ctaShape)
                    .background(accentGradientBrush())
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.28f),
                        shape = ctaShape
                    )
                    .clickable(onClick = onLogout),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Logout,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = "Log Out",
                        color = Color.White,
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.5.sp
                    )
                }
            }
        }
    }

    if (showEditModal) {
        EditProfileDialog(
            authViewModel = authViewModel,
            currentName = currentUser?.name ?: "",
            currentRole = currentUser?.role ?: "Cultural Connoisseur",
            currentAvatar = currentUser?.avatar ?: "",
            currentEmail = currentUser?.email,
            currentUserId = currentUser?.id,
            onDismiss = { showEditModal = false }
        )
    }
}

@Composable
private fun StatColumn(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(horizontal = 6.dp)
    ) {
        Text(
            text = "$value",
            fontFamily = Inter,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label.uppercase(),
            fontFamily = JetBrainsMono,
            fontSize = 9.sp,
            letterSpacing = 0.6.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 11.sp
        )
    }
}

@Composable
private fun SettingsCard(isDark: Boolean, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDark) Color(0xE80C1020) else Color(0xFAFFFFFF))
            .border(
                width = 1.dp,
                brush = glassBorderBrush(isDark, alphaBoost = if (isDark) 0.95f else 0.90f),
                shape = shape
            )
    ) { content() }
}

@Composable
private fun SettingsDivider(isDark: Boolean) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(0.8.dp)
            .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE0E6F7))
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailingValue: String? = null,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color.White.copy(alpha = 0.07f) else iconTint.copy(alpha = 0.12f))
                    .border(0.7.dp, if (isDark) Color.White.copy(alpha = 0.09f) else Color.Transparent, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 13.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!trailingValue.isNullOrBlank()) {
                Text(
                    text = trailingValue,
                    fontFamily = Inter,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    authViewModel: AuthViewModel,
    currentName: String,
    currentRole: String,
    currentAvatar: String,
    currentEmail: String?,
    currentUserId: String?,
    onDismiss: () -> Unit
) {
    val isDark = LocalHiddenIndiaIsDark.current
    var nameInput by remember { mutableStateOf(currentName) }
    var roleInput by remember { mutableStateOf(currentRole) }
    val accountDefaultAvatar = remember(currentEmail, currentUserId) {
        defaultAvatarForAccount(currentEmail, currentUserId)
    }
    val normalizedDefaultAvatar = remember(accountDefaultAvatar) {
        normalizeAvatarSvg(accountDefaultAvatar)
    }
    val initialAvatar = remember(currentAvatar, accountDefaultAvatar) {
        if (currentAvatar.isBlank()) accountDefaultAvatar else normalizeAvatarSvg(currentAvatar)
    }
    var selectedAvatar by remember { mutableStateOf(initialAvatar) }
    val profileActionState by authViewModel.profileActionState.collectAsState()
    val context = LocalContext.current
    var justSaved by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val input = context.contentResolver.openInputStream(it)
                val bitmap = android.graphics.BitmapFactory.decodeStream(input)
                val maxSize = 256
                val ratio = minOf(maxSize.toFloat() / bitmap.width, maxSize.toFloat() / bitmap.height, 1f)
                val scaled = android.graphics.Bitmap.createScaledBitmap(bitmap, (bitmap.width * ratio).toInt(), (bitmap.height * ratio).toInt(), true)
                val out = ByteArrayOutputStream()
                scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, out)
                val base64 = android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP)
                selectedAvatar = "data:image/jpeg;base64,$base64"
            } catch (e: Exception) {
                Toast.makeText(context, "Please choose a valid image file.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(profileActionState) {
        if (profileActionState is AuthFormState.Idle && justSaved) {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val dialogShape = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(dialogShape)
                .background(if (isDark) Color(0xFF0D1120) else Color(0xFFFFFFFF))
                .border(1.dp, glassBorderBrush(isDark, 1f), dialogShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        "Customize Explorer Profile",
                        fontFamily = PlayfairDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Select an avatar preset, upload a photo, or update your name.",
                        fontFamily = Inter,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEEF2FD))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.padding(horizontal = 18.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    if (profileActionState is AuthFormState.Error) {
                        Text(
                            (profileActionState as AuthFormState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            fontFamily = Inter,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (isDark) Color(0xFF13182B) else Color(0xFFF3F6FE))
                            .border(0.8.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD6DEF5), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(accentDiagonalBrush())
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF0D1120) else Color.White)
                                .padding(2.dp)
                        ) {
                            UserAvatar(src = selectedAvatar, name = nameInput.ifBlank { "Explorer" }, size = AvatarSize.Lg)
                        }
                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text(
                                "Profile Picture",
                                fontFamily = Inter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Choose a preset below or upload your own.",
                                fontFamily = Inter,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isDark) Color(0xFF1B223C) else Color.White)
                                        .border(0.8.dp, if (isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFCBD4F2), RoundedCornerShape(50))
                                        .clickable { photoPicker.launch("image/*") }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Upload, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(14.dp))
                                    Text(
                                        "  Upload Photo",
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (normalizeAvatarSvg(selectedAvatar) != normalizedDefaultAvatar) {
                                    Text(
                                        "Reset to Default",
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        color = if (isDark) Color(0xFFB3C4FF) else GlassBlue,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(GlassBlue.copy(alpha = 0.14f))
                                            .border(0.8.dp, GlassBlue.copy(alpha = 0.38f), RoundedCornerShape(50))
                                            .clickable { selectedAvatar = normalizedDefaultAvatar }
                                            .padding(horizontal = 11.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        "CULTURAL EXPLORER PRESETS",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.7.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                item {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(220.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(AVATAR_PRESETS, key = { it.id }) { preset ->
                            val isSelected = normalizeAvatarSvg(selectedAvatar) == preset.svg
                            Column(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) GlassBlue.copy(alpha = if (isDark) 0.22f else 0.12f)
                                        else if (isDark) Color(0xFF13182B) else Color(0xFFF3F6FE)
                                    )
                                    .border(
                                        if (isSelected) 1.5.dp else 0.8.dp,
                                        if (isSelected) GlassBlue else if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD6DEF5),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { selectedAvatar = preset.svg }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.size(44.dp).clip(CircleShape)) {
                                    UserAvatar(src = preset.svg, name = preset.name, size = AvatarSize.Md)
                                }
                                Text(
                                    preset.name,
                                    fontFamily = Inter,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            "DISPLAY NAME",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                        LabeledTextField(nameInput, { nameInput = it }, "e.g. Explorer", isDark = isDark)
                        Text(
                            "EXPLORER TITLE / ROLE",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp, bottom = 5.dp)
                        )
                        LabeledTextField(roleInput, { roleInput = it }, "e.g. Cultural Connoisseur", isDark = isDark)
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Cancel",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable(onClick = onDismiss)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(accentGradientBrush())
                                .clickable(enabled = profileActionState !is AuthFormState.Loading) {
                                    justSaved = true
                                    authViewModel.updateProfile(
                                        name = nameInput.trim().ifBlank { currentName.ifBlank { "Explorer" } },
                                        role = roleInput.trim().ifBlank { "Conscious Explorer" },
                                        avatar = selectedAvatar.ifBlank { currentAvatar.ifBlank { accountDefaultAvatar } }
                                    )
                                }
                                .padding(horizontal = 20.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (profileActionState is AuthFormState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color.White)
                                Text("  Saving...", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                            } else {
                                Text("Save Changes", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledTextField(value: String, onValueChange: (String) -> Unit, placeholder: String, isDark: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDark) Color(0xFF13182B) else Color(0xFFF3F6FE))
            .border(0.8.dp, if (isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFD0D9F2), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontFamily = Inter, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
        )
        if (value.isEmpty()) {
            Text(placeholder, fontFamily = Inter, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
        }
    }
}
