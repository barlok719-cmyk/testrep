package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.i18n.appStrings
import icq.settings.SoundCatalog
import icq.settings.SoundLocator
import icq.settings.SoundSettings
import icq.theme.appSkin

@Composable
fun SettingsSoundScreen(onBack: () -> Unit) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale.name == "Ru"
    var cfg by remember { mutableStateOf(SoundLocator.settings) }

    fun apply(next: SoundSettings) {
        cfg = next
        SoundLocator.update(next)
    }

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
            TextButton(onClick = onBack) { Text("←", color = skin.accent, fontSize = 18.sp) }
            Text(
                if (ru) "Звук и вибрация" else "Sound & vibration",
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }

        ToggleRow(if (ru) "Все звуки в приложении" else "In-app master sound", cfg.masterEnabled) {
            apply(cfg.copy(masterEnabled = it))
        }
        ToggleRow(if (ru) "Входящее сообщение" else "Incoming message", cfg.incomingEnabled) {
            apply(cfg.copy(incomingEnabled = it))
        }
        ToggleRow(if (ru) "Печатает" else "Typing", cfg.typingEnabled) {
            apply(cfg.copy(typingEnabled = it))
        }
        ToggleRow(if (ru) "Исходящее" else "Outgoing", cfg.sentEnabled) {
            apply(cfg.copy(sentEnabled = it))
        }
        ToggleRow(if (ru) "Вибрация" else "Vibration", cfg.vibrationEnabled) {
            apply(cfg.copy(vibrationEnabled = it))
            if (it) SoundLocator.player.vibratePreview()
        }

        Text(
            if (ru) "Громкость (медиа, не зависит от беззвучного режима звонка)" else "Volume (media — not ringer silent)",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp),
        )
        Slider(
            value = cfg.volume.toFloat(),
            onValueChange = { v ->
                apply(cfg.copy(volume = v.toInt().coerceIn(0, 100)))
            },
            onValueChangeFinished = {
                SoundLocator.player.playPreview(cfg.incomingSoundId)
            },
            valueRange = 0f..100f,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        SoundDropdown(
            title = if (ru) "Входящее (тап ▶ в списке = прослушать)" else "Incoming (tap ▶ to preview)",
            selectedId = cfg.incomingSoundId,
            onSelect = { id ->
                apply(cfg.copy(incomingSoundId = id, incomingEnabled = id != "off"))
                SoundLocator.player.playPreview(id)
            },
        )
        SoundDropdown(
            title = if (ru) "В открытом чате (короткий, не ооу)" else "In open chat (short, not full alert)",
            selectedId = cfg.activeChatSoundId,
            onSelect = { id ->
                apply(cfg.copy(activeChatSoundId = id))
                SoundLocator.player.playPreview(id)
            },
        )
        SoundDropdown(
            title = if (ru) "Набор / печатает (Jimm typing по умолчанию)" else "Typing / composing (Jimm typing default)",
            selectedId = cfg.typingSoundId,
            onSelect = { id ->
                apply(cfg.copy(typingSoundId = id, typingEnabled = id != "off"))
                SoundLocator.player.playPreview(id)
            },
        )
        SoundDropdown(
            title = if (ru) "Исходящее / отправлено" else "Outgoing / sent",
            selectedId = cfg.sentSoundId,
            onSelect = { id ->
                apply(cfg.copy(sentSoundId = id, sentEnabled = id != "off"))
                SoundLocator.player.playPreview(id)
            },
        )

        SoundDropdown(
            title = if (ru) "Контакт в сети (по умолчанию выкл — не пиликает всем)" else "Contact online (default off)",
            selectedId = if (cfg.onlineEnabled) cfg.onlineSoundId else "off",
            onSelect = { id ->
                apply(cfg.copy(onlineSoundId = id, onlineEnabled = id != "off"))
                SoundLocator.player.playPreview(id)
            },
        )
        SoundDropdown(
            title = if (ru) "Контакт оффлайн" else "Contact offline",
            selectedId = if (cfg.offlineEnabled) cfg.offlineSoundId else "off",
            onSelect = { id ->
                apply(cfg.copy(offlineSoundId = id, offlineEnabled = id != "off"))
                SoundLocator.player.playPreview(id)
            },
        )

        Text(
            if (ru) "Вибрация (тап = попробовать)" else "Vibration (tap to try)",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
        )
        SoundSettings.vibeChoices.forEach { (id, label) ->
            ChoiceRow(label, cfg.vibePattern == id) {
                apply(cfg.copy(vibePattern = id, vibrationEnabled = id != "off"))
                SoundLocator.player.vibratePreview()
            }
        }

        Text(
            if (ru)
                "Пакет: ${SoundCatalog.all.size - 2} файла из sound_for_icq + оригиналы ICQ. Беззвучный режим телефона не глушит звуки внутри открытого приложения."
            else
                "Pack: ${SoundCatalog.all.size - 2} files from sound_for_icq + ICQ originals. Phone silent mode does not mute in-app audio.",
            color = skin.muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun SoundDropdown(
    title: String,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    val skin = appSkin
    var open by remember { mutableStateOf(false) }
    val selectedLabel = SoundCatalog.label(selectedId)

    Text(
        title,
        color = skin.muted,
        fontSize = 12.sp,
        modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .background(skin.surface, RoundedCornerShape(10.dp))
            .border(1.dp, skin.muted.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { open = !open }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                selectedLabel,
                color = skin.onBackground,
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
            )
            Text(if (open) "▲" else "▼", color = skin.accent, fontSize = 12.sp)
        }
        if (open) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 8.dp),
            ) {
                SoundCatalog.all.forEach { entry ->
                    val sel = entry.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(entry.id)
                                open = false
                            }
                            .background(if (sel) skin.header else skin.surface)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            entry.label,
                            color = if (sel) skin.onBackground else skin.muted,
                            modifier = Modifier.weight(1f),
                            fontSize = 13.sp,
                        )
                        Text(
                            "▶",
                            color = skin.accent,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clickable {
                                    SoundLocator.player.playPreview(entry.id)
                                }
                                .padding(start = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, value: Boolean, onChange: (Boolean) -> Unit) {
    val skin = appSkin
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(skin.surface, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = skin.onBackground, modifier = Modifier.weight(1f), fontSize = 14.sp)
        Switch(checked = value, onCheckedChange = onChange)
    }
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val skin = appSkin
    Text(
        label,
        color = if (selected) skin.onBackground else skin.muted,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .background(if (selected) skin.header else skin.surface, RoundedCornerShape(8.dp))
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) skin.accent else skin.muted.copy(alpha = 0.25f),
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
    )
}
