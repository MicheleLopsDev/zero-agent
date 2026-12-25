package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/** Testi e icone crescono con la finestra, come se fosse sempre lo schermo di un telefono. */
@Composable
fun ScaledToWindow(content: @Composable () -> Unit) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val scale = minOf(constraints.maxWidth / 800f, constraints.maxHeight / 450f).coerceAtLeast(0.1f)
    CompositionLocalProvider(LocalDensity provides Density(scale), content = content)
}
