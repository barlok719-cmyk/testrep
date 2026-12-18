package icq.chat

import androidx.compose.runtime.snapshots.SnapshotStateList
import icq.log.LogLocator
import icq.log.error
import icq.log.info

class PersistentMessageStore(
    private val memory: InMemoryMessageStore = InMemoryMessageStore(),
    private val persistence: MessagePersistence,
) : MessageStore {

    private val log get() = LogLocator.logger
    private var loaded = false

    init {
        loadFromDisk()
    }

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
        val msg = memory.sendOutgoing(contactId, text) ?: return null
        flush()
        return msg
    }

    override fun ensureSeed(contactId: String, seed: List<ChatMessage>) {
        ensureLoaded()
        val before = memory.messages(contactId).size
        memory.ensureSeed(contactId, seed)
        if (memory.messages(contactId).size != before) {
            flush()
        }
    }

    private fun ensureLoaded() {
        if (!loaded) loadFromDisk()
    }

    private fun loadFromDisk() {
        loaded = true
        val data = try {
            persistence.load()
        } catch (e: Exception) {
            log.error(
                where = "PersistentMessageStore.load",
                message = "Не удалось прочитать историю с диска",
                code = "CHAT_LOAD_FAIL",
                detail = e.message,
            )
            emptyMap()
        }
        if (data.isEmpty()) {
            log.info(
                where = "PersistentMessageStore.load",
                message = "На диске нет истории (первый запуск или пустой файл)",
                code = "CHAT_LOAD_EMPTY",
            )
            return
        }
        var count = 0
        data.forEach { (cid, msgs) ->
            memory.replaceThread(cid, msgs)
            count += msgs.size
        }
        log.info(
            where = "PersistentMessageStore.load",
            message = "История загружена с диска",
            code = "CHAT_LOAD_OK",
            detail = "contacts=${data.size} messages=$count",
        )
    }

    private fun flush() {
        val snapshot = memory.exportAll()
        try {
            persistence.save(snapshot)
            val n = snapshot.values.sumOf { it.size }
            log.info(
                where = "PersistentMessageStore.save",
                message = "История сохранена на диск",
                code = "CHAT_SAVE_OK",
                detail = "contacts=${snapshot.size} messages=$n",
            )
        } catch (e: Exception) {
            log.error(
                where = "PersistentMessageStore.save",
                message = "Не удалось записать историю на диск",
                code = "CHAT_SAVE_FAIL",
                detail = e.message,
            )
        }
    }
}
