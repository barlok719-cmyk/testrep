package icq.packs

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefineIniParserTest {
    @Test
    fun parsesAliasesAndCount() {
        val sample = """
            O:-),O=)
            :-),:),=)
            :-(,:(,;(
            *ROFL*,*LOL*
        """.trimIndent()
        val def = DefineIniParser.parse(sample)
        assertEquals(4, def.size)
        assertEquals(0, def.indexOf("O:-)"))
        assertEquals(1, def.indexOf(":)"))
        assertEquals(3, def.indexOf("*LOL*"))
        assertTrue(def.codesLongestFirst.first().length >= def.codesLongestFirst.last().length)
    }

    @Test
    fun splitsSpaceAfterComma() {
        assertEquals(
            listOf("*DASH*", "*WALL*"),
            DefineIniParser.splitCodes("*DASH*, *WALL*"),
        )
    }
}
