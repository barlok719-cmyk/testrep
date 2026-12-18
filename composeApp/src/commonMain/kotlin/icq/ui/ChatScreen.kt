package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.chat.ChatLocator
import icq.chat.ChatMessage
import icq.chat.MessageStore
import icq.contacts.Contact
import icq.theme.StatusSprite

@Composable
fun ChatScreen(
    contact: Contact,
    onBack: () -> Unit,
    store: MessageStore = ChatLocator.messages,
) {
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
        ?: remember(contact.id) {
            store.messages(contact.id).toMutableStateList()
        }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun send() {
        val sent = store.sendOutgoing(contact.id, input)
        if (sent != null) {
            input = ""
            showPicker = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1B2A)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B3A5F))
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text("←", color = Color(0xFF7EB5E6), fontSize = 18.sp)
            }
            StatusSprite(status = contact.status, size = 14.dp)
            Spacer(modifier = Modifier.padding(4.dp))
            Column {
                Text(
                    contact.displayName,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                )
                Text(
                    contact.statusText.ifBlank { contact.status.name },
                    color = Color(0xFF8BA3B8),
                    fontSize = 11.sp,
                )
            }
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
                val bg = if (msg.incoming) Color(0xFF1A3050) else Color(0xFF2A4A6A)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = align) {
                    Box(
                        modifier = Modifier
                            .background(bg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        MessageContent(text = msg.text)
                    }
                }
            }
        }

        if (showPicker) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .background(Color(0xFF121E2E)),
            ) {
                SmileyPicker(onPick = { code -> input += code })
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF152A40))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { showPicker = !showPicker }) {
                Text(if (showPicker) "▼" else "☺", color = Color(0xFF7EB5E6), fontSize = 18.sp)
            }
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                cursorBrush = SolidColor(Color(0xFF7EB5E6)),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .background(Color(0xFF0D1B2A), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                decorationBox = { inner ->
                    if (input.isEmpty()) {
                        Text("Message…", color = Color(0xFF6B7C8A), fontSize = 14.sp)
                    }
                    inner()
                },
            )
            TextButton(onClick = { send() }) {
                Text("Send", color = Color(0xFF7EB5E6))
            }
        }
    }
}
