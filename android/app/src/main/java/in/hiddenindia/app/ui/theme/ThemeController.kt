package `in`.hiddenindia.app.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private const val PREFS_NAME = "hidden_india_theme_prefs"
private const val KEY_THEME = "hidden_india_theme"

/**
 * Persists explicit user theme choice. Defaults to Dark ("Midnight Glass") so the
 * preview app opens directly into the Midnight Indigo Glass theme; users can still
 * toggle to the companion Cloud Periwinkle Frost light theme anytime.
 */
class ThemeController(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDark by mutableStateOf(
        when (prefs.getString(KEY_THEME, null)) {
            "light" -> false
            "dark" -> true
            else -> true
        }
    )
        private set

    fun toggle() {
        isDark = !isDark
        prefs.edit().putString(KEY_THEME, if (isDark) "dark" else "light").apply()
    }
}

@Composable
fun rememberThemeController(): ThemeController {
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember { ThemeController(context) }
}
