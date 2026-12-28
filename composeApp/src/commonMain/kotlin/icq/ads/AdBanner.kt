package icq.ads

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Top ad slot (under app chrome).
 * When ads are off → no composable, no reserved height.
 * When on → fixed reserved height so content never jumps under the banner.
 * Height is the minimum practical sticky banner strip (Yandex sticky ≈ 50 dp).
 */
@Composable
fun AdBanner(
    manager: AdsManager,
    placement: AdPlacement = AdPlacement.MainTop,
    modifier: Modifier = Modifier,
    reservedHeight: Dp = BANNER_HEIGHT,
) {
    if (!manager.shouldShowBanner(placement)) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(reservedHeight)
            .background(Color(0xFF121820))
            .border(width = 0.5.dp, color = Color(0xFF2A3A4A))
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Placeholder until Yandex BannerAdView is wired in androidMain
        Text(
            text = "Реклама",
            color = Color(0xFF6B7C8F),
            fontSize = 10.sp,
        )
    }
}

/** Minimum reserved strip for sticky banner (Yandex / common networks). */
val BANNER_HEIGHT: Dp = 50.dp
