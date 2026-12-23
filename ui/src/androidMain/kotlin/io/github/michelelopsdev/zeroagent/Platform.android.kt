package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap

actual fun ImageBitmap.withSmoothEdges(): ImageBitmap = apply { asAndroidBitmap().setHasMipMap(true) }

actual fun Modifier.excludeBackGesture(): Modifier = systemGestureExclusion()
