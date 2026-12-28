package `in`.hiddenindia.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.data.SupportedLanguage
import `in`.hiddenindia.app.ui.components.rememberSpeechController
import `in`.hiddenindia.app.ui.theme.GlassAmber
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassPeriwinkle
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Gold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.accentDiagonalBrush
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassBorderBrush
import `in`.hiddenindia.app.ui.theme.glassFillColor
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

private val QUICK_PHRASES = listOf(
    "Where is the bus stop?",
    "How much is this?",
    "Thank you",
    "Delicious food!",
    "Can you help me?",
    "Water, please"
)

/**
 * Redesigned AMOLED Midnight Glass Local Language Assistant.
 * Preserves all supported languages, source/target swap, AI translation, TTS audio playback,
 * error retry, and testTags, while adding quick-try phrase chips and copy-to-clipboard.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslatorScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val languages by viewModel.allLanguages.collectAsState()
    val isTranslating by viewModel.isTranslating.collectAsState()
    val result by viewModel.translationResult.collectAsState()
    val error by viewModel.translationError.collectAsState()
    val speech = rememberSpeechController()
    var playingPhraseId by remember { mutableStateOf<String?>(null) }

    var inputText by remember { mutableStateOf("") }
    var sourceLanguage by remember(languages) {
        mutableStateOf(languages.find { it.name == "English" }?.name ?: "English")
    }
    var targetLanguage by remember(languages) {
        mutableStateOf<SupportedLanguage?>(
            languages.firstOrNull { it.name != "English" } ?: languages.firstOrNull()
        )
    }
    var targetDropdownExpanded by remember { mutableStateOf(false) }
    var sourceDropdownExpanded by remember { mutableStateOf(false) }
    var swapTurns by remember { mutableStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapTurns * 180f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "swap_rotation"
    )

    val sourceNative = remember(languages, sourceLanguage) {
        languages.find { it.name == sourceLanguage }?.nativeName.orEmpty()
    }

    fun speakPhrase(id: String, text: String, languageName: String?) {
        val speechCode = languages.find { it.name == languageName }?.speechCode
        playingPhraseId = id
        speech?.speak(text, speechCode) { playingPhraseId = null }
    }

    LaunchedEffect(inputText, targetLanguage) {
        if (result != null || error != null) viewModel.clearTranslation()
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sleek smoked-glass header bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) Color(0xE005070E) else Color(0xF0FFFFFF))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(glassFillColor(isDark, elevated = true))
                            .border(0.8.dp, glassBorderBrush(isDark, 0.9f), CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("btn_translator_back"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(accentDiagonalBrush()),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Language Assistant",
                            fontFamily = PlayfairDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "AI Phrase & Etiquette Guide",
                            fontFamily = Inter,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                if (languages.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GlassBlue.copy(alpha = if (isDark) 0.16f else 0.10f))
                            .border(0.8.dp, GlassBlue.copy(alpha = 0.38f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${languages.size} langs",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            color = if (isDark) Color(0xFFB3C4FF) else GlassBlue
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = 0.8.dp,
                color = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD6DEF5)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Translate traveler phrases across Indian languages with phonetic pronunciation guides and cultural etiquette tips.",
                fontFamily = Inter,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ---- Symmetrical Unified Language Picker Glass Bar ----
            val selectorShape = RoundedCornerShape(24.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 84.dp)
                    .clip(selectorShape)
                    .background(if (isDark) Color(0xE80C1020) else Color(0xFAFFFFFF))
                    .border(
                        width = 1.dp,
                        brush = glassBorderBrush(isDark, alphaBoost = 0.95f),
                        shape = selectorShape
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // FROM language picker
                Box(modifier = Modifier.weight(1f)) {
                    LanguageSelectorSlot(
                        label = "FROM",
                        languageName = sourceLanguage,
                        nativeName = sourceNative,
                        accent = GlassBlue,
                        isDark = isDark,
                        onClick = { sourceDropdownExpanded = true }
                    )
                }

                // Centered hairline + rotating glowing swap button
                Box(
                    modifier = Modifier.padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(0.8.dp)
                            .height(50.dp)
                            .background(if (isDark) Color.White.copy(alpha = 0.09f) else Color(0xFFD6DEF5))
                    )
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .shadow(
                                elevation = if (isDark) 10.dp else 4.dp,
                                shape = CircleShape,
                                ambientColor = GlassViolet.copy(alpha = 0.40f),
                                spotColor = GlassBlue.copy(alpha = 0.45f)
                            )
                            .clip(CircleShape)
                            .background(accentDiagonalBrush())
                            .border(0.8.dp, Color.White.copy(alpha = 0.30f), CircleShape)
                            .clickable {
                                swapTurns++
                                val prevSource = sourceLanguage
                                val prevTarget = targetLanguage
                                sourceLanguage = prevTarget?.name ?: sourceLanguage
                                targetLanguage = languages.find { it.name == prevSource } ?: targetLanguage
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Swap languages",
                            tint = Color.White,
                            modifier = Modifier
                                .size(19.dp)
                                .rotate(swapRotation)
                        )
                    }
                }

                // TO language picker
                Box(modifier = Modifier.weight(1f)) {
                    LanguageSelectorSlot(
                        label = "TO",
                        languageName = targetLanguage?.name ?: "Select",
                        nativeName = targetLanguage?.nativeName.orEmpty(),
                        accent = GlassViolet,
                        isDark = isDark,
                        onClick = { targetDropdownExpanded = true }
                    )
                }
            }

            // ---- Smoked-Glass Phrase Composer Card ----
            val hasText = inputText.isNotBlank()
            val composerShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(composerShape)
                    .background(if (isDark) Color(0xE80C1020) else Color(0xFAFFFFFF))
                    .border(
                        width = if (hasText) 1.1.dp else 1.dp,
                        brush = if (hasText) Brush.linearGradient(
                            colors = listOf(
                                GlassBlue.copy(alpha = 0.65f),
                                GlassViolet.copy(alpha = 0.55f)
                            )
                        ) else glassBorderBrush(isDark, alphaBoost = 0.90f),
                        shape = composerShape
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(GlassBlue)
                        )
                        Text(
                            text = sourceLanguage.uppercase(),
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.7.sp,
                            color = if (isDark) Color(0xFFB3C4FF) else GlassBlue
                        )
                    }

                    if (hasText) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEEF2FD))
                                .clickable { inputText = "" }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Clear",
                                fontFamily = Inter,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp)
                ) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        cursorBrush = SolidColor(if (isDark) Color(0xFF93B8FF) else GlassBlue),
                        textStyle = TextStyle(
                            fontFamily = Inter,
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("translator_input_field")
                    )
                    if (inputText.isEmpty()) {
                        Text(
                            text = "Type a phrase in $sourceLanguage…\ne.g. Where is the nearest bus stop?",
                            fontFamily = Inter,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${inputText.length} chars",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                }
            }

            // ---- Quick-Tap Traveler Phrases ----
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(
                    text = "QUICK PHRASES",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.7.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_PHRASES.forEach { phrase ->
                        val selected = inputText == phrase
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) GlassBlue.copy(alpha = if (isDark) 0.22f else 0.14f)
                                    else if (isDark) Color(0xFF0E1220)
                                    else Color(0xFFF0F4FD)
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = if (selected) GlassBlue.copy(alpha = 0.65f)
                                    else if (isDark) Color.White.copy(alpha = 0.10f)
                                    else Color(0xFFCBD4F2),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { inputText = phrase }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = phrase,
                                fontFamily = Inter,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected && isDark) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // ---- Glowing Full-Pill Translate CTA ----
            val canTranslate = inputText.isNotBlank() && targetLanguage != null && !isTranslating
            val ctaShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .then(
                        if (canTranslate) Modifier.shadow(
                            elevation = if (isDark) 16.dp else 10.dp,
                            shape = ctaShape,
                            ambientColor = GlassViolet.copy(alpha = 0.45f),
                            spotColor = GlassBlue.copy(alpha = 0.55f)
                        ) else Modifier
                    )
                    .clip(ctaShape)
                    .background(
                        if (canTranslate) accentGradientBrush()
                        else Brush.horizontalGradient(
                            if (isDark) listOf(Color(0xFF1A2138), Color(0xFF1E1E36))
                            else listOf(Color(0xFFDDE4F7), Color(0xFFE3DDF7))
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (canTranslate) Color.White.copy(alpha = 0.30f)
                        else if (isDark) Color.White.copy(alpha = 0.10f)
                        else Color(0xFFCBD4F2),
                        shape = ctaShape
                    )
                    .clickable(enabled = canTranslate) {
                        val target = targetLanguage?.name ?: return@clickable
                        viewModel.translate(text = inputText, targetLang = target)
                    }
                    .testTag("btn_translate"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isTranslating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Translating…",
                            fontFamily = Inter,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (canTranslate) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = targetLanguage?.name?.let { "Translate to $it" } ?: "Translate",
                            fontFamily = Inter,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (canTranslate) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ---- Error Glass Alert ----
            if (error != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFEF4444).copy(alpha = if (isDark) 0.14f else 0.10f))
                        .border(0.8.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = error ?: "",
                            color = if (isDark) Color(0xFFFFB4B4) else Color(0xFFB91C1C),
                            fontFamily = Inter,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "Retry",
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (isDark) Color(0xFFFF8F8F) else Color(0xFFB91C1C),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFEF4444).copy(alpha = 0.16f))
                            .clickable {
                                val target = targetLanguage?.name ?: return@clickable
                                viewModel.translate(text = inputText, targetLang = target)
                            }
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }

            // ---- Elevated Translation Result Glass Card ----
            AnimatedVisibility(
                visible = result != null,
                enter = fadeIn(tween(260)) + expandVertically(tween(280)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(180))
            ) {
                val translation = result ?: return@AnimatedVisibility
                val resShape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isDark) 18.dp else 10.dp,
                            shape = resShape,
                            ambientColor = GlassViolet.copy(alpha = if (isDark) 0.35f else 0.14f),
                            spotColor = GlassBlue.copy(alpha = if (isDark) 0.30f else 0.12f)
                        )
                        .clip(resShape)
                        .background(if (isDark) Color(0xED0C1020) else Color(0xFAFFFFFF))
                        .border(
                            width = 1.1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    GlassBlue.copy(alpha = 0.55f),
                                    GlassViolet.copy(alpha = 0.45f),
                                    Gold.copy(alpha = 0.35f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(900f, 700f)
                            ),
                            shape = resShape
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        GlassViolet.copy(alpha = if (isDark) 0.15f else 0.07f),
                                        Color.Transparent
                                    ),
                                    center = Offset(120f, 60f),
                                    radius = 440f
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top bar: target language pill + Copy & Audio controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Gold.copy(alpha = if (isDark) 0.16f else 0.12f))
                                    .border(0.7.dp, Gold.copy(alpha = 0.42f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Gold)
                                )
                                Text(
                                    text = (targetLanguage?.name ?: "Translation").uppercase(),
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = if (isDark) Gold else Color(0xFF92600A)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEEF2FD))
                                        .border(0.7.dp, if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFCBD4F2), CircleShape)
                                        .clickable {
                                            clipboard.setText(AnnotatedString(translation.translatedText))
                                            Toast.makeText(context, "Copied translation", Toast.LENGTH_SHORT).show()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy translation",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                val isPlaying = playingPhraseId == "custom_res"
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(accentDiagonalBrush())
                                        .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                                        .clickable {
                                            speakPhrase("custom_res", translation.translatedText, targetLanguage?.name)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.VolumeUp else Icons.Default.PlayArrow,
                                        contentDescription = "Play pronunciation",
                                        tint = Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        // Translated output
                        Text(
                            text = translation.translatedText,
                            fontFamily = PlayfairDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            lineHeight = 32.sp,
                            color = if (isDark) Gold else Color(0xFF1A2240)
                        )

                        // Phonetic guide pill
                        if (translation.phonetic.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDark) Color(0xFF13182B) else Color(0xFFF1F4FE))
                                    .border(0.7.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD6DEF5), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Pronunciation:  ${translation.phonetic}",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 11.5.sp,
                                    color = if (isDark) Color(0xFFD0DAF7) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE0E6F7)
                        )

                        // Literal meaning mini-tile
                        if (translation.literalMeaning.isNotBlank()) {
                            TranslationInsightRow(
                                icon = Icons.Default.MenuBook,
                                accent = GlassPeriwinkle,
                                label = "LITERAL MEANING",
                                body = translation.literalMeaning,
                                isDark = isDark
                            )
                        }

                        // Cultural etiquette mini-tile
                        if (translation.culturalTip.isNotBlank()) {
                            TranslationInsightRow(
                                icon = Icons.Default.Lightbulb,
                                accent = GlassTeal,
                                label = "CULTURAL TIP",
                                body = translation.culturalTip,
                                isDark = isDark
                            )
                        }
                    }
                }
            }
        }
    }

    if (sourceDropdownExpanded) {
        LanguagePickerBottomSheet(
            title = "Translate From",
            languages = languages,
            selectedName = sourceLanguage,
            accent = GlassBlue,
            isDark = isDark,
            onDismiss = { sourceDropdownExpanded = false },
            onSelect = { chosen ->
                sourceLanguage = chosen.name
                sourceDropdownExpanded = false
            }
        )
    }

    if (targetDropdownExpanded) {
        LanguagePickerBottomSheet(
            title = "Translate To",
            languages = languages,
            selectedName = targetLanguage?.name,
            accent = GlassViolet,
            isDark = isDark,
            onDismiss = { targetDropdownExpanded = false },
            onSelect = { chosen ->
                targetLanguage = chosen
                targetDropdownExpanded = false
            }
        )
    }
}

@Composable
private fun LanguageSelectorSlot(
    label: String,
    languageName: String,
    nativeName: String,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val slotShape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(slotShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMono,
                fontSize = 8.5.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.7.sp,
                color = accent
            )
            Text(
                text = languageName,
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (nativeName.isNotBlank() && nativeName != languageName) {
                Text(
                    text = nativeName,
                    fontFamily = Inter,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = "Choose $label language",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun TranslationInsightRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    label: String,
    body: String,
    isDark: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(if (isDark) Color(0xFF101526) else Color(0xFFF3F6FE))
            .border(0.7.dp, accent.copy(alpha = if (isDark) 0.24f else 0.18f), RoundedCornerShape(15.dp))
            .padding(11.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (isDark) 0.20f else 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
                color = accent
            )
            Text(
                text = body,
                fontFamily = Inter,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = if (isDark) Color(0xFFD6DEF5) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Sleek searchable Midnight Glass language picker bottom sheet replacing the plain DropdownMenu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguagePickerBottomSheet(
    title: String,
    languages: List<SupportedLanguage>,
    selectedName: String?,
    accent: Color,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSelect: (SupportedLanguage) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(languages, query) {
        val q = query.trim()
        if (q.isEmpty()) languages
        else languages.filter { lang ->
            lang.name.contains(q, ignoreCase = true) || lang.nativeName.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (isDark) Color(0xFF0A0D18) else Color(0xFFFFFFFF),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFFCBD4F2))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        fontFamily = PlayfairDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${languages.size} supported languages & dialects",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEEF2FD))
                        .border(0.8.dp, if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFD0D9F2), CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Frosted search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isDark) Color(0xFF13182B) else Color(0xFFF1F4FE))
                    .border(0.9.dp, glassBorderBrush(isDark, 0.90f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        cursorBrush = SolidColor(accent),
                        textStyle = TextStyle(
                            fontFamily = Inter,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (query.isEmpty()) {
                        Text(
                            text = "Search language or native script…",
                            fontFamily = Inter,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { query = "" }
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching languages found",
                        fontFamily = Inter,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(filtered, key = { it.name }) { lang ->
                        val isSelected = lang.name == selectedName
                        val rowShape = RoundedCornerShape(16.dp)
                        val badgeLabel = remember(lang.nativeName, lang.name) {
                            lang.nativeName.trim().take(1).ifBlank { lang.name.take(2).uppercase() }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(
                                    if (isSelected) accent.copy(alpha = if (isDark) 0.18f else 0.12f)
                                    else if (isDark) Color(0xFF101526)
                                    else Color(0xFFF5F7FE)
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.7.dp,
                                    brush = if (isSelected) accentDiagonalBrush() else glassBorderBrush(isDark, 0.55f),
                                    shape = rowShape
                                )
                                .clickable { onSelect(lang) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) accentDiagonalBrush()
                                            else Brush.linearGradient(
                                                listOf(
                                                    accent.copy(alpha = if (isDark) 0.24f else 0.16f),
                                                    GlassBlue.copy(alpha = if (isDark) 0.16f else 0.10f)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isSelected || isDark) Color.White else accent
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = lang.name,
                                        fontFamily = Inter,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 14.5.sp,
                                        color = if (isSelected && isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (lang.nativeName.isNotBlank() && lang.nativeName != lang.name) {
                                        Text(
                                            text = lang.nativeName,
                                            fontFamily = Inter,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(accentDiagonalBrush()),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
