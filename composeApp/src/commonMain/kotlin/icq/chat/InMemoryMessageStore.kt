package icq.chat

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import icq.log.LogLocator
import icq.log.debug
import icq.log.info
import icq.log.warn
import kotlin.random.Random

class InMemoryMessageStore : MessageStore {

    private val threads = mutableMapOf<String, SnapshotStateList<ChatMessage>>()
    private var nextId: Long = 100L
    private val log get() = LogLocator.logger

    override fun messages(contactId: String, limit: Int): List<ChatMessage> {
        val all = thread(contactId).toList()
        if (limit <= 0 || all.size <= limit) return all
        return all.takeLast(limit)
    }

    fun observable(contactId: String): SnapshotStateList<ChatMessage> =
        thread(contactId)

    fun exportAll(): Map<String, List<ChatMessage>> =
        threads.mapValues { (_, list) -> list.toList() }

    override fun clearThread(contactId: String) {
        val list = threads[contactId] ?: return
        list.clear()
        log.info("MessageStore.clearThread", "cleared", code = "CHAT_CLEAR", detail = contactId)
    }

    override fun deleteThread(contactId: String) {
        threads.remove(contactId)
        log.info("MessageStore.deleteThread", "deleted", code = "CHAT_DEL", detail = contactId)
    }

    fun replaceThread(contactId: String, messages: List<ChatMessage>) {
        val list = thread(contactId)
        list.clear()
        messages.forEach { list.add(it.copy(contactId = contactId)) }
        messages.maxOfOrNull { it.id }?.let { max ->
            if (max >= nextId) nextId = max + 1
        }
    }

    override fun sendOutgoing(contactId: String, text: String): ChatMessage? {
        val body = text.trim()
        if (body.isEmpty()) {
            log.warn(
                where = "MessageStore.sendOutgoing",
                message = "Пустой текст, сообщение не сохранено",
                code = "CHAT_EMPTY",
                detail = "contactId=$contactId",
            )
            return null
        }
        val clientMsgId = "c-$nextId-${Random.nextInt(1000, 9999)}"
        val msg = ChatMessage(
            id = nextId++,
            incoming = false,
            text = body,
            contactId = contactId,
            clientMsgId = clientMsgId,
            status = MessageStatus.Queued,
        )
        thread(contactId).add(msg)
        log.info(
            where = "MessageStore.sendOutgoing",
            message = "Сообщение сохранено",
            code = "CHAT_SENT",
            detail = "contactId=$contactId id=${msg.id} clientMsgId=$clientMsgId len=${body.length}",
        )
        return msg
    }

    override fun appendIncoming(contactId: String, text: String): ChatMessage? {
        val body = text.trim()
        if (body.isEmpty()) {
            log.warn(
                where = "MessageStore.appendIncoming",
                message = "Пустой входящий текст",
                code = "CHAT_EMPTY_IN",
                detail = "contactId=$contactId",
            )
            return null
        }
        val msg = ChatMessage(
            id = nextId++,
            incoming = true,
            text = body,
            contactId = contactId,
            status = MessageStatus.Delivered,
        )
        thread(contactId).add(msg)
        log.info(
            where = "MessageStore.appendIncoming",
            message = "Входящее сохранено",
            code = "CHAT_IN",
            detail = "contactId=$contactId id=${msg.id} len=${body.length}",
        )
        return msg
    }

    override fun ensureSeed(contactId: String, seed: List<ChatMessage>) {
        val list = thread(contactId)
        if (list.isNotEmpty()) {
            log.debug(
                where = "MessageStore.ensureSeed",
                message = "Seed пропущен — история уже есть",
                code = "CHAT_SEED_SKIP",
                detail = "contactId=$contactId count=${list.size}",
            )
            return
        }
        seed.forEach { list.add(it.copy(contactId = contactId)) }
        seed.maxOfOrNull { it.id }?.let { max ->
            if (max >= nextId) nextId = max + 1
        }
        log.info(
            where = "MessageStore.ensureSeed",
            message = "Seed добавлен",
            code = "CHAT_SEED",
            detail = "contactId=$contactId count=${seed.size}",
        )
    }

    override fun updateStatus(
        contactId: String,
        localId: Long?,
        clientMsgId: String?,
        status: MessageStatus,
        serverMsgId: String?,
    ): Boolean {
        val list = thread(contactId)
        val idx = list.indexOfFirst { m ->
            (localId != null && m.id == localId) ||
                (!clientMsgId.isNullOrEmpty() && m.clientMsgId == clientMsgId)
        }
        if (idx < 0) return false
        val old = list[idx]
        list[idx] = old.copy(
            status = status,
            serverMsgId = serverMsgId ?: old.serverMsgId,
        )
        log.debug(
            where = "MessageStore.updateStatus",
            message = "status → $status",
            code = "CHAT_STATUS",
            detail = "id=${old.id} clientMsgId=${old.clientMsgId}",
        )
        return true
    }


    override fun pendingOutgoing(): List<ChatMessage> {
        val pending = listOf(
            MessageStatus.Queued,
            MessageStatus.Sending,
            MessageStatus.Failed,
        )
        return threads.values.flatten().filter { !it.incoming && it.status in pending && it.clientMsgId.isNotEmpty() }
    }

    override fun findByClientMsgId(clientMsgId: String): ChatMessage? {
        if (clientMsgId.isEmpty()) return null
        return threads.values.asSequence().flatten().find { it.clientMsgId == clientMsgId }
    }

    private fun thread(contactId: String): SnapshotStateList<ChatMessage> =
        threads.getOrPut(contactId) { mutableStateListOf() }
}
