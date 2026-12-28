package icq.chat

import androidx.compose.runtime.snapshots.SnapshotStateList
import icq.log.LogLocator
import icq.log.error
import icq.log.info
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * File-backed MessageStore. Memory for UI; disk async with serialized writes.
 */
class PersistentMessageStore(
    private val persistence: MessagePersistence,
    private val memory: InMemoryMessageStore = InMemoryMessageStore(),
) : MessageStore {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val writeMutex = Mutex()
    private val log get() = LogLocator.logger
    private var loaded = false

    fun observable(contactId: String): SnapshotStateList<ChatMessage> {
        ensureLoaded()
        return memory.observable(contactId)
    }

    override fun messages(contactId: String, limit: Int): List<ChatMessage> {
        ensureLoaded()
        return memory.messages(contactId, limit)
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

    override fun clearThread(contactId: String) {
        ensureLoaded()
        memory.clearThread(contactId)
        scheduleSave()
    }

    override fun deleteThread(contactId: String) {
        ensureLoaded()
        memory.deleteThread(contactId)
        scheduleSave()
    }


    override fun ensureSeed(contactId: String, seed: List<ChatMessage>) {
        ensureLoaded()
        memory.ensureSeed(contactId, seed)
        scheduleSave()
    }

    override fun updateStatus(
        contactId: String,
        localId: Long?,
        clientMsgId: String?,
        status: MessageStatus,
        serverMsgId: String?,
    ): Boolean {
        ensureLoaded()
        val ok = memory.updateStatus(contactId, localId, clientMsgId, status, serverMsgId)
        if (ok) scheduleSave()
        return ok
    }


    override fun pendingOutgoing(): List<ChatMessage> {
        ensureLoaded()
        return memory.pendingOutgoing()
    }

    override fun findByClientMsgId(clientMsgId: String): ChatMessage? {
        ensureLoaded()
        return memory.findByClientMsgId(clientMsgId)
    }

    private fun ensureLoaded() {
        if (loaded) return
        loadFromDisk()
        loaded = true
    }

    private fun loadFromDisk() {
        try {
            val map = persistence.load()
            if (map.isEmpty()) {
                log.info(
                    where = "PersistentMessageStore",
                    message = "Нет файла истории",
                    code = "CHAT_LOAD_EMPTY",
                )
                return
            }
            for (entry in map.entries) {
                memory.replaceThread(entry.key, entry.value)
            }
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
                detail = e.message ?: e.toString(),
            )
        }
    }

    private fun scheduleSave() {
        scope.launch { flush() }
    }

    /** Wait until pending writes finish (tests / shutdown). */
    fun flushBlocking() {
        kotlinx.coroutines.runBlocking { flush() }
    }

    private suspend fun flush() {
        writeMutex.withLock {
            try {
                persistence.save(memory.exportAll())
                log.info(
                    where = "PersistentMessageStore",
                    message = "История сохранена",
                    code = "CHAT_SAVE",
                )
            } catch (e: Exception) {
                log.error(
                    where = "PersistentMessageStore",
                    message = "Ошибка сохранения",
                    code = "CHAT_SAVE_ERR",
                    detail = e.message ?: e.toString(),
                )
            }
        }
    }
}
