package icq.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
import icq.contacts.Contact
import icq.log.LogLocator
import icq.log.info
import icq.platform.AppBackHandler
import icq.ui.AtlasGalleryScreen
import icq.ui.ChatScreen
import icq.ui.ContactsScreen
import icq.ui.LogScreen
import icq.ui.PackPreviewScreen
import icq.ui.Screen
import icq.ui.SettingsScreen
import icq.ui.SignInScreen

private val AppBg = Color(0xFF0D1B2A)

private val IcColorScheme = darkColorScheme(
    primary = Color(0xFF7EB5E6),
    secondary = Color(0xFF4A90C8),
    background = AppBg,
    surface = Color(0xFF16213E),
    onPrimary = Color.White,
    onBackground = Color(0xFFE8E8E8),
    onSurface = Color(0xFFE8E8E8),
)

@Composable
fun IcApp() {
    var screen by remember { mutableStateOf(Screen.SignIn) }
    var chatContact by remember { mutableStateOf<Contact?>(null) }
    val ads = remember { AdsLocator.manager }

    LaunchedEffect(Unit) {
        LogLocator.logger.info(
            where = "IcApp",
            message = "Приложение запущено",
            code = "APP_START",
        )
        ads.refreshIfNeeded()
    }

    AppBackHandler(enabled = screen != Screen.SignIn) {
        when (screen) {
            Screen.Chat -> {
                chatContact = null
                screen = Screen.Contacts
            }
            Screen.Contacts -> screen = Screen.SignIn
            Screen.AtlasGallery,
            Screen.PackPreview,
            Screen.Log,
            Screen.Settings -> screen = Screen.Contacts
            Screen.SignIn -> Unit
        }
    }

    MaterialTheme(colorScheme = IcColorScheme) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            color = AppBg,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (screen) {
                        Screen.SignIn -> SignInScreen(
                            onContinue = { screen = Screen.Contacts },
                            onOpenAtlas = { screen = Screen.AtlasGallery },
                            onOpenPack = { screen = Screen.PackPreview },
                        )
                        Screen.Contacts -> ContactsScreen(
                            onOpenChat = { c ->
                                chatContact = c
                                screen = Screen.Chat
                            },
                            onOpenPack = { screen = Screen.PackPreview },
                            onOpenAtlas = { screen = Screen.AtlasGallery },
                            onSignOut = { screen = Screen.SignIn },
                            onOpenLog = { screen = Screen.Log },
                            onOpenSettings = { screen = Screen.Settings },
                        )
                        Screen.Chat -> {
                            val c = chatContact
                            if (c == null) {
                                screen = Screen.Contacts
                            } else {
                                ChatScreen(
                                    contact = c,
                                    onBack = { screen = Screen.Contacts },
                                )
                            }
                        }
                        Screen.AtlasGallery -> AtlasGalleryScreen(
                            onBack = { screen = Screen.Contacts },
                        )
                        Screen.PackPreview -> PackPreviewScreen(
                            onBack = { screen = Screen.Contacts },
                        )
                        Screen.Log -> LogScreen(
                            onBack = { screen = Screen.Contacts },
                        )
                        Screen.Settings -> SettingsScreen(
                            onBack = { screen = Screen.Contacts },
                        )
                    }
                }
                AdBanner(manager = ads, placement = AdPlacement.MainBottom)
            }
        }
    }
}
