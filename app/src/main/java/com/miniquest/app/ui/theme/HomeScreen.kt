package com.miniquest.app.ui.theme

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import com.miniquest.app.R
import kotlinx.coroutines.delay
val PixelFont = FontFamily(Font(R.font.pf))

enum class AppScreen {
    HOME,
    WIZARD_ROOM
}

enum class BottomCardType {
    LOGS,
    WIZARD,
    WOODEN_FISH,
    MUSIC,
    EMPTY
}

fun Color.darken(factor: Float = 0.6f): Color {
    return Color(
        red = (this.red * factor).coerceIn(0f, 1f),
        green = (this.green * factor).coerceIn(0f, 1f),
        blue = (this.blue * factor).coerceIn(0f, 1f),
        alpha = this.alpha
    )
}

@Composable
fun HardShadowBox(
    modifier: Modifier = Modifier,
    offset: androidx.compose.ui.unit.Dp = 4.dp,
    color: Color = Color.Black,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = offset, y = offset)
                .background(color)
        )
        // Content layer
        Box {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                Toast.makeText(context, "Notification permission granted!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Notifications disabled", Toast.LENGTH_SHORT).show()
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val quests by viewModel.allQuests.collectAsState()
    val playerStats by viewModel.playerStats.collectAsState()
    val steps by viewModel.currentSteps.collectAsState()
    val hasSensor = viewModel.hasSensor
    val wizardReply by viewModel.wizardReply.collectAsState()
    val isWizardThinking by viewModel.isWizardThinking.collectAsState()
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var isCharacterAreaExpanded by remember { mutableStateOf(false) }
    val animatedGold by animateIntAsState(playerStats?.gold ?: 0, label = "Gold")
    val animatedSteps by animateIntAsState(steps, label = "Steps")
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEEEEEE))
    ) {
        AnimatedContent(
            targetState = viewModel.showSplashScreen,
            transitionSpec = {
                if (targetState) {
                    fadeIn() togetherWith fadeOut()
                } else {
                    fadeIn(animationSpec = tween(600)) togetherWith
                            slideOutVertically(animationSpec = tween(600)) { -it } + fadeOut(animationSpec = tween(600))
                }
            },
            label = "SplashTransition"
        ) { showSplash ->
            if (showSplash) {
                OpeningSplashScreen(
                    viewModel = viewModel,
                    steps = animatedSteps,
                    gold = animatedGold
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            if (targetState == AppScreen.WIZARD_ROOM) {
                                slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                            } else {
                                slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                            }
                        },
                        label = "ScreenTransition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.WIZARD_ROOM -> {
                                WizardScreen(
                                    onBack = { currentScreen = AppScreen.HOME },
                                    onAsk = { q -> viewModel.askGrandWizard(q) },
                                    wizardReply = wizardReply,
                                    isThinking = isWizardThinking
                                )
                            }
                            AppScreen.HOME -> {
                                MainContent(
                                    viewModel = viewModel,
                                    quests = quests,
                                    playerStats = playerStats,
                                    steps = steps,
                                    hasSensor = hasSensor,
                                    onOpenWizard = { currentScreen = AppScreen.WIZARD_ROOM },
                                    animatedGoldForChar = animatedGold,
                                    animatedStepsForChar = animatedSteps,
                                    onToggleCharacterExpand = { isCharacterAreaExpanded = !isCharacterAreaExpanded }
                                )
                            }
                        }
                    }

                    // Expand layer
                    AnimatedVisibility(
                        visible = isCharacterAreaExpanded && currentScreen == AppScreen.HOME,
                        enter = fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.95f),
                        exit = fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.95f),
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(100f)
                    ) {
                        ExpandedCharacterScreen(
                            steps = animatedSteps,
                            gold = animatedGold,
                            viewModel = viewModel,
                            onClose = { isCharacterAreaExpanded = false }
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("NewApi")
@Composable
fun OpeningSplashScreen(
    viewModel: AppViewModel,
    steps: Int,
    gold: Int
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val density = LocalDensity.current
    val startOffsetX = with(density) { -(screenWidth / 2 + 100.dp).toPx() }
    val characterOffsetX = remember { androidx.compose.animation.core.Animatable(startOffsetX) }
    val uiAlpha = remember { androidx.compose.animation.core.Animatable(0f) }

    LaunchedEffect(Unit) {
        characterOffsetX.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing)
        )
        delay(200)
        uiAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE0E0E0)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = 2.0f
                        scaleY = 2.0f
                        translationX = characterOffsetX.value
                    }
            ) {
                PixelCharacterDisplay(
                    steps = steps,
                    gold = gold,
                    onInteract = { viewModel.clickCharacterBonus() }
                )
            }

            Spacer(modifier = Modifier.height(140.dp))

            Box(modifier = Modifier.graphicsLayer { alpha = uiAlpha.value }) {
                HardShadowBox(
                    modifier = Modifier.width(200.dp).height(56.dp),
                    offset = 4.dp
                ) {
                    Button(
                        onClick = { viewModel.dismissSplashScreen() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RectangleShape,
                        border = BorderStroke(2.dp, Color.Black),
                        modifier = Modifier.fillMaxSize(),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = "START DAY",
                            fontFamily = PixelFont,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
                .graphicsLayer { alpha = uiAlpha.value }
        ) {
            Text(
                text = "Every step counts.",
                fontFamily = PixelFont,
                color = Color.Black,
                fontSize = 12.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainContent(
    viewModel: AppViewModel,
    quests: List<com.miniquest.app.model.Quest>,
    playerStats: com.miniquest.app.model.PlayerStats?,
    steps: Int,
    hasSensor: Boolean,
    onOpenWizard: () -> Unit,
    animatedGoldForChar: Int,
    animatedStepsForChar: Int,
    onToggleCharacterExpand: () -> Unit
) {
    val context = LocalContext.current
    var showTypeDialog by remember { mutableStateOf(false) }
    var showInputDialog by remember { mutableStateOf(false) }
    var showShopDialog by remember { mutableStateOf(false) }
    val showEmergencyAlert by viewModel.showEmergencyAlert.collectAsState()
    var isListExpanded by remember { mutableStateOf(false) }
    val animatedExpProgress by animateFloatAsState(
        targetValue = if (playerStats != null && playerStats.maxExp > 0)
            playerStats.currentExp.toFloat() / playerStats.maxExp.toFloat()
        else 0f,
        label = "Exp"
    )

    var showLevelUpAnimation by remember { mutableStateOf(false) }
    var previousLevel by remember { mutableIntStateOf(-1) }
    val currentLevel = playerStats?.level

    LaunchedEffect(currentLevel) {
        currentLevel?.let { level ->
            if (previousLevel == -1) {
                previousLevel = level
            } else if (level > previousLevel) {
                showLevelUpAnimation = true
                previousLevel = level
            }
        }
    }
    LaunchedEffect(showLevelUpAnimation) {
        if (showLevelUpAnimation) {
            delay(3000)
            showLevelUpAnimation = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("MiniQuest", fontFamily = PixelFont, fontWeight = FontWeight.Black, color = Color.Black) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White),
                actions = {
                    IconButton(onClick = { showShopDialog = true }) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Shop", tint = Color.Black)
                    }
                },
                modifier = Modifier.border(BorderStroke(2.dp, Color.Black))
            )
        },
        //The shadow doesn't look good, remember to change it
        floatingActionButton = {
            HardShadowBox(
                modifier = Modifier.size(64.dp),
                offset = 6.dp,
                color = Color.Black.copy(0.4f)
            ) {
                FloatingActionButton(
                    onClick = { showTypeDialog = true },
                    containerColor = Color(0xFFFFC107),
                    contentColor = Color.Black,
                    shape = RectangleShape,
                    modifier = Modifier.fillMaxSize().border(2.dp, Color.Black),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Color(0xFFEEEEEE))
        ) {
            // Character Area
            Box(
                modifier = Modifier
                    .weight(0.32f)
                    .fillMaxWidth()
                    .background(Color(0xFFE3F2FD))
                    .clickable { onToggleCharacterExpand() }
                    .border(BorderStroke(2.dp, Color.Black)),
                contentAlignment = Alignment.Center
            ) {
                PixelCharacterDisplay(
                    steps = animatedStepsForChar,
                    gold = animatedGoldForChar,
                    onInteract = {
                        val bonus = viewModel.clickCharacterBonus()
                        if (bonus > 0) {
                            Toast.makeText(context, "Lucky! Found $bonus Gold! ", Toast.LENGTH_SHORT).show()
                        }
                        bonus
                    }
                )
                Box(Modifier.align(Alignment.BottomEnd).padding(8.dp)) {
                    Text("TAP TO EXPAND", fontFamily = PixelFont, fontSize = 8.sp, color = Color.Black.copy(0.5f))
                }
            }

            // Stats Dashboard
            playerStats?.let { stats ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    HardShadowBox(
                        offset = 6.dp,
                        color = Color.Black.copy(alpha = 0.15f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .border(BorderStroke(2.dp, Color.Black))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color.Black)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "LV.${stats.level}",
                                                fontFamily = PixelFont,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 12.sp,
                                                color = Color.White,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "$animatedGoldForChar G",
                                            fontFamily = PixelFont,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp,
                                            color = Color(0xFFFFC107)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (hasSensor) {
                                            Text(
                                                text = "⚡ $animatedStepsForChar",
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = PixelFont,
                                                fontSize = 16.sp,
                                                color = Color.Black
                                            )
                                        }
                                        if (steps >= 10) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(Modifier.height(30.dp).width(60.dp)) {
                                                Box(Modifier.matchParentSize().offset(2.dp, 2.dp).background(Color.Black))
                                                Button(
                                                    onClick = { viewModel.claimEnergy() },
                                                    shape = RectangleShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                                                    border = BorderStroke(2.dp, Color.Black),
                                                    contentPadding = PaddingValues(0.dp),
                                                    modifier = Modifier.fillMaxSize()
                                                ) {
                                                    Text("GET", fontFamily = PixelFont, fontSize = 10.sp, color = Color.White)
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // xp
                                Column(Modifier.fillMaxWidth()) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("EXP", fontFamily = PixelFont, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("${playerStats.currentExp}/${playerStats.maxExp}", fontFamily = PixelFont, fontSize = 10.sp)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(12.dp)
                                            .border(2.dp, Color.Black, RectangleShape)
                                            .background(Color.White)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animatedExpProgress)
                                                .fillMaxHeight()
                                                .background(Color(0xFF4CAF50))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quest List
            Box(
                modifier = Modifier
                    .weight(0.68f)
                    .fillMaxWidth()
                    .background(Color(0xFFEEEEEE))
            ) {
                val activeQuests = quests.filter { !it.isCompleted }
                val completedQuests = quests.filter { it.isCompleted }

                DraggableQuestList(
                    quests = activeQuests,
                    isExpanded = isListExpanded,
                    onMove = { from, to -> viewModel.moveQuest(from, to) },
                    onComplete = { viewModel.completeQuest(it) },
                    onDelete = { viewModel.deleteQuest(it) },
                    onToggleExpand = { isListExpanded = !isListExpanded },
                    bottomContent = {
                        DraggableBottomGrid(
                            completedQuests = completedQuests,
                            onClearLogs = { viewModel.clearCompletedQuests() },
                            onOpenWizard = onOpenWizard
                        )
                    }
                )
            }
        }

        LevelUpOverlay(isVisible = showLevelUpAnimation, level = playerStats?.level ?: 1)

        if (showEmergencyAlert) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissEmergencyAlert() },
                icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Black) },
                title = { Text("EMERGENCY QUEST!", fontFamily = PixelFont, fontWeight = FontWeight.Black, color = Color.Red) },
                text = { Text("It appears to be an urgent task!", fontFamily = PixelFont) },
                containerColor = Color.White,
                shape = RectangleShape,
                modifier = Modifier.border(2.dp, Color.Black),
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissEmergencyAlert() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = RectangleShape,
                        border = BorderStroke(2.dp, Color.Black),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Text("CHECK", fontFamily = PixelFont)
                    }
                }
            )
        }
        if (showTypeDialog) {
            Dialog(onDismissRequest = { showTypeDialog = false }) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.wrapContentSize()) {
                    HardShadowBox(offset = 8.dp, color = Color.Black) {
                        Column(
                            Modifier
                                .background(Color.White)
                                .border(2.dp, Color.Black)
                                .padding(24.dp)
                                .width(IntrinsicSize.Max)
                        ) {
                            Text("NEW CHALLENGE", fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.addRandomAdventure(); showTypeDialog = false },
                                shape = RectangleShape,
                                border = BorderStroke(2.dp, Color.Black),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Black, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("ADVENTURE", fontFamily = PixelFont)
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { showTypeDialog = false; showInputDialog = true },
                                shape = RectangleShape,
                                border = BorderStroke(2.dp, Color.Black),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CUSTOM", fontFamily = PixelFont)
                            }
                        }
                    }
                }
            }
        }
        if (showInputDialog) {
            InputQuestDialog(
                onDismiss = { showInputDialog = false },
                onConfirm = { text, difficulty -> viewModel.addRoutineQuest(text, difficulty); showInputDialog = false }
            )
        }
        if (showShopDialog) {
            ShopDialog(
                currentGold = playerStats?.gold ?: 0,
                onDismiss = { showShopDialog = false },
                onBuy = { cost -> viewModel.spendGold(cost) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraggableQuestList(
    quests: List<com.miniquest.app.model.Quest>,
    isExpanded: Boolean,
    onMove: (Int, Int) -> Unit,
    onComplete: (com.miniquest.app.model.Quest) -> Unit,
    onDelete: (com.miniquest.app.model.Quest) -> Unit,
    onToggleExpand: () -> Unit,
    bottomContent: @Composable () -> Unit
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("miniquest_ui_prefs", Context.MODE_PRIVATE) }
    val localQuests = remember { mutableStateListOf<com.miniquest.app.model.Quest>() }
    var draggingItemId by remember { mutableStateOf<Int?>(null) }

    fun saveQuestOrder(items: List<com.miniquest.app.model.Quest>) {
        val ids = items.joinToString(",") { it.id.toString() }
        sharedPrefs.edit().putString("quest_sort_order", ids).apply()
    }

    LaunchedEffect(quests, draggingItemId) {
        if (draggingItemId == null) {
            val savedOrderStr = sharedPrefs.getString("quest_sort_order", null)
            val sortedList = if (savedOrderStr != null) {
                try {
                    val savedIds = savedOrderStr.split(",").mapNotNull { it.toIntOrNull() }
                    quests.sortedBy { quest ->
                        val idx = savedIds.indexOf(quest.id)
                        if (idx == -1) -1 else idx
                    }
                } catch (e: Exception) { quests }
            } else { quests }

            if (localQuests.toList() != sortedList) {
                localQuests.clear()
                localQuests.addAll(sortedList)
            }
        }
    }

    var dragStartIndex by remember { mutableIntStateOf(-1) }
    var totalDragOffsetY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableIntStateOf(0) }
    val forceShowAll = draggingItemId != null
    val displayQuests = if (isExpanded || forceShowAll) localQuests else localQuests.take(3)
    val shouldShowExpandButton = localQuests.size > 3 && !forceShowAll

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 0.dp, top = 20.dp),
        userScrollEnabled = draggingItemId == null
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                HardShadowBox(offset = 6.dp, color = Color.Black.copy(alpha = 0.15f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .border(2.dp, Color.Black, RectangleShape)
                            .padding(vertical = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ACTIVE QUESTS", style = MaterialTheme.typography.titleMedium, fontFamily = PixelFont, fontWeight = FontWeight.Black, color = Color.Black)
                            if (localQuests.isNotEmpty()) {
                                Box(Modifier.background(Color.Black).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text("${localQuests.size}", fontFamily = PixelFont, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                        Divider(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp), color = Color.Black, thickness = 2.dp)

                        if (localQuests.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                                Text("NO ACTIVE QUESTS", fontFamily = PixelFont, color = Color.Gray)
                            }
                        } else {
                            displayQuests.forEachIndexed { visualIndex, quest ->
                                key(quest.id) {
                                    val isDragging = draggingItemId == quest.id
                                    val isEmergency = quest.title.startsWith("!!!")
                                    val difficultyColor = when (quest.difficulty) {
                                        com.miniquest.app.model.Difficulty.EASY -> Color(0xFF8BC34A)
                                        com.miniquest.app.model.Difficulty.MEDIUM -> Color(0xFFFFC107)
                                        com.miniquest.app.model.Difficulty.HARD -> Color(0xFFF48236)
                                        com.miniquest.app.model.Difficulty.EPIC -> Color(0xFF9C27B0)
                                    }
                                    val shadowColor = if (isEmergency) Color.Red.darken(0.75f) else difficultyColor.darken(0.75f)
                                    val translationY = if (isDragging && itemHeightPx > 0) totalDragOffsetY - (visualIndex - dragStartIndex) * itemHeightPx else 0f

                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                            .zIndex(if (isDragging) 100f else 0f)
                                            .graphicsLayer {
                                                this.translationY = translationY
                                                this.scaleX = if (isDragging) 1.05f else 1f
                                                this.scaleY = if (isDragging) 1.05f else 1f
                                                this.shadowElevation = if (isDragging) 10f else 0f
                                            }
                                            .onGloballyPositioned { coords -> if (itemHeightPx == 0 && coords.size.height > 0) itemHeightPx = coords.size.height }
                                            .pointerInput(quest.id) {
                                                detectDragGesturesAfterLongPress(
                                                    onDragStart = {
                                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                                        draggingItemId = quest.id
                                                        dragStartIndex = visualIndex
                                                        totalDragOffsetY = 0f
                                                        if (!isExpanded) onToggleExpand()
                                                    },
                                                    onDragEnd = { draggingItemId = null; totalDragOffsetY = 0f; dragStartIndex = -1 },
                                                    onDragCancel = { draggingItemId = null; totalDragOffsetY = 0f; dragStartIndex = -1 },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        totalDragOffsetY += dragAmount.y
                                                        if (itemHeightPx > 0) {
                                                            val estimatedIndexOffset = (totalDragOffsetY / itemHeightPx).let { if (it > 0) it + 0.5f else it - 0.5f }.toInt()
                                                            val targetIndex = (dragStartIndex + estimatedIndexOffset).coerceIn(0, localQuests.lastIndex)
                                                            val currentRealIndex = localQuests.indexOfFirst { it.id == quest.id }
                                                            if (currentRealIndex != -1 && currentRealIndex != targetIndex) {
                                                                val item = localQuests.removeAt(currentRealIndex)
                                                                localQuests.add(targetIndex, item)
                                                                saveQuestOrder(localQuests)
                                                                onMove(currentRealIndex, targetIndex)
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                    ) {
                                        HardShadowBox(offset = 4.dp, color = shadowColor) {
                                            QuestItem(
                                                quest = quest,
                                                onComplete = { onComplete(quest) },
                                                onDelete = { onDelete(quest) },
                                                backgroundColor = if (isEmergency) Color.Black else Color.White,
                                                contentColor = if (isEmergency) Color.White else Color.Black,
                                                border = BorderStroke(2.dp, if (isEmergency) Color.Red else difficultyColor),
                                                difficulty = quest.difficulty
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (shouldShowExpandButton) {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) {
                                Button(
                                    onClick = onToggleExpand,
                                    shape = RectangleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                    border = BorderStroke(2.dp, Color.Black),
                                    modifier = Modifier.height(36.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    elevation = ButtonDefaults.buttonElevation(0.dp)
                                ) {
                                    Text(if (isExpanded) "COLLAPSE" else "VIEW ALL (${localQuests.size})", fontFamily = PixelFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "section_bottom") {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 24.dp).padding(bottom = 80.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Divider(modifier = Modifier.weight(1f), color = Color.Black.copy(alpha = 0.3f), thickness = 2.dp)
                    Text(text = " ADVENTURE TOOLS ", style = MaterialTheme.typography.labelMedium, fontFamily = PixelFont, color = Color.Black.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                    Divider(modifier = Modifier.weight(1f), color = Color.Black.copy(alpha = 0.3f), thickness = 2.dp)
                }
                Spacer(modifier = Modifier.height(8.dp))
                bottomContent()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DraggableBottomGrid(
    completedQuests: List<com.miniquest.app.model.Quest>,
    onClearLogs: () -> Unit,
    onOpenWizard: () -> Unit
) {
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("miniquest_ui_prefs", Context.MODE_PRIVATE) }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val cardWidth = (screenWidth - 32.dp - 12.dp) / 2
    val imageHeight = cardWidth * 9f / 16f
    val textBarHeight = 36.dp
    val manualCardHeight = imageHeight + textBarHeight

    fun loadOrder(): List<BottomCardType> {
        val savedString = sharedPrefs.getString("bottom_card_order", null)
        val defaultList = listOf(BottomCardType.LOGS, BottomCardType.WIZARD, BottomCardType.WOODEN_FISH, BottomCardType.MUSIC, BottomCardType.EMPTY)

        return if (savedString != null) {
            try {
                val loadedList = savedString.split(",").map { BottomCardType.valueOf(it) }
                if (loadedList.size == defaultList.size && loadedList.containsAll(defaultList)) {
                    loadedList
                } else {
                    defaultList
                }
            } catch (e: Exception) {
                defaultList
            }
        } else {
            defaultList
        }
    }

    fun saveOrder(newOrder: List<BottomCardType>) {
        val orderString = newOrder.joinToString(",") { it.name }
        sharedPrefs.edit().putString("bottom_card_order", orderString).apply()
    }

    var cardOrder by remember { mutableStateOf(loadOrder()) }
    var draggingItemType by remember { mutableStateOf<BottomCardType?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var itemSize by remember { mutableStateOf(IntSize.Zero) }
    var showMusicDialog by remember { mutableStateOf(false) }
    val rowCount = (cardOrder.size + 1) / 2
    val gridHeight = manualCardHeight * rowCount + 12.dp * (rowCount - 1) + 20.dp

    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(gridHeight),
            userScrollEnabled = draggingItemType == null
        ) {
            itemsIndexed(items = cardOrder, key = { _, type -> type }) { index, type ->
                val currentIndex by rememberUpdatedState(index)
                val isDragging = draggingItemType == type
                val translationX = if (isDragging) dragOffset.x else 0f
                val translationY = if (isDragging) dragOffset.y else 0f
                val scale by animateFloatAsState(if (isDragging) 1.05f else 1f, label = "scale")
                val elevation by animateDpAsState(if (isDragging) 8.dp else 0.dp, label = "elevation")
                val zIndex = if (isDragging) 1f else 0f
                val cardShape = if(type == BottomCardType.LOGS) RectangleShape else RoundedCornerShape(12.dp)

                Box(
                    modifier = Modifier
                        .height(manualCardHeight)
                        .zIndex(zIndex)
                        .onGloballyPositioned { coordinates -> if (index == 0) itemSize = coordinates.size }
                        .graphicsLayer {
                            this.translationX = translationX
                            this.translationY = translationY
                            shadowElevation = elevation.toPx()
                            scaleX = scale
                            scaleY = scale
                            shape = cardShape
                            clip = false
                        }
                        .pointerInput(Unit) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    draggingItemType = type
                                    dragOffset = Offset.Zero
                                },
                                onDragEnd = { draggingItemType = null; dragOffset = Offset.Zero },
                                onDragCancel = { draggingItemType = null; dragOffset = Offset.Zero },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset += dragAmount
                                    val width = itemSize.width.toFloat()
                                    val height = itemSize.height.toFloat()
                                    val threshold = 0.6f

                                    if (dragOffset.x > width * threshold && (currentIndex % 2 == 0) && currentIndex + 1 < cardOrder.size) {
                                        val newList = cardOrder.toMutableList()
                                        newList.add(currentIndex + 1, newList.removeAt(currentIndex))
                                        saveOrder(newList)
                                        cardOrder = newList
                                        dragOffset -= Offset(width + with(density){12.dp.toPx()}, 0f)
                                    } else if (dragOffset.x < -width * threshold && (currentIndex % 2 != 0) && currentIndex - 1 >= 0) {
                                        val newList = cardOrder.toMutableList()
                                        newList.add(currentIndex - 1, newList.removeAt(currentIndex))
                                        saveOrder(newList)
                                        cardOrder = newList
                                        dragOffset += Offset(width + with(density){12.dp.toPx()}, 0f)
                                    } else if (dragOffset.y > height * threshold && currentIndex + 2 < cardOrder.size) {
                                        val newList = cardOrder.toMutableList()
                                        val item = newList.removeAt(currentIndex)
                                        newList.add(currentIndex + 2, item)
                                        saveOrder(newList)
                                        cardOrder = newList
                                        dragOffset -= Offset(0f, height + with(density){12.dp.toPx()})
                                    } else if (dragOffset.y < -height * threshold && currentIndex - 2 >= 0) {
                                        val newList = cardOrder.toMutableList()
                                        val item = newList.removeAt(currentIndex)
                                        newList.add(currentIndex - 2, item)
                                        saveOrder(newList)
                                        cardOrder = newList
                                        dragOffset += Offset(0f, height + with(density){12.dp.toPx()})
                                    }
                                }
                            )
                        }
                ) {
                    if (type != BottomCardType.LOGS && type != BottomCardType.EMPTY) {
                        HardShadowBox(offset = 4.dp, color = Color.Black) { /* Content below */ }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (type) {
                            BottomCardType.EMPTY -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = Stroke(
                                            width = 2.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
                                            cap = StrokeCap.Round
                                        )
                                        drawRoundRect(
                                            color = Color.Black.copy(alpha = 0.4f),
                                            size = size,
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
                                            style = stroke
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.Black.copy(alpha = 0.2f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            BottomCardType.LOGS -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val width = size.width
                                        val height = size.height
                                        val tearHeight = 6.dp.toPx()
                                        val paperPath = Path().apply {
                                            moveTo(0f, 0f)
                                            lineTo(width, 0f)
                                            lineTo(width, height - tearHeight)
                                            val toothWidth = 10.dp.toPx()
                                            val teethCount = (width / toothWidth).toInt() + 1
                                            for (i in 0 until teethCount) {
                                                val x = width - (i * toothWidth)
                                                lineTo(x - (toothWidth / 2), height)
                                                lineTo(x - toothWidth, height - tearHeight)
                                            }
                                            lineTo(0f, height - tearHeight)
                                            close()
                                        }
                                        drawPath(path = paperPath, color = Color.Black.copy(alpha = 0.15f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx()))
                                        drawPath(path = paperPath, color = Color(0xFFFFF8E1))
                                        val lineHeight = 18.dp.toPx()
                                        var currentY = 32.dp.toPx()
                                        while (currentY < height - tearHeight - 10) {
                                            drawLine(color = Color(0xFFB3E5FC), start = Offset(10.dp.toPx(), currentY), end = Offset(width - 10.dp.toPx(), currentY), strokeWidth = 1.dp.toPx())
                                            currentY += lineHeight
                                        }
                                    }
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("ADVENTURE LOG", fontFamily = PixelFont, fontWeight = FontWeight.Black, color = Color(0xFF5D4037), fontSize = 10.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (completedQuests.isEmpty()) {
                                            Text("No records", fontFamily = PixelFont, color = Color.Gray.copy(0.6f), fontSize = 10.sp)
                                        } else {
                                            completedQuests.take(3).forEach {
                                                Text("• ${it.title}", fontFamily = PixelFont, color = Color(0xFF4E342E), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                    if (completedQuests.isNotEmpty()) {
                                        Box(modifier = Modifier.fillMaxSize().padding(bottom = 6.dp, end = 6.dp), contentAlignment = Alignment.BottomEnd) {
                                            IconButton(onClick = onClearLogs, modifier = Modifier.size(20.dp)) { Icon(Icons.Default.DeleteForever, null, tint = Color(0xFFD32F2F)) }
                                        }
                                    }
                                }
                            }
                            BottomCardType.WIZARD -> {
                                CommonToolCard(title = "ASK WIZARD", iconRes = R.drawable.mm_c, onClick = onOpenWizard, barColor = Color(0xFFE8F5E9))
                            }
                            BottomCardType.WOODEN_FISH -> {
                                val intent = Intent(context, com.miniquest.stressrelief.WoodenFishActivity::class.java)
                                CommonToolCard(title = "WOODEN FISH", iconRes = R.drawable.sr_gk, onClick = { context.startActivity(intent) }, barColor = Color(0xFFFFF3E0))
                            }
                            BottomCardType.MUSIC -> {
                                CommonToolCard(title = "MUSIC PLAYER", iconRes = R.drawable.music_cover, onClick = { showMusicDialog = true }, barColor = Color(0xFFE1F5FE))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMusicDialog) {
        MusicPlayerDialog(onDismiss = { showMusicDialog = false })
    }
}

@Composable
fun CommonToolCard(
    title: String,
    iconRes: Int,
    onClick: () -> Unit,
    barColor: Color
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color.Black)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.LightGray)
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(Color.Black))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(barColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontFamily = PixelFont,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = Color.Black,
                    maxLines = 1
                )
            }
        }
    }
}


@Composable
fun MusicPlayerDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = {
        mediaPlayer?.let { mp ->
            if (mp.isPlaying) mp.stop()
            mp.release()
        }
        mediaPlayer = null
        isPlaying = false
        onDismiss()
    }) {
        HardShadowBox(offset = 8.dp, color = Color.Black) {
            Surface(
                modifier = Modifier
                    .width(320.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {

                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .border(BorderStroke(2.dp, Color.Black), RoundedCornerShape(8.dp))
                            .background(Color(0xFFE0F7FA), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Music Icon",
                            tint = Color(0xFF00BCD4),
                            modifier = Modifier.size(80.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Custom Track", fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            if (mediaPlayer == null) {
                                try {
                                    val mp = MediaPlayer.create(context, R.raw.music_track)
                                    mediaPlayer = mp
                                    mp.isLooping = true
                                    mp.start()
                                    isPlaying = true
                                } catch (e: Exception) {
                                    Toast.makeText(context, "play failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                mediaPlayer?.let { mp ->
                                    if (mp.isPlaying) {
                                        mp.pause()
                                        isPlaying = false
                                    } else {
                                        mp.start()
                                        isPlaying = true
                                    }
                                }
                            }
                        }) {
                            if (isPlaying) {
                                Icon(imageVector = Icons.Default.Pause, contentDescription = "Pause", tint = Color.Black)
                            } else {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.Black)
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(onClick = {
                            mediaPlayer?.let { mp ->
                                if (mp.isPlaying) mp.stop()
                                mp.release()
                            }
                            mediaPlayer = null
                            isPlaying = false
                            onDismiss()
                        }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Black)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tap play to start. Close will stop and release.", fontFamily = PixelFont, fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
            mediaPlayer = null
            isPlaying = false
        }
    }
}

@Composable
fun QuestItem(
    quest: com.miniquest.app.model.Quest,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    backgroundColor: Color = Color.White,
    contentColor: Color = Color.Black,
    border: BorderStroke? = null,
    difficulty: com.miniquest.app.model.Difficulty
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor, contentColor = contentColor),
        border = border,
        shape = RectangleShape
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.White)
                    .border(2.dp, Color.Black, RectangleShape)
                    .clickable(onClick = onComplete)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = quest.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = PixelFont,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (quest.description.isNotBlank()) {
                    Text(
                        text = quest.description,
                        fontSize = 12.sp,
                        fontFamily = PixelFont,
                        color = contentColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val rewardColor = if (contentColor == Color.White) Color(0xFFFF5252) else Color.Black
                Text(
                    text = "REWARD: ${quest.goldReward} G  ${quest.expReward} EXP",
                    fontSize = 10.sp,
                    color = rewardColor,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PixelFont,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            val difficultyColor = when (difficulty) {
                com.miniquest.app.model.Difficulty.EASY -> Color(0xFF8BC34A)
                com.miniquest.app.model.Difficulty.MEDIUM -> Color(0xFFFFC107)
                com.miniquest.app.model.Difficulty.HARD -> Color(0xFFF44336)
                com.miniquest.app.model.Difficulty.EPIC -> Color(0xFF9C27B0)
            }
            Box(
                modifier = Modifier
                    .border(2.dp, Color.Black, RectangleShape)
                    .background(difficultyColor)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(text = difficulty.name.take(1), fontFamily = PixelFont, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Delete", tint = contentColor.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun ExpandedCharacterScreen(
    steps: Int,
    gold: Int,
    viewModel: AppViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD))
            .clickable { onClose() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(320.dp),
                contentAlignment = Alignment.Center
            ) {
                PixelCharacterDisplay(
                    steps = steps,
                    gold = gold,
                    onInteract = {
                        val bonus = viewModel.clickCharacterBonus()
                        if (bonus > 0) {
                            Toast.makeText(context, "Lucky! Found $bonus Gold! ", Toast.LENGTH_SHORT).show()
                        }
                        bonus
                    }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "TAP SCREEN TO CLOSE",
                fontFamily = PixelFont,
                color = Color.Black.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 32.dp, end = 16.dp)
        ) {
            HardShadowBox(offset = 4.dp, color = Color.Black) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .border(2.dp, Color.Black, RectangleShape)
                        .background(Color.White)
                        .size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}