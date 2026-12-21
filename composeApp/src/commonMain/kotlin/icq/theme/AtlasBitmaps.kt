package icq.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import icq.resources.Res
import icq.resources.emoticons
import icq.resources.icons16
import icq.resources.statuses
import org.jetbrains.compose.resources.imageResource

/**
 * Loads theme atlases from composeResources/drawable.
 * StatusSprite lives in StatusSprite.kt (neon icons + atlas fallback).
 */
object AtlasBitmaps {
    @Composable
    fun emoticons(): ImageBitmap = imageResource(Res.drawable.emoticons)

    @Composable
    fun statuses(): ImageBitmap = imageResource(Res.drawable.statuses)

    @Composable
    fun icons16(): ImageBitmap = imageResource(Res.drawable.icons16)
}

@Composable
fun rememberEmoticonAtlas(): ImageBitmap = AtlasBitmaps.emoticons()

@Composable
fun rememberStatusAtlas(): ImageBitmap = AtlasBitmaps.statuses()

@Composable
fun rememberIcons16Atlas(): ImageBitmap = AtlasBitmaps.icons16()

@Composable
fun EmoticonSprite(
    index: Int,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val bitmap = rememberEmoticonAtlas()
    val frame = remember(index) { IcAtlas.emoticon(index) }
    AtlasSprite(atlas = bitmap, frame = frame, modifier = modifier, size = size)
}
