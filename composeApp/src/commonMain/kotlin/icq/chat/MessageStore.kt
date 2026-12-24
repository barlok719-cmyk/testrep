package icq.chat

interface MessageStore {
    fun messages(contactId: String): List<ChatMessage>
    fun sendOutgoing(contactId: String, text: String): ChatMessage?
    fun appendIncoming(contactId: String, text: String): ChatMessage?
    fun ensureSeed(contactId: String, seed: List<ChatMessage>)

    /** Update status / server id of an existing message by local id or clientMsgId. */
    fun updateStatus(
        contactId: String,
        localId: Long? = null,
        clientMsgId: String? = null,
        status: MessageStatus,
        serverMsgId: String? = null,
    ): Boolean = false
}
