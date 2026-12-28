package icq.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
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
import icq.i18n.AppLocale
import icq.i18n.appStrings
import icq.net.NetworkSession
import icq.theme.IcStatus
import icq.theme.appSkin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onAdded: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale == AppLocale.Ru
    val groups = RosterLocator.repository.groups().filter { it.id != "blocked" }

    var uin by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var groupId by remember { mutableStateOf(groups.firstOrNull()?.id ?: "general") }
    var groupExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val groupTitle = groups.find { it.id == groupId }?.title
        ?: if (ru) "Общие" else "General"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ru) "Добавить контакт" else "Add contact") },
        text = {
            Column {
                Text(
                    if (ru) "Введите UIN. Имя подставится, если известно, иначе можно задать своё."
                    else "Enter UIN. Name is looked up when known, or set your own.",
                    color = skin.muted,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = uin,
                    onValueChange = {
                        uin = it.filter { ch -> ch.isDigit() }
                        error = null
                        val looked = icq.contacts.FakeRoster.lookupName(uin, s.locale)
                        if (looked != null && name.isBlank()) name = looked
                    },
                    label = { Text("UIN") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (ru) "Имя" else "Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = groupExpanded,
                    onExpandedChange = { groupExpanded = it },
                ) {
                    TextField(
                        value = groupTitle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(if (ru) "Группа" else "Group") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(groupExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = groupExpanded,
                        onDismissRequest = { groupExpanded = false },
                    ) {
                        groups.forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g.title) },
                                onClick = {
                                    groupId = g.id
                                    groupExpanded = false
                                },
                            )
                        }
                    }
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
                        error = if (ru) "UIN слишком короткий" else "UIN too short"
                        return@TextButton
                    }
                    if (RosterLocator.repository.contactByUin(id) != null) {
                        error = if (ru) "Уже в списке" else "Already in list"
                        return@TextButton
                    }
                    val display = name.trim().ifBlank {
                        icq.contacts.FakeRoster.lookupName(id, s.locale) ?: "UIN $id"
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
