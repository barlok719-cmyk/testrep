package icq.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import icq.ads.AdBanner
import icq.ads.AdPlacement
import icq.ads.AdsLocator
import icq.ui.AtlasGalleryScreen
import icq.ui.PackPreviewScreen
import icq.ui.Screen
import icq.ui.SignInScreen

private val IcColorScheme = darkColorScheme(
    primary = Color(0xFF7EB5E6),
    secondary = Color(0xFF4A90C8),
    background = Color(0xFF1A1A2E),
    surface = Color(0xFF16213E),
    onPrimary = Color.White,
    onBackground = Color(0xFFE8E8E8),
    onSurface = Color(0xFFE8E8E8),
)

@Composable
fun IcApp() {
    var screen by remember { mutableStateOf(Screen.SignIn) }
    val ads = remember { AdsLocator.manager }

    LaunchedEffect(Unit) {
        ads.refreshIfNeeded()
    }

    MaterialTheme(colorScheme = IcColorScheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(Modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (screen) {
                        Screen.SignIn -> SignInScreen(
                            onContinue = { screen = Screen.PackPreview },
                            onOpenAtlas = { screen = Screen.AtlasGallery },
                            onOpenPack = { screen = Screen.PackPreview },
                        )
                        Screen.AtlasGallery -> AtlasGalleryScreen(
                            onBack = { screen = Screen.SignIn },
                        )
                        Screen.PackPreview -> PackPreviewScreen(
                            onBack = { screen = Screen.SignIn },
                        )
                    }
                }
                AdBanner(manager = ads, placement = AdPlacement.MainBottom)
            }
        }
    }
}
