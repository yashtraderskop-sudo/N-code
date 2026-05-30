package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NCodeCalculatorScreen(
    viewModel: NCodeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rawInput by viewModel.rawInput.collectAsStateWithLifecycle()
    val calculationResult by viewModel.calculationResult.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val toastEvent by viewModel.toastEvent.collectAsStateWithLifecycle()

    // Dialog state for code naming / saving
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitleInput by remember { mutableStateOf("") }
    var showHistoryDialog by remember { mutableStateOf(false) }

    // Handle incoming toasts/feedbacks
    LaunchedEffect(toastEvent) {
        toastEvent?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    // Modern Deep Charcoal & Midnight Blue Radial Gradient
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Slate 900
            Color(0xFF1E293B)  // Slate 800
        )
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "N-Code Generator",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "एन-कोड जनरेटर & कॅल्क्युलेटर",
                            fontSize = 12.sp,
                            color = Color(0xFF10B981), // Emerald Accent
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showHistoryDialog = true },
                        modifier = Modifier.testTag("history_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (historyList.isNotEmpty()) {
                                    Badge(
                                        containerColor = Color(0xFF10B981),
                                        contentColor = Color.White
                                    ) {
                                        Text(historyList.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "मागील इतिहास",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF0F172A)
                )
            )
        },
        containerColor = Color.Transparent,
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Tab Selectors
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = Color(0xFF1E293B).copy(alpha = 0.6f),
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                        color = Color(0xFF10B981)
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .padding(bottom = 12.dp)
            ) {
                Tab(
                    selected = activeTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("डायरेक्ट जनरेटर", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Direct Generator", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                    },
                    modifier = Modifier.testTag("tab_generator")
                )
                Tab(
                    selected = activeTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("कॅल्क्युलेटर", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Calculator Mode", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                    },
                    modifier = Modifier.testTag("tab_calculator")
                )
            }

            // Display Screens (Takes up top half)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E293B).copy(alpha = 0.8f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        // Header label indicating current state
                        Text(
                            text = if (activeTab == 0) "एन-कोड रिझल्ट (N-Code Output)" else "समीकरण (Formula & Math)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF10B981),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Visual Output: Mapped Alphabets (N-Codes)
                        val translatedCode = viewModel.convertDigitsToNCode(rawInput)
                        Text(
                            text = translatedCode.ifEmpty { "N..." },
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (translatedCode.isEmpty()) Color.LightGray.copy(alpha = 0.3f) else Color.White,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ncode_display")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Subtitle: Displays Raw numeric digits clicked for user comfort
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "संख्या (Numbers):",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                            Text(
                                text = rawInput.ifEmpty { "0" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF10B981).copy(alpha = 0.8f),
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("digits_display")
                            )
                        }

                        // Calculator Live Result Display:
                        if (activeTab == 1 && calculationResult.isNotEmpty()) {
                            Divider(
                                color = Color.White.copy(alpha = 0.1f),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                            
                            // Math results section
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "उत्तर (Result):",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    // Encoded result
                                    Text(
                                        text = viewModel.convertDigitsToNCode(calculationResult),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    // Raw mathematical answer
                                    Text(
                                        text = "(= $calculationResult)",
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Quick Actions Bar under Output Panel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Copy Translated text action
                            Button(
                                onClick = {
                                    val textToCopy = if (activeTab == 1 && calculationResult.isNotEmpty()) {
                                        viewModel.convertDigitsToNCode(calculationResult)
                                    } else {
                                        translatedCode
                                    }
                                    if (textToCopy.isNotEmpty()) {
                                        viewModel.copyToClipboard(textToCopy)
                                    }
                                },
                                enabled = translatedCode.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981),
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.White.copy(alpha = 0.1f),
                                    disabledContentColor = Color.White.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "कॉपी करा",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("कॉपी", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            // Save to Local Room Database Action
                            Button(
                                onClick = {
                                    saveTitleInput = ""
                                    showSaveDialog = true
                                },
                                enabled = translatedCode.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF8B5CF6), // Violet Purple Accent
                                    contentColor = Color.White,
                                    disabledContainerColor = Color.White.copy(alpha = 0.1f),
                                    disabledContentColor = Color.White.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("save_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = "जतन करा",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("जतन करा", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Keyboard Layout Controls (Strictly fits mobile screen dimensions using optimal weight spacers)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                // Formatting Legend Indicator (K=1, L=2...)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF334155).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Z=0", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("K=1", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("L=2", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("M=3", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("N=4", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("O=5", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("P=6", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Q=7", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("R=8", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("S=9", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Keyboard Rows Config
                val keys = if (activeTab == 0) {
                    // direct generator keys
                    listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("⌫", "0", "C")
                    )
                } else {
                    // math calculator keys
                    listOf(
                        listOf("7", "8", "9", "÷"),
                        listOf("4", "5", "6", "×"),
                        listOf("1", "2", "3", "-"),
                        listOf("C", "0", ".", "+"),
                        listOf("⌫", "=")
                    )
                }

                keys.forEach { rowKeys ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val weight = if (rowKeys.size == 1) 1f else 1f
                            Box(
                                modifier = Modifier
                                    .weight(weight)
                                    .height(if (activeTab == 0) 56.dp else 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(getKeyBackgroundColor(key))
                                    .clickable { viewModel.onKeyPress(key) }
                                    .testTag("key_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                KeyContent(key)
                            }
                        }
                    }
                }
            }
        }
    }

    // Save dialog popup
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("कोड जतन करा (Save Code)") },
            text = {
                Column {
                    Text(
                        text = "अनुवादित केलेला कोड: ${viewModel.convertDigitsToNCode(rawInput)}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = saveTitleInput,
                        onValueChange = { saveTitleInput = it },
                        label = { Text("शीर्षक / प्रोजेक्टचे नाव (Label/Project Title)") },
                        singleLine = true,
                        placeholder = { Text("उदा. Project A, Serial 3") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_title_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentCodeToHistory(saveTitleInput)
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("जतन करा (Save)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("रद्द करा")
                }
            }
        )
    }

    // History dialog sheet popup
    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("जतन केलेले कोड्स (History)", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    if (historyList.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                viewModel.clearAllHistory()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ClearAll,
                                contentDescription = "सर्व इतिहास पुसा",
                                tint = Color.Red
                            )
                        }
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                ) {
                    if (historyList.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "कोणताही इतिहास सापडला नाही.",
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "पहिला कोड जतन करण्यासाठी 'जतन करा' वर टॅप करा.",
                                color = Color.Gray.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(historyList) { item ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = item.code,
                                                color = Color(0xFF10B981),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 16.sp
                                            )
                                            Text(
                                                text = "संख्या: ${item.digits}",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }

                                        Row {
                                            IconButton(
                                                onClick = { viewModel.copyToClipboard(item.code) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = "कॉपी करा",
                                                    tint = Color.Gray
                                                )
                                            }
                                            IconButton(
                                                onClick = { viewModel.deleteHistoryItem(item.id) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "हटवा",
                                                    tint = Color.Red
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showHistoryDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("बंद करा")
                }
            }
        )
    }
}

@Composable
fun getKeyBackgroundColor(key: String): Color {
    return when (key) {
        "C" -> Color(0xFFEF4444).copy(alpha = 0.9f) // Coral Red
        "⌫" -> Color(0xFF64748B) // Slate Gray
        "=", "+", "-", "×", "÷" -> Color(0xFF8B5CF6) // Royal Violet for math operations
        else -> Color(0xFF334155).copy(alpha = 0.8f) // Deep Charcoal Slate for pure digits
    }
}

@Composable
fun KeyContent(key: String) {
    val mappedChar = when (key) {
        "1" -> "K"
        "2" -> "L"
        "3" -> "M"
        "4" -> "N"
        "5" -> "O"
        "6" -> "P"
        "7" -> "Q"
        "8" -> "R"
        "9" -> "S"
        "0" -> "Z"
        else -> ""
    }

    if (mappedChar.isNotEmpty()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Large Bold Custom Mapped Alphabets (Users requested to see alphabets prominently)
            Text(
                text = mappedChar,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            // Smaller visual indices representing keys
            Text(
                text = key,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF10B981) // High contrast emerald label for digits
            )
        }
    } else {
        // standard symbol elements like "+", "-", "⌫" or "="
        Text(
            text = key,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}
