package icq.chat

/**
 * Delivery / send lifecycle of a message.
 * UI displays status; network layer updates it — UI does not drive networking.
 */
enum class MessageStatus {
    Queued,
    Sending,
    Sent,
    Delivered,
    Read,
    Failed,
}

/**
 * One chat bubble.
 *
 * [id] — local unique id (survives restart via store).
 * [clientMsgId] — client-generated id for send/ack correlation (empty for pure incoming).
 * [serverMsgId] — server id when known.
 * [status] — send/delivery state; incoming messages are typically [Delivered] or [Read].
 */
data class ChatMessage(
    val id: Long,
    val incoming: Boolean,
    val text: String,
    val contactId: String = "",
    val clientMsgId: String = "",
    val serverMsgId: String = "",
    val status: MessageStatus = if (incoming) MessageStatus.Delivered else MessageStatus.Queued,
)

sealed class MsgPart {
    data class Text(val value: String) : MsgPart()
    data class Smile(val index: Int, val code: String) : MsgPart()
}
