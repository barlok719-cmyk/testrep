package icq.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import icq.classic.remake.R

@Composable
actual fun StatusSprite(
    status: IcStatus,
    modifier: Modifier,
    size: Dp,
) {
    val resId = when (status) {
        IcStatus.Available -> R.drawable.ic_status_available
        IcStatus.FreeForChat -> R.drawable.ic_status_free_for_chat
        IcStatus.Away -> R.drawable.ic_status_away
        IcStatus.Na -> R.drawable.ic_status_na
        IcStatus.Busy, IcStatus.Occupied -> R.drawable.ic_status_busy
        IcStatus.Dnd -> R.drawable.ic_status_dnd
        IcStatus.Invisible -> R.drawable.ic_status_invisible
        IcStatus.Offline -> R.drawable.ic_status_offline
        IcStatus.Lunch -> R.drawable.ic_status_lunch
        IcStatus.Angry -> R.drawable.ic_status_angry
        IcStatus.Depression -> R.drawable.ic_status_unknown
        IcStatus.AtHome -> R.drawable.ic_status_coffee
        IcStatus.AtWork -> R.drawable.ic_status_busy
        IcStatus.Sick -> R.drawable.ic_status_sleeping
        IcStatus.Meeting -> R.drawable.ic_status_busy
    }
    Image(
        painter = painterResource(resId),
        contentDescription = status.name,
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit,
    )
}
