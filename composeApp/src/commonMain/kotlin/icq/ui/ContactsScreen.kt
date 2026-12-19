package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.contacts.Contact
import icq.contacts.ContactGroup
import icq.contacts.FakeRoster
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.theme.StatusSprite

private val ListBg = Color(0xFF0D1B2A)
private val HeaderBg = Color(0xFF1B3A5F)
private val GroupBg = Color(0xFF152A40)
private val RowBg = Color(0xFF0F2030)
private val Accent = Color(0xFF7EB5E6)
private val Muted = Color(0xFF8BA3B8)
private val Unread = Color(0xFFE8A838)

@Composable
fun ContactsScreen(
    onOpenChat: (Contact) -> Unit,
    onOpenPack: () -> Unit,
    onOpenAtlas: () -> Unit,
    onSignOut: () -> Unit,
    onOpenLog: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val expanded = remember {
        mutableStateMapOf<String, Boolean>().apply {
            FakeRoster.groups.forEach { put(it.id, it.expanded) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ListBg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderBg)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val me = when (val s = SettingsLocator.settings) {
                is PersistentSettingsStore -> s.current
                is InMemorySettingsStore -> s.current
                else -> SettingsLocator.current()
            }
            StatusSprite(status = me.status, size = 16.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = me.displayName.ifBlank { "ZombiQ" },
                    color = Accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Contacts",
                    color = Muted,
                    fontSize = 12.sp,
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            FakeRoster.groups.forEach { group ->
                item(key = "g-${group.id}") {
                    GroupHeader(
                        group = group,
                        expanded = expanded[group.id] == true,
                        onToggle = {
                            expanded[group.id] = !(expanded[group.id] ?: true)
                        },
                    )
                }
                if (expanded[group.id] == true) {
                    items(group.contacts, key = { it.id }) { contact ->
                        ContactRow(
                            contact = contact,
                            onClick = { onOpenChat(contact) },
                        )
                        HorizontalDivider(color = Color(0xFF1A3048), thickness = 0.5.dp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderBg)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            TextButton(onClick = onOpenPack) {
                Text("Smileys", color = Accent, fontSize = 12.sp)
            }
            TextButton(onClick = onOpenAtlas) {
                Text("Theme", color = Accent, fontSize = 12.sp)
            }
            TextButton(onClick = onOpenSettings) {
                Text("Settings", color = Accent, fontSize = 12.sp)
            }
            TextButton(onClick = onOpenLog) {
                Text("Log", color = Accent, fontSize = 12.sp)
            }
            TextButton(onClick = onSignOut) {
                Text("Sign out", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun GroupHeader(
    group: ContactGroup,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val online = group.contacts.count {
        it.status != icq.theme.IcStatus.Offline && it.status != icq.theme.IcStatus.Undefined
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GroupBg)
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = if (expanded) "▼" else "▶", color = Accent, fontSize = 10.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = group.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = "$online/${group.contacts.size}", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ContactRow(
    contact: Contact,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(RowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusSprite(status = contact.status, size = 16.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = contact.displayName,
                    color = Color.White,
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
                        color = Unread,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            val sub = contact.statusText.ifBlank { contact.uin }
            Text(
                text = sub,
                color = Muted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
