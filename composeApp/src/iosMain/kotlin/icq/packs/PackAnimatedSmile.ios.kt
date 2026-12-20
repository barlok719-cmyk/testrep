package icq.packs

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
actual fun PackAnimatedSmile(
    index: Int,
    modifier: Modifier,
    size: Dp,
) {
    PackStaticSmile(index = index, modifier = modifier, size = size)
}
