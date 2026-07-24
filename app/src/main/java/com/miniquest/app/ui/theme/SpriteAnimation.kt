package com.miniquest.app.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import kotlinx.coroutines.delay

@Composable
fun SpriteAnimation(
    frames: List<Int>,
    modifier: Modifier = Modifier,
    frameDuration: Long = 200
) {
    var currentFrame by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(frameDuration)
            currentFrame = (currentFrame + 1) % frames.size
        }
    }

    val bitmap = ImageBitmap.imageResource(id = frames[currentFrame])

    Image(
        bitmap = bitmap,
        contentDescription = "Character Animation",
        modifier = modifier,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.None
    )
}