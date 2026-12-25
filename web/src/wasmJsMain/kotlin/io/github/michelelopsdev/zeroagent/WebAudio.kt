package io.github.michelelopsdev.zeroagent

import kotlin.js.Promise
import org.khronos.webgl.ArrayBuffer

// Solo ciò che serve dell'audio del browser: https://www.w3.org/TR/webaudio/
external class AudioContext : JsAny {
    val currentTime: Double
    val destination: JsAny
    val state: String
    fun createBufferSource(): AudioBufferSourceNode
    fun decodeAudioData(data: ArrayBuffer): Promise<AudioBuffer>
    fun resume(): Promise<JsAny?>
    fun close(): Promise<JsAny?>
}

external class AudioBuffer : JsAny {
    val duration: Double
}

external class AudioBufferSourceNode : JsAny {
    var buffer: AudioBuffer?
    var loop: Boolean
    fun connect(destination: JsAny)
    fun start(at: Double, offset: Double)
    fun stop()
}
