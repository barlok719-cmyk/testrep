package icq.net

import icq.theme.IcStatus

/**
 * Wire-level events. Real server will map the same shapes from JSON/binary.
 * Encryption later wraps payload bytes — not these types.
 */
sealed class ProtocolEvent {
    data class AuthOk(val uin: String) : ProtocolEvent()
    data class AuthFail(val code: String, val message: String) : ProtocolEvent()
    data class RosterSnapshot(val groupCount: Int, val contactCount: Int) : ProtocolEvent()
    data class Presence(
        val contactId: String,
        val status: IcStatus,
        val statusText: String,
    ) : ProtocolEvent()
    data class IncomingMessage(
        val contactId: String,
        val serverMsgId: String,
        val text: String,
        val timeMs: Long,
    ) : ProtocolEvent()
    data class DeliveryAck(
        val contactId: String,
        val clientMsgId: String,
    ) : ProtocolEvent()
    data class ServerError(
        val code: String,
        val message: String,
        val detail: String? = null,
    ) : ProtocolEvent()
}

/** Outgoing client→server commands (pre-encryption). */
sealed class ProtocolCommand {
    data class Login(val uin: String, val password: String) : ProtocolCommand()
    data object Logout : ProtocolCommand()
    data class SendText(
        val contactId: String,
        val text: String,
        val clientMsgId: String,
    ) : ProtocolCommand()
    data class SetMyStatus(val status: IcStatus, val statusText: String) : ProtocolCommand()
}
