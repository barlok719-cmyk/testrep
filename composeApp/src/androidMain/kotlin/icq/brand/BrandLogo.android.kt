package icq.brand

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import icq.classic.remake.R

@Composable
actual fun BrandLogoImage(
    modifier: Modifier,
    variant: LogoVariant,
) {
    val resId = when (variant) {
        LogoVariant.Normal -> R.drawable.logo_normal
        LogoVariant.Snow -> R.drawable.logo_snow
        LogoVariant.Christmas -> R.drawable.logo_christmas
    }
    Image(
        painter = painterResource(resId),
        contentDescription = "ZombiQ",
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
