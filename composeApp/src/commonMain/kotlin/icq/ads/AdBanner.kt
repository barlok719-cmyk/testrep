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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Bottom ad slot. When ads are off, emits nothing (no reserved height).
 * When on, shows labeled "Реклама" region for a future platform banner.
 */
@Composable
fun AdBanner(
    manager: AdsManager,
    placement: AdPlacement = AdPlacement.MainBottom,
    modifier: Modifier = Modifier,
) {
    if (!manager.shouldShowBanner(placement)) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color(0xFF1A2332))
            .border(1.dp, Color(0xFF2A3A4A))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Реклама",
            color = Color(0xFF8BA3B8),
            fontSize = 11.sp,
        )
    }
}
