package icq.net

import icq.contacts.FakeRoster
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Extended mock protocol: structured events, delivery ack, presence ticks.
 * Not encrypted — crypto plugs in above/below this layer later.
 */
class MockChatProtocol : ChatProtocol {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val log get() = LogLocator.logger
    private var listener: ((ProtocolEvent) -> Unit)? = null
    private var presenceJob: Job? = null
    private var seq = 0L
    private var online = false

    override fun setListener(listener: ((ProtocolEvent) -> Unit)?) {
        this.listener = listener
    }

    private fun emit(event: ProtocolEvent) {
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
        delay(500)
        if (password == "fail") {
            emit(ProtocolEvent.AuthFail("401", "Неверный пароль (mock)"))
            return NetResult.Err("401", "Неверный пароль (mock)")
        }
        online = true
        val id = uin.ifBlank { "guest" }
        emit(ProtocolEvent.AuthOk(id))
        val contacts = FakeRoster.groups.sumOf { it.contacts.size }
        emit(ProtocolEvent.RosterSnapshot(FakeRoster.groups.size, contacts))
        startPresenceLoop()
        log.info("MockProtocol", "login ok", code = "AUTH_OK", detail = id)
        return NetResult.Ok(Unit)
    }

    override fun logout() {
        online = false
        presenceJob?.cancel()
        presenceJob = null
        log.info("MockProtocol", "logout", code = "AUTH_OUT")
    }

    override suspend fun sendText(
        contactId: String,
        text: String,
        clientMsgId: String,
    ): NetResult<Unit> {
        if (!online) {
            return NetResult.Err("NET_OFFLINE", "Нет сессии")
        }
        delay(150 + Random.nextLong(0, 250))
        if (Random.nextInt(100) < 10) {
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
        scope.launch {
            delay(400 + Random.nextLong(0, 800))
            if (!online) return@launch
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
        }
        return NetResult.Ok(Unit)
    }

    private fun startPresenceLoop() {
        presenceJob?.cancel()
        presenceJob = scope.launch {
            while (isActive && online) {
                delay(8000 + Random.nextLong(0, 7000))
                if (!online) break
                val all = FakeRoster.groups.flatMap { it.contacts }
                if (all.isEmpty()) continue
                val c = all.random()
                val statuses = listOf(
                    IcStatus.Available to "Online",
                    IcStatus.Away to "Away",
                    IcStatus.Busy to "Busy",
                    IcStatus.Na to "N/A",
                    IcStatus.Offline to "Offline",
                )
                val (st, txt) = statuses.random()
                emit(ProtocolEvent.Presence(c.id, st, txt))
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
