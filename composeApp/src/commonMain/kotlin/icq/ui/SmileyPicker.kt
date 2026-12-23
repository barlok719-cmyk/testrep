package icq.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.packs.PackAnimatedSmile
import icq.packs.PackIcqAnimated
import icq.theme.appSkin

/**
 * Chat smiley picker: animated GIFs (same as message bubbles), lazy grid
 * so only visible cells load.
 */
@Composable
fun SmileyPicker(
    onPick: (code: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val skin = appSkin
    val entries = PackIcqAnimated.entries

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(8.dp),
    ) {
        Text(
            "Smiles for ICQ · ${PackIcqAnimated.COUNT} · GIF",
            color = skin.muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            items(
                items = entries,
                key = { it.index },
            ) { entry ->
                val code = entry.codes.firstOrNull() ?: return@items
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .border(1.dp, skin.muted.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .clickable { onPick(code) }
                        .padding(4.dp),
                ) {
                    PackAnimatedSmile(
                        index = entry.index,
                        size = 36.dp,
                    )
                }
            }
        }
    }
}
