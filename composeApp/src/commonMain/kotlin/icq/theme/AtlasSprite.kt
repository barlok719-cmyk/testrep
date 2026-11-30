package icq.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Draws a single frame cropped from an atlas [ImageBitmap].
 * Nearest-neighbor filtering keeps 16×16 icons sharp when scaled up.
 */
@Composable
fun AtlasSprite(
    atlas: ImageBitmap,
    frame: AtlasFrame,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    filterQuality: FilterQuality = FilterQuality.None,
) {
    Canvas(modifier = modifier.size(size)) {
        drawAtlasFrame(atlas, frame, filterQuality)
    }
}

fun DrawScope.drawAtlasFrame(
    atlas: ImageBitmap,
    frame: AtlasFrame,
    filterQuality: FilterQuality = FilterQuality.None,
) {
    val dstW = size.width.roundToInt().coerceAtLeast(1)
    val dstH = size.height.roundToInt().coerceAtLeast(1)
    drawImage(
        image = atlas,
        srcOffset = IntOffset(frame.x, frame.y),
        srcSize = IntSize(frame.w, frame.h),
        dstSize = IntSize(dstW, dstH),
        filterQuality = filterQuality,
    )
}

@Composable
fun AtlasSprite(
    atlasBitmap: ImageBitmap,
    spriteAtlas: SpriteAtlas,
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val frame = spriteAtlas[name] ?: return
    AtlasSprite(atlas = atlasBitmap, frame = frame, modifier = modifier, size = size)
}
