package icq.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
actual fun StatusSprite(
    status: IcStatus,
    modifier: Modifier,
    size: Dp,
) {
    StatusSpriteFallback(status = status, modifier = modifier, size = size)
}
