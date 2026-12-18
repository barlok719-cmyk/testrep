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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        ChatLocator.install(
            PersistentMessageStore(
                persistence = AndroidFileMessagePersistence(applicationContext),
            ),
        )
        LogLocator.logger.info(
            where = "MainActivity",
            message = "Файловое хранилище чата подключено",
            code = "CHAT_DISK_READY",
            detail = "chat_history.json",
        )

        setContent {
            IcApp()
        }
    }
}
