package icq.net

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import icq.chat.ChatLocator
import icq.contacts.FakeRoster
import icq.log.LogLocator
import icq.log.error
import icq.log.httpError
import icq.log.info
import icq.log.warn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * App-wide mock session: connect, roster, send + auto-reply.
 * Separate from MessageStore — network failure must not wipe history.
 */
object NetworkSession {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val log get() = LogLocator.logger

    var state by mutableStateOf(ConnectionState.Disconnected)
        private set

    var statusText by mutableStateOf("Не в сети")
        private set

    var groups by mutableStateOf(FakeRoster.groups)
        private set

    var lastError by mutableStateOf<String?>(null)
        private set

    private var signedUin: String = ""

    suspend fun connect(uin: String, password: String): Boolean {
        state = ConnectionState.Connecting
        statusText = "Подключение…"
        lastError = null
        log.info(
            where = "NetworkSession.connect",
            message = "Подключение (mock)",
            code = "NET_CONNECT",
            detail = "uin=${uin.ifBlank { "(empty)" }}",
        )

        delay(600)

        if (password == "fail") {
            state = ConnectionState.Error
            statusText = "Ошибка входа"
            lastError = "Неверный пароль (mock)"
            log.error(
                where = "NetworkSession.connect",
                message = "Ошибка входа",
                code = "401",
                detail = "password=fail",
            )
            return false
        }

        signedUin = uin.ifBlank { "guest" }
        delay(300)
        groups = FakeRoster.groups
        state = ConnectionState.Connected
        statusText = "В сети (mock) · $signedUin"
        log.info(
            where = "NetworkSession.connect",
            message = "Сессия открыта",
            code = "NET_OK",
            detail = "contacts=${groups.sumOf { it.contacts.size }}",
        )
        return true
    }

    fun disconnect() {
        state = ConnectionState.Disconnected
        statusText = "Не в сети"
        signedUin = ""
        log.info(
            where = "NetworkSession.disconnect",
            message = "Отключено",
            code = "NET_OFF",
        )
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
        scope.launch {
            delay(200 + Random.nextLong(0, 400))
            if (Random.nextInt(100) < 12) {
                log.httpError(
                    where = "NetworkSession.send",
                    status = 502,
                    message = "Сервер недоступен (mock)",
                    detail = "contactId=$contactId",
                )
                lastError = "502 Bad Gateway (mock)"
                return@launch
            }
            log.info(
                where = "NetworkSession.send",
                message = "Доставлено (mock)",
                code = "NET_SENT",
                detail = "contactId=$contactId len=${text.length}",
            )
            delay(500 + Random.nextLong(0, 900))
            val reply = mockReply(text)
            ChatLocator.messages.appendIncoming(contactId, reply)
            log.info(
                where = "NetworkSession.reply",
                message = "Входящий ответ (mock)",
                code = "NET_REPLY",
                detail = "contactId=$contactId",
            )
        }
    }

    private fun mockReply(outgoing: String): String {
        val t = outgoing.lowercase()
        return when {
            ":)" in t || ":-)" in t -> ":-) тоже рад!"
            "привет" in t || "hello" in t || "hi" in t -> "Привет! (mock-сервер)"
            "пинг" in t || "ping" in t -> "pong"
            t.length < 4 -> "ок"
            else -> "Принято: ${outgoing.take(40)}${if (outgoing.length > 40) "…" else ""}"
        }
    }
}
