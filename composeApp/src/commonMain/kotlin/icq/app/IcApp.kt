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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import icq.ads.AdBanner
import icq.ads.AdPlacement
import icq.ads.AdsLocator
import icq.contacts.Contact
import icq.contacts.RosterLocator
import icq.i18n.LocalStrings
import icq.i18n.Strings
import icq.log.LogLocator
import icq.log.info
import icq.account.AccountSession
import icq.net.NetworkSession
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import icq.platform.AppBackHandler
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.theme.BuiltinSkins
import icq.theme.LocalAppSkin
import icq.ui.ChatScreen
import icq.ui.ContactsScreen
import icq.ui.LogScreen
import icq.ui.PackPreviewScreen
import icq.ui.ProfileScreen
import icq.ui.Screen
import icq.ui.SettingsAccountScreen
import icq.ui.SettingsAppearanceScreen
import icq.ui.SettingsHubScreen
import icq.ui.SettingsSoundScreen
import icq.ui.SignInScreen
import icq.ui.SplashScreen

@Composable
fun IcApp() {
    var screen by remember { mutableStateOf(Screen.Splash) }
    var chatContact by remember { mutableStateOf<Contact?>(null) }
    val ads = remember { AdsLocator.manager }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        LogLocator.logger.info(
            where = "IcApp",
            message = "Приложение запущено",
            code = "APP_START",
        )
        ads.refreshIfNeeded()
    }

    AppBackHandler(enabled = screen != Screen.Splash && screen != Screen.SignIn) {
        when (screen) {
            Screen.Chat -> {
                chatContact = null
                screen = Screen.Contacts
            }
            Screen.Contacts -> screen = Screen.SignIn
            Screen.Profile,
            Screen.PackPreview,
            Screen.Log,
            Screen.SettingsHub -> screen = Screen.Contacts
            Screen.SettingsProfile,
            Screen.SettingsAppearance,
            Screen.SettingsSound,
            Screen.SettingsAccount -> screen = Screen.SettingsHub
            Screen.SignIn, Screen.Splash -> Unit
        }
    }

    val store = SettingsLocator.settings
    val live = when (store) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }
    val skin = BuiltinSkins.byId(live.skinId)
    val strings = Strings.forLocale(live.locale)

    LaunchedEffect(live.locale) {
        RosterLocator.repository.loadDemo(live.locale)
        NetworkSession.applyRoster(RosterLocator.repository.groups())
    }

    val scheme = darkColorScheme(
        primary = skin.accent,
        secondary = skin.header,
        background = skin.background,
        surface = skin.surface,
        onPrimary = skin.onBackground,
        onBackground = skin.onBackground,
        onSurface = skin.onBackground,
    )
    CompositionLocalProvider(
        LocalAppSkin provides skin,
        LocalStrings provides strings,
    ) {
        MaterialTheme(colorScheme = scheme) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                color = skin.background,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (screen) {
                            Screen.Splash -> SplashScreen(
                                onFinished = { screen = Screen.SignIn },
                            )
                            Screen.SignIn -> SignInScreen(
                                onContinue = { screen = Screen.Contacts },
                                onOpenAtlas = { screen = Screen.Profile },
                                onOpenPack = { screen = Screen.PackPreview },
                            )
                            Screen.Contacts -> ContactsScreen(
                                onOpenChat = { c ->
                                    chatContact = c
                                    screen = Screen.Chat
                                },
                                onOpenPack = { screen = Screen.PackPreview },
                                onOpenProfile = { screen = Screen.Profile },
                                onSignOut = { scope.launch { AccountSession.logout(); NetworkSession.signOut(); screen = Screen.SignIn } },
                                onOpenLog = { screen = Screen.Log },
                                onOpenSettings = { screen = Screen.SettingsHub },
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
                            Screen.Profile, Screen.SettingsProfile -> ProfileScreen(
                                onBack = {
                                    screen = if (screen == Screen.SettingsProfile) {
                                        Screen.SettingsHub
                                    } else {
                                        Screen.Contacts
                                    }
                                },
                            )
                            Screen.PackPreview -> PackPreviewScreen(
                                onBack = { screen = Screen.Contacts },
                            )
                            Screen.Log -> LogScreen(
                                onBack = { screen = Screen.Contacts },
                            )
                            Screen.SettingsHub -> SettingsHubScreen(
                                onBack = { screen = Screen.Contacts },
                                onProfile = { screen = Screen.SettingsProfile },
                                onAppearance = { screen = Screen.SettingsAppearance },
                                onSound = { screen = Screen.SettingsSound },
                                onAccount = { screen = Screen.SettingsAccount },
                            )
                            Screen.SettingsAppearance -> SettingsAppearanceScreen(
                                onBack = { screen = Screen.SettingsHub },
                                onOpenPack = { screen = Screen.PackPreview },
                            )
                            Screen.SettingsSound -> SettingsSoundScreen(
                                onBack = { screen = Screen.SettingsHub },
                            )
                            Screen.SettingsAccount -> SettingsAccountScreen(
                                onBack = { screen = Screen.SettingsHub },
                                onSignOut = { scope.launch { AccountSession.logout(); NetworkSession.signOut(); screen = Screen.SignIn } },
                            )
                        }
                    }
                    if (screen != Screen.Splash) {
                        AdBanner(manager = ads, placement = AdPlacement.MainBottom)
                    }
                }
            }
        }
    }
}
