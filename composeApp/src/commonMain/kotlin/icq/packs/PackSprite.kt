package icq.packs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun PackSmileySprite(
    atlas: ImageBitmap,
    entry: PackIcqAnimated.Entry,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    val cell = PackIcqAnimated.ATLAS_CELL
    Canvas(modifier = modifier.size(size)) {
        val dst = this.size.width.roundToInt().coerceAtLeast(1)
        drawImage(
            image = atlas,
            srcOffset = IntOffset(entry.atlasX, entry.atlasY),
            srcSize = IntSize(cell, cell),
            dstSize = IntSize(dst, dst),
            filterQuality = FilterQuality.None,
        )
    }
}
