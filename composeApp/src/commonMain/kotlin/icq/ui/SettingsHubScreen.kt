package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.i18n.appStrings
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.theme.StatusSprite
import icq.theme.appSkin

@Composable
fun SettingsHubScreen(
    onBack: () -> Unit,
    onProfile: () -> Unit,
    onAppearance: () -> Unit,
    onSound: () -> Unit,
    onAccount: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    val store = SettingsLocator.settings
    val me = when (store) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }
    val ru = s.locale.name == "Ru"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(skin.header)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("←", color = skin.accent, fontSize = 18.sp) }
            Text(s.settings, color = skin.onBackground, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        // Summary card → profile
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(skin.surface, RoundedCornerShape(10.dp))
                .clickable(onClick = onProfile)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusSprite(status = me.status, size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    me.displayName.ifBlank { "ZombiQ" },
                    color = skin.onBackground,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                )
                if (me.statusText.isNotBlank()) {
                    SmileyInlineText(me.statusText, color = skin.muted, smileSize = 16.dp)
                } else {
                    Text(s.statusLabel(me.status), color = skin.muted, fontSize = 13.sp)
                }
            }
            Text("›", color = skin.muted, fontSize = 22.sp)
        }

        HubRow(if (ru) "Профиль" else "Profile", if (ru) "Имя, статус, текст" else "Name, status, text", onProfile)
        HubRow(if (ru) "Оформление" else "Appearance", if (ru) "Тема, пакеты смайлов" else "Theme, smiley packs", onAppearance)
        HubRow(if (ru) "Звук и вибрация" else "Sound & vibration", if (ru) "Входящие, печать, вибро" else "Incoming, typing, vibe", onSound)
        HubRow(if (ru) "Аккаунт" else "Account", if (ru) "UIN, выход" else "UIN, sign out", onAccount)

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            if (ru) "Язык меняется в Профиле / на входе" else "Language: Profile / Sign-in",
            color = skin.muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun HubRow(title: String, subtitle: String, onClick: () -> Unit) {
    val skin = appSkin
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(skin.surface, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(title, color = skin.onBackground, fontWeight = FontWeight.Medium, fontSize = 15.sp)
        Text(subtitle, color = skin.muted, fontSize = 12.sp)
    }
}
