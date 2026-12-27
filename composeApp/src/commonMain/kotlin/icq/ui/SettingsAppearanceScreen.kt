package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.i18n.appStrings
import icq.packs.PackAnimatedSmile
import icq.packs.PackIcqAnimated
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.brand.BrandLogoImage
import icq.brand.BrandLogoPrefs
import icq.brand.LogoVariant
import icq.theme.BuiltinSkins
import icq.theme.appSkin

@Composable
fun SettingsAppearanceScreen(
    onBack: () -> Unit,
    onOpenPack: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    val store = SettingsLocator.settings
    val live = when (store) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }
    val ru = s.locale.name == "Ru"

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
            Text(if (ru) "Оформление" else "Appearance", color = skin.onBackground, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }

        Text(
            s.shellTheme,
            color = skin.muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
        )

        BuiltinSkins.all.forEach { option ->
            val selected = live.skinId == option.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .background(if (selected) option.header else skin.surface, RoundedCornerShape(8.dp))
                    .border(
                        if (selected) 2.dp else 1.dp,
                        if (selected) option.accent else skin.muted.copy(alpha = 0.3f),
                        RoundedCornerShape(8.dp),
                    )
                    .clickable { store.update { it.copy(skinId = option.id) } }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(modifier = Modifier.weight(1f)) {
                    Spacer(Modifier.width(14.dp).height(14.dp).background(option.header, RoundedCornerShape(3.dp)))
                    Spacer(Modifier.width(4.dp))
                    Spacer(Modifier.width(14.dp).height(14.dp).background(option.accent, RoundedCornerShape(3.dp)))
                    Spacer(Modifier.width(4.dp))
                    Spacer(Modifier.width(14.dp).height(14.dp).background(option.background, RoundedCornerShape(3.dp)))
                }
                Column(modifier = Modifier.weight(2f)) {
                    Text(option.name, color = skin.onBackground, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text(option.description, color = skin.muted, fontSize = 11.sp)
                }
                if (selected) Text("✓", color = option.accent, fontSize = 16.sp)
            }
        }

        Text(
            if (ru) "Логотип (без текста)" else "Logo (no text)",
            color = skin.muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 6.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                LogoVariant.Normal to (if (ru) "Обычный" else "Normal"),
                LogoVariant.Snow to (if (ru) "Снежный" else "Snow"),
                LogoVariant.Christmas to (if (ru) "Новогодний" else "New Year"),
            ).forEach { (v, label) ->
                val sel = BrandLogoPrefs.variant == v
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .background(if (sel) skin.header else skin.surface, RoundedCornerShape(10.dp))
                        .border(
                            if (sel) 2.dp else 1.dp,
                            if (sel) skin.accent else skin.muted.copy(alpha = 0.25f),
                            RoundedCornerShape(10.dp),
                        )
                        .clickable { BrandLogoPrefs.variant = v }
                        .padding(8.dp),
                ) {
                    BrandLogoImage(modifier = Modifier.size(56.dp), variant = v)
                    Spacer(Modifier.height(6.dp))
                    Text(label, color = skin.onBackground, fontSize = 11.sp)
                }
            }
        }

        Text(
            if (ru) "Пакеты смайлов" else "Smiley packs",
            color = skin.muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 12.dp, top = 16.dp, bottom = 6.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .background(skin.surface, RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenPack)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PackAnimatedSmile(index = 1, size = 36.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(PackIcqAnimated.NAME, color = skin.onBackground, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("${PackIcqAnimated.COUNT} GIF", color = skin.muted, fontSize = 12.sp)
            }
            Text("›", color = skin.muted, fontSize = 20.sp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .background(skin.fieldBg, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (ru) "+ Добавить свой из памяти (скоро)" else "+ Add from storage (soon)",
                color = skin.muted,
                fontSize = 13.sp,
            )
        }
    }
}
