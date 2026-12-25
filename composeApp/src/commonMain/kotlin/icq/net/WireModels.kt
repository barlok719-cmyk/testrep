package icq.net

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Wire format v1 — structured JSON over framed+encrypted transport.
 * Replaces legacy [WireText] pipe (`|`) format which corrupted text containing `|`.
 *
 * Unknown fields are ignored; missing optional fields use defaults.
 * Bump [WIRE_FORMAT_VERSION] only on breaking changes.
 */
const val WIRE_FORMAT_VERSION: Int = 1

val WireJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    isLenient = true
    explicitNulls = false
}

@Serializable
sealed class WireMessage {
    abstract val v: Int
}

@Serializable
@SerialName("auth")
data class WireAuth(
    override val v: Int = WIRE_FORMAT_VERSION,
    val uin: String,
    val password: String,
) : WireMessage()

@Serializable
@SerialName("auth_ok")
data class WireAuthOk(
    override val v: Int = WIRE_FORMAT_VERSION,
    val uin: String,
) : WireMessage()

@Serializable
@SerialName("auth_fail")
data class WireAuthFail(
    override val v: Int = WIRE_FORMAT_VERSION,
    val code: String,
    val message: String,
) : WireMessage()

@Serializable
@SerialName("msg")
data class WireMsgOut(
    override val v: Int = WIRE_FORMAT_VERSION,
    val contactId: String,
    val clientMsgId: String,
    val text: String,
) : WireMessage()

@Serializable
@SerialName("msg_in")
data class WireMsgIn(
    override val v: Int = WIRE_FORMAT_VERSION,
    val contactId: String,
    val serverMsgId: String,
    val text: String,
) : WireMessage()

@Serializable
@SerialName("ack")
data class WireAck(
    override val v: Int = WIRE_FORMAT_VERSION,
    val contactId: String,
    val clientMsgId: String,
) : WireMessage()

@Serializable
@SerialName("presence")
data class WirePresence(
    override val v: Int = WIRE_FORMAT_VERSION,
    val contactId: String,
    val status: String,
    val statusText: String = "",
) : WireMessage()

@Serializable
@SerialName("err")
data class WireError(
    override val v: Int = WIRE_FORMAT_VERSION,
    val code: String,
    val message: String,
) : WireMessage()
