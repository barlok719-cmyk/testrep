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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.contacts.Contact
import icq.theme.StatusSprite

private data class DemoMsg(val incoming: Boolean, val text: String)

@Composable
fun ChatScreen(
    contact: Contact,
    onBack: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val messages = remember(contact.id) {
        listOf(
            DemoMsg(true, "hey, you there?"),
            DemoMsg(false, "yeah, testing ZombiQ"),
            DemoMsg(true, "looks like old ICQ :)"),
            DemoMsg(false, "Contacts + status icons first"),
        )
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
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(messages) { msg ->
                val align = if (msg.incoming) Alignment.CenterStart else Alignment.CenterEnd
                val bg = if (msg.incoming) Color(0xFF1A3050) else Color(0xFF2A4A6A)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = align) {
                    Text(
                        text = msg.text,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .background(bg, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF152A40))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
            TextButton(onClick = { /* demo */ }) {
                Text("Send", color = Color(0xFF7EB5E6))
            }
        }
    }
}
