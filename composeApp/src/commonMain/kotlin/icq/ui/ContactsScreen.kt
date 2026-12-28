package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.contacts.Contact
import icq.contacts.ContactGroup
import icq.contacts.ContactTrust
import icq.i18n.appStrings
import icq.net.ConnectionState
import icq.net.NetworkSession
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.theme.IcStatus
import icq.theme.StatusSprite
import icq.brand.SettingsGearIcon
import icq.theme.appSkin

@Composable
fun ContactsScreen(
    onOpenChat: (Contact) -> Unit,
    onOpenPack: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenLog: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val skin = appSkin
    val s = appStrings
    var confirmExit by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var showBlacklist by remember { mutableStateOf(false) }
    val session = NetworkSession
    val groups = session.groups
    val store = SettingsLocator.settings
    val me = when (store) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }
    val expanded = remember {
        mutableStateMapOf<String, Boolean>().apply {
            groups.forEach { put(it.id, it.expanded) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(skin.fieldBg)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val stColor = when (session.state) {
                ConnectionState.Connected,
                ConnectionState.Authenticated -> skin.accent
                ConnectionState.Connecting,
                ConnectionState.Authenticating,
                ConnectionState.Reconnecting -> skin.accent
                ConnectionState.Error -> skin.danger
                ConnectionState.Disconnected -> skin.muted
            }
            Text(
                text = session.statusText,
                color = stColor,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f),
            )
            session.lastError?.let { err ->
                Text(text = err, color = skin.danger, fontSize = 10.sp)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(skin.header)
                .clickable(onClick = onOpenProfile)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusSprite(status = me.status, size = 36.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = me.displayName.ifBlank { "ZombiQ" },
                    color = skin.accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
                if (me.statusText.isNotBlank()) {
                    SmileyInlineText(
                        text = me.statusText,
                        color = skin.muted,
                        smileSize = 16.dp,
                        fontSize = 12.sp,
                    )
                } else {
                    Text(
                        text = s.statusLabel(me.status),
                        color = skin.muted,
                        fontSize = 12.sp,
                    )
                }
            }
            Text("›", color = skin.muted, fontSize = 20.sp)
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            groups.forEach { group ->
                val isOpen = expanded[group.id] != false
                item(key = "g-${group.id}") {
                    GroupHeader(
                        group = group,
                        expanded = isOpen,
                        onToggle = { expanded[group.id] = !isOpen },
                    )
                }
                if (isOpen) {
                    items(group.contacts, key = { it.id }) { contact ->
                        ContactRow(contact = contact, onClick = { onOpenChat(contact) })
                        HorizontalDivider(color = skin.muted.copy(alpha = 0.15f))
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(skin.header)
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { showAdd = true }) {
                Text("+", color = skin.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { showBlacklist = true }) {
                Text(if (s.locale.name == "Ru") "ЧС" else "BL", color = skin.danger, fontSize = 12.sp)
            }
            TextButton(onClick = onOpenSettings) { SettingsGearIcon(size = 32.dp) }
            TextButton(onClick = onOpenProfile) {
                Text(if (s.locale.name == "Ru") "Профиль" else "Profile", color = skin.accent)
            }
            TextButton(onClick = onOpenLog) { Text(s.contactsLog, color = skin.accent) }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { confirmExit = true }) {
                Text(s.contactsOut, color = skin.danger)
            }
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = {
                Text(if (s.locale.name == "Ru") "Выйти из профиля?" else "Sign out?")
            },
            text = {
                Text(
                    if (s.locale.name == "Ru")
                        "Сессия на этом устройстве будет сброшена."
                    else
                        "Session on this device will be cleared.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmExit = false
                    NetworkSession.signOut()
                    onSignOut()
                }) {
                    Text(if (s.locale.name == "Ru") "Да, выйти" else "Yes", color = skin.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExit = false }) {
                    Text(if (s.locale.name == "Ru") "Нет" else "No", color = skin.accent)
                }
            },
        )
    }

    if (showAdd) {
        AddContactDialog(onDismiss = { showAdd = false }, onAdded = { })
    }
    if (showBlacklist) {
        BlacklistDialog(onDismiss = { showBlacklist = false })
    }
}

@Composable
private fun GroupHeader(

    group: ContactGroup,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val skin = appSkin
    val online = group.contacts.count { it.status != IcStatus.Offline }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(skin.surface)
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = if (expanded) "▼" else "▶", color = skin.accent, fontSize = 10.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = group.title,
            color = skin.onBackground,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(text = "$online/${group.contacts.size}", color = skin.muted, fontSize = 12.sp)
    }
}

@Composable
private fun ContactRow(
    contact: Contact,
    onClick: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    var confirmExit by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var showBlacklist by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(skin.row)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusSprite(status = contact.status, size = 34.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = contact.displayName,
                    color = skin.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (contact.unread > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(${contact.unread})",
                        color = skin.unread,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            val trustHint = when (contact.trust) {
                ContactTrust.PendingIncoming -> if (s.locale.name == "Ru") " · новый" else " · new"
                ContactTrust.PendingOutgoing -> if (s.locale.name == "Ru") " · ждём" else " · waiting"
                ContactTrust.Blocked -> if (s.locale.name == "Ru") " · блок" else " · block"
                else -> ""
            }
            val sub = (contact.statusText.ifBlank { s.statusLabel(contact.status) }) + trustHint
            Text(
                text = sub,
                color = if (contact.trust == ContactTrust.Blocked) skin.danger else skin.muted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
