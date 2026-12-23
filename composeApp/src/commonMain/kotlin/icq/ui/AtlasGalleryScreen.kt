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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.settings.SettingsLocator
import icq.settings.UserSettings
import icq.theme.EmoticonSprite
import icq.theme.IcEmoticon
import icq.theme.StatusSprite
import icq.theme.appSkin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AtlasGalleryScreen(onBack: () -> Unit) {
    val skin = appSkin
    var hint by remember {
        mutableStateOf("Нажми статус — станет твоим.")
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
            Text(
                "Статусы и смайлы",
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }

        Text(
            text = hint,
            color = skin.accent,
            fontSize = 12.sp,
            modifier = Modifier
                .fillMaxWidth()
                .background(skin.surface)
                .padding(12.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Выбери свой статус", color = skin.muted, fontSize = 13.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                UserSettings.selectableStatuses.forEach { st ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(skin.surface, RoundedCornerShape(10.dp))
                            .clickable {
                                SettingsLocator.settings.update { it.copy(status = st) }
                                hint = "Статус: ${st.labelRu} (сохранён)"
                            }
                            .padding(12.dp),
                    ) {
                        StatusSprite(status = st, size = 40.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(st.labelRu, color = skin.onBackground, fontSize = 11.sp)
                    }
                }
            }

            Text("Смайлы темы (превью)", color = skin.muted, fontSize = 13.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IcEmoticon.All.forEach { emot ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { hint = "Смайл: ${emot.resourceName}" }
                            .border(1.dp, skin.muted.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(4.dp),
                    ) {
                        EmoticonSprite(index = emot.index, size = 32.dp)
                    }
                }
            }
        }
    }
}
