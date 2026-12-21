package icq.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import icq.resources.Res
import icq.resources.status_available
import icq.resources.status_away
import icq.resources.status_busy
import icq.resources.status_na
import icq.resources.status_offline
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Neon ZombiQ status icons for core presence; classic atlas for the rest. */
@Composable
fun StatusSprite(
    status: IcStatus,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    val modern: DrawableResource? = when (status) {
        IcStatus.Available -> Res.drawable.status_available
        IcStatus.Away -> Res.drawable.status_away
        IcStatus.Busy -> Res.drawable.status_busy
        IcStatus.Na -> Res.drawable.status_na
        IcStatus.Offline -> Res.drawable.status_offline
        else -> null
    }
    if (modern != null) {
        Image(
            painter = painterResource(modern),
            contentDescription = status.name,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size),
        )
    } else {
        val bitmap = rememberStatusAtlas()
        AtlasSprite(atlas = bitmap, frame = status.frame, modifier = modifier, size = size)
    }
}
