package icq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import icq.app.IcApp
import icq.chat.AndroidFileMessagePersistence
import icq.chat.ChatLocator
import icq.chat.PersistentMessageStore
import icq.log.LogLocator
import icq.log.info
import icq.settings.AndroidFileSettingsPersistence
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        ChatLocator.install(
            PersistentMessageStore(
                persistence = AndroidFileMessagePersistence(applicationContext),
            ),
        )
        SettingsLocator.install(
            PersistentSettingsStore(
                persistence = AndroidFileSettingsPersistence(applicationContext),
            ),
        )
        LogLocator.logger.info(
            where = "MainActivity",
            message = "Диск: чат + настройки",
            code = "DISK_READY",
            detail = "chat_history.json, user_settings.json",
        )

        setContent {
            IcApp()
        }
    }
}
