package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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

        ToggleRow(if (ru) "Все звуки" else "Master sound", cfg.masterEnabled) {
            apply(cfg.copy(masterEnabled = it))
        }
        ToggleRow(if (ru) "Входящее сообщение" else "Incoming message", cfg.incomingEnabled) {
            apply(cfg.copy(incomingEnabled = it))
        }
        ToggleRow(if (ru) "Печатает" else "Typing", cfg.typingEnabled) {
            apply(cfg.copy(typingEnabled = it))
        }
        ToggleRow(if (ru) "Отправка" else "Sent", cfg.sentEnabled) {
            apply(cfg.copy(sentEnabled = it))
        }
        ToggleRow(if (ru) "Вибрация" else "Vibration", cfg.vibrationEnabled) {
            apply(cfg.copy(vibrationEnabled = it))
            if (it) SoundLocator.player.vibratePreview()
        }

        Text(
            if (ru) "Громкость: ${cfg.volume}%" else "Volume: ${cfg.volume}%",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp),
        )
        Slider(
            value = cfg.volume.toFloat(),
            onValueChange = { v ->
                val iv = v.toInt().coerceIn(0, 100)
                apply(cfg.copy(volume = iv))
            },
            onValueChangeFinished = {
                SoundLocator.player.playPreview(cfg.incomingSoundId)
            },
            valueRange = 0f..100f,
            modifier = Modifier.padding(horizontal = 12.dp),
        )

        Text(
            if (ru) "Звук входящего (тап = прослушать)" else "Incoming sound (tap to preview)",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
        )
        SoundSettings.incomingChoices.forEach { (id, label) ->
            ChoiceRow(label, cfg.incomingSoundId == id) {
                apply(cfg.copy(incomingSoundId = id))
                SoundLocator.player.playPreview(id)
            }
        }

        Text(
            if (ru) "Звук «печатает» (тап = прослушать)" else "Typing sound (tap to preview)",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
        )
        SoundSettings.typingChoices.forEach { (id, label) ->
            ChoiceRow(label, cfg.typingSoundId == id) {
                apply(cfg.copy(typingSoundId = id))
                SoundLocator.player.playPreview(id)
            }
        }

        Text(
            if (ru) "Исходящее сообщение" else "Outgoing message",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
        )
        SoundSettings.sentChoices.forEach { (id, label) ->
            ChoiceRow(label, cfg.sentSoundId == id) {
                apply(cfg.copy(sentSoundId = id, sentEnabled = id != "off"))
                SoundLocator.player.playPreview(id)
            }
        }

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
                "По умолчанию: ICQ Incoming IM («ооу»). Все клипы из оригинального JAR, имена из ID3."
            else
                "Default: ICQ Incoming IM. All clips from original JAR (ID3 titles).",
            color = skin.muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(12.dp),
        )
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
