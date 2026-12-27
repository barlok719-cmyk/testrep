package icq.brand

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import icq.classic.remake.R

@Composable
actual fun SettingsGearIcon(modifier: Modifier, size: Dp) {
    Image(
        painter = painterResource(R.drawable.ic_settings),
        contentDescription = "Settings",
        modifier = modifier.size(size),
        contentScale = ContentScale.Fit,
    )
}
