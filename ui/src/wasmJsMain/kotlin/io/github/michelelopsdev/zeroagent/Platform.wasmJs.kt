package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap

// Come sul PC: basta FilterQuality.Medium, già usato nel disegno.
actual fun ImageBitmap.withSmoothEdges(): ImageBitmap = this

actual fun Modifier.excludeBackGesture(): Modifier = this
