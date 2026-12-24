package icq.net

import icq.contacts.ContactGroup

/**
 * @deprecated Dead duplicate of [ChatProtocol]. Do not use.
 * Kept only so existing references compile until Stage 3 cleanup.
 * All new code must use [ChatProtocol] via [ProtocolFactory].
 */
@Deprecated(
    message = "Use ChatProtocol via ProtocolFactory / NetworkSession",
    replaceWith = ReplaceWith("ChatProtocol"),
    level = DeprecationLevel.WARNING,
)
interface ChatTransport {
    val state: ConnectionState
    suspend fun connect(uin: String, password: String): NetResult<Unit>
    fun disconnect()
    suspend fun fetchRoster(): NetResult<List<ContactGroup>>
    suspend fun sendMessage(contactId: String, text: String): NetResult<Unit>
}
