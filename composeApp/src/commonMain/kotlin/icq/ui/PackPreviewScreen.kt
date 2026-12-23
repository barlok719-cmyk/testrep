package icq.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.packs.PackAnimatedSmile
import icq.packs.PackIcqAnimated
import icq.theme.appSkin

@Composable
fun PackPreviewScreen(onBack: () -> Unit) {
    val skin = appSkin

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(0.dp),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text("←", color = skin.accent, fontSize = 18.sp)
            }
            Text(
                PackIcqAnimated.NAME,
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }

        Text(
            "${PackIcqAnimated.COUNT} GIF · анимация как в чате",
            fontSize = 12.sp,
            color = skin.muted,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 56.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
        ) {
            items(PackIcqAnimated.entries, key = { it.index }) { entry ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .border(1.dp, skin.muted.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                            .padding(4.dp),
                    ) {
                        PackAnimatedSmile(index = entry.index, size = 44.dp)
                    }
                    Text(
                        text = entry.codes.firstOrNull().orEmpty(),
                        fontSize = 8.sp,
                        color = skin.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
