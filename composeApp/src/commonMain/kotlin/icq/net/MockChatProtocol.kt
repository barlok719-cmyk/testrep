package icq.net

import icq.contacts.RosterLocator
import icq.log.LogLocator
import icq.log.debug
import icq.log.error
import icq.log.httpError
import icq.log.info
import icq.theme.IcStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

/**
 * Bounded Mock protocol for development and demos.
 *
 * Rules (architecture 0.2.0):
 * - Lives behind [ChatProtocol]; UI never constructs it directly
 * - Background work off UI thread
 * - Limited concurrent tasks, event queue, contacts, messages
 * - No infinite generation; all jobs cancelled on [logout]
 * - Does not start automatically in production paths
 */
class MockChatProtocol(
    private val config: MockConfig = MockConfig.Default,
) : ChatProtocol {

    private val scopeJob = SupervisorJob()
    private val scope = CoroutineScope(scopeJob + Dispatchers.Default)
    private val log get() = LogLocator.logger
    private var listener: ((ProtocolEvent) -> Unit)? = null
    private var presenceJob: Job? = null
    private var activeReplyJobs = 0
    private val replyMutex = Mutex()
    private var seq = 0L
    private var online = false
    private val eventMutex = Mutex()
    private val eventBuffer = ArrayDeque<ProtocolEvent>(config.maxEventQueue)

    override fun setListener(listener: ((ProtocolEvent) -> Unit)?) {
        this.listener = listener
    }

    private suspend fun emit(event: ProtocolEvent) {
        eventMutex.withLock {
            if (eventBuffer.size >= config.maxEventQueue) {
                eventBuffer.removeFirst()
                log.debug("MockProtocol", "event queue full — drop oldest", code = "MOCK_DROP")
            }
            eventBuffer.addLast(event)
        }
        listener?.invoke(event)
        when (event) {
            is ProtocolEvent.ServerError ->
                log.httpError(
                    "MockProtocol",
                    event.code.toIntOrNull() ?: 0,
                    event.message,
                    event.detail,
                )
            is ProtocolEvent.AuthFail ->
                log.error("MockProtocol", event.message, code = event.code)
            is ProtocolEvent.DeliveryAck ->
                log.debug("MockProtocol", "ACK ${event.clientMsgId}", code = "ACK")
            is ProtocolEvent.IncomingMessage ->
                log.info(
                    "MockProtocol",
                    "IN ${event.contactId}",
                    code = "MSG_IN",
                    detail = event.serverMsgId,
                )
            is ProtocolEvent.Presence ->
                log.debug(
                    "MockProtocol",
                    "presence ${event.contactId}=${event.status}",
                    code = "PRESENCE",
                )
            else -> Unit
        }
    }

    override suspend fun login(uin: String, password: String): NetResult<Unit> {
        delay(300)
        if (password == "fail") {
            emit(ProtocolEvent.AuthFail("401", "Неверный пароль (mock)"))
            return NetResult.Err("401", "Неверный пароль (mock)")
        }
        online = true
        val id = uin.ifBlank { "guest" }
        emit(ProtocolEvent.AuthOk(id))

        val limitedGroups = RosterLocator.repository.groups()
            .take(config.maxGroups)
            .map { g ->
                val perGroup = maxOf(1, config.maxContacts / maxOf(1, config.maxGroups))
                g.copy(contacts = g.contacts.take(perGroup))
            }
        val contactCount = limitedGroups.sumOf { it.contacts.size }
        emit(ProtocolEvent.RosterSnapshot(limitedGroups.size, contactCount))
        startPresenceLoop(limitedGroups.flatMap { it.contacts }.map { it.id })
        log.info("MockProtocol", "login ok", code = "AUTH_OK", detail = id)
        return NetResult.Ok(Unit)
    }

    override fun logout() {
        online = false
        presenceJob?.cancel()
        presenceJob = null
        // Cancel all child jobs (replies, presence); keep supervisor for potential reuse
        scopeJob.children.forEach { it.cancel() }
        listener = null
        eventBuffer.clear()
        activeReplyJobs = 0
        log.info("MockProtocol", "logout — all tasks cancelled", code = "AUTH_OUT")
    }

    override suspend fun sendText(
        contactId: String,
        text: String,
        clientMsgId: String,
    ): NetResult<Unit> {
        if (!online) {
            return NetResult.Err("NET_OFFLINE", "Нет сессии")
        }
        delay(100 + Random.nextLong(0, 150))
        if (Random.nextInt(100) < config.sendErrorPercent) {
            emit(
                ProtocolEvent.ServerError(
                    code = "502",
                    message = "Сервер недоступен (mock)",
                    detail = "contactId=$contactId clientMsgId=$clientMsgId",
                ),
            )
            return NetResult.Err("502", "Сервер недоступен (mock)", "contactId=$contactId")
        }
        emit(ProtocolEvent.DeliveryAck(contactId, clientMsgId))

        val canReply = replyMutex.withLock {
            if (config.autoReplyEnabled && activeReplyJobs < config.maxConcurrentTasks) {
                activeReplyJobs++
                true
            } else {
                false
            }
        }
        if (canReply) {
            scope.launch {
                try {
                    delay(300 + Random.nextLong(0, 500))
                    if (!online || !isActive) return@launch
                    val reply = mockReply(text)
                    val id = ++seq
                    emit(
                        ProtocolEvent.IncomingMessage(
                            contactId = contactId,
                            serverMsgId = "s-$id",
                            text = reply,
                            timeMs = id,
                        ),
                    )
                } finally {
                    replyMutex.withLock { activeReplyJobs = maxOf(0, activeReplyJobs - 1) }
                }
            }
        }
        return NetResult.Ok(Unit)
    }

    private fun startPresenceLoop(contactIds: List<String>) {
        presenceJob?.cancel()
        if (contactIds.isEmpty()) return
        presenceJob = scope.launch {
            while (isActive && online) {
                val delayMs = config.presenceIntervalMs.random()
                delay(delayMs)
                if (!online || !isActive) break
                val id = contactIds.random()
                val statuses = listOf(
                    IcStatus.Available to "Online",
                    IcStatus.Away to "Away",
                    IcStatus.Busy to "Busy",
                    IcStatus.Na to "N/A",
                    IcStatus.Offline to "Offline",
                )
                val (st, txt) = statuses.random()
                emit(ProtocolEvent.Presence(id, st, txt))
            }
        }
    }

    private fun mockReply(outgoing: String): String {
        val t = outgoing.lowercase()
        return when {
            ":)" in t || ":-)" in t -> ":-) тоже рад!"
            "привет" in t || "hello" in t || "hi" in t -> "Привет! (протокол mock)"
            "пинг" in t || "ping" in t -> "pong"
            "статус" in t || "status" in t -> "Мой статус меняется сам — смотри контакты."
            t.length < 4 -> "ок"
            else -> "Принято: ${outgoing.take(40)}${if (outgoing.length > 40) "…" else ""}"
        }
    }
}
