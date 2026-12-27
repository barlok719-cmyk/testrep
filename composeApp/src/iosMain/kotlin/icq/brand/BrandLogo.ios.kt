package icq.brand

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import icq.resources.Res
import org.jetbrains.compose.resources.painterResource

@Composable
actual fun BrandLogoImage(modifier: Modifier) {
    Image(
        painter = painterResource(Res.drawable.zombiq_logo),
        contentDescription = "ZombiQ",
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
