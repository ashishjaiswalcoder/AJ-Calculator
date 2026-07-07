package com.example

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel) {
    val context = LocalContext.current
    val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val expression by viewModel.expression.collectAsStateWithLifecycle()
    val historyExpression by viewModel.historyExpression.collectAsStateWithLifecycle()
    val displayResult by viewModel.displayResult.collectAsStateWithLifecycle()

    val historyList by viewModel.historyList.collectAsStateWithLifecycle(initialValue = emptyList())

    // Sheets control state
    var showHistorySheet by remember { mutableStateOf(false) }

    // Screen dimension checks for responsive layout
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val isTablet = screenWidth >= 600

    // Solid clean flat background colors matching the video perfectly
    val backgroundColor = if (isDark) Color(0xFF17171C) else Color(0xFFF6F6F9)

    GlassCalculatorTheme(darkTheme = isDark) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopToolbar(
                        isDark = isDark,
                        onThemeToggle = { viewModel.toggleDarkMode() },
                        onHistoryClick = { if (!isTablet) showHistorySheet = true },
                        isTablet = isTablet
                    )
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Tablet Layout: show History sidebar
                    if (isTablet) {
                        Box(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                        ) {
                            HistorySidebar(
                                historyList = historyList,
                                onSelect = { viewModel.selectHistoryItem(it) },
                                onClearAll = { viewModel.clearAllHistory() }
                            )
                        }
                    }

                    // Calculator core layout
                    Box(
                        modifier = Modifier
                            .weight(2f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 500.dp)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // A. DISPLAY SECTION (3-line layout with real-time cursor)
                            DisplayPanel(
                                historyExpression = historyExpression,
                                expression = expression,
                                result = displayResult,
                                isDark = isDark
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            // B. KEYPAD GRID
                            KeypadGrid(
                                onKeyClick = { viewModel.onButtonClick(it) }
                            )
                        }
                    }
                }
            }

            // Sliding Drawers for Phone Mode
            if (!isTablet) {
                AnimatedVisibility(
                    visible = showHistorySheet,
                    enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                    exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable { showHistorySheet = false }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.82f)
                                .background(if (isDark) Color(0xFF17171C) else Color(0xFFF6F6F9))
                                .clickable(enabled = false) {}
                                .padding(16.dp)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Expression History",
                                        color = if (isDark) Color.white else Color(0xFF17171C),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { showHistorySheet = false }) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = "Close panel",
                                            tint = if (isDark) Color.white else Color(0xFF17171C)
                                        )
                                    }
                                }
                                Divider(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = if (isDark) Color(0x33FFFFFF) else Color(0x1F000000)
                                )
                                HistoryList(
                                    historyList = historyList,
                                    onSelect = {
                                        viewModel.selectHistoryItem(it)
                                        showHistorySheet = false
                                    },
                                    onClearAll = { viewModel.clearAllHistory() },
                                    isDark = isDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TOP TOOLBAR ---
@Composable
fun TopToolbar(
    isDark: Boolean,
    onThemeToggle: () -> Unit,
    onHistoryClick: () -> Unit,
    isTablet: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.AutoMode,
                contentDescription = null,
                tint = if (isDark) Color(0xFF2F58CD) else Color(0xFF1D4ED8),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "AJ",
                color = if (isDark) Color.white else Color(0xFF17171C),
                fontWeight = FontWeight.Light,
                fontSize = 20.sp
            )
            Text(
                text = "Calculator",
                color = if (isDark) Color(0xFF2F58CD) else Color(0xFF1D4ED8),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dark/Light Theme Switcher
            IconButton(onClick = onThemeToggle) {
                Icon(
                    if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle color scheme",
                    tint = if (isDark) Color.white else Color(0xFF17171C)
                )
            }

            // History slideout button
            if (!isTablet) {
                IconButton(
                    onClick = onHistoryClick,
                    modifier = Modifier.testTag("toolbar_history")
                ) {
                    Icon(
                        Icons.Filled.History,
                        contentDescription = "Open calculation history",
                        tint = if (isDark) Color.white else Color(0xFF17171C)
                    )
                }
            }
        }
    }
}

// --- DISPLAY PANEL WITH REAL-TIME CURSOR ---
@Composable
fun DisplayPanel(
    historyExpression: String,
    expression: String,
    result: String,
    isDark: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "CursorBlinking")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1000
                0.5f at 500
            },
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Line 1: History expression (pushed up when operator is clicked)
        Text(
            text = historyExpression.ifEmpty { " " },
            color = if (isDark) Color(0x66FFFFFF) else Color(0x6617171C),
            fontSize = 18.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .testTag("history_display")
        )

        // Line 2: Active input expression with a pulsing vertical orange cursor
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(
                text = expression,
                color = if (isDark) Color.white else Color(0xFF17171C),
                fontSize = if (expression.length > 12) 34.sp else 46.sp,
                fontWeight = FontWeight.Light,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .testTag("expression_display")
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(36.dp)
                    .background(Color(0xFFE15A2E).copy(alpha = cursorAlpha))
            )
        }

        // Line 3: Running preview result calculated in real-time
        Text(
            text = result,
            color = if (isDark) Color(0x80FFFFFF) else Color(0x8017171C),
            fontSize = 26.sp,
            fontWeight = FontWeight.Light,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .testTag("result_display")
        )
    }
}

// --- STANDARD KEYPAD GRIDS ---
@Composable
fun KeypadGrid(
    onKeyClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Row 1
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton("AC", onClick = { onKeyClick("AC") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.CLEAR)
            GlassButton("⌫", onClick = { onKeyClick("C") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.CLEAR)
            GlassButton("%", onClick = { onKeyClick("%") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.SECONDARY)
            GlassButton("÷", onClick = { onKeyClick("÷") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.OPERATOR)
        }

        // Row 2
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton("7", onClick = { onKeyClick("7") }, modifier = Modifier.weight(1f))
            GlassButton("8", onClick = { onKeyClick("8") }, modifier = Modifier.weight(1f))
            GlassButton("9", onClick = { onKeyClick("9") }, modifier = Modifier.weight(1f))
            GlassButton("×", onClick = { onKeyClick("×") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.OPERATOR)
        }

        // Row 3
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton("4", onClick = { onKeyClick("4") }, modifier = Modifier.weight(1f))
            GlassButton("5", onClick = { onKeyClick("5") }, modifier = Modifier.weight(1f))
            GlassButton("6", onClick = { onKeyClick("6") }, modifier = Modifier.weight(1f))
            GlassButton("−", onClick = { onKeyClick("−") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.OPERATOR)
        }

        // Row 4
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton("1", onClick = { onKeyClick("1") }, modifier = Modifier.weight(1f))
            GlassButton("2", onClick = { onKeyClick("2") }, modifier = Modifier.weight(1f))
            GlassButton("3", onClick = { onKeyClick("3") }, modifier = Modifier.weight(1f))
            GlassButton("+", onClick = { onKeyClick("+") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.OPERATOR)
        }

        // Row 5
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton("+/-", onClick = { onKeyClick("+/-") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.SECONDARY)
            GlassButton("0", onClick = { onKeyClick("0") }, modifier = Modifier.weight(1f))
            GlassButton(".", onClick = { onKeyClick(".") }, modifier = Modifier.weight(1f))
            GlassButton("=", onClick = { onKeyClick("=") }, modifier = Modifier.weight(1f), style = GlassButtonStyle.EQUAL)
        }
    }
}

// --- TABLET HISTORY SIDEBAR ---
@Composable
fun HistorySidebar(
    historyList: List<HistoryItem>,
    onSelect: (HistoryItem) -> Unit,
    onClearAll: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "History",
                color = if (isDark) Color.white else Color(0xFF17171C),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            if (historyList.isNotEmpty()) {
                Text(
                    text = "Clear All",
                    color = GlassTheme.accentRedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onClearAll() }
                        .padding(4.dp)
                        .testTag("clear_history_sidebar")
                )
            }
        }
        Divider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = if (isDark) Color(0x33FFFFFF) else Color(0x1F000000)
        )
        HistoryList(
            historyList = historyList,
            onSelect = onSelect,
            onClearAll = onClearAll,
            isDark = isDark
        )
    }
}

// --- RECYCLER-STYLE HISTORY LIST ---
@Composable
fun HistoryList(
    historyList: List<HistoryItem>,
    onSelect: (HistoryItem) -> Unit,
    onClearAll: () -> Unit,
    isDark: Boolean
) {
    if (historyList.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Filled.History,
                    contentDescription = null,
                    tint = if (isDark) Color(0x4DFFFFFF) else Color(0x4D000000),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No calculations yet",
                    color = if (isDark) Color(0x80FFFFFF) else Color(0x80000000),
                    fontSize = 14.sp
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(historyList) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0x13FFFFFF) else Color(0x0A000000))
                        .clickable { onSelect(item) }
                        .padding(12.dp)
                ) {
                    Text(
                        text = item.expression,
                        color = if (isDark) Color(0x80FFFFFF) else Color(0x80000000),
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "= ${item.result}",
                        color = if (isDark) Color(0xFF2F58CD) else Color(0xFF1D4ED8),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}
