package icq.chat

data class ChatMessage(
    val id: Long,
    val incoming: Boolean,
    val text: String,
)

sealed class MsgPart {
    data class Text(val value: String) : MsgPart()
    data class Smile(val index: Int, val code: String) : MsgPart()
}
