package icq.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import icq.resources.Res
import icq.resources.emoticons
import icq.resources.icons16
import icq.resources.statuses
import org.jetbrains.compose.resources.imageResource

/**
 * Theme atlases. If a drawable is missing at runtime, UI falls back to placeholders
 * instead of crashing the process.
 */
object AtlasBitmaps {
    @Composable
    fun emoticonsOrNull(): ImageBitmap? = runCatching {
        imageResource(Res.drawable.emoticons)
    }.getOrNull()

    @Composable
    fun statusesOrNull(): ImageBitmap? = runCatching {
        imageResource(Res.drawable.statuses)
    }.getOrNull()

    @Composable
    fun icons16OrNull(): ImageBitmap? = runCatching {
        imageResource(Res.drawable.icons16)
    }.getOrNull()
}

@Composable
fun rememberEmoticonAtlas(): ImageBitmap? = AtlasBitmaps.emoticonsOrNull()

@Composable
fun rememberStatusAtlas(): ImageBitmap? = AtlasBitmaps.statusesOrNull()

@Composable
fun rememberIcons16Atlas(): ImageBitmap? = AtlasBitmaps.icons16OrNull()

@Composable
fun EmoticonSprite(
    index: Int,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val bitmap = rememberEmoticonAtlas()
    if (bitmap != null) {
        val frame = remember(index) {
            runCatching { IcAtlas.emoticon(index) }.getOrNull()
        }
        if (frame != null) {
            AtlasSprite(atlas = bitmap, frame = frame, modifier = modifier, size = size)
            return
        }
    }
    // Placeholder so missing atlas never kills the process.
    Canvas(modifier = modifier.size(size)) {
        drawCircle(Color(0xFF7EB5E6), radius = this.size.minDimension / 2.4f)
    }
}
