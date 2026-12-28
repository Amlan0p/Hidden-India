package `in`.hiddenindia.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.R
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.accentDiagonalBrush

enum class LogoSize(
    val box: androidx.compose.ui.unit.Dp,
    val corner: androidx.compose.ui.unit.Dp,
    val icon: androidx.compose.ui.unit.Dp,
    val title: androidx.compose.ui.unit.TextUnit,
    val tagline: androidx.compose.ui.unit.TextUnit
) {
    Sm(32.dp, 11.dp, 18.dp, 15.sp, 7.sp),
    Md(38.dp, 13.dp, 22.dp, 17.sp, 8.sp),
    Lg(48.dp, 16.dp, 26.dp, 20.sp, 9.sp)
}

@Composable
fun HiddenIndiaLogo(
    modifier: Modifier = Modifier,
    size: LogoSize = LogoSize.Sm,
    showText: Boolean = true,
    iconOnly: Boolean = false,
    darkTheme: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f
) {
    val badge: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(size.box)
                .clip(RoundedCornerShape(size.corner))
                .background(accentDiagonalBrush())
                .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(size.corner)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_temple_hindu),
                contentDescription = null,
                modifier = Modifier.size(size.icon),
                colorFilter = ColorFilter.tint(if (darkTheme) Color.Black else Color.White)
            )
        }
    }

    if (iconOnly || !showText) {
        Row(modifier = modifier) { badge() }
        return
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        badge()
        Column {
            Text(
                text = "Hidden India",
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = size.title,
                color = if (darkTheme) Color.White else Color(0xFF11162B)
            )
            Text(
                text = "EXPLORE · DISCOVER",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = size.tagline,
                letterSpacing = 1.2.sp,
                color = if (darkTheme) Color(0xFF93ADFF) else GlassBlue
            )
        }
    }
}
