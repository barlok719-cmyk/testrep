package icq.chat

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * Process-lifetime history. Survives leaving the chat screen and coming back.
 * Does not survive process death (next step: file-backed store).
 */
class InMemoryMessageStore : MessageStore {

    private val threads = mutableMapOf<String, SnapshotStateList<ChatMessage>>()
    private var nextId: Long = 100L

    override fun messages(contactId: String): List<ChatMessage> =
        thread(contactId)

    /** Compose-friendly list: mutations trigger recomposition. */
    fun observable(contactId: String): SnapshotStateList<ChatMessage> =
        thread(contactId)

    override fun sendOutgoing(contactId: String, text: String): ChatMessage? {
        val body = text.trim()
        if (body.isEmpty()) return null
        val msg = ChatMessage(
            id = nextId++,
            incoming = false,
            text = body,
            contactId = contactId,
        )
        thread(contactId).add(msg)
        return msg
    }

    override fun ensureSeed(contactId: String, seed: List<ChatMessage>) {
        val list = thread(contactId)
        if (list.isNotEmpty()) return
        seed.forEach { list.add(it.copy(contactId = contactId)) }
    }

    private fun thread(contactId: String): SnapshotStateList<ChatMessage> =
        threads.getOrPut(contactId) { mutableStateListOf() }
}
