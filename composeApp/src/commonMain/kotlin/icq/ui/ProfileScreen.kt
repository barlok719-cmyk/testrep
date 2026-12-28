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
import icq.account.AccountSession
import icq.i18n.AppLocale
import icq.i18n.appStrings
import icq.packs.PackAnimatedSmile
import icq.packs.PackIcqAnimated
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.settings.UserSettings
import icq.theme.StatusSprite
import icq.theme.appSkin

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

    var nameDraft by remember(live.displayName) { mutableStateOf(live.displayName) }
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
                if (s.locale == AppLocale.Ru) "Профиль" else "Profile",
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
                    val uin = AccountSession.publicUin
                    if (!uin.isNullOrBlank()) {
                        Text(
                            "UIN $uin",
                            color = skin.accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    val em = AccountSession.email
                    if (!em.isNullOrBlank()) {
                        Text(em, color = skin.muted, fontSize = 12.sp)
                    }
                    Text(s.statusLabel(live.status), color = skin.muted, fontSize = 13.sp)
                    if (live.statusText.isNotBlank()) {
                        SmileyInlineText(
                            text = live.statusText,
                            color = skin.muted,
                            smileSize = 18.dp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }

        Text(s.language, color = skin.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 6.dp))
        Row(modifier = Modifier.padding(horizontal = 12.dp)) {
            listOf(AppLocale.Ru to "Русский", AppLocale.En to "English").forEach { (loc, label) ->
                val sel = live.locale == loc
                Text(
                    label,
                    color = if (sel) skin.onBackground else skin.muted,
                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .background(if (sel) skin.header else skin.surface, RoundedCornerShape(8.dp))
                        .border(
                            if (sel) 2.dp else 1.dp,
                            if (sel) skin.accent else skin.muted.copy(alpha = 0.3f),
                            RoundedCornerShape(8.dp),
                        )
                        .clickable { store.update { it.copy(locale = loc) } }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        Text(s.name, color = skin.muted, fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp))
        BasicTextField(
            value = nameDraft,
            onValueChange = { nameDraft = it },
            textStyle = TextStyle(color = skin.onBackground, fontSize = 14.sp),
            cursorBrush = SolidColor(skin.accent),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .background(skin.fieldBg, RoundedCornerShape(6.dp))
                .padding(12.dp),
        )
        TextButton(onClick = {
            store.update { it.copy(displayName = nameDraft.trim().ifBlank { it.displayName }) }
        }) {
            Text(s.saveName, color = skin.accent)
        }

        Text(s.status, color = skin.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 6.dp))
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

        Text(s.statusText, color = skin.muted, fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 6.dp))

        // Live preview with actual smile images
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .background(skin.fieldBg, RoundedCornerShape(6.dp))
                .padding(12.dp),
        ) {
            if (textDraft.isBlank()) {
                Text(
                    if (s.locale == AppLocale.Ru) "Превью статуса…" else "Status preview…",
                    color = skin.muted,
                    fontSize = 13.sp,
                )
            } else {
                SmileyInlineText(text = textDraft, color = skin.onBackground, smileSize = 22.dp)
            }
        }

        Text(
            if (s.locale == AppLocale.Ru) "Смайл вставляется картинкой (не :) )" else "Smiley inserts as image (not :))",
            color = skin.muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )

        FlowRow(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PackIcqAnimated.entries.take(48).forEach { entry ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable {
                            val token = SmileyTokens.forIndex(entry.index)
                            textDraft += token
                            store.update { it.copy(statusText = textDraft) }
                        }
                        .border(1.dp, skin.muted.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(4.dp),
                ) {
                    PackAnimatedSmile(index = entry.index, size = 32.dp)
                }
            }
        }

        TextButton(onClick = {
            store.update { it.copy(statusText = textDraft) }
        }) {
            Text(s.saveStatusText, color = skin.accent)
        }

        TextButton(onClick = {
            textDraft = ""
            store.update { it.copy(statusText = "") }
        }) {
            Text(if (s.locale == AppLocale.Ru) "Очистить текст" else "Clear text", color = skin.danger)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
