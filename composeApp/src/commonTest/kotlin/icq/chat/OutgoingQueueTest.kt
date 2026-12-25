package icq.chat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OutgoingQueueTest {

    @Test
    fun pendingIncludesQueuedAndFailed_notDelivered() {
        val store = InMemoryMessageStore()
        val a = store.sendOutgoing("1", "hello")!!
        assertEquals(MessageStatus.Queued, a.status)

        store.updateStatus("1", clientMsgId = a.clientMsgId, status = MessageStatus.Failed)
        val b = store.sendOutgoing("1", "ok")!!
        store.updateStatus("1", clientMsgId = b.clientMsgId, status = MessageStatus.Delivered)

        val pending = store.pendingOutgoing()
        assertEquals(1, pending.size)
        assertEquals(a.clientMsgId, pending[0].clientMsgId)
    }

    @Test
    fun retryReusesSameClientMsgId() {
        val store = InMemoryMessageStore()
        val msg = store.sendOutgoing("9", "retry me")!!
        val id = msg.clientMsgId
        store.updateStatus("9", clientMsgId = id, status = MessageStatus.Failed)
        assertTrue(store.updateStatus("9", clientMsgId = id, status = MessageStatus.Queued))
        val found = store.findByClientMsgId(id)
        assertEquals(id, found?.clientMsgId)
        assertEquals(1, store.messages("9").size)
    }
}
