package icq.chat

interface MessageStore {
    fun messages(contactId: String, limit: Int = 0): List<ChatMessage>
    fun sendOutgoing(contactId: String, text: String): ChatMessage?
    fun appendIncoming(contactId: String, text: String): ChatMessage?
    fun ensureSeed(contactId: String, seed: List<ChatMessage>)

    fun updateStatus(
        contactId: String,
        localId: Long? = null,
        clientMsgId: String? = null,
        status: MessageStatus,
        serverMsgId: String? = null,
    ): Boolean = false

    fun pendingOutgoing(): List<ChatMessage> = emptyList()

    fun findByClientMsgId(clientMsgId: String): ChatMessage? = null

    /** Clear history for contact. */
    fun clearThread(contactId: String) {}

    /** Remove thread entirely. */
    fun deleteThread(contactId: String) {
        clearThread(contactId)
    }
}
