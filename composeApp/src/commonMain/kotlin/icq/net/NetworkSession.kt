package icq.net

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import icq.chat.ActiveChat
import icq.chat.ChatLocator
import icq.notify.MessageNotifierLocator
import icq.settings.SoundLocator
import icq.contacts.Contact
import icq.contacts.ContactTrust
import icq.contacts.ContactGroup
import icq.contacts.RosterLocator
import icq.log.LogLocator
import icq.log.info
import icq.log.warn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Session façade over [ChatProtocol].
 *
 * Stage 2: uses [ProtocolFactory], supports Mock / Loopback / Real,
 * improves disconnect (cancel protocol + clear listener).
 * Full lifecycle object removal and multi-account is Stage 3.
 *
 * UI should not construct protocols; only call connect / disconnect / sendMessage.
 */
object NetworkSession {
    private val scopeJob = SupervisorJob()
    private val scope = CoroutineScope(scopeJob + Dispatchers.Default)
    private val log get() = LogLocator.logger

    private var mode: NetworkMode = NetworkMode.EncryptedLoopback
    private var protocol: ChatProtocol? = null

    var state by mutableStateOf(ConnectionState.Disconnected)
        private set

    var statusText by mutableStateOf("Не в сети")
        private set

    var groups by mutableStateOf(RosterLocator.repository.groups())
        private set

    var lastError by mutableStateOf<String?>(null)
        private set

    private var signedUin: String = ""
    private var msgSeq = 0L

    fun currentMode(): NetworkMode = mode

    fun applyRoster(roster: List<ContactGroup>) {
        RosterLocator.repository.setGroups(roster)
        groups = roster
    }

    private fun ensureProtocol(): ChatProtocol {
        val existing = protocol
        if (existing != null) return existing
        val created = ProtocolFactory.create(mode)
        created.setListener { event -> handleEvent(event) }
        protocol = created
        log.info(
            where = "NetworkSession",
            message = "Protocol created",
            code = "NET_PROTO",
            detail = mode.name,
        )
        return created
    }

    private fun handleEvent(event: ProtocolEvent) {
        when (event) {
            is ProtocolEvent.AuthOk -> {
                signedUin = event.uin
                state = ConnectionState.Connected
                statusText = "В сети · ${mode.name} · $signedUin"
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
                val prev = RosterLocator.repository.groups()
                    .flatMap { it.contacts }
                    .find { it.id == event.contactId }
                    ?.status
                RosterLocator.repository.updatePresence(event.contactId, event.status, event.statusText)
                groups = RosterLocator.repository.groups()
                val wasOff = prev == null || prev == icq.theme.IcStatus.Offline || prev == icq.theme.IcStatus.Invisible
                val nowOn = event.status != icq.theme.IcStatus.Offline && event.status != icq.theme.IcStatus.Invisible
                val nowOff = event.status == icq.theme.IcStatus.Offline
                if (wasOff && nowOn) {
                    SoundLocator.player.playOnline()
                } else if (nowOff && prev != null && prev != icq.theme.IcStatus.Offline) {
                    SoundLocator.player.playOffline()
                }
            }
            is ProtocolEvent.IncomingMessage -> {
                // Unknown sender → create pending contact (first message)
                var contact = RosterLocator.repository.contactById(event.contactId)
                    ?: RosterLocator.repository.contactByUin(event.contactId)
                if (contact == null) {
                    contact = RosterLocator.repository.addContact(
                        uin = event.contactId,
                        displayName = "UIN ${event.contactId}",
                        groupId = "general",
                        trust = ContactTrust.PendingIncoming,
                        status = icq.theme.IcStatus.Available,
                    )
                    groups = RosterLocator.repository.groups()
                }
                if (contact.trust == ContactTrust.Blocked) {
                    log.warn("NetworkSession", "drop msg from blocked", code = "NET_BLOCK", detail = contact.id)
                    return
                }
                // If already accepted outbound wait → promote to accepted on their reply
                if (contact.trust == ContactTrust.PendingOutgoing) {
                    RosterLocator.repository.setTrust(contact.id, ContactTrust.Accepted)
                    groups = RosterLocator.repository.groups()
                }
                ChatLocator.messages.appendIncoming(contact.id, event.text)
                if (contact.trust == ContactTrust.PendingIncoming ||
                    RosterLocator.repository.contactById(contact.id)?.trust == ContactTrust.PendingIncoming
                ) {
                    // keep pending; unread bump
                    val c = RosterLocator.repository.contactById(contact.id)
                    if (c != null) {
                        RosterLocator.repository.setUnread(c.id, c.unread + 1)
                        groups = RosterLocator.repository.groups()
                    }
                }

                val openId = ActiveChat.contactId
                if (openId != null && openId == contact.id) {
                    SoundLocator.player.playActiveChat()
                } else {
                    SoundLocator.player.playIncoming()
                    val name = RosterLocator.repository.contactById(contact.id)?.displayName
                        ?: contact.displayName
                    MessageNotifierLocator.notifier.notifyIncoming(
                        contactId = contact.id,
                        contactName = name,
                        text = event.text,
                    )
                }
            }
            is ProtocolEvent.DeliveryAck -> {
                log.info(
                    where = "NetworkSession",
                    message = "Доставлено",
                    code = "ACK",
                    detail = event.clientMsgId,
                )
                // Update existing message status — do not create a duplicate
                ChatLocator.messages.updateStatus(
                    contactId = event.contactId,
                    clientMsgId = event.clientMsgId,
                    status = icq.chat.MessageStatus.Delivered,
                )
            }
            is ProtocolEvent.ServerError -> {
                lastError = "${event.code} ${event.message}"
            }
        }
    }

    suspend fun connect(uin: String, password: String): Boolean {
        // Avoid duplicate connections
        if (state == ConnectionState.Connecting ||
            state == ConnectionState.Authenticating ||
            state == ConnectionState.Connected ||
            state == ConnectionState.Authenticated
        ) {
            log.warn(
                where = "NetworkSession.connect",
                message = "Already connecting/connected — ignored",
                code = "NET_DUP",
                detail = state.name,
            )
            return state == ConnectionState.Connected || state == ConnectionState.Authenticated
        }

        state = ConnectionState.Connecting
        statusText = "Подключение…"
        lastError = null
        log.info(
            where = "NetworkSession.connect",
            message = "Подключение (${mode.name})",
            code = "NET_CONNECT",
            detail = "uin=${uin.ifBlank { "(empty)" }}",
        )

        state = ConnectionState.Authenticating
        return try {
            when (val r = ensureProtocol().login(uin, password)) {
                is NetResult.Ok -> {
                    // AuthOk event may already have set Connected
                    if (state != ConnectionState.Connected && state != ConnectionState.Error) {
                        state = ConnectionState.Connected
                        statusText = "В сети · ${mode.name}"
                    }
                    flushOutgoingQueue()
                    true
                }
                is NetResult.Err -> {
                    if (state != ConnectionState.Error) {
                        state = ConnectionState.Error
                        statusText = "Ошибка"
                        lastError = r.message
                    }
                    false
                }
            }
        } catch (t: Throwable) {
            state = ConnectionState.Error
            statusText = "Сбой сети"
            lastError = t.message ?: t::class.simpleName
            log.warn(
                where = "NetworkSession.connect",
                message = "Исключение при connect",
                code = "NET_CRASH",
                detail = lastError,
            )
            false
        }
    }

    /**
     * Full teardown: protocol logout (cancels jobs), clear listener reference,
     * drop protocol instance so next connect creates a fresh one.
     */
    fun disconnect() {
        try {
            protocol?.setListener(null)
            protocol?.logout()
        } catch (_: Throwable) {
        }
        protocol = null
        state = ConnectionState.Disconnected
        statusText = "Не в сети"
        signedUin = ""
        lastError = null
        // Cancel outstanding send launches from this session
        scopeJob.children.forEach { it.cancel() }
        log.info(where = "NetworkSession.disconnect", message = "Отключено", code = "NET_OFF")
    }

    fun sendMessage(contactId: String, text: String, clientMsgId: String? = null) {
        val contact = RosterLocator.repository.contactById(contactId)
        when (contact?.trust) {
            ContactTrust.Blocked -> {
                lastError = "Контакт в чёрном списке"
                if (!clientMsgId.isNullOrEmpty()) {
                    ChatLocator.messages.updateStatus(
                        contactId = contactId,
                        clientMsgId = clientMsgId,
                        status = icq.chat.MessageStatus.Failed,
                    )
                }
                log.warn("NetworkSession.send", "blocked", code = "NET_BLOCK", detail = contactId)
                return
            }
            ContactTrust.PendingOutgoing -> {
                // Only the first outbound is allowed until peer accepts
                val priorOut = ChatLocator.messages.messages(contactId)
                    .count { !it.incoming }
                if (priorOut > 1) {
                    lastError = "Ожидаем, пока собеседник разрешит переписку"
                    if (!clientMsgId.isNullOrEmpty()) {
                        ChatLocator.messages.updateStatus(
                            contactId = contactId,
                            clientMsgId = clientMsgId,
                            status = icq.chat.MessageStatus.Failed,
                        )
                    }
                    log.warn("NetworkSession.send", "await accept", code = "NET_WAIT", detail = contactId)
                    return
                }
            }
            ContactTrust.PendingIncoming -> {
                // We can reply after accepting in UI; until then block outgoing
                lastError = "Сначала нажмите «Продолжить общение»"
                if (!clientMsgId.isNullOrEmpty()) {
                    ChatLocator.messages.updateStatus(
                        contactId = contactId,
                        clientMsgId = clientMsgId,
                        status = icq.chat.MessageStatus.Failed,
                    )
                }
                return
            }
            else -> Unit
        }
        if (state != ConnectionState.Connected && state != ConnectionState.Authenticated) {
            log.warn(
                where = "NetworkSession.send",
                message = "Нет соединения — сообщение в очереди",
                code = "NET_OFFLINE",
                detail = "contactId=$contactId state=$state",
            )
            // Keep Queued so flushOutgoingQueue can retry after reconnect (no duplicate)
            if (!clientMsgId.isNullOrEmpty()) {
                ChatLocator.messages.updateStatus(
                    contactId = contactId,
                    clientMsgId = clientMsgId,
                    status = icq.chat.MessageStatus.Queued,
                )
            }
            return
        }
        val id = clientMsgId ?: "c-${++msgSeq}-${Random.nextInt(1000, 9999)}"
        val proto = protocol ?: return
        // Ensure Sending status
        ChatLocator.messages.updateStatus(
            contactId = contactId,
            clientMsgId = id,
            status = icq.chat.MessageStatus.Sending,
        )
        scope.launch {
            when (val r = proto.sendText(contactId, text, id)) {
                is NetResult.Ok -> {
                    ChatLocator.messages.updateStatus(
                        contactId = contactId,
                        clientMsgId = id,
                        status = icq.chat.MessageStatus.Sent,
                    )
                }
                is NetResult.Err -> {
                    lastError = "${r.code} ${r.message}"
                    ChatLocator.messages.updateStatus(
                        contactId = contactId,
                        clientMsgId = id,
                        status = icq.chat.MessageStatus.Failed,
                    )
                }
            }
        }
    }

    fun useMode(newMode: NetworkMode) {
        if (state != ConnectionState.Disconnected && state != ConnectionState.Error) {
            disconnect()
        }
        mode = newMode
        protocol = null
        log.info(
            where = "NetworkSession.useMode",
            message = "Режим сети",
            code = "NET_MODE",
            detail = newMode.name,
        )
    }


    /**
     * Full account exit (Stage 3):
     * stop network tasks → cancel coroutines → close protocol → close crypto → clear temp → reset state.
     * Call this before navigating to SignIn from any UI path.
     */
    fun signOut() {
        log.info(where = "NetworkSession.signOut", message = "Выход из аккаунта", code = "NET_SIGNOUT")
        disconnect()
        // Crypto is per-protocol; closed in protocol.logout() via disconnect() above.
        // No process-wide CryptoSession singleton anymore.
        // Drop in-memory roster back to demo default so next login starts clean
        // Keep last roster snapshot offline; demo reload happens on next SignIn path
        groups = RosterLocator.repository.groups()
        signedUin = ""
        msgSeq = 0L
        lastError = null
    }


    /**
     * Send all pending outgoing messages (Queued/Sending/Failed) after reconnect.
     * Reuses clientMsgId — does not create duplicate local bubbles.
     */
    fun flushOutgoingQueue() {
        val pending = ChatLocator.messages.pendingOutgoing()
        if (pending.isEmpty()) return
        log.info(
            where = "NetworkSession.flushQueue",
            message = "Слив очереди исходящих",
            code = "NET_FLUSH",
            detail = "count=${pending.size}",
        )
        for (m in pending) {
            sendMessage(m.contactId, m.text, m.clientMsgId)
        }
    }

    /**
     * Retry a single Failed/Queued message by clientMsgId without creating a new one.
     */
    fun retryMessage(contactId: String, clientMsgId: String) {
        if (clientMsgId.isEmpty()) return
        val msg = ChatLocator.messages.findByClientMsgId(clientMsgId) ?: return
        ChatLocator.messages.updateStatus(
            contactId = contactId,
            clientMsgId = clientMsgId,
            status = icq.chat.MessageStatus.Queued,
        )
        sendMessage(contactId, msg.text, clientMsgId)
    }

    fun contactById(id: String): Contact? =
        RosterLocator.repository.contactById(id)
            ?: groups.asSequence().flatMap { it.contacts.asSequence() }.find { it.id == id }
}
