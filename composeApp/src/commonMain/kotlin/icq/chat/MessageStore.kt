package icq.chat

interface MessageStore {
    fun messages(contactId: String, limit: Int = 0): List<ChatMessage>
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

    /**
     * Outgoing messages that still need network work:
     * Queued (waiting), Sending (in flight / interrupted), Failed (retryable).
     * Same clientMsgId must be reused on retry — no duplicates.
     */
    fun pendingOutgoing(): List<ChatMessage> = emptyList()

    /** Find a single message by clientMsgId across threads. */
    fun findByClientMsgId(clientMsgId: String): ChatMessage? = null
}
