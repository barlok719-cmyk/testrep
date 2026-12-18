package icq.chat

/**
 * One chat bubble. [contactId] is set when stored; UI may pass messages without it.
 */
data class ChatMessage(
    val id: Long,
    val incoming: Boolean,
    val text: String,
    val contactId: String = "",
)

sealed class MsgPart {
    data class Text(val value: String) : MsgPart()
    data class Smile(val index: Int, val code: String) : MsgPart()
}
