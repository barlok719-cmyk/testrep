package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.settings.SettingsStore
import icq.settings.UserSettings
import icq.theme.IcStatus
import icq.theme.StatusSprite

private val Bg = Color(0xFF0D1B2A)
private val HeaderBg = Color(0xFF1B3A5F)
private val Card = Color(0xFF152A40)
private val Accent = Color(0xFF7EB5E6)
private val Muted = Color(0xFF8BA3B8)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    store: SettingsStore = SettingsLocator.settings,
) {
    val live: UserSettings = when (store) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }

    var nameDraft by remember(live.displayName) { mutableStateOf(live.displayName) }
    var textDraft by remember(live.statusText) { mutableStateOf(live.statusText) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderBg)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) {
                Text("←", color = Accent, fontSize = 18.sp)
            }
            Text(
                "Настройки",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(Card, RoundedCornerShape(8.dp))
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusSprite(status = live.status, size = 20.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    live.displayName.ifBlank { "—" },
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                )
            }
            if (live.statusText.isNotBlank()) {
                Text(
                    live.statusText,
                    color = Muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, start = 30.dp),
                )
            }
        }

        Text("Имя", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))
        BasicTextField(
            value = nameDraft,
            onValueChange = { nameDraft = it },
            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
            cursorBrush = SolidColor(Accent),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(42.dp)
                .background(Card, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
        )

        Text("Текст статуса", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))
        BasicTextField(
            value = textDraft,
            onValueChange = { textDraft = it },
            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
            cursorBrush = SolidColor(Accent),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(42.dp)
                .background(Card, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
        )

        Text("Статус", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UserSettings.selectableStatuses.forEach { st ->
                val selected = live.status == st
                val border = if (selected) Accent else Color(0xFF2A3A4A)
                Row(
                    modifier = Modifier
                        .border(1.dp, border, RoundedCornerShape(6.dp))
                        .background(if (selected) Color(0xFF1A3050) else Card, RoundedCornerShape(6.dp))
                        .clickable { store.update { it.copy(status = st) } }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusSprite(status = st, size = 14.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(st.name, color = if (selected) Accent else Color.White, fontSize = 12.sp)
                }
            }
        }

        TextButton(
            onClick = {
                store.update {
                    it.copy(
                        displayName = nameDraft.trim().ifBlank { it.displayName },
                        statusText = textDraft.trim(),
                    )
                }
            },
            modifier = Modifier.padding(12.dp),
        ) {
            Text("Сохранить имя и текст", color = Accent)
        }
    }
}
