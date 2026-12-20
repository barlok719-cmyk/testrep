package icq.net

import icq.contacts.ContactGroup

/** Network boundary for chat/roster. Real protocol later. */
interface ChatTransport {
    val state: ConnectionState
    suspend fun connect(uin: String, password: String): NetResult<Unit>
    fun disconnect()
    suspend fun fetchRoster(): NetResult<List<ContactGroup>>
    suspend fun sendMessage(contactId: String, text: String): NetResult<Unit>
}
