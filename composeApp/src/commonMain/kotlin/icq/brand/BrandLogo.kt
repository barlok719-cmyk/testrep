package icq.brand

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** App logo mark (splash / sign-in). Platform provides the bitmap source. */
@Composable
expect fun BrandLogoImage(modifier: Modifier = Modifier)
