package icq.brand

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import icq.theme.appSkin

@Composable
actual fun SettingsGearIcon(modifier: Modifier, size: Dp) {
    Text("⚙", color = appSkin.accent, fontSize = 18.sp, modifier = modifier)
}
