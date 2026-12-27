package icq.brand

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

@Composable
actual fun BrandLogoImage(
    modifier: Modifier,
    variant: LogoVariant,
) {
    // iOS: soft green mark until asset pipeline includes seasonal logos
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color(0xFF39FF14), radius = r * 0.72f, center = c)
        drawCircle(Color(0xFF0A0A12), radius = r * 0.28f, center = c)
    }
}
