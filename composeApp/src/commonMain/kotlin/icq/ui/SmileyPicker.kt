package icq.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.packs.PackIcqAnimated
import icq.packs.PackSmileySprite
import icq.resources.Res
import icq.resources.pack_icq_animated_preview
import org.jetbrains.compose.resources.imageResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmileyPicker(
    onPick: (code: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val atlas = imageResource(Res.drawable.pack_icq_animated_preview)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 200.dp)
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
    ) {
        Text(
            "Smiles for ICQ · ${PackIcqAnimated.COUNT}",
            color = Color(0xFF8BA3B8),
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PackIcqAnimated.entries.forEach { entry ->
                val code = entry.codes.firstOrNull() ?: return@forEach
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onPick(code) }
                        .padding(2.dp),
                ) {
                    PackSmileySprite(
                        atlas = atlas,
                        entry = entry,
                        size = 28.dp,
                        modifier = Modifier.border(1.dp, Color(0x33445566)),
                    )
                }
            }
        }
    }
}
