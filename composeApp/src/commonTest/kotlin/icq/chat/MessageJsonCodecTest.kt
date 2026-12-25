package icq.chat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MessageJsonCodecTest {

    @Test
    fun roundTrip() {
        val src = mapOf(
            "1" to listOf(
                ChatMessage(1, true, "hi :-)", "1"),
                ChatMessage(2, false, "line with quotes", "1"),
            ),
        )
        val json = MessageJsonCodec.encode(src)
        val back = MessageJsonCodec.decode(json)
        assertEquals(1, back.size)
        assertEquals(2, back["1"]!!.size)
        assertEquals("hi :-)", back["1"]!![0].text)
    }
}

class PersistentMessageStoreTest {

    private class MemPersistence : MessagePersistence {
        var raw: Map<String, List<ChatMessage>> = emptyMap()
        override fun load() = raw
        override fun save(threads: Map<String, List<ChatMessage>>) {
            raw = threads.mapValues { it.value.toList() }
        }
    }

    @Test
    fun survivesNewStoreInstance() {
        val disk = MemPersistence()
        val first = PersistentMessageStore(persistence = disk)
        first.sendOutgoing("c1", "hello")
        first.flushBlocking()
        assertTrue(disk.raw["c1"]!!.any { it.text == "hello" })

        val second = PersistentMessageStore(persistence = disk)
        assertEquals("hello", second.messages("c1").last().text)
    }
}
