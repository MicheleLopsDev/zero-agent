package io.github.michelelopsdev.zeroagent

import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

// Comandi e partita in corso; il nome è rimasto quello dei primi tasti.
private val Context.savedData by preferencesDataStore("buttons")

class MainActivity : ComponentActivity() {
    private val model: GameViewModel by viewModels {
        viewModelFactory { initializer { GameViewModel(applicationContext.savedData, InputDevice.TOUCH) } }
    }

    private val pad by lazy { PadReader(Gamepad(model)) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            BackHandler(enabled = !model.isPaused || model.areControlsUnlocked, onBack = model::goBack)
            GameScreen(model)
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent) = pad.onKey(event) || super.dispatchKeyEvent(event)

    override fun dispatchGenericMotionEvent(event: MotionEvent) = pad.onMotion(event) || super.dispatchGenericMotionEvent(event)

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        model.useTouch()
        return super.dispatchTouchEvent(event)
    }

    private fun hideSystemBars() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}
