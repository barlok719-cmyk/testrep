package icq.chat

import icq.packs.PackIcqAnimated

/** Splits message text into plain runs and smiley codes (longest match first). */
object SmileyTextParser {

    private val codeToIndex: Map<String, Int> by lazy {
        buildMap {
            PackIcqAnimated.entries.forEach { e ->
                e.codes.forEach { code -> putIfAbsent(code, e.index) }
            }
        }
    }

    private val codesLongestFirst: List<String> by lazy {
        codeToIndex.keys.sortedByDescending { it.length }
    }

    fun parse(text: String): List<MsgPart> {
        if (text.isEmpty()) return emptyList()
        val out = mutableListOf<MsgPart>()
        var i = 0
        val n = text.length
        val buf = StringBuilder()
        while (i < n) {
            var matched: String? = null
            for (code in codesLongestFirst) {
                if (i + code.length <= n && text.regionMatches(i, code, 0, code.length)) {
                    matched = code
                    break
                }
            }
            if (matched != null) {
                if (buf.isNotEmpty()) {
                    out += MsgPart.Text(buf.toString())
                    buf.clear()
                }
                val idx = codeToIndex[matched] ?: 0
                out += MsgPart.Smile(idx, matched)
                i += matched.length
            } else {
                buf.append(text[i])
                i++
            }
        }
        if (buf.isNotEmpty()) out += MsgPart.Text(buf.toString())
        return out
    }
}
