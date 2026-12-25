package io.github.michelelopsdev.zeroagent.data

internal actual fun readFile(path: String): ByteArray? =
    RoomLibrary::class.java.getResourceAsStream("/$path")?.use { it.readBytes() }

internal actual suspend fun readImage(path: String): ByteArray? = readFile(path)
