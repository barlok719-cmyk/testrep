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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.i18n.appStrings
import icq.packs.PackAnimatedSmile
import icq.packs.PackIcqAnimated
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.settings.UserSettings
import icq.theme.StatusSprite
import icq.theme.appSkin

/**
 * Profile: own status + status text. Smileys insert codes into status text.
 * Opened by tapping the header on Contacts.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val skin = appSkin
    val s = appStrings
    val store = SettingsLocator.settings
    val live = when (store) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }

    var textDraft by remember(live.statusText) { mutableStateOf(live.statusText) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.background)
            .verticalScroll(rememberScrollState()),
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
            Text(
                if (s.locale.name == "Ru") "Профиль" else "Profile",
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(skin.surface, RoundedCornerShape(8.dp))
                .padding(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusSprite(status = live.status, size = 40.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        live.displayName.ifBlank { "ZombiQ" },
                        color = skin.onBackground,
                        fontWeight = FontWeight.Medium,
                        fontSize = 18.sp,
                    )
                    Text(s.statusLabel(live.status), color = skin.muted, fontSize = 13.sp)
                }
            }
        }

        Text(
            s.status,
            color = skin.muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 6.dp),
        )
        FlowRow(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            UserSettings.selectableStatuses.forEach { st ->
                val sel = live.status == st
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(if (sel) skin.header else skin.surface, RoundedCornerShape(10.dp))
                        .border(
                            if (sel) 2.dp else 1.dp,
                            if (sel) skin.accent else skin.muted.copy(alpha = 0.25f),
                            RoundedCornerShape(10.dp),
                        )
                        .clickable { store.update { it.copy(status = st) } }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                ) {
                    StatusSprite(status = st, size = 36.dp)
                    Text(s.statusLabel(st), color = skin.muted, fontSize = 11.sp)
                }
            }
        }

        Text(
            s.statusText,
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 6.dp),
        )
        BasicTextField(
            value = textDraft,
            onValueChange = { textDraft = it },
            textStyle = TextStyle(color = skin.onBackground, fontSize = 14.sp),
            cursorBrush = SolidColor(skin.accent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .background(skin.fieldBg, RoundedCornerShape(6.dp))
                .padding(12.dp),
        )
        TextButton(
            onClick = {
                store.update { it.copy(statusText = textDraft) }
            },
        ) {
            Text(s.saveStatusText, color = skin.accent)
        }

        Text(
            if (s.locale.name == "Ru") "Смайл → в текст статуса" else "Smiley → status text",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 6.dp),
        )
        FlowRow(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // First 40 for profile (full pack still in Smiley pack screen)
            PackIcqAnimated.entries.take(40).forEach { entry ->
                val code = entry.codes.firstOrNull() ?: return@forEach
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable {
                            textDraft += code
                            store.update { it.copy(statusText = textDraft) }
                        }
                        .border(1.dp, skin.muted.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(4.dp),
                ) {
                    PackAnimatedSmile(index = entry.index, size = 32.dp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
