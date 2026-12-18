package icq.chat

/**
 * Local message history API.
 * UI talks only to this interface — not to maps or files.
 * Later: file / SQL implementation without changing ChatScreen.
 */
interface MessageStore {
    /** Messages for a contact (oldest → newest). Same list instance while process lives. */
    fun messages(contactId: String): List<ChatMessage>

    /** Append outgoing text; returns stored message with new id. */
    fun sendOutgoing(contactId: String, text: String): ChatMessage?

    /** Optional seed/demo lines if the thread is empty (first open). */
    fun ensureSeed(contactId: String, seed: List<ChatMessage>)
}
