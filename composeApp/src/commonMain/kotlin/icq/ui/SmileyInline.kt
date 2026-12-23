package icq.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.packs.PackAnimatedSmile
import icq.packs.PackIcqAnimated

/** Tokens stored in status/chat text: [s:12] means smile index 12. */
object SmileyTokens {
    fun forIndex(index: Int): String = "[s:$index]"

    private val tokenRe = Regex("\\[s:(\\d+)\\]")

    data class Part(val text: String? = null, val smileIndex: Int? = null)

    fun parse(raw: String): List<Part> {
        if (raw.isEmpty()) return emptyList()
        val out = mutableListOf<Part>()
        var last = 0
        for (m in tokenRe.findAll(raw)) {
            if (m.range.first > last) {
                out += Part(text = raw.substring(last, m.range.first))
            }
            val idx = m.groupValues[1].toIntOrNull()
            if (idx != null && idx in 0 until PackIcqAnimated.COUNT) {
                out += Part(smileIndex = idx)
            } else {
                out += Part(text = m.value)
            }
            last = m.range.last + 1
        }
        if (last < raw.length) out += Part(text = raw.substring(last))

        // Also expand classic codes if no [s:N] was used
        if (out.none { it.smileIndex != null }) {
            return expandClassicCodes(raw)
        }
        return out
    }

    private fun expandClassicCodes(raw: String): List<Part> {
        val byCode = PackIcqAnimated.entries
            .flatMap { e -> e.codes.map { it to e.index } }
            .sortedByDescending { it.first.length }
        if (byCode.isEmpty()) return listOf(Part(text = raw))
        val out = mutableListOf<Part>()
        var i = 0
        while (i < raw.length) {
            var matched = false
            for ((code, idx) in byCode) {
                if (raw.startsWith(code, i)) {
                    out += Part(smileIndex = idx)
                    i += code.length
                    matched = true
                    break
                }
            }
            if (!matched) {
                val start = i
                i++
                while (i < raw.length && byCode.none { raw.startsWith(it.first, i) }) i++
                out += Part(text = raw.substring(start, i))
            }
        }
        return out
    }
}

@Composable
fun SmileyInlineText(
    text: String,
    color: Color,
    fontSize: TextUnit = 13.sp,
    smileSize: Dp = 18.dp,
    fontWeight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier,
) {
    val parts = remember(text) { SmileyTokens.parse(text) }
    if (parts.isEmpty()) {
        Text("", color = color, fontSize = fontSize, modifier = modifier)
        return
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        parts.forEach { p ->
            when {
                p.smileIndex != null -> {
                    PackAnimatedSmile(
                        index = p.smileIndex,
                        size = smileSize,
                        modifier = Modifier.padding(horizontal = 1.dp),
                    )
                }
                !p.text.isNullOrEmpty() -> {
                    Text(
                        text = p.text,
                        color = color,
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                    )
                }
            }
        }
    }
}
