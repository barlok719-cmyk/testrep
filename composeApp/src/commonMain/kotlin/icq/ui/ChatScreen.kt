package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.contacts.ContactTrust
import icq.contacts.RosterLocator
import icq.chat.ActiveChat
import icq.chat.ChatLocator
import icq.chat.ChatMessage
import icq.chat.MessageStatus
import icq.chat.MessageStore
import icq.contacts.Contact
import icq.i18n.appStrings
import icq.net.NetworkSession
import icq.settings.SoundLocator
import icq.theme.StatusSprite
import icq.theme.appSkin

@Composable
fun ChatScreen(
    contact: Contact,
    onBack: () -> Unit,
    store: MessageStore = ChatLocator.messages,
) {
    val skin = appSkin
    DisposableEffect(contact.id) {
        ActiveChat.contactId = contact.id
        onDispose { if (ActiveChat.contactId == contact.id) ActiveChat.contactId = null }
    }
    val s = appStrings
    var input by remember { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }
    var showChatMenu by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmBlock by remember { mutableStateOf(false) }
    val liveContact = RosterLocator.repository.contactById(contact.id) ?: contact

    LaunchedEffect(contact.id) {
        // Demo seed only for built-in FakeRoster contacts (numeric ids)
        if (contact.id.all { it.isDigit() }) {
            store.ensureSeed(
                contact.id,
                listOf(
                    ChatMessage(1, true, "hey, you there?", contact.id),
                    ChatMessage(2, false, "yeah, testing ZombiQ :-)", contact.id),
                    ChatMessage(3, true, "looks like old ICQ *ROFL*", contact.id),
                    ChatMessage(4, false, "Contacts + smileys *OK*", contact.id),
                ),
            )
        }
    }

    val messages = ChatLocator.observable(contact.id)
        ?: remember(contact.id, store.messages(contact.id).size) {
            store.messages(contact.id).toMutableStateList()
        }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun send() {
        val text = input
        val sent = store.sendOutgoing(contact.id, text)
        if (sent != null) {
            input = ""
            showPicker = false
            SoundLocator.player.playSent()
            NetworkSession.sendMessage(contact.id, text, sent.clientMsgId)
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
                .background(skin.header)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text("←", color = skin.accent, fontSize = 18.sp)
            }
            StatusSprite(status = liveContact.status, size = 24.dp)
            Text(
                text = "  ${liveContact.displayName}",
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { showChatMenu = true }) {
                Text("⋮", color = skin.accent, fontSize = 20.sp)
            }
            DropdownMenu(
                expanded = showChatMenu,
                onDismissRequest = { showChatMenu = false },
            ) {
                DropdownMenuItem(
                    text = { Text(if (s.locale.name == "Ru") "Очистить чат" else "Clear chat") },
                    onClick = { showChatMenu = false; confirmClear = true },
                )
                DropdownMenuItem(
                    text = { Text(if (s.locale.name == "Ru") "Удалить чат" else "Delete chat") },
                    onClick = { showChatMenu = false; confirmDelete = true },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (liveContact.trust == ContactTrust.Blocked) {
                                if (s.locale.name == "Ru") "Разблокировать" else "Unblock"
                            } else {
                                if (s.locale.name == "Ru") "Заблокировать" else "Block"
                            },
                            color = skin.danger,
                        )
                    },
                    onClick = { showChatMenu = false; confirmBlock = true },
                )
            }
        }

        if (liveContact.trust == ContactTrust.PendingIncoming) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(skin.surface)
                    .padding(10.dp),
            ) {
                Text(
                    if (s.locale.name == "Ru")
                        "Этот пользователь пишет вам впервые. Продолжить общение?"
                    else
                        "This user is messaging you for the first time. Continue?",
                    color = skin.onBackground,
                    fontSize = 13.sp,
                )
                Row {
                    TextButton(onClick = {
                        RosterLocator.repository.setTrust(liveContact.id, ContactTrust.Accepted)
                        RosterLocator.repository.setUnread(liveContact.id, 0)
                        NetworkSession.applyRoster(RosterLocator.repository.groups())
                    }) {
                        Text(if (s.locale.name == "Ru") "Продолжить" else "Continue", color = skin.accent)
                    }
                    TextButton(onClick = {
                        RosterLocator.repository.setTrust(liveContact.id, ContactTrust.Blocked)
                        NetworkSession.applyRoster(RosterLocator.repository.groups())
                        onBack()
                    }) {
                        Text(if (s.locale.name == "Ru") "В ЧС" else "Block", color = skin.danger)
                    }
                }
            }
        }
        if (liveContact.trust == ContactTrust.PendingOutgoing) {
            Text(
                if (s.locale.name == "Ru")
                    "Ожидаем разрешения собеседника. Пока можно отправить только первое сообщение."
                else
                    "Waiting for accept. Only the first message is allowed for now.",
                color = skin.muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(8.dp),
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                val align = if (msg.incoming) Alignment.CenterStart else Alignment.CenterEnd
                val bg = if (msg.incoming) skin.bubbleIn else skin.bubbleOut
                val canRetry = !msg.incoming && msg.status == MessageStatus.Failed && msg.clientMsgId.isNotEmpty()
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = align) {
                    Column(horizontalAlignment = if (msg.incoming) Alignment.Start else Alignment.End) {
                        Box(
                            modifier = Modifier
                                .background(bg, RoundedCornerShape(8.dp))
                                .then(
                                    if (canRetry) {
                                        Modifier.clickable {
                                            NetworkSession.retryMessage(msg.contactId, msg.clientMsgId)
                                        }
                                    } else Modifier
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        ) {
                            MessageContent(text = msg.text)
                        }
                        if (!msg.incoming) {
                            Text(
                                text = statusLabel(msg.status),
                                color = when (msg.status) {
                                    MessageStatus.Failed -> skin.danger
                                    MessageStatus.Delivered, MessageStatus.Read -> skin.accent
                                    else -> skin.muted
                                },
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        if (showPicker) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(skin.fieldBg),
            ) {
                SmileyPicker(onPick = { code -> input += code })
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(skin.surface)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { showPicker = !showPicker }) {
                Text(if (showPicker) "▼" else "☺", color = skin.accent, fontSize = 18.sp)
            }
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                textStyle = TextStyle(color = skin.onBackground, fontSize = 14.sp),
                cursorBrush = SolidColor(skin.accent),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(skin.background, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    if (input.isEmpty()) {
                        Text(s.messageHint, color = skin.muted, fontSize = 14.sp)
                    }
                    inner()
                },
            )
            TextButton(onClick = { send() }) {
                Text("➤", color = skin.accent, fontSize = 22.sp)
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(if (s.locale.name == "Ru") "Очистить чат?" else "Clear chat?") },
            text = { Text(if (s.locale.name == "Ru") "История сообщений будет удалена." else "History will be deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    store.clearThread(contact.id)
                    confirmClear = false
                }) { Text(if (s.locale.name == "Ru") "Очистить" else "Clear", color = skin.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(if (s.locale.name == "Ru") "Нет" else "No", color = skin.accent)
                }
            },
        )
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (s.locale.name == "Ru") "Удалить чат?" else "Delete chat?") },
            text = { Text(if (s.locale.name == "Ru") "Контакт и история будут удалены." else "Contact and history will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    store.deleteThread(contact.id)
                    RosterLocator.repository.removeContact(contact.id)
                    NetworkSession.applyRoster(RosterLocator.repository.groups())
                    confirmDelete = false
                    onBack()
                }) { Text(if (s.locale.name == "Ru") "Удалить" else "Delete", color = skin.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(if (s.locale.name == "Ru") "Нет" else "No", color = skin.accent)
                }
            },
        )
    }
    if (confirmBlock) {
        val blocked = liveContact.trust == ContactTrust.Blocked
        AlertDialog(
            onDismissRequest = { confirmBlock = false },
            title = {
                Text(
                    if (blocked) {
                        if (s.locale.name == "Ru") "Разблокировать?" else "Unblock?"
                    } else {
                        if (s.locale.name == "Ru") "Заблокировать?" else "Block?"
                    },
                )
            },
            text = {
                Text(
                    if (blocked) {
                        if (s.locale.name == "Ru") "Можно снова писать." else "You can message again."
                    } else {
                        if (s.locale.name == "Ru") "Сообщения от этого UIN не принимаются." else "Messages from this UIN are ignored."
                    },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    RosterLocator.repository.setTrust(
                        contact.id,
                        if (blocked) ContactTrust.Accepted else ContactTrust.Blocked,
                    )
                    NetworkSession.applyRoster(RosterLocator.repository.groups())
                    confirmBlock = false
                    if (!blocked) onBack()
                }) { Text(if (s.locale.name == "Ru") "Да" else "Yes", color = skin.danger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmBlock = false }) {
                    Text(if (s.locale.name == "Ru") "Нет" else "No", color = skin.accent)
                }
            },
        )
    }
}


private fun statusLabel(status: MessageStatus): String = when (status) {
    MessageStatus.Queued -> "в очереди"
    MessageStatus.Sending -> "отправка…"
    MessageStatus.Sent -> "✓ отправлено"
    MessageStatus.Delivered -> "✓✓ доставлено"
    MessageStatus.Read -> "✓✓ прочитано"
    MessageStatus.Failed -> "ошибка · нажмите повторить"
}
