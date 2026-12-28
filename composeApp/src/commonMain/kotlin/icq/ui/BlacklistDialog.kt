package icq.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.contacts.ContactTrust
import icq.contacts.RosterLocator
import icq.i18n.appStrings
import icq.net.NetworkSession
import icq.theme.appSkin

@Composable
fun BlacklistDialog(onDismiss: () -> Unit) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale.name == "Ru"
    var tick by remember { mutableStateOf(0) }
    val blocked = remember(tick) { RosterLocator.repository.blockedContacts() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ru) "Чёрный список" else "Blacklist") },
        text = {
            if (blocked.isEmpty()) {
                Text(
                    if (ru) "Пусто. Блокировка — в меню чата." else "Empty. Block from chat menu.",
                    color = skin.muted,
                    fontSize = 13.sp,
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(blocked, key = { it.id }) { c ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(c.displayName, color = skin.onBackground)
                            Text("UIN ${c.uin}", color = skin.muted, fontSize = 12.sp)
                            TextButton(
                                onClick = {
                                    RosterLocator.repository.setTrust(c.id, ContactTrust.Accepted)
                                    NetworkSession.applyRoster(RosterLocator.repository.groups())
                                    tick++
                                },
                            ) {
                                Text(if (ru) "Разблокировать" else "Unblock", color = skin.accent)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (ru) "Закрыть" else "Close", color = skin.accent)
            }
        },
    )
}
