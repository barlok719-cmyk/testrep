package icq.net

/**
 * Protocol engine. UI never talks here — only [NetworkSession].
 * Swap [MockChatProtocol] → real socket implementation later.
 */
interface ChatProtocol {
    suspend fun login(uin: String, password: String): NetResult<Unit>
    fun logout()
    suspend fun sendText(contactId: String, text: String, clientMsgId: String): NetResult<Unit>
    fun setListener(listener: ((ProtocolEvent) -> Unit)?)
}
