package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap

/** Prepara un disegno a essere rimpicciolito senza bordi seghettati. */
expect fun ImageBitmap.withSmoothEdges(): ImageBitmap

/** Un dito che scivola vicino al bordo non deve valere come gesto "Indietro". */
expect fun Modifier.excludeBackGesture(): Modifier
