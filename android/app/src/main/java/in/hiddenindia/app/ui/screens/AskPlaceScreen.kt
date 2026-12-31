package `in`.hiddenindia.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import `in`.hiddenindia.app.ui.components.GlassSelectorOption
import `in`.hiddenindia.app.ui.components.GlassSelectorSheet
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.data.ChatHistoryRepository
import `in`.hiddenindia.app.data.LocalConversation
import `in`.hiddenindia.app.data.MessageSender
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassIconCircle
import `in`.hiddenindia.app.ui.theme.GlassPeriwinkle
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LatticeDots
import `in`.hiddenindia.app.ui.theme.LatticeLoader
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.accentDiagonalBrush
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassPanel
import `in`.hiddenindia.app.ui.theme.glassShape
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

private val ALL_INDIA_SUGGESTIONS = listOf(
    "Plan a peaceful trip",
    "Best time to visit",
    "Street food in Kolkata",
    "Hidden gems in Kerala",
    "Tranquil stepwells in India"
)

/**
 * Full-bleed Midnight AMOLED Glass AI Travel Assistant matching the inspiration design:
 * - Clean full-bleed header with glowing AI avatar, subtitle, History & New Chat circles
 * - Compact destination scope selector pill
 * - Right-aligned electric blue->violet gradient user bubbles & left-aligned smoked glass AI cards
 * - Horizontal quick-suggestion glass pills hovering right above a floating glass pill composer
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskPlaceScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val messages by viewModel.chatMessages.collectAsState()
    val destination by viewModel.selectedDestination.collectAsState()
    val allDestinations by viewModel.allDestinations.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    val chatError by viewModel.chatError.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val currentConvId by viewModel.currentConversationId.collectAsState()

    var inputText by remember { mutableStateOf("") }
    var lastQuestion by remember { mutableStateOf("") }
    var locationMenuOpen by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var conversationToDelete by remember { mutableStateOf<LocalConversation?>(null) }
    val listState = rememberLazyListState()

    val density = LocalDensity.current
    val isImeOpen = WindowInsets.ime.getBottom(density) > 0

    LaunchedEffect(messages.size, isImeOpen) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    val suggestions = if (destination != null) {
        listOf(
            "Hidden legend of ${destination?.name}",
            "Food under ₹300 in ${destination?.name}",
            "Sunset spots in ${destination?.name}",
            "Local etiquette tips",
            "3-hour plan for ${destination?.name}"
        )
    } else ALL_INDIA_SUGGESTIONS

    val topCurtain = if (isDark) {
        Brush.verticalGradient(
            0.00f to Color(0xFC000000),
            0.62f to Color(0xEB000000),
            0.82f to Color(0x8A000000),
            1.00f to Color.Transparent
        )
    } else {
        Brush.verticalGradient(
            0.00f to Color(0xFCEBF0FD),
            0.62f to Color(0xEBEBF0FD),
            0.82f to Color(0x8AEBF0FD),
            1.00f to Color.Transparent
        )
    }
    val bottomCurtain = if (isDark) {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.24f to Color(0x70020308),
            0.52f to Color(0xCC000000),
            0.78f to Color(0xF0000000),
            1.00f to Color(0xFC000000)
        )
    } else {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.24f to Color(0x70EDF1FC),
            0.52f to Color(0xCCEDF1FC),
            0.78f to Color(0xF0EDF1FC),
            1.00f to Color(0xFCEDF1FC)
        )
    }
    val bottomMist = if (isDark) {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.50f to Color(0x1E3B4CCA),
            1.00f to Color(0x0A000000)
        )
    } else {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.50f to Color(0x24FFFFFF),
            1.00f to Color(0x30FFFFFF)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.ime)
    ) {
        // ---- Full-height Chat Message Stream (flows smoothly behind both top & bottom progressive blur curtains) ----
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(top = 128.dp, bottom = 152.dp + navBottom, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.sender == MessageSender.USER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Top
                ) {
                    if (!isUser) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp, end = 9.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accentDiagonalBrush())
                                .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                    }

                    val bubbleShape = RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (isUser) 20.dp else 6.dp,
                        bottomEnd = if (isUser) 6.dp else 20.dp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (isUser) 0.78f else 0.86f)
                            .then(
                                if (isUser) Modifier
                                    .shadow(10.dp, bubbleShape, spotColor = GlassViolet.copy(alpha = 0.45f))
                                    .clip(bubbleShape)
                                    .background(accentGradientBrush())
                                    .border(0.8.dp, Color.White.copy(alpha = 0.24f), bubbleShape)
                                else Modifier.glassShape(shape = bubbleShape, elevated = true, isDark = isDark)
                            )
                            .padding(horizontal = 15.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (isUser) msg.text else remember(msg.text) { cleanChatText(msg.text) },
                            fontFamily = Inter,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(end = 9.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accentDiagonalBrush()),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        }
                        Box(
                            modifier = Modifier
                                .glassShape(shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp), elevated = true, isDark = isDark)
                                .padding(horizontal = 13.dp, vertical = 9.dp)
                                .testTag("chat_typing_indicator")
                        ) {
                            LatticeLoader(
                                label = "Thinking",
                                color = if (isDark) GlassPeriwinkle else GlassBlue,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                cellSize = 3.2.dp,
                                gap = 1.5.dp,
                                glow = true,
                                showTimer = true
                            )
                        }
                    }
                }
            }

            if (chatError != null) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .glassPanel(
                                cornerRadius = 18.dp,
                                overrideFill = Color(0xFFEF4444).copy(alpha = 0.16f),
                                isDark = isDark
                            )
                            .padding(14.dp)
                    ) {
                        Text(chatError ?: "", fontFamily = Inter, fontSize = 12.sp, color = Color(0xFFFFA3A3))
                        if (lastQuestion.isNotBlank()) {
                            Text(
                                "Retry",
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .clickable { viewModel.sendChatMessage(lastQuestion) }
                                    .testTag("btn_retry_chat")
                            )
                        }
                    }
                }
            }
        }

        // ---- Floating Top Header with Progressive Fade Curtain Underneath ----
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(topCurtain)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    GlassIconCircle(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        size = 38.dp,
                        iconSize = 18.dp,
                        isDark = isDark,
                        modifier = Modifier.testTag("btn_ask_place_back")
                    )

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(10.dp, CircleShape, spotColor = GlassViolet.copy(alpha = 0.6f))
                            .clip(CircleShape)
                            .background(accentDiagonalBrush())
                            .border(1.dp, Color.White.copy(alpha = 0.30f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Travel Assistant",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = destination?.let { "Focused on ${it.name}" } ?: "Your travel buddy in India",
                                fontFamily = Inter,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassIconCircle(
                        icon = Icons.Filled.History,
                        contentDescription = "History",
                        onClick = {
                            viewModel.loadChatHistory()
                            showHistorySheet = true
                        },
                        size = 38.dp,
                        iconSize = 19.dp,
                        tint = MaterialTheme.colorScheme.tertiary,
                        isDark = isDark,
                        modifier = Modifier.testTag("btn_chat_history")
                    )
                    GlassIconCircle(
                        icon = Icons.Filled.Add,
                        contentDescription = "New Chat",
                        onClick = { viewModel.startNewChat() },
                        size = 38.dp,
                        iconSize = 20.dp,
                        tint = Color.White,
                        overrideFill = GlassBlue.copy(alpha = 0.85f),
                        isDark = true
                    )
                }
            }

            // Compact Context / Location Scope Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .glassShape(shape = RoundedCornerShape(50), elevated = false, isDark = isDark)
                            .clickable { locationMenuOpen = true }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("chat_location_selector"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                        Text(
                            text = destination?.let { "${it.name}, ${it.state}" } ?: "All India",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    }
                    if (locationMenuOpen) {
                        val chatLocationOptions = remember(allDestinations) {
                            buildList {
                                add(
                                    GlassSelectorOption(
                                        key = "__ALL_INDIA__",
                                        title = "All India",
                                        subtitle = "Pan-India travel guidance",
                                        searchTerms = "all india pan india",
                                        isAllOption = true
                                    )
                                )
                                allDestinations.forEach { dest ->
                                    add(
                                        GlassSelectorOption(
                                            key = dest.id,
                                            title = dest.name,
                                            subtitle = listOf(dest.state, dest.region)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • "),
                                            searchTerms = "${dest.name} ${dest.state} ${dest.region}"
                                        )
                                    )
                                }
                            }
                        }
                        GlassSelectorSheet(
                            title = "Chat Context",
                            subtitle = "Focus answers on a place or all of India",
                            options = chatLocationOptions,
                            selectedKey = destination?.id ?: "__ALL_INDIA__",
                            searchPlaceholder = "Search destination, state, or region…",
                            emptyText = "No matching destinations found",
                            isDark = isDark,
                            onDismiss = { locationMenuOpen = false },
                            onSelect = { option ->
                                viewModel.selectedDestination.value =
                                    if (option.key == "__ALL_INDIA__") null
                                    else allDestinations.find { it.id == option.key }
                                locationMenuOpen = false
                            }
                        )
                    }
                }
            }
        }

        // ---- Bottom Progressive Blur/Fade Curtain + Floating Suggestions & Composer ----
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(bottomCurtain)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(bottomMist)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(top = 24.dp, bottom = 12.dp)
            ) {
                // Quick Suggestions Pill Strip hovering over the blurred stream
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(suggestions) { chip ->
                        Box(
                            modifier = Modifier
                                .glassShape(shape = RoundedCornerShape(50), elevated = true, isDark = isDark)
                                .clickable(enabled = !isLoading) {
                                    lastQuestion = chip
                                    viewModel.sendChatMessage(chip)
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                chip,
                                fontFamily = Inter,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Floating Glass Pill Composer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .glassShape(shape = RoundedCornerShape(50), elevated = true, isDark = isDark)
                        .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .clickable(enabled = !isLoading) {
                                val chip = suggestions.random()
                                lastQuestion = chip
                                viewModel.sendChatMessage(chip)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Suggest prompt", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(17.dp))
                    }

                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        enabled = !isLoading,
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        textStyle = TextStyle(
                            fontFamily = Inter,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                            .testTag("chat_input_field"),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = destination?.let { "Ask about ${it.name}..." } ?: "Ask anything about India...",
                                        fontFamily = Inter,
                                        fontSize = 14.sp,
                                        style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    val canSend = inputText.isNotBlank() && !isLoading
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .then(
                                if (canSend) Modifier.background(accentGradientBrush())
                                else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                            .clickable(enabled = canSend) {
                                val text = inputText
                                inputText = ""
                                lastQuestion = text
                                viewModel.sendChatMessage(text)
                            }
                            .testTag("btn_send_chat"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            LatticeDots(
                                color = Color.White,
                                cellSize = 2.5.dp,
                                gap = 1.2.dp,
                                idleOpacity = 0.25f,
                                glow = false
                            )
                        } else {
                            Icon(
                                Icons.Filled.Send,
                                contentDescription = "Send",
                                tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // ---- Conversation History Bottom Sheet ----
    if (showHistorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = if (isDark) Color(0xFF0C1020) else Color(0xFFF3F6FE)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Conversation History", fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Saved AI chats on this device", fontFamily = Inter, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    GlassIconCircle(icon = Icons.Filled.Close, contentDescription = "Close", onClick = { showHistorySheet = false }, size = 34.dp, iconSize = 16.dp, isDark = isDark)
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (chatHistory.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No conversations yet", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Your AI travel chats will appear here.", fontFamily = Inter, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(chatHistory, key = { it.id }) { conv ->
                            val isCurrent = conv.id == currentConvId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassPanel(
                                        cornerRadius = 18.dp,
                                        elevated = isCurrent,
                                        overrideFill = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else null,
                                        isDark = isDark
                                    )
                                    .clickable {
                                        viewModel.selectConversation(conv.id)
                                        showHistorySheet = false
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isCurrent) {
                                            Text("ACTIVE • ", fontFamily = JetBrainsMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                                        }
                                        Text(conv.title, fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(conv.destinationName, fontFamily = JetBrainsMono, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
                                    Text("${ChatHistoryRepository.formatTimestamp(conv.updatedAt)} · ${conv.messages.size} messages", fontFamily = Inter, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                                }
                                IconButton(onClick = { conversationToDelete = conv }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (conversationToDelete != null) {
        val target = conversationToDelete!!
        AlertDialog(
            onDismissRequest = { conversationToDelete = null },
            containerColor = if (isDark) Color(0xFF10152A) else Color.White,
            title = { Text("Delete Conversation?", fontFamily = Inter, fontWeight = FontWeight.Bold) },
            text = { Text("Delete \"${target.title}\"? This cannot be undone.", fontFamily = Inter, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteConversation(target.id); conversationToDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { conversationToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

internal fun cleanChatText(input: String): String {
    var t = input.replace("\r", "")
    t = Regex("```[a-zA-Z]*\\n?([\\s\\S]*?)```").replace(t, "$1")
    t = Regex("(?m)^\\s{0,3}#{1,6}\\s*").replace(t, "")
    t = Regex("!\\[[^\\]]*\\]\\([^)]*\\)").replace(t, "")
    t = Regex("\\[([^\\]]+)\\]\\([^)]*\\)").replace(t, "$1")
    t = Regex("\\*\\*\\*([^*\\n]+?)\\*\\*\\*").replace(t, "$1")
    t = Regex("\\*\\*([^*\\n]+?)\\*\\*").replace(t, "$1")
    t = Regex("__([^_\\n]+?)__").replace(t, "$1")
    t = Regex("(^|[\\s(\\[])\\*(?!\\s)([^*\\n]+?)\\*(?=[\\s).,;:!?\\]]|$)", RegexOption.MULTILINE).replace(t, "$1$2")
    t = Regex("`([^`\\n]+)`").replace(t, "$1")
    t = Regex("(?m)^\\s*[-*+\u2022]\\s+").replace(t, "\u2022 ")
    t = Regex("(?m)^\\s*[-_*]{3,}\\s*$").replace(t, "")
    t = Regex("(?m)^\\s*>\\s?").replace(t, "")
    t = t.replace(Regex("\\*{2,}"), "")
    t = Regex("\\n{3,}").replace(t, "\n\n")
    return t.trim()
}
