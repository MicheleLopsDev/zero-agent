package io.github.michelelopsdev.zeroagent.data

import kotlinx.browser.window
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.await
import kotlinx.coroutines.coroutineScope
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.khronos.webgl.toByteArray
import org.w3c.fetch.Response

private val files = mutableMapOf<String, ByteArray>()

/** Scarica stanze e testi: va fatto una volta, prima di aprire il gioco. */
suspend fun downloadFiles() = coroutineScope {
    val paths = listOf("rooms.json") + listOf("de", "en", "es", "fr", "it").map { "story/$it.json" }
    paths.map { path -> async { download(path)?.let { files[path] = it } } }.awaitAll()
}

internal actual fun readFile(path: String): ByteArray? = files[path]

internal actual suspend fun readImage(path: String): ByteArray? = download(path)

// Gli indirizzi sono relativi alla pagina: su itch.io il gioco sta in una sottocartella.
private suspend fun download(path: String): ByteArray? {
    val response = window.fetch(path).await<Response>()
    if (!response.ok) return null
    return Int8Array(response.arrayBuffer().await<ArrayBuffer>()).toByteArray()
}
