package icq.net

import icq.contacts.FakeRoster
import icq.crypto.CryptoSession
import icq.log.LogLocator
import icq.log.debug
import icq.log.error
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
 * Full stack without external host:
 * client ↔ length frames ↔ AES-GCM ↔ in-process server.
 * Replace BytePipe with TCP later; crypto/frames stay.
 */
class EncryptedLoopbackProtocol : ChatProtocol {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val log get() = LogLocator.logger
    private var listener: ((ProtocolEvent) -> Unit)? = null
    private var pipe: BytePipe? = null
    private var readerJob: Job? = null
    private var serverJob: Job? = null
    private var presenceJob: Job? = null
    private var online = false
    private var seq = 0L

    override fun setListener(listener: ((ProtocolEvent) -> Unit)?) {
        this.listener = listener
    }

    private fun emit(e: ProtocolEvent) {
        listener?.invoke(e)
    }

    override suspend fun login(uin: String, password: String): NetResult<Unit> {
        if (password == "fail") {
            emit(ProtocolEvent.AuthFail("401", "Неверный пароль"))
            return NetResult.Err("401", "Неверный пароль")
        }

        CryptoSession.open(uin, password)
        val p = BytePipe()
        pipe = p

        serverJob = scope.launch { runServer(p.server) }
        readerJob = scope.launch { runClientReader(p.client) }

        val sealed = CryptoSession.seal(WireText.auth(uin.ifBlank { "guest" }, password))
        p.client.sendFrame(sealed)
        log.info(
            where = "EncPipe.login",
            message = "AUTH отправлен (AES-GCM + frames)",
            code = "CRYPTO_AUTH",
            detail = "uin=${uin.ifBlank { "guest" }}",
        )

        delay(500)
        if (!online) {
            return NetResult.Err("TIMEOUT", "Нет ответа AUTH_OK")
        }
        return NetResult.Ok(Unit)
    }

    override fun logout() {
        online = false
        readerJob?.cancel()
        serverJob?.cancel()
        presenceJob?.cancel()
        readerJob = null
        serverJob = null
        presenceJob = null
        pipe = null
        listener = null
        CryptoSession.close()
        log.info("EncPipe", "logout — jobs cancelled", code = "CRYPTO_OUT")
    }

    override suspend fun sendText(
        contactId: String,
        text: String,
        clientMsgId: String,
    ): NetResult<Unit> {
        if (!online || !CryptoSession.isReady) {
            return NetResult.Err("NET_OFFLINE", "Нет защищённой сессии")
        }
        val ep = pipe?.client ?: return NetResult.Err("NET_OFFLINE", "Нет pipe")
        return try {
            val sealed = CryptoSession.seal(WireText.msg(contactId, clientMsgId, text))
            ep.sendFrame(sealed)
            log.debug("EncPipe", "MSG sealed", code = "CRYPTO_SEND", detail = clientMsgId)
            NetResult.Ok(Unit)
        } catch (e: Exception) {
            log.error("EncPipe", "encrypt/send fail", code = "CRYPTO_ERR", detail = e.message)
            NetResult.Err("CRYPTO_ERR", e.message ?: "encrypt failed")
        }
    }

    private suspend fun runClientReader(ep: ByteEndpoint) {
        try {
            while (true) {
                val frame = ep.receiveFrame()
                val line = try {
                    CryptoSession.open(frame)
                } catch (e: Exception) {
                    log.error("EncPipe", "decrypt fail", code = "CRYPTO_DECRYPT", detail = e.message)
                    continue
                }
                handleServerLine(line)
            }
        } catch (_: Exception) {
        }
    }

    private fun handleServerLine(line: String) {
        val p = WireText.parse(line)
        when (p.getOrNull(0)) {
            "AUTH_OK" -> {
                online = true
                val uin = p.getOrElse(1) { "guest" }
                emit(ProtocolEvent.AuthOk(uin))
                emit(
                    ProtocolEvent.RosterSnapshot(
                        FakeRoster.groups.size,
                        FakeRoster.groups.sumOf { it.contacts.size },
                    ),
                )
                startPresence()
                log.info("EncPipe", "сессия открыта", code = "CRYPTO_OK", detail = uin)
            }
            "AUTH_FAIL" -> {
                emit(ProtocolEvent.AuthFail(p.getOrElse(1) { "401" }, p.getOrElse(2) { "fail" }))
            }
            "ACK" -> {
                emit(
                    ProtocolEvent.DeliveryAck(
                        contactId = p.getOrElse(1) { "" },
                        clientMsgId = p.getOrElse(2) { "" },
                    ),
                )
            }
            "MSG_IN" -> {
                emit(
                    ProtocolEvent.IncomingMessage(
                        contactId = p.getOrElse(1) { "" },
                        serverMsgId = p.getOrElse(2) { "s" },
                        text = p.getOrElse(3) { "" },
                        timeMs = ++seq,
                    ),
                )
            }
            "PRESENCE" -> {
                val st = IcStatus.entries.find { it.name == p.getOrElse(2) { "" } }
                    ?: IcStatus.Available
                emit(
                    ProtocolEvent.Presence(
                        contactId = p.getOrElse(1) { "" },
                        status = st,
                        statusText = p.getOrElse(3) { "" },
                    ),
                )
            }
            "ERR" -> {
                emit(
                    ProtocolEvent.ServerError(
                        code = p.getOrElse(1) { "500" },
                        message = p.getOrElse(2) { "error" },
                    ),
                )
            }
        }
    }

    private suspend fun runServer(ep: ByteEndpoint) {
        try {
            while (true) {
                val frame = ep.receiveFrame()
                val line = try {
                    CryptoSession.open(frame)
                } catch (_: Exception) {
                    ep.sendFrame(CryptoSession.seal(WireText.err("400", "bad ciphertext")))
                    continue
                }
                val p = WireText.parse(line)
                when (p.getOrNull(0)) {
                    "AUTH" -> {
                        val uin = p.getOrElse(1) { "guest" }
                        ep.sendFrame(CryptoSession.seal(WireText.authOk(uin)))
                    }
                    "MSG" -> {
                        val contactId = p.getOrElse(1) { "" }
                        val clientMsgId = p.getOrElse(2) { "" }
                        val text = p.getOrElse(3) { "" }
                        if (Random.nextInt(100) < 8) {
                            ep.sendFrame(CryptoSession.seal(WireText.err("502", "Сервер недоступен")))
                        } else {
                            ep.sendFrame(CryptoSession.seal(WireText.ack(contactId, clientMsgId)))
                            delay(300 + Random.nextLong(0, 600))
                            val reply = mockReply(text)
                            val id = "s-${++seq}"
                            ep.sendFrame(CryptoSession.seal(WireText.msgIn(contactId, id, reply)))
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun startPresence() {
        presenceJob?.cancel()
        presenceJob = scope.launch {
            while (isActive && online) {
                delay(10000 + Random.nextLong(0, 8000))
                val all = FakeRoster.groups.flatMap { it.contacts }
                if (all.isEmpty()) continue
                val c = all.random()
                val st = listOf(
                    IcStatus.Available,
                    IcStatus.Away,
                    IcStatus.Busy,
                    IcStatus.Offline,
                ).random()
                emit(ProtocolEvent.Presence(c.id, st, st.name))
            }
        }
    }

    private fun mockReply(text: String): String {
        val t = text.lowercase()
        return when {
            "ping" in t || "пинг" in t -> "pong (encrypted)"
            "привет" in t || "hello" in t -> "Привет по AES-GCM"
            else -> "OK(enc): ${text.take(36)}"
        }
    }
}
