package `in`.hiddenindia.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import `in`.hiddenindia.app.ui.components.HiddenIndiaLogo
import `in`.hiddenindia.app.ui.components.LogoSize
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassGradientButton
import `in`.hiddenindia.app.ui.theme.GlassIconCircle
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.ThemeController
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassPanel
import `in`.hiddenindia.app.ui.theme.glassShape
import `in`.hiddenindia.app.ui.viewmodel.AuthFormState
import `in`.hiddenindia.app.ui.viewmodel.AuthViewModel

private const val DEMO_EMAIL = "developer@hidden_india.in"
private const val DEMO_PASSWORD = "heritage123"

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    themeController: ThemeController,
    onBackToWelcome: () -> Unit,
    onNavigateToSignup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formState by authViewModel.loginFormState.collectAsState()
    val isDark = LocalHiddenIndiaIsDark.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var showForgotModal by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var formVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { formVisible = true }

    val isLoading = formState is AuthFormState.Loading
    val backendError = formState as? AuthFormState.Error
    val emailTrimmed = email.trim()
    val emailValid = emailTrimmed.isEmpty() ||
        emailTrimmed.equals(DEMO_EMAIL, ignoreCase = true) ||
        android.util.Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches() ||
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9._-]+\\.[A-Za-z]{2,}$").matches(emailTrimmed)
    val canSubmit = emailTrimmed.isNotEmpty() && password.isNotBlank() && emailValid && !isLoading

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassIconCircle(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = onBackToWelcome,
                isDark = isDark
            )
            GlassIconCircle(
                icon = if (themeController.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                contentDescription = "Toggle theme",
                onClick = { themeController.toggle() },
                tint = if (themeController.isDark) Color(0xFFF5C14A) else GlassBlue,
                isDark = isDark
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        AnimatedVisibility(
            visible = formVisible,
            enter = fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                slideInVertically(tween(380, easing = FastOutSlowInEasing)) { -it / 5 }
        ) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                HiddenIndiaLogo(size = LogoSize.Lg, showText = false, darkTheme = isDark)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    "Welcome Back",
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Sign in to sync saved gems, AI itineraries, chat history, and offline vaults.",
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassPanel(cornerRadius = 24.dp, elevated = true, isDark = isDark)
                .padding(20.dp)
        ) {
            val displayErrorMessage = localError ?: backendError?.message
            if (displayErrorMessage != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .glassPanel(
                            cornerRadius = 16.dp,
                            overrideFill = Color(0xFFEF4444).copy(alpha = 0.14f),
                            isDark = isDark
                        )
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Error, contentDescription = null, tint = Color(0xFFFF6B6B), modifier = Modifier.size(18.dp))
                        Text("  $displayErrorMessage", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFFFF8A8A))
                    }
                    if (backendError?.notFound == true) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("No account exists for this email.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(accentGradientBrush())
                                    .clickable(onClick = onNavigateToSignup)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Create Account", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            Text(
                "EMAIL ADDRESS",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            HiddenIndiaTextField(
                value = email,
                onValueChange = {
                    email = it
                    localError = null
                    if (formState is AuthFormState.Error) authViewModel.clearLoginError()
                },
                placeholder = "explorer@hiddenindia.com",
                trailingIcon = Icons.Filled.Mail,
                isError = !emailValid,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "PASSWORD",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Forgot password?",
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable { showForgotModal = true }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            HiddenIndiaTextField(
                value = password,
                onValueChange = {
                    password = it
                    localError = null
                    if (formState is AuthFormState.Error) authViewModel.clearLoginError()
                },
                placeholder = "••••••••",
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIconToggle = Pair(if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility) { passwordVisible = !passwordVisible },
                keyboardType = KeyboardType.Password
            )

            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                )
                Text("Remember me on this device", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(6.dp))

            GlassGradientButton(
                text = if (isLoading) "Authenticating..." else "Log In",
                trailingIcon = if (isLoading) null else Icons.Filled.ArrowForward,
                enabled = !isLoading,
                onClick = {
                    localError = null
                    if (email.isBlank()) {
                        localError = "Please enter your email address."
                    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
                        localError = "Please enter a valid email address."
                    } else if (password.isBlank()) {
                        localError = "Please enter your password."
                    } else {
                        authViewModel.login(email.trim(), password)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                height = 50.dp
            )

            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassShape(
                        shape = RoundedCornerShape(50),
                        overrideFill = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        isDark = isDark
                    )
                    .clickable(enabled = !isLoading) {
                        email = DEMO_EMAIL
                        password = DEMO_PASSWORD
                        authViewModel.login(DEMO_EMAIL, DEMO_PASSWORD)
                    }
                    .padding(vertical = 12.dp)
                    .testTag("btn_demo_login"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Text(
                    "  Try Demo Explorer Login",
                    fontFamily = Inter,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Don't have an account?", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.clickable(onClick = onNavigateToSignup).padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Create Account", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp).padding(start = 4.dp))
            }
        }
    }

    if (showForgotModal) {
        ForgotPasswordDialog(
            authViewModel = authViewModel,
            initialEmail = email,
            onDismiss = {
                showForgotModal = false
                authViewModel.clearForgotPasswordStatus()
            }
        )
    }
}

@Composable
private fun ForgotPasswordDialog(authViewModel: AuthViewModel, initialEmail: String, onDismiss: () -> Unit) {
    val isDark = LocalHiddenIndiaIsDark.current
    var forgotEmail by remember { mutableStateOf(initialEmail) }
    var newPassword by remember { mutableStateOf("") }
    val state by authViewModel.forgotPasswordState.collectAsState()
    val message by authViewModel.forgotPasswordMessage.collectAsState()
    val isLoading = state is AuthFormState.Loading
    val error = (state as? AuthFormState.Error)?.message

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassPanel(cornerRadius = 24.dp, elevated = true, isDark = isDark)
                .padding(20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.LockReset, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clickable(onClick = onDismiss))
            }
            Text("Reset Your Password", fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 12.dp))
            Text(
                "Enter your registered email address to set a new password or receive reset instructions.",
                fontFamily = Inter, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
            )

            if (message != null) {
                Text(
                    message ?: "", fontSize = 12.sp, color = GlassTeal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassTeal.copy(alpha = 0.14f))
                        .padding(10.dp)
                )
            }
            if (error != null) {
                Text(
                    error, fontSize = 12.sp, color = Color(0xFFFF8A8A),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                        .padding(10.dp)
                )
            }

            Text("REGISTERED EMAIL", fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
            HiddenIndiaTextField(value = forgotEmail, onValueChange = { forgotEmail = it }, placeholder = "explorer@hiddenindia.com", keyboardType = KeyboardType.Email)

            Spacer(modifier = Modifier.height(10.dp))
            Text("NEW PASSWORD (OPTIONAL — INSTANT RESET)", fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
            HiddenIndiaTextField(value = newPassword, onValueChange = { newPassword = it }, placeholder = "At least 6 characters", visualTransformation = PasswordVisualTransformation())

            Spacer(modifier = Modifier.height(16.dp))
            GlassGradientButton(
                text = if (isLoading) "Resetting..." else "Reset Password",
                enabled = !isLoading && forgotEmail.isNotBlank(),
                onClick = { authViewModel.resetPassword(forgotEmail.trim(), newPassword.ifBlank { null }) },
                modifier = Modifier.fillMaxWidth(),
                height = 46.dp
            )
        }
    }
}

@Composable
internal fun HiddenIndiaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingIconToggle: Pair<androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>? = null
) {
    val isDark = LocalHiddenIndiaIsDark.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        placeholder = {
            Text(
                placeholder,
                fontFamily = Inter,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        },
        textStyle = androidx.compose.ui.text.TextStyle(
            fontFamily = Inter,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        ),
        trailingIcon = {
            if (trailingIconToggle != null) {
                val (icon, onClick) = trailingIconToggle
                IconButton(onClick = onClick) {
                    Icon(
                        icon,
                        contentDescription = "Toggle password visibility",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (trailingIcon != null) {
                Icon(
                    trailingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (isDark) Color(0x99121936) else Color.White.copy(alpha = 0.85f),
            unfocusedContainerColor = if (isDark) Color(0x80101630) else Color.White.copy(alpha = 0.68f),
            errorContainerColor = if (isDark) Color(0x40EF4444) else Color(0x18EF4444),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF6B82D6).copy(alpha = 0.25f),
            errorBorderColor = Color(0xFFEF4444),
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}
