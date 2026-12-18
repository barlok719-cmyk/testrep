package icq.chat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MessageStoreTest {

    @Test
    fun sendAndReadBack() {
        val store = InMemoryMessageStore()
        val sent = store.sendOutgoing("1", "hello :-)")
        assertTrue(sent != null)
        assertEquals("hello :-)", sent!!.text)
        assertEquals(false, sent.incoming)
        assertEquals(1, store.messages("1").size)
    }

    @Test
    fun emptyTextNotStored() {
        val store = InMemoryMessageStore()
        assertNull(store.sendOutgoing("1", "   "))
        assertEquals(0, store.messages("1").size)
    }

    @Test
    fun historySurvivesSeparateReads() {
        val store = InMemoryMessageStore()
        store.sendOutgoing("alice", "one")
        store.sendOutgoing("alice", "two")
        store.sendOutgoing("bob", "only bob")
        assertEquals(2, store.messages("alice").size)
        assertEquals(1, store.messages("bob").size)
    }

    @Test
    fun seedOnlyWhenEmpty() {
        val store = InMemoryMessageStore()
        store.ensureSeed(
            "1",
            listOf(ChatMessage(1, true, "seed", "1")),
        )
        store.ensureSeed(
            "1",
            listOf(ChatMessage(99, true, "ignored", "1")),
        )
        assertEquals(1, store.messages("1").size)
        assertEquals("seed", store.messages("1").first().text)
    }
}
