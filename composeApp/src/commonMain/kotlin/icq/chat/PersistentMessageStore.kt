package icq.chat

import androidx.compose.runtime.snapshots.SnapshotStateList
import icq.log.LogLocator
import icq.log.error
import icq.log.info
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * File-backed MessageStore. Memory for UI; disk async.
 */
class PersistentMessageStore(
    private val persistence: MessagePersistence,
    private val memory: InMemoryMessageStore = InMemoryMessageStore(),
) : MessageStore {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val log get() = LogLocator.logger
    private var loaded = false

    fun observable(contactId: String): SnapshotStateList<ChatMessage> {
        ensureLoaded()
        return memory.observable(contactId)
    }

    override fun messages(contactId: String): List<ChatMessage> {
        ensureLoaded()
        return memory.messages(contactId)
    }

    override fun sendOutgoing(contactId: String, text: String): ChatMessage? {
        ensureLoaded()
        val msg = memory.sendOutgoing(contactId, text)
        if (msg != null) scheduleSave()
        return msg
    }

    override fun appendIncoming(contactId: String, text: String): ChatMessage? {
        ensureLoaded()
        val msg = memory.appendIncoming(contactId, text)
        if (msg != null) scheduleSave()
        return msg
    }

    override fun ensureSeed(contactId: String, seed: List<ChatMessage>) {
        ensureLoaded()
        memory.ensureSeed(contactId, seed)
        scheduleSave()
    }

    private fun ensureLoaded() {
        if (loaded) return
        loadFromDisk()
        loaded = true
    }

    private fun loadFromDisk() {
        try {
            val raw = persistence.readText()
            if (raw.isNullOrBlank()) {
                log.info("PersistentMessageStore", "Нет файла истории", code = "CHAT_LOAD_EMPTY")
                return
            }
            val map = MessageJsonCodec.decode(raw)
            map.forEach { (cid, msgs) -> memory.replaceThread(cid, msgs) }
            log.info(
                where = "PersistentMessageStore",
                message = "История загружена",
                code = "CHAT_LOAD",
                detail = "threads=${map.size}",
            )
        } catch (e: Exception) {
            log.error(
                where = "PersistentMessageStore",
                message = "Ошибка загрузки истории",
                code = "CHAT_LOAD_ERR",
                detail = e.message,
            )
        }
    }

    private fun scheduleSave() {
        scope.launch { flush() }
    }

    private fun flush() {
        try {
            val encoded = MessageJsonCodec.encode(memory.exportAll())
            persistence.writeText(encoded)
            log.info("PersistentMessageStore", "История сохранена", code = "CHAT_SAVE")
        } catch (e: Exception) {
            log.error(
                where = "PersistentMessageStore",
                message = "Ошибка сохранения",
                code = "CHAT_SAVE_ERR",
                detail = e.message,
            )
        }
    }
}
