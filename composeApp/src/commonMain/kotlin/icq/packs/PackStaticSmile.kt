package icq.packs

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import icq.resources.Res
import icq.resources.pack_icq_animated_preview
import org.jetbrains.compose.resources.imageResource

@Composable
fun PackStaticSmile(
    index: Int,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    val atlas = imageResource(Res.drawable.pack_icq_animated_preview)
    val safe = index.coerceIn(0, (PackIcqAnimated.COUNT - 1).coerceAtLeast(0))
    val entry = PackIcqAnimated.entry(safe)
    PackSmileySprite(atlas = atlas, entry = entry, size = size, modifier = modifier)
}
