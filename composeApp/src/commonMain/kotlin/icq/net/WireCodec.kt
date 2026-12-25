package icq.net

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * Encode/decode [WireMessage] as UTF-8 JSON strings for the framed transport.
 * Safe for Unicode, emoji, `|`, quotes, newlines inside message text.
 */
object WireCodec {

    private val module = SerializersModule {
        polymorphic(WireMessage::class) {
            subclass(WireAuth::class)
            subclass(WireAuthOk::class)
            subclass(WireAuthFail::class)
            subclass(WireMsgOut::class)
            subclass(WireMsgIn::class)
            subclass(WireAck::class)
            subclass(WirePresence::class)
            subclass(WireError::class)
        }
    }

    private val json = Json(WireJson) {
        serializersModule = module
        classDiscriminator = "type"
    }

    fun encode(message: WireMessage): String = json.encodeToString(WireMessage.serializer(), message)

    fun decode(raw: String): WireMessage? {
        val t = raw.trim()
        if (t.isEmpty()) return null
        return try {
            json.decodeFromString(WireMessage.serializer(), t)
        } catch (_: Exception) {
            null
        }
    }
}
