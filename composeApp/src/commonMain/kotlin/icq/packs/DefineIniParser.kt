package icq.packs

/**
 * Parser for classic smiley pack `_define.ini` (Jimm / QIP-style).
 *
 * One smiley per non-empty line; comma-separated text codes (aliases).
 * Image is implied by line index (0-based); files usually sequential
 * (`1.gif`, `2.png`, …) — see [candidateImageNames].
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
            codes.forEach { code ->
                codeToIndex.putIfAbsent(code, index)
            }
        }

        return SmileyPackDefinition(
            format = SmileyPackFormat.DefineIni,
            entries = entries,
            codeToIndex = codeToIndex,
        )
    }

    fun splitCodes(line: String): List<String> =
        line.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    fun candidateImageNames(index: Int): List<String> {
        val n = index + 1
        val zero = index
        return listOf(
            "$n.gif", "$n.png", "$n.jpg",
            "$zero.gif", "$zero.png",
            "smile$n.gif", "smile$n.png",
            "sm$n.gif",
            String.format("%03d.gif", n),
            String.format("%03d.png", n),
        )
    }
}

enum class SmileyPackFormat {
    DefineIni,
}

data class SmileyEntry(
    val index: Int,
    val codes: List<String>,
)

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
}
