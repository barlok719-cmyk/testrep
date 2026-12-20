package icq.packs

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Animated GIF on Android; static atlas elsewhere. */
@Composable
expect fun PackAnimatedSmile(
    index: Int,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
)
