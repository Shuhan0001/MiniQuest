package com.miniquest.app.ui.theme

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miniquest.app.R
import kotlinx.coroutines.delay

data class CharacterMood(
    val thought: String,
    val color: Color,
    val icon: ImageVector? = null,
    val animationFrames: List<Int>? = null,
    val isSpecial: Boolean = false
)

fun getCharacterMood(steps: Int, gold: Int): CharacterMood {
    return when {
        //easter egg here
        steps > 12 -> CharacterMood(
            thought = "Warning: Power is coming out!\nThe body's capabilities are pushing beyond their limits!\nBest body ever!",
            color = Color(0xFFE91E63),
            animationFrames = listOf(R.drawable.char_idle0, R.drawable.char_idle1, R.drawable.char_idle2, R.drawable.char_idle3),
            isSpecial = true
        )
        steps > 10 -> CharacterMood(
            thought = "Just Warm Up!",
            color = Color(0xFFFF5722),
            animationFrames = listOf(R.drawable.char_idle4, R.drawable.char_idle5, R.drawable.char_idle6, R.drawable.char_idle7)
        )
        //new character pics should be added in the future
        gold > 50 -> CharacterMood(
            thought = "I am a rich man^-^",
            color = Color(0xFFFFD700),
            animationFrames = listOf(R.drawable.char_idle0, R.drawable.char_idle1, R.drawable.char_idle2, R.drawable.char_idle3)
        )
        else -> CharacterMood(
            thought = "...",
            color = Color.Unspecified,
            animationFrames = listOf(R.drawable.char_idle0, R.drawable.char_idle1, R.drawable.char_idle2, R.drawable.char_idle3)
        )
    }
}

@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    typingSpeed: Long = 50,
    isSpecial: Boolean = false
) {
    var displayedText by remember { mutableStateOf("") }
    LaunchedEffect(text) {
        displayedText = ""
        text.forEachIndexed { index, _ ->
            delay(typingSpeed)
            displayedText = text.substring(0, index + 1)
        }
    }
    Text(
        text = displayedText,
        style = MaterialTheme.typography.bodyMedium,
        color = if (isSpecial) Color.White else Color.Black,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = if (isSpecial) 18.sp else 16.sp,
        lineHeight = 24.sp,
        modifier = modifier
    )
}

@Composable
fun PixelThoughtBubble(text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .widthIn(max = 200.dp)
                .border(3.dp, Color.Black, RectangleShape)
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            TypewriterText(text = text)
        }
        Box(modifier = Modifier.size(8.dp).background(Color.Black))
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun PixelSideThoughtBubble(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(Color.Black))
        Box(
            modifier = Modifier
                .widthIn(max = 250.dp)
                .border(3.dp, Color.Black, RectangleShape)
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            TypewriterText(text = text)
        }
    }
}

@Composable
fun PixelNPCBox(text: String, isVisible: Boolean) {
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    LaunchedEffect(text) { scrollState.animateScrollTo(scrollState.maxValue) }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { with(density) { 100.dp.roundToPx() } }, animationSpec = tween(500))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(modifier = Modifier.background(Color.Black).padding(horizontal = 12.dp, vertical = 4.dp)) {
                Text("SYSTEM", color = Color.White, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 200.dp)
                    .border(4.dp, Color.Black, RectangleShape)
                    .background(Color(0xFF222222))
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                TypewriterText(text = text, isSpecial = true, typingSpeed = 30)
            }
        }
    }
}

@Composable
fun FloatingGoldPopup(amount: Int, isVisible: Boolean) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
    ) {
        Text(
            text = "+$amount G",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFFDAA520),
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.offset(y = (-50).dp)
        )
    }
}

@Composable
fun PixelCharacterDisplay(
    steps: Int,
    gold: Int,
    onInteract: () -> Int = { 0 }
) {
    val mood = getCharacterMood(steps, gold)
    var showSpecialDialog by remember { mutableStateOf(false) }

    var bubbleText by remember { mutableStateOf(mood.thought) }

    var bonusGoldAmount by remember { mutableIntStateOf(0) }
    var showBonusAnimation by remember { mutableStateOf(false) }

    val randomPhrases = remember {
        listOf("I need gold qwq", "Let's get some special drinks", "Calm down", "Take a deep breath...", "Oh babe click me plz")
    }
    val luckyPhrases = remember {
        listOf("Oh! gold!", "Oh my gold!", "Lucky!", "Oh no my secret stash.!", "My favorite shiny little  gold!")
    }

    LaunchedEffect(mood.thought) {
        bubbleText = mood.thought
    }

    LaunchedEffect(bubbleText, mood.thought) {
        if (bubbleText != mood.thought) {
            delay(4000)
            bubbleText = mood.thought
        }
    }


    LaunchedEffect(showBonusAnimation) {
        if (showBonusAnimation) { delay(1500); showBonusAnimation = false }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    LaunchedEffect(mood.isSpecial) {
        if (mood.isSpecial) showSpecialDialog = true else { delay(500); showSpecialDialog = false }
    }

    val isNormalLandscape = isLandscape && !mood.isSpecial
    val boxSize = if (isNormalLandscape) 220.dp else 140.dp
    val imageSize = if (isNormalLandscape) 190.dp else 120.dp

    val CharacterSprite = @Composable {
        Box(
            modifier = Modifier
                .size(boxSize)
                .clickable {
                    if (!mood.isSpecial) {
                        val goldFound = onInteract()
                        if (goldFound > 0) {
                            bonusGoldAmount = goldFound
                            showBonusAnimation = true
                            bubbleText = luckyPhrases.random()
                        } else {
                            bubbleText = randomPhrases.random()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (mood.animationFrames != null) {
                SpriteAnimation(frames = mood.animationFrames, modifier = Modifier.size(imageSize), frameDuration = 200)
            } else {
                mood.icon?.let { Icon(it, null, Modifier.size(imageSize * 0.7f), tint = mood.color) }
            }
            Box(modifier = Modifier.align(Alignment.TopCenter)) {
                FloatingGoldPopup(amount = bonusGoldAmount, isVisible = showBonusAnimation)
            }
        }
    }

    if (isLandscape) {
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.wrapContentSize()) {
                CharacterSprite()
                if (!mood.isSpecial) {
                    Spacer(modifier = Modifier.width(16.dp))
                    PixelSideThoughtBubble(text = bubbleText)
                } else if (mood.isSpecial || showSpecialDialog) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(modifier = Modifier.widthIn(max = 400.dp).weight(1f, fill = false)) {
                        PixelNPCBox(text = mood.thought, isVisible = showSpecialDialog)
                    }
                }
            }
        }
    } else {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            if (!mood.isSpecial) PixelThoughtBubble(text = bubbleText) else Spacer(modifier = Modifier.height(20.dp))
            CharacterSprite()
            if (mood.isSpecial || showSpecialDialog) {
                Spacer(modifier = Modifier.height(16.dp))
                PixelNPCBox(text = mood.thought, isVisible = showSpecialDialog)
            }
        }
    }
}