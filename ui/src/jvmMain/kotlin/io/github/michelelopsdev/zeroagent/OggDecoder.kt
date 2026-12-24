package io.github.michelelopsdev.zeroagent

import com.jcraft.jogg.Packet
import com.jcraft.jogg.Page
import com.jcraft.jogg.StreamState
import com.jcraft.jogg.SyncState
import com.jcraft.jorbis.Block
import com.jcraft.jorbis.Comment
import com.jcraft.jorbis.DspState
import com.jcraft.jorbis.Info

/** I primi tre pacchetti descrivono il file, gli altri contengono l'audio. */
private const val HEADER_PACKETS = 3

/** Decodifica per intero un file Ogg Vorbis con un solo canale. I nomi con il trattino basso sono quelli di JOrbis. */
internal fun decodeOgg(file: ByteArray): ShortArray {
    val decoder = OggDecoder()
    val sync = SyncState().apply { init() }
    file.copyInto(sync.data(file.size))
    sync.wrote(file.size)
    val page = Page()
    val stream = StreamState()
    val packet = Packet()
    var isFirstPage = true
    var length = 0L
    while (sync.pageout(page) == 1) {
        if (isFirstPage) stream.init(page.serialno())
        isFirstPage = false
        stream.pagein(page)
        while (stream.packetout(packet) == 1) decoder.read(packet)
        length = page.granulepos()
    }
    // L'ultimo blocco è più lungo del brano: l'avanzo si taglia, o la ripetizione arriverebbe in ritardo.
    return decoder.samples.copyOf(length.toInt())
}

private fun SyncState.data(size: Int): ByteArray {
    check(buffer(size) == 0)
    return data
}

private class OggDecoder {
    var samples = ShortArray(0)
        private set
    private var count = 0
    private var packets = 0
    private val info = Info().apply { init() }
    private val comment = Comment().apply { init() }
    private val state = DspState()
    private val block = Block(state)

    fun read(packet: Packet) {
        packets++
        if (packets <= HEADER_PACKETS) check(info.synthesis_headerin(comment, packet) == 0) { "Non è un file Ogg Vorbis" }
        if (packets == HEADER_PACKETS) {
            state.synthesis_init(info)
            block.init(state)
        }
        if (packets <= HEADER_PACKETS) return
        if (block.synthesis(packet) == 0) state.synthesis_blockin(block)
        takeSamples()
    }

    private fun takeSamples() {
        val channels = arrayOfNulls<Array<FloatArray>>(1)
        val start = IntArray(info.channels)
        while (true) {
            val ready = state.synthesis_pcmout(channels, start)
            if (ready <= 0) return
            val sound = checkNotNull(channels[0])[0]
            if (count + ready > samples.size) samples = samples.copyOf((count + ready) * 2)
            for (index in 0 until ready) samples[count++] = (sound[start[0] + index] * 32767).toInt().coerceIn(-32768, 32767).toShort()
            state.synthesis_read(ready)
        }
    }
}
