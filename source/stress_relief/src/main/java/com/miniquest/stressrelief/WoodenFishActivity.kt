package com.miniquest.stressrelief

import android.app.Activity
import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.miniquest.stressrelief.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WoodenFishActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WoodenFishScreen()
        }
    }
}

@Composable
fun WoodenFishScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var meritCount by remember { mutableIntStateOf(0) }
    val scale = remember { Animatable(1f) }
    val floatingTexts = remember { mutableStateListOf<FloatingTextData>() }

    val idleFrames = listOf(
        R.drawable.mouse_ani1,
        R.drawable.mouse_ani2,
        R.drawable.mouse_ani3
    )
    val clickFrames = listOf(
        R.drawable.mouse_ani4,
        R.drawable.mouse_ani5,
        R.drawable.mouse_ani6
    )

    val frameDelayMs = 100L

    var currentFrame by remember { mutableIntStateOf(idleFrames[0]) }
    var isClickAnimating by remember { mutableStateOf(false) }

    LaunchedEffect(isClickAnimating) {
        if (!isClickAnimating) {
            var idleFrameIndex = 0
            while (true) {
                currentFrame = idleFrames[idleFrameIndex]
                idleFrameIndex = (idleFrameIndex + 1) % idleFrames.size
                delay(frameDelayMs)
            }
        }
    }

    fun vibrate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            (context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator).vibrate(50)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            IconButton(
                onClick = {
                    (context as? Activity)?.finish()
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .padding(top = 24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.align(Alignment.TopCenter).padding(top = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Hit", color = Color.Gray, fontSize = 14.sp)
                Text("$meritCount", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .size(240.dp)
                    .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {

                        if (isClickAnimating) return@clickable

                        meritCount++
                        scope.launch {
                            scale.animateTo(0.9f, spring(stiffness = Spring.StiffnessHigh))
                            scale.animateTo(1f, spring(stiffness = Spring.StiffnessMedium))
                        }
                        vibrate()
                        floatingTexts.add(FloatingTextData(System.nanoTime(), "hit + 1"))

                        scope.launch {
                            isClickAnimating = true

                            clickFrames.forEach { frame ->
                                currentFrame = frame
                                delay(frameDelayMs)
                            }

                            isClickAnimating = false
                        }
                    }
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        ImageView(ctx).apply {
                            scaleType = ImageView.ScaleType.FIT_CENTER
                        }
                    },
                    update = { view ->
                        view.setImageResource(currentFrame)
                        (view.drawable as? BitmapDrawable)?.paint?.isFilterBitmap = false
                    }
                )
            }

            floatingTexts.forEach { data ->
                FloatingText(data) { floatingTexts.remove(data) }
            }

            Text("Tap to Hit", color = Color.DarkGray, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp))
        }
    }
}

@Composable
fun FloatingText(data: FloatingTextData, onComplete: () -> Unit) {
    val offsetY = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        launch { offsetY.animateTo(-150f, spring(stiffness = Spring.StiffnessVeryLow)) }
        launch { delay(400); alpha.animateTo(0f); onComplete() }
    }
    Text(data.text, color = Color.White.copy(alpha = alpha.value), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.offset(y = offsetY.value.dp))
}

data class FloatingTextData(val id: Long, val text: String)