package io.github.michelelopsdev.zeroagent

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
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
        viewModelFactory {
            initializer { GameViewModel(applicationContext.savedData, InputDevice.TOUCH, BuildConfig.IS_TRIAL) { AndroidAudioPlayer(applicationContext) } }
        }
    }

    private val pad by lazy { PadReader(Gamepad(model)) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // I tasti del volume regolano il gioco anche nei momenti di silenzio.
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContent {
            BackHandler(enabled = !model.isPaused || model.areControlsUnlocked || model.reader != null, onBack = model::goBack)
            GameScreen(model)
        }
    }

    // È una funzione pubblica di Android: il divieto riguarda solo una classe interna di Jetpack.
    @SuppressLint("RestrictedApi")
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
