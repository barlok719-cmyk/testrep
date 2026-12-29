package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import icq.contacts.FakeRoster
import icq.contacts.RosterLocator
import icq.i18n.AppLocale
import icq.i18n.appStrings
import icq.net.NetworkSession
import icq.theme.IcStatus
import icq.theme.appSkin

/**
 * Add contact by **public UIN** (not email).
 * Email is only for *your* registration/login.
 * UIN is the public identity others use to find you (ICQ-style).
 */
@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onAdded: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale == AppLocale.Ru
    val groups = RosterLocator.repository.groups().ifEmpty {
        listOf(
            icq.contacts.ContactGroup("general", if (ru) "Общие" else "General", emptyList()),
            icq.contacts.ContactGroup("work", if (ru) "Работа" else "Work", emptyList()),
        )
    }

    var uin by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var groupId by remember { mutableStateOf(groups.firstOrNull()?.id ?: "general") }
    var error by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = skin.onBackground,
        unfocusedTextColor = skin.onBackground,
        focusedBorderColor = skin.accent,
        unfocusedBorderColor = skin.muted.copy(alpha = 0.4f),
        focusedLabelColor = skin.accent,
        unfocusedLabelColor = skin.muted,
        cursorColor = skin.accent,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ru) "Добавить контакт" else "Add contact") },
        text = {
            Column {
                Text(
                    if (ru)
                        "Людей ищут по публичному UIN (номер), не по email.\n" +
                            "Email нужен только чтобы зарегистрировать свой аккаунт; UIN выдаётся автоматически и виден в профиле."
                    else
                        "Find people by public UIN (number), not email.\n" +
                            "Email is only for your own registration; UIN is assigned and shown in profile.",
                    color = skin.muted,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = uin,
                    onValueChange = {
                        uin = it.filter { ch -> ch.isDigit() }
                        error = null
                        val looked = FakeRoster.lookupName(uin, s.locale)
                        if (looked != null) name = looked
                    },
                    label = { Text(if (ru) "UIN собеседника" else "Their UIN") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (ru) "Имя (можно изменить)" else "Name (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    if (ru) "Группа" else "Group",
                    color = skin.muted,
                    fontSize = 12.sp,
                )
                groups.forEach { g ->
                    val selected = g.id == groupId
                    Text(
                        text = g.title,
                        color = if (selected) skin.accent else skin.onBackground,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(
                                if (selected) skin.surface else skin.background,
                                RoundedCornerShape(6.dp),
                            )
                            .clickable { groupId = g.id }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
                error?.let {
                    Text(it, color = skin.danger, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val id = uin.trim()
                    if (id.length < 3) {
                        error = if (ru) "Введите UIN (цифры)" else "Enter UIN (digits)"
                        return@TextButton
                    }
                    if (RosterLocator.repository.contactByUin(id) != null) {
                        error = if (ru) "Уже в списке" else "Already in list"
                        return@TextButton
                    }
                    val display = name.trim().ifBlank {
                        FakeRoster.lookupName(id, s.locale) ?: "UIN $id"
                    }
                    RosterLocator.repository.addContact(
                        uin = id,
                        displayName = display,
                        groupId = groupId,
                        trust = ContactTrust.PendingOutgoing,
                        status = IcStatus.Offline,
                    )
                    NetworkSession.applyRoster(RosterLocator.repository.groups())
                    onAdded()
                    onDismiss()
                },
            ) {
                Text(if (ru) "Добавить" else "Add", color = skin.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (ru) "Отмена" else "Cancel", color = skin.muted)
            }
        },
    )
}
