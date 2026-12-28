package `in`.hiddenindia.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassShape

@Composable
fun FloatingAiButtons(
    onOpenTranslator: () -> Unit,
    onOpenAskAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    Column(
        modifier = modifier.padding(end = 16.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Frosted glass Translator circle
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(10.dp, CircleShape, spotColor = GlassBlue.copy(alpha = 0.35f))
                .glassShape(shape = CircleShape, elevated = true, isDark = isDark)
                .clickable(onClick = onOpenTranslator),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Translate,
                contentDescription = "Translate & Language Assistant",
                tint = if (isDark) Color(0xFFB5C7FF) else GlassBlue,
                modifier = Modifier.size(21.dp)
            )
        }

        // Electric blue-violet gradient Ask AI pill
        Row(
            modifier = Modifier
                .shadow(12.dp, RoundedCornerShape(50), spotColor = GlassViolet.copy(alpha = 0.45f))
                .clip(RoundedCornerShape(50))
                .background(accentGradientBrush())
                .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                .clickable(onClick = onOpenAskAi)
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                "Ask AI",
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.White
            )
        }
    }
}
