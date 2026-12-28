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

    LaunchedEffect(contact.id) {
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
            StatusSprite(status = contact.status, size = 24.dp)
            Text(
                text = "  ${contact.displayName}",
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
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
}


private fun statusLabel(status: MessageStatus): String = when (status) {
    MessageStatus.Queued -> "в очереди"
    MessageStatus.Sending -> "отправка…"
    MessageStatus.Sent -> "✓ отправлено"
    MessageStatus.Delivered -> "✓✓ доставлено"
    MessageStatus.Read -> "✓✓ прочитано"
    MessageStatus.Failed -> "ошибка · нажмите повторить"
}
