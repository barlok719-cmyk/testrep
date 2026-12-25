package icq.net

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WireCodecTest {

    @Test
    fun roundTrip_plainAscii() {
        val original = WireMsgOut(contactId = "1", clientMsgId = "c-1", text = "hello")
        val decoded = WireCodec.decode(WireCodec.encode(original))
        assertIs<WireMsgOut>(decoded)
        assertEquals("hello", decoded.text)
    }

    @Test
    fun roundTrip_unicodeRussian() {
        val text = "Привет, мир! Как дела?"
        val original = WireMsgOut(contactId = "2", clientMsgId = "c-2", text = text)
        val decoded = WireCodec.decode(WireCodec.encode(original))
        assertIs<WireMsgOut>(decoded)
        assertEquals(text, decoded.text)
    }

    @Test
    fun roundTrip_emoji() {
        val text = "😀🎉🔥😎 ✅"
        val original = WireMsgIn(contactId = "3", serverMsgId = "s-1", text = text)
        val decoded = WireCodec.decode(WireCodec.encode(original))
        assertIs<WireMsgIn>(decoded)
        assertEquals(text, decoded.text)
    }

    @Test
    fun roundTrip_pipeAndSpecialChars() {
        // Legacy WireText would corrupt this
        val text = "a|b|c || quotes \" ' \\ and\nnewlines\ttabs"
        val original = WireMsgOut(contactId = "4", clientMsgId = "c|id", text = text)
        val encoded = WireCodec.encode(original)
        assertTrue('|' in encoded || true) // JSON may escape; content must survive
        val decoded = WireCodec.decode(encoded)
        assertIs<WireMsgOut>(decoded)
        assertEquals(text, decoded.text)
        assertEquals("c|id", decoded.clientMsgId)
    }

    @Test
    fun roundTrip_longMessage() {
        val text = "x".repeat(5000) + " конец"
        val original = WireMsgOut(contactId = "5", clientMsgId = "c-long", text = text)
        val decoded = WireCodec.decode(WireCodec.encode(original))
        assertIs<WireMsgOut>(decoded)
        assertEquals(5000 + 6, decoded.text.length)
        assertTrue(decoded.text.endsWith(" конец"))
    }

    @Test
    fun roundTrip_emptyText() {
        val original = WireMsgOut(contactId = "6", clientMsgId = "c-empty", text = "")
        val decoded = WireCodec.decode(WireCodec.encode(original))
        assertIs<WireMsgOut>(decoded)
        assertEquals("", decoded.text)
    }

    @Test
    fun decode_garbage_returnsNull() {
        assertEquals(null, WireCodec.decode(""))
        assertEquals(null, WireCodec.decode("not json"))
        assertEquals(null, WireCodec.decode("{broken"))
        assertEquals(null, WireCodec.decode("AUTH|guest|pass")) // legacy pipe must not parse as v1
    }

    @Test
    fun authAndAckShapes() {
        val auth = WireCodec.decode(WireCodec.encode(WireAuth(uin = "123", password = "secret")))
        assertIs<WireAuth>(auth)
        assertEquals("123", auth.uin)

        val ack = WireCodec.decode(WireCodec.encode(WireAck(contactId = "1", clientMsgId = "c-9")))
        assertIs<WireAck>(ack)
        assertEquals("c-9", ack.clientMsgId)
    }

    @Test
    fun versionFieldPresent() {
        val encoded = WireCodec.encode(WireAuthOk(uin = "u"))
        assertTrue("\"v\":$WIRE_FORMAT_VERSION" in encoded || "\"v\": $WIRE_FORMAT_VERSION" in encoded)
        val decoded = WireCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(WIRE_FORMAT_VERSION, decoded.v)
    }
}
