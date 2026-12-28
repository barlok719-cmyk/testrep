package icq.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Status glyph — bitmaps on Android, Canvas fallback elsewhere. */
@Composable
expect fun StatusSprite(
    status: IcStatus,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
)
