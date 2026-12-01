package icq.chat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SmileyTextParserTest {
    @Test
    fun parsesSmileAndText() {
        val parts = SmileyTextParser.parse("hi :-) there")
        assertTrue(parts.any { it is MsgPart.Smile })
        assertTrue(parts.any { it is MsgPart.Text })
        assertEquals(":-)", parts.filterIsInstance<MsgPart.Smile>().first().code)
    }

    @Test
    fun longestMatchPreferred() {
        val parts = SmileyTextParser.parse(":-)")
        assertEquals(1, parts.size)
        assertTrue(parts[0] is MsgPart.Smile)
    }
}
