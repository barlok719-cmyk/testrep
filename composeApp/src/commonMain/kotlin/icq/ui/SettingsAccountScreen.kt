package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import icq.account.AccountSession
import icq.net.NetworkSession
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.theme.appSkin

@Composable
fun SettingsAccountScreen(
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale.name == "Ru"
    val me = when (val store = SettingsLocator.settings) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }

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
            Text(if (ru) "Аккаунт" else "Account", color = skin.onBackground, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(skin.surface, RoundedCornerShape(10.dp))
                .padding(14.dp),
        ) {
            Text(if (ru) "Имя" else "Name", color = skin.muted, fontSize = 12.sp)
            Text(me.displayName.ifBlank { "—" }, color = skin.onBackground, fontSize = 16.sp)
            Text(
                if (ru) "Публичный UIN" else "Public UIN",
                color = skin.muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                AccountSession.publicUin ?: "—",
                color = skin.onBackground,
                fontSize = 16.sp,
            )
            Text(
                if (ru) "Внутренний ID" else "Internal ID",
                color = skin.muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                AccountSession.internalId ?: "—",
                color = skin.onBackground,
                fontSize = 14.sp,
            )
            Text(NetworkSession.statusText, color = skin.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }

        TextButton(
            onClick = onSignOut,
            modifier = Modifier.padding(12.dp),
        ) {
            Text(if (ru) "Выйти" else "Sign out", color = skin.danger)
        }
    }
}
