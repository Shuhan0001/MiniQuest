package com.miniquest.app.ui.theme

import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.miniquest.app.R
import kotlinx.coroutines.delay
@Composable
fun WizardScreen(
    onBack: () -> Unit,
    onAsk: (String) -> Unit,
    wizardReply: String?,
    isThinking: Boolean
) {
    var userText by remember { mutableStateOf("") }
    var lastQuestion by remember { mutableStateOf("") }
    var isSceneReady by remember { mutableStateOf(false) }
    val idleFrames = remember {
        listOf(
            R.drawable.char_idle0,
            R.drawable.char_idle1,
            R.drawable.char_idle2,
            R.drawable.char_idle3
        )
    }
    var currentFrameIndex by remember { mutableIntStateOf(0) }
    val wizardFrames = remember {
        listOf(
            R.drawable.char_m_idle0, R.drawable.char_m_idle1, R.drawable.char_m_idle2,
            R.drawable.char_m_idle3, R.drawable.char_m_idle4, R.drawable.char_m_idle5
        )
    }

    var wizardFrameIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(100)
        isSceneReady = true
        while (true) {
            delay(200)
            currentFrameIndex = (currentFrameIndex + 1) % idleFrames.size
            wizardFrameIndex = (wizardFrameIndex + 1) % wizardFrames.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2D1B4E))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .statusBarsPadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                "THE WIZARD'S HALL",
                color = Color(0xFFFFFFFF),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .align(Alignment.TopCenter),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color(0xFF8942B2))
                    .align(Alignment.BottomCenter)
                    .offset(y = (-40).dp)
            )
            AnimatedVisibility(
                visible = isSceneReady,
                enter = slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(durationMillis = 1500)
                ) + fadeIn(),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 40.dp, bottom = 40.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (lastQuestion.isNotEmpty()) {
                        PixelThoughtBubble(text = lastQuestion)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Box(modifier = Modifier.size(120.dp)) {
                        PixelArtImage(
                            resId = idleFrames[currentFrameIndex],
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isSceneReady,
                enter = fadeIn(animationSpec = tween(2000)),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 1.dp)
                    .offset(y = 50.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isThinking || !wizardReply.isNullOrEmpty()) {
                        val textToShow = if (isThinking) "..." else wizardReply!!
                        PixelThoughtBubble(text = textToShow)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Box(modifier = Modifier.size(200.dp)) {
                        PixelArtImage(
                            resId = wizardFrames[wizardFrameIndex],
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xFF1A0F2E))
                .padding(16.dp)
                .navigationBarsPadding()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = userText,
                    onValueChange = { userText = it },
                    placeholder = { Text("Ask...", color = Color.Gray, fontFamily = FontFamily.Monospace) },
                    modifier = Modifier.weight(1f).height(56.dp),
                    textStyle = LocalTextStyle.current.copy(color = Color.White, fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFB388FF),
                        unfocusedBorderColor = Color(0xFF6A1B9A),
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = {
                        if (userText.isNotBlank()) {
                            lastQuestion = userText
                            onAsk(userText)
                            userText = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Send, null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun PixelArtImage(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
        },
        update = { view ->
            val drawable = ContextCompat.getDrawable(view.context, resId)
            drawable?.isFilterBitmap = false
            view.setImageDrawable(drawable)
        }
    )
}