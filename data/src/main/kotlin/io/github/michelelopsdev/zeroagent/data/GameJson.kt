package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.RoomMap
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule

/** Trasforma una partita in testo e viceversa. Della stanza si scrive solo il nome: la pianta è già in [rooms]. */
class GameJson(rooms: List<RoomMap>) {
    private val json = Json {
        allowStructuredMapKeys = true
        ignoreUnknownKeys = true
        serializersModule = SerializersModule { contextual(RoomMap::class, RoomMapSerializer(rooms)) }
    }

    fun write(state: GameState): String = json.encodeToString(state)

    /** Null se il testo non è una partita leggibile, per esempio perché una stanza non c'è più. */
    fun read(text: String): GameState? = try {
        json.decodeFromString<GameState>(text)
    } catch (_: IllegalArgumentException) {
        null
    }
}

private class RoomMapSerializer(private val rooms: List<RoomMap>) : KSerializer<RoomMap> {
    override val descriptor = PrimitiveSerialDescriptor("RoomMap", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: RoomMap) = encoder.encodeString(value.plan.id)

    override fun deserialize(decoder: Decoder): RoomMap {
        val id = decoder.decodeString()
        return requireNotNull(rooms.find { it.plan.id == id }) { "Manca la stanza $id" }
    }
}
