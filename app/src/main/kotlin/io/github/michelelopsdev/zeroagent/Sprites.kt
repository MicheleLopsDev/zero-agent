package io.github.michelelopsdev.zeroagent

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/** I disegni del gioco. Ogni immagine misura 200x200 unità, con i piedi alla riga 192 e al centro. */
class Sprites(private val resources: Resources) {
    val idle = load(R.drawable.agent_idle)
    val run = listOf(
        R.drawable.agent_run_1, R.drawable.agent_run_2, R.drawable.agent_run_3, R.drawable.agent_run_4,
        R.drawable.agent_run_5, R.drawable.agent_run_6, R.drawable.agent_run_7, R.drawable.agent_run_8,
    ).map(::load)
    val jump = load(R.drawable.agent_jump)
    val roll = load(R.drawable.agent_roll)
    val search = listOf(load(R.drawable.agent_search_1), load(R.drawable.agent_search_2))
    val rivalRun = listOf(
        R.drawable.rival_run_1, R.drawable.rival_run_2, R.drawable.rival_run_3, R.drawable.rival_run_4,
        R.drawable.rival_run_5, R.drawable.rival_run_6, R.drawable.rival_run_7, R.drawable.rival_run_8,
    ).map(::load)
    val rivalLock = listOf(load(R.drawable.rival_lock_1), load(R.drawable.rival_lock_2))
    val robot = load(R.drawable.robot)
    val terminal = load(R.drawable.terminal)
    val furniture = listOf(
        load(R.drawable.furniture_cabinet),
        load(R.drawable.furniture_books),
        load(R.drawable.furniture_safe),
        load(R.drawable.furniture_tapes),
    )

    private fun load(@DrawableRes id: Int): ImageBitmap =
        // Senza mipmap i disegni rimpiccioliti hanno i bordi seghettati.
        BitmapFactory.decodeResource(resources, id).apply { setHasMipMap(true) }.asImageBitmap()

    companion object {
        const val SIZE = 200f
        const val FEET = 192f
    }
}
