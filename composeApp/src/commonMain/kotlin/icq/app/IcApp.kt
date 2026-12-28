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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import icq.account.AccountSession
import icq.ads.AdBanner
import icq.ads.AdPlacement
import icq.ads.AdsLocator
import icq.contacts.Contact
import icq.contacts.RosterLocator
import icq.i18n.LocalStrings
import icq.i18n.Strings
import icq.log.LogLocator
import icq.log.info
import icq.net.NetworkSession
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
import icq.ui.RegisterScreen
import icq.ui.SignInScreen
import icq.ui.SplashScreen
import kotlinx.coroutines.launch

@Composable
fun IcApp() {
    var screen by remember { mutableStateOf(Screen.Splash) }
    var backStack by remember { mutableStateOf(listOf<Screen>()) }
    var chatContact by remember { mutableStateOf<Contact?>(null) }
    val ads = remember { AdsLocator.manager }
    val scope = rememberCoroutineScope()

    fun navigate(to: Screen, clearStack: Boolean = false) {
        if (clearStack) {
            backStack = emptyList()
            screen = to
            return
        }
        if (screen == to) return
        // Do not push Splash onto the stack
        if (screen != Screen.Splash) {
            backStack = backStack + screen
        }
        screen = to
    }

    fun goBack() {
        if (backStack.isNotEmpty()) {
            val prev = backStack.last()
            backStack = backStack.dropLast(1)
            if (screen == Screen.Chat) {
                chatContact = null
            }
            screen = prev
            return
        }
        // Fallback roots only
        when (screen) {
            Screen.Chat -> {
                chatContact = null
                screen = Screen.Contacts
            }
            Screen.Contacts -> {
                // Leave network as-is; user can sign in again
                screen = Screen.SignIn
            }
            else -> Unit
        }
    }

    LaunchedEffect(Unit) {
        LogLocator.logger.info(
            where = "IcApp",
            message = "Приложение запущено",
            code = "APP_START",
        )
        ads.refreshIfNeeded()
    }

    // System back: one level up, not always Contacts
    AppBackHandler(enabled = screen != Screen.Splash && screen != Screen.SignIn && screen != Screen.Register) {
        goBack()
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
                    // Narrow Yandex banner strip under safe area — only if remote ads enabled
                    if (screen != Screen.Splash) {
                        AdBanner(manager = ads, placement = AdPlacement.MainTop)
                    }
                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        when (screen) {
                            Screen.Splash -> SplashScreen(
                                onGoContacts = { navigate(Screen.Contacts, clearStack = true) },
                                onGoSignIn = { navigate(Screen.SignIn, clearStack = true) },
                            )
                            Screen.SignIn -> SignInScreen(
                                onContinue = {
                                    navigate(Screen.Contacts, clearStack = true)
                                },
                                onOpenRegister = { navigate(Screen.Register) },
                                onOpenAtlas = { navigate(Screen.Profile) },
                                onOpenPack = { navigate(Screen.SettingsAppearance) },
                            )
                            Screen.Register -> RegisterScreen(
                                onRegistered = {
                                    navigate(Screen.Contacts, clearStack = true)
                                },
                                onBackToLogin = { navigate(Screen.SignIn, clearStack = true) },
                            )
                            Screen.Contacts -> ContactsScreen(
                                onOpenChat = { c ->
                                    chatContact = c
                                    navigate(Screen.Chat)
                                },
                                onOpenPack = { navigate(Screen.SettingsAppearance) },
                                onOpenSettings = { navigate(Screen.SettingsHub) },
                                onOpenProfile = { navigate(Screen.Profile) },
                                onOpenLog = { navigate(Screen.Log) },
                                onSignOut = {
                                    scope.launch {
                                        AccountSession.logout()
                                        NetworkSession.signOut()
                                        navigate(Screen.SignIn, clearStack = true)
                                    }
                                },
                            )
                            Screen.Chat -> {
                                val c = chatContact
                                if (c == null) {
                                    navigate(Screen.Contacts, clearStack = true)
                                } else {
                                    ChatScreen(
                                        contact = c,
                                        onBack = { goBack() },
                                    )
                                }
                            }
                            Screen.Profile, Screen.SettingsProfile -> ProfileScreen(
                                onBack = { goBack() },
                            )
                            Screen.PackPreview -> PackPreviewScreen(
                                onBack = { goBack() },
                            )
                            Screen.Log -> LogScreen(
                                onBack = { goBack() },
                            )
                            Screen.SettingsHub -> SettingsHubScreen(
                                onBack = { goBack() },
                                onProfile = { navigate(Screen.SettingsProfile) },
                                onAppearance = { navigate(Screen.SettingsAppearance) },
                                onSound = { navigate(Screen.SettingsSound) },
                                onAccount = { navigate(Screen.SettingsAccount) },
                            )
                            Screen.SettingsAppearance -> SettingsAppearanceScreen(
                                onBack = { goBack() },
                                onOpenPack = { navigate(Screen.PackPreview) },
                            )
                            Screen.SettingsSound -> SettingsSoundScreen(
                                onBack = { goBack() },
                            )
                            Screen.SettingsAccount -> SettingsAccountScreen(
                                onBack = { goBack() },
                                onSignOut = {
                                    scope.launch {
                                        AccountSession.logout()
                                        NetworkSession.signOut()
                                        navigate(Screen.SignIn, clearStack = true)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
