package icq.net

import icq.contacts.RosterLocator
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
 * client ↔ length frames ↔ AES-GCM ↔ JSON wire (v1) ↔ in-process server.
 *
 * Wire payload is [WireCodec] JSON — safe for Unicode, emoji, `|` in text.
 * Replace BytePipe with TCP later; crypto/frames/JSON stay.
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
    private var crypto: CryptoSession? = null

    override fun setListener(listener: ((ProtocolEvent) -> Unit)?) {
        this.listener = listener
    }

    private fun emit(e: ProtocolEvent) {
        listener?.invoke(e)
    }

    private fun sealJson(message: WireMessage): ByteArray {
        val c = crypto ?: error("CryptoSession closed")
        return c.seal(WireCodec.encode(message))
    }

    override suspend fun login(uin: String, password: String): NetResult<Unit> {
        if (password == "fail") {
            emit(ProtocolEvent.AuthFail("401", "Неверный пароль"))
            return NetResult.Err("401", "Неверный пароль")
        }

        // Password required; UIN is identity only — not key material
        val sessionCrypto = try {
            CryptoSession.open(password)
        } catch (e: IllegalArgumentException) {
            emit(ProtocolEvent.AuthFail("400", e.message ?: "empty password"))
            return NetResult.Err("400", e.message ?: "empty password")
        }
        crypto = sessionCrypto
        val p = BytePipe()
        pipe = p

        serverJob = scope.launch { runServer(p.server) }
        readerJob = scope.launch { runClientReader(p.client) }

        val id = uin.ifBlank { "guest" }
        p.client.sendFrame(sealJson(WireAuth(uin = id, password = password)))
        log.info(
            where = "EncPipe.login",
            message = "AUTH JSON v$WIRE_FORMAT_VERSION (AES-GCM + frames)",
            code = "CRYPTO_AUTH",
            detail = "uin=$id",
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
        crypto?.close()
        crypto = null
        log.info("EncPipe", "logout — jobs cancelled", code = "CRYPTO_OUT")
    }

    override suspend fun sendText(
        contactId: String,
        text: String,
        clientMsgId: String,
    ): NetResult<Unit> {
        if (!online || crypto?.isReady != true) {
            return NetResult.Err("NET_OFFLINE", "Нет защищённой сессии")
        }
        val ep = pipe?.client ?: return NetResult.Err("NET_OFFLINE", "Нет pipe")
        return try {
            ep.sendFrame(
                sealJson(
                    WireMsgOut(
                        contactId = contactId,
                        clientMsgId = clientMsgId,
                        text = text,
                    ),
                ),
            )
            log.debug("EncPipe", "MSG sealed JSON", code = "CRYPTO_SEND", detail = clientMsgId)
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
                    crypto!!.unseal(frame)
                } catch (e: Exception) {
                    log.error("EncPipe", "decrypt fail", code = "CRYPTO_DECRYPT", detail = e.message)
                    continue
                }
                handleServerMessage(line)
            }
        } catch (_: Exception) {
        }
    }

    private fun handleServerMessage(line: String) {
        when (val msg = WireCodec.decode(line)) {
            is WireAuthOk -> {
                online = true
                emit(ProtocolEvent.AuthOk(msg.uin))
                emit(
                    ProtocolEvent.RosterSnapshot(
                        RosterLocator.repository.groups().size,
                        RosterLocator.repository.allContacts().size,
                    ),
                )
                startPresence()
                log.info("EncPipe", "сессия открыта (JSON wire)", code = "CRYPTO_OK", detail = msg.uin)
            }
            is WireAuthFail -> {
                emit(ProtocolEvent.AuthFail(msg.code, msg.message))
            }
            is WireAck -> {
                emit(ProtocolEvent.DeliveryAck(msg.contactId, msg.clientMsgId))
            }
            is WireMsgIn -> {
                emit(
                    ProtocolEvent.IncomingMessage(
                        contactId = msg.contactId,
                        serverMsgId = msg.serverMsgId,
                        text = msg.text,
                        timeMs = ++seq,
                    ),
                )
            }
            is WirePresence -> {
                val st = IcStatus.entries.find { it.name == msg.status } ?: IcStatus.Available
                emit(ProtocolEvent.Presence(msg.contactId, st, msg.statusText.ifBlank { st.name }))
            }
            is WireError -> {
                emit(ProtocolEvent.ServerError(msg.code, msg.message))
            }
            is WireAuth, is WireMsgOut, null -> {
                log.error("EncPipe", "unexpected or bad wire", code = "WIRE_BAD", detail = line.take(80))
            }
        }
    }

    private suspend fun runServer(ep: ByteEndpoint) {
        try {
            while (true) {
                val frame = ep.receiveFrame()
                val line = try {
                    crypto!!.unseal(frame)
                } catch (_: Exception) {
                    ep.sendFrame(sealJson(WireError(code = "400", message = "bad ciphertext")))
                    continue
                }
                when (val msg = WireCodec.decode(line)) {
                    is WireAuth -> {
                        ep.sendFrame(sealJson(WireAuthOk(uin = msg.uin.ifBlank { "guest" })))
                    }
                    is WireMsgOut -> {
                        if (Random.nextInt(100) < 8) {
                            ep.sendFrame(sealJson(WireError(code = "502", message = "Сервер недоступен")))
                        } else {
                            ep.sendFrame(
                                sealJson(
                                    WireAck(
                                        contactId = msg.contactId,
                                        clientMsgId = msg.clientMsgId,
                                    ),
                                ),
                            )
                            delay(300 + Random.nextLong(0, 600))
                            val reply = mockReply(msg.text)
                            val id = "s-${++seq}"
                            ep.sendFrame(
                                sealJson(
                                    WireMsgIn(
                                        contactId = msg.contactId,
                                        serverMsgId = id,
                                        text = reply,
                                    ),
                                ),
                            )
                        }
                    }
                    else -> {
                        // ignore unknown / client-only shapes on server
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
                val all = RosterLocator.repository.allContacts()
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
