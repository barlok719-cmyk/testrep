package icq

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import icq.app.IcApp
import icq.chat.AndroidFileMessagePersistence
import icq.chat.ChatLocator
import icq.chat.InMemoryMessageStore
import icq.chat.PersistentMessageStore
import icq.log.LogLocator
import icq.log.info
import icq.notify.AndroidMessageNotifier
import icq.notify.AppForeground
import icq.notify.MessageNotifierLocator
import icq.settings.AndroidFileSettingsPersistence
import icq.settings.AndroidSoundPersistence
import icq.settings.AndroidSoundPlayer
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.settings.SoundLocator
import icq.account.AccountSession
import icq.account.AndroidSessionStore

class MainActivity : ComponentActivity() {

    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* user choice */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            )
        } catch (t: Throwable) {
            Log.e("ZombiQ", "enableEdgeToEdge failed", t)
        }
        super.onCreate(savedInstanceState)
        try {
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        } catch (t: Throwable) {
            Log.e("ZombiQ", "insets failed", t)
        }

        try {
            ChatLocator.install(
                PersistentMessageStore(
                    persistence = AndroidFileMessagePersistence(applicationContext),
                ),
            )
        } catch (t: Throwable) {
            Log.e("ZombiQ", "ChatLocator install failed", t)
            ChatLocator.install(InMemoryMessageStore())
        }
        try {
            SettingsLocator.install(
                PersistentSettingsStore(
                    persistence = AndroidFileSettingsPersistence(applicationContext),
                ),
            )
        } catch (t: Throwable) {
            Log.e("ZombiQ", "SettingsLocator install failed", t)
            SettingsLocator.install(InMemorySettingsStore())
        }
        try {
            AccountSession.installPersistent(AndroidSessionStore(applicationContext))
        } catch (t: Throwable) {
            Log.e("ZombiQ", "AccountSession install failed", t)
        }
        try {
            SoundLocator.install(
                AndroidSoundPlayer(applicationContext),
                persistence = AndroidSoundPersistence(applicationContext),
            )
        } catch (t: Throwable) {
            Log.e("ZombiQ", "SoundPlayer install failed", t)
        }
        try {
            MessageNotifierLocator.install(AndroidMessageNotifier(applicationContext))
        } catch (t: Throwable) {
            Log.e("ZombiQ", "MessageNotifier install failed", t)
        }
        try {
            LogLocator.logger.info(
                where = "MainActivity",
                message = "Старт",
                code = "APP_ONCREATE",
            )
        } catch (_: Throwable) {
        }

        maybeRequestNotificationPermission()

        setContent {
            IcApp()
        }
    }

    override fun onResume() {
        super.onResume()
        AppForeground.isForeground = true
        try {
            MessageNotifierLocator.notifier.cancelAll()
        } catch (_: Throwable) {
        }
    }

    override fun onPause() {
        AppForeground.isForeground = false
        super.onPause()
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
