package icq

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import icq.app.IcApp
import icq.chat.AndroidFileMessagePersistence
import icq.chat.ChatLocator
import icq.chat.InMemoryMessageStore
import icq.chat.PersistentMessageStore
import icq.log.LogLocator
import icq.log.info
import icq.settings.AndroidFileSettingsPersistence
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator

class MainActivity : ComponentActivity() {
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
            LogLocator.logger.info(
                where = "MainActivity",
                message = "Старт",
                code = "APP_ONCREATE",
            )
        } catch (_: Throwable) {
        }

        setContent {
            try {
                IcApp()
            } catch (t: Throwable) {
                Log.e("ZombiQ", "IcApp crashed", t)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0D1B2A))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ZombiQ error:\n${t.message ?: t::class.simpleName}",
                        color = Color(0xFFE86A5A),
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}
