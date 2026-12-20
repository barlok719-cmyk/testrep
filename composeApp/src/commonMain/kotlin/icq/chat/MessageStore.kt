package icq.chat

interface MessageStore {
    fun messages(contactId: String): List<ChatMessage>
    fun sendOutgoing(contactId: String, text: String): ChatMessage?
    fun appendIncoming(contactId: String, text: String): ChatMessage?
    fun ensureSeed(contactId: String, seed: List<ChatMessage>)
}
