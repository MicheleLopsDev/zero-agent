package io.github.michelelopsdev.zeroagent.data

/** Un file del gioco, o null se non c'è. */
internal expect fun readFile(path: String): ByteArray?

/** Come [readFile], ma può aspettare: nel browser le immagini si scaricano solo quando servono. */
internal expect suspend fun readImage(path: String): ByteArray?
