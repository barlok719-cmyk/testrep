package icq.ui

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.chat.MsgPart
import icq.chat.SmileyTextParser
import icq.packs.PackAnimatedSmile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessageContent(
    text: String,
    textColor: Color = Color.White,
) {
    val parts = remember(text) { SmileyTextParser.parse(text) }

    FlowRow(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        parts.forEach { part ->
            when (part) {
                is MsgPart.Text -> Text(
                    text = part.value,
                    color = textColor,
                    fontSize = 14.sp,
                )
                is MsgPart.Smile -> {
                    PackAnimatedSmile(
                        index = part.index,
                        size = 28.dp,
                        modifier = Modifier.padding(horizontal = 1.dp),
                    )
                }
            }
        }
    }
}
