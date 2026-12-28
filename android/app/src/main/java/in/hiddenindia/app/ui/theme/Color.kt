package `in`.hiddenindia.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ---- Midnight Indigo & Electric Periwinkle Glass Design System ----
// Default Dark Theme: deep midnight navy-indigo with translucent slate glass panels
// and electric sky-blue -> violet gradient accents.
// Companion Light Theme: airy cloud-periwinkle frost with milky glass panels.

// Shared Accent Palette (Electric Blue -> Indigo -> Violet)
val GlassBlue = Color(0xFF4A90FF)
val GlassPeriwinkle = Color(0xFF6376FF)
val GlassViolet = Color(0xFF8156FF)
val GlassGlowBlue = Color(0x555B86FF)
val GlassGlowViolet = Color(0x448156FF)

// Semantic Category & Status Colors
val Gold = Color(0xFFF5C14A)                  // Featured star / Heritage icon
val GlassAmber = Color(0xFFFF9F43)            // Spiritual icon / warm highlight
val GlassSky = Color(0xFF4DA3FF)              // Nature icon
val GlassTeal = Color(0xFF2DD4BF)             // Beaches / Eco / Downloaded check
val ForestGreen = Color(0xFF22C55E)           // Verified / online / downloaded check
val SosCrimson = Color(0xFFE53935)            // Emergency SOS primary button
val SosCrimsonBright = Color(0xFFFF4D4D)      // Emergency SOS highlights
val SosDarkTop = Color(0xFF47101A)            // Emergency SOS atmospheric gradient top
val SosDarkMid = Color(0xFF1A090F)            // Emergency SOS atmospheric gradient mid

// ---- Light Mode: Cloud Periwinkle Frost ----
val LightSurface = Color(0xFFF2F5FD)
val LightBackgroundTop = Color(0xFFE8EEFF)
val LightBackgroundBottom = Color(0xFFF5F6FC)
val LightOnSurface = Color(0xFF11162B)
val LightOnSurfaceVariant = Color(0xFF525C80)
val LightPrimary = Color(0xFF4D6BFF)
val LightPrimaryDark = Color(0xFF3950CC)
val LightPrimaryContainer = Color(0xFF5B7CFA)
val LightOnPrimaryContainer = Color(0xFFFFFFFF)
val LightTertiary = Color(0xFF7B5CFA)
val LightTertiaryContainer = Color(0xFFE5E9FF)
val LightOnTertiaryContainer = Color(0xFF273170)
val LightSurfaceContainerLow = Color(0xF5F5F8FF)
val LightSurfaceContainer = Color(0xFAFFFFFF)
val LightSurfaceContainerHigh = Color(0xF5EBF0FD)
val LightOutlineVariant = Color(0xFFBFC8E8)
val LightGlassFill = Color(0xD9FFFFFF)        // ~85% frosted white
val LightGlassFillElevated = Color(0xF0FFFFFF)// ~94% frosted white
val LightGlassBorder = Color(0xB3FFFFFF)
val LightGlassStroke = Color(0x3D4D6BFF)

// ---- Dark Mode: AMOLED Black + Ambient Glow Glass ----
val DarkBackground = Color(0xFF000000)        // Pure AMOLED black base
val DarkBackgroundMid = Color(0xFF050712)     // Subtle deep transition
val DarkBackgroundGlow = Color(0xFF1D2452)    // Ambient indigo radial glow
val DarkSecondaryBackground = Color(0xFF05060C)
val DarkCard = Color(0xD40F1322)              // Crisp smoked glass base
val DarkElevatedSurface = Color(0xE8171D33)   // Elevated smoked glass
val DarkInputBackground = Color(0xD90E1220)   // Translucent search/input glass

val DarkPrimary = Color(0xFF6482FF)           // Electric periwinkle
val DarkPrimaryDark = Color(0xFF4B67E5)
val DarkSecondaryOrange = Color(0xFF8156FF)   // Violet accent
val DarkPrimaryContainer = Color(0xFF5B7CFA)
val DarkOnPrimary = Color(0xFFFFFFFF)
val DarkOnPrimaryContainer = Color(0xFFFFFFFF)

val DarkTertiary = Color(0xFF8FA6FF)
val DarkTertiaryContainer = Color(0xEB171D33)
val DarkOnTertiaryContainer = Color(0xFFD6E0FF)

val DarkSurface = Color(0xF20D1120)           // Crisp near-opaque surface for menus/sheets/cards
val DarkOnSurface = Color(0xFFF5F7FF)
val DarkOnSurfaceVariant = Color(0xFFB4BEDE)
val DarkMutedText = Color(0xFF7D88B0)

val DarkSurfaceContainerLowest = Color(0xFF000000)
val DarkSurfaceContainerLow = Color(0xFA0A0D18)
val DarkSurfaceContainer = Color(0xFA0D1120)
val DarkSurfaceContainerHigh = Color(0xFC13182B)
val DarkSurfaceContainerHighest = Color(0xFF1A2138)
val DarkOutlineVariant = Color(0x47A3B4FF)    // Crisper hairline glass border on black
val DarkOutline = Color(0xFF596696)
val DarkError = Color(0xFFFF5A5F)
val DarkSuccess = Color(0xFF2DD4BF)

// Glass chrome helpers
val LightGlassBg = Color(0xE0F2F5FD)
val DarkGlassBg = Color(0xEB05070E)
val DarkGlassFill = Color(0xD90E1220)         // ~85% smoked glass — readable on every backdrop
val DarkGlassFillElevated = Color(0xED141A2E) // ~93% elevated glass — zero text bleed
val DarkGlassBorderTop = Color(0x42FFFFFF)    // Crisper specular white top highlight
val DarkGlassBorderBottom = Color(0x268CA4FF) // Soft indigo lower edge
val LightGlowShadow = Color(0x405B7CFA)
val DarkGlowShadow = Color(0x4D6482FF)

// ---- Back-compat aliases for existing screen references ----
val TerracottaPrimary: Color
    @Composable get() = if (LocalHiddenIndiaIsDark.current) DarkPrimary else LightPrimary
val TerracottaDark: Color
    @Composable get() = if (LocalHiddenIndiaIsDark.current) DarkPrimaryDark else LightPrimaryDark
val HeritageGold = Gold
