package icq.packs

/**
 * Parser for `_define.ini` smiley packs.
 *
 * Confirmed with `Smiles for ICQ.zip` / Animated/:
 * - 210 ini lines ↔ 210 files `aa.gif` … `ib.gif`
 * - index 0 → aa.gif (base-26 letter pair)
 */
object DefineIniParser {

    fun parse(text: String): SmileyPackDefinition {
        val entries = mutableListOf<SmileyEntry>()
        val codeToIndex = linkedMapOf<String, Int>()

        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith(";") || line.startsWith("#")) return@forEach

            val codes = splitCodes(line)
            if (codes.isEmpty()) return@forEach

            val index = entries.size
            entries += SmileyEntry(index = index, codes = codes)
            codes.forEach { code -> codeToIndex.putIfAbsent(code, index) }
        }

        return SmileyPackDefinition(
            format = SmileyPackFormat.DefineIni,
            entries = entries,
            codeToIndex = codeToIndex,
        )
    }

    fun splitCodes(line: String): List<String> =
        line.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    /** index 0 → "aa.gif", 1 → "ab.gif", … */
    fun letterPairFileName(index: Int, extension: String = "gif"): String {
        require(index >= 0) { "index >= 0" }
        val hi = index / 26
        val lo = index % 26
        require(hi < 26) { "index too large for 2-letter scheme: $index" }
        return "${'a' + hi}${'a' + lo}.$extension"
    }

    fun candidateImageNames(index: Int): List<String> {
        val n = index + 1
        return listOf(
            letterPairFileName(index, "gif"),
            letterPairFileName(index, "png"),
            "$n.gif", "$n.png",
            "$index.gif", "$index.png",
            String.format("%03d.gif", n),
        )
    }
}

enum class SmileyPackFormat { DefineIni }

data class SmileyEntry(val index: Int, val codes: List<String>)

data class SmileyPackDefinition(
    val format: SmileyPackFormat,
    val entries: List<SmileyEntry>,
    val codeToIndex: Map<String, Int>,
) {
    val size: Int get() = entries.size
    fun indexOf(code: String): Int? = codeToIndex[code]
    val codesLongestFirst: List<String> by lazy {
        codeToIndex.keys.sortedByDescending { it.length }
    }
    fun imageNameForIndex(index: Int): String =
        DefineIniParser.letterPairFileName(index)
}
