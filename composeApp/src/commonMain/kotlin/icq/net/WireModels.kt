package icq.net

/**
 * Typed wire models for future Kotlinx Serialization migration (Stage 5).
 * Current runtime still uses [WireText] pipe format in Loopback;
 * new code should prefer these shapes so UI/storage stay independent of framing.
 *
 * Format version allows additive evolution without breaking older clients.
 */
const val WIRE_FORMAT_VERSION: Int = 1

data class WireAuth(val uin: String, val password: String)
data class WireAuthOk(val uin: String)
data class WireAuthFail(val code: String, val message: String)
data class WireMsgOut(
    val contactId: String,
    val clientMsgId: String,
    val text: String,
)
data class WireMsgIn(
    val contactId: String,
    val serverMsgId: String,
    val text: String,
)
data class WireAck(val contactId: String, val clientMsgId: String)
data class WirePresence(
    val contactId: String,
    val status: String,
    val statusText: String,
)
data class WireError(val code: String, val message: String)

/**
 * Envelope for versioned payloads (JSON/binary later).
 * Not yet on the wire — prepared for kotlinx.serialization.
 */
data class WireEnvelope(
    val v: Int = WIRE_FORMAT_VERSION,
    val type: String,
    val payload: String,
)
