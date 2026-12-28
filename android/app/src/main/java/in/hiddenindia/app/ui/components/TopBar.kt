package `in`.hiddenindia.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.ui.theme.ForestGreen
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.SosCrimson
import `in`.hiddenindia.app.ui.theme.glassPanel
import `in`.hiddenindia.app.ui.theme.glassShape

/**
 * Compact Midnight Glass top bar replacing the old solid orange strip.
 * Keeps instant search with live suggestions, crimson-glass SOS pill, theme toggle,
 * avatar, and a subtle inline offline status dot pill only when relevant.
 */
@Composable
fun HiddenIndiaTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onAvatarClick: () -> Unit,
    onSosClick: () -> Unit,
    onOfflineStripClick: () -> Unit,
    avatarSrc: String?,
    avatarName: String?,
    isOfflineMode: Boolean,
    onLogoClick: () -> Unit = {},
    destinations: List<Destination> = emptyList(),
    onDestinationClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val q = searchQuery.trim().lowercase()

    val suggestions: List<Destination> = remember(q, destinations) {
        if (q.isBlank() || destinations.isEmpty()) emptyList()
        else {
            destinations.filter { dest ->
                dest.name.lowercase().contains(q) ||
                    dest.state.lowercase().contains(q) ||
                    dest.places.any { it.name.lowercase().contains(q) }
            }.sortedWith(
                compareBy(
                    { if (it.name.lowercase().startsWith(q)) 0 else 1 },
                    { if (it.name.lowercase().split(" ").any { w -> w.startsWith(q) }) 0 else 1 },
                    { if (it.state.lowercase().startsWith(q)) 0 else 1 },
                    { if (it.places.any { p -> p.name.lowercase().startsWith(q) }) 0 else 1 },
                    { it.name }
                )
            ).take(5)
        }
    }

    val barBg = if (isDarkTheme) Color(0xCC000000) else Color(0xCCF2F5FD)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .border(
                width = 0.5.dp,
                color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color(0xFF6B82D6).copy(alpha = 0.14f)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onLogoClick)
            ) {
                HiddenIndiaLogo(size = LogoSize.Sm, showText = false, iconOnly = true, darkTheme = isDarkTheme)
            }

            // Frosted glass search pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .glassShape(shape = RoundedCornerShape(50), elevated = false, isDark = isDarkTheme)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = if (isDarkTheme) Color(0xFF93ADFF) else GlassBlue,
                    modifier = Modifier.size(16.dp)
                )
                val searchInteraction = remember { MutableInteractionSource() }
                val isSearchFocused by searchInteraction.collectIsFocusedAsState()
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    interactionSource = searchInteraction,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focusManager.clearFocus()
                        onSearchSubmit()
                    }),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp),
                    textStyle = TextStyle(
                        fontFamily = Inter,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty() && !isSearchFocused) {
                                Text(
                                    "Search destinations...",
                                    fontFamily = Inter,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .clickable {
                                onSearchQueryChange("")
                                focusManager.clearFocus()
                            }
                    )
                }
            }

            // Crimson glass SOS pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(SosCrimson.copy(alpha = 0.90f), Color(0xFFB71C1C).copy(alpha = 0.90f))
                        )
                    )
                    .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .clickable { onSosClick() }
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Filled.Emergency, contentDescription = "SOS", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("SOS", color = Color.White, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }

            // Glass theme toggle circle
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .glassShape(shape = CircleShape, elevated = false, isDark = isDarkTheme)
                    .clickable { onToggleTheme() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = if (isDarkTheme) Color(0xFFF5C14A) else Color(0xFF4D6BFF),
                    modifier = Modifier.size(17.dp)
                )
            }

            // Avatar ring
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .border(1.2.dp, Color(0xFF7B93FF).copy(alpha = 0.55f), CircleShape)
                    .clickable { onAvatarClick() }
                    .padding(1.dp)
            ) {
                UserAvatar(src = avatarSrc, name = avatarName, size = AvatarSize.Sm)
            }
        }

        // Subtle offline indicator pill only when strict offline mode is toggled on
        if (isOfflineMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 8.dp)
                    .glassPanel(cornerRadius = 50.dp, overrideFill = ForestGreen.copy(alpha = 0.16f), isDark = isDarkTheme)
                    .clickable { onOfflineStripClick() }
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Circle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(7.dp))
                Text(
                    text = "Offline Vault Active • Using Cached Data",
                    fontFamily = Inter,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDarkTheme) Color(0xFF86EFAC) else Color(0xFF15803D)
                )
            }
        }

        // Live glass suggestions dropdown when typing
        if (suggestions.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 8.dp)
                    .glassPanel(cornerRadius = 18.dp, elevated = true, isDark = isDarkTheme)
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    text = "MATCHING DESTINATIONS (${suggestions.size})",
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
                suggestions.forEach { dest ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                focusManager.clearFocus()
                                onDestinationClick(dest.id)
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = dest.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                            Text(
                                text = " • ${dest.state}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = dest.category,
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}
