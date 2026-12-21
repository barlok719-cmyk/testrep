package icq.net

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import icq.chat.ChatLocator
import icq.contacts.Contact
import icq.contacts.FakeRoster
import icq.log.LogLocator
import icq.log.info
import icq.log.warn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Facade for UI. Protocol work lives in [ChatProtocol] (mock now, real later).
 */
object NetworkSession {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val log get() = LogLocator.logger
    private val protocol: ChatProtocol = MockChatProtocol()

    var state by mutableStateOf(ConnectionState.Disconnected)
        private set

    var statusText by mutableStateOf("Не в сети")
        private set

    var groups by mutableStateOf(FakeRoster.groups)
        private set

    var lastError by mutableStateOf<String?>(null)
        private set

    private var signedUin: String = ""
    private var msgSeq = 0L

    init {
        protocol.setListener { event -> handleEvent(event) }
    }

    private fun handleEvent(event: ProtocolEvent) {
        when (event) {
            is ProtocolEvent.AuthOk -> {
                signedUin = event.uin
                state = ConnectionState.Connected
                statusText = "В сети (протокол) · $signedUin"
                groups = FakeRoster.groups
            }
            is ProtocolEvent.AuthFail -> {
                state = ConnectionState.Error
                statusText = "Ошибка входа"
                lastError = event.message
            }
            is ProtocolEvent.RosterSnapshot -> {
                log.info(
                    where = "NetworkSession",
                    message = "Ростер",
                    code = "ROSTER",
                    detail = "groups=${event.groupCount} contacts=${event.contactCount}",
                )
            }
            is ProtocolEvent.Presence -> {
                applyPresence(event.contactId, event.status, event.statusText)
            }
            is ProtocolEvent.IncomingMessage -> {
                ChatLocator.messages.appendIncoming(event.contactId, event.text)
            }
            is ProtocolEvent.DeliveryAck -> {
                log.info(
                    where = "NetworkSession",
                    message = "Доставлено",
                    code = "ACK",
                    detail = event.clientMsgId,
                )
            }
            is ProtocolEvent.ServerError -> {
                lastError = "${event.code} ${event.message}"
            }
        }
    }

    private fun applyPresence(
        contactId: String,
        status: icq.theme.IcStatus,
        statusText: String,
    ) {
        groups = groups.map { g ->
            g.copy(
                contacts = g.contacts.map { c ->
                    if (c.id == contactId) {
                        c.copy(status = status, statusText = statusText)
                    } else {
                        c
                    }
                },
            )
        }
    }

    suspend fun connect(uin: String, password: String): Boolean {
        state = ConnectionState.Connecting
        statusText = "Подключение…"
        lastError = null
        log.info(
            where = "NetworkSession.connect",
            message = "Подключение (протокол mock)",
            code = "NET_CONNECT",
            detail = "uin=${uin.ifBlank { "(empty)" }}",
        )
        return when (val r = protocol.login(uin, password)) {
            is NetResult.Ok -> true
            is NetResult.Err -> {
                if (state != ConnectionState.Error) {
                    state = ConnectionState.Error
                    statusText = "Ошибка"
                    lastError = r.message
                }
                false
            }
        }
    }

    fun disconnect() {
        protocol.logout()
        state = ConnectionState.Disconnected
        statusText = "Не в сети"
        signedUin = ""
        groups = FakeRoster.groups
        log.info(where = "NetworkSession.disconnect", message = "Отключено", code = "NET_OFF")
    }

    fun sendMessage(contactId: String, text: String) {
        if (state != ConnectionState.Connected) {
            log.warn(
                where = "NetworkSession.send",
                message = "Нет соединения — только локальная история",
                code = "NET_OFFLINE",
                detail = "contactId=$contactId",
            )
            return
        }
        val clientMsgId = "c-${++msgSeq}-${Random.nextInt(1000, 9999)}"
        scope.launch {
            when (val r = protocol.sendText(contactId, text, clientMsgId)) {
                is NetResult.Ok -> Unit
                is NetResult.Err -> {
                    lastError = "${r.code} ${r.message}"
                }
            }
        }
    }

    fun contactById(id: String): Contact? =
        groups.asSequence().flatMap { it.contacts.asSequence() }.find { it.id == id }
}
