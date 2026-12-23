package icq.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.settings.SettingsLocator
import icq.settings.UserSettings
import icq.theme.AtlasSprite
import icq.theme.EmoticonSprite
import icq.theme.IcAtlas
import icq.theme.IcEmoticon
import icq.theme.IcStatus
import icq.theme.StatusSprite
import icq.theme.rememberIcons16Atlas

private val Bg = Color(0xFF0D1B2A)
private val HeaderBg = Color(0xFF1B3A5F)
private val Card = Color(0xFF152A40)
private val Accent = Color(0xFF7EB5E6)
private val Muted = Color(0xFF8BA3B8)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AtlasGalleryScreen(onBack: () -> Unit) {
    var hint by remember {
        mutableStateOf("Нажми статус — станет твоим. Смайл/иконка — только просмотр.")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg),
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
                "Тема (атлас)",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            )
        }

        Text(
            text = hint,
            color = Accent,
            fontSize = 12.sp,
            modifier = Modifier
                .fillMaxWidth()
                .background(Card)
                .padding(12.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Статусы — нажми, чтобы выбрать свой", color = Muted, fontSize = 13.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                UserSettings.selectableStatuses.forEach { st ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .background(Card, RoundedCornerShape(8.dp))
                            .clickable {
                                SettingsLocator.settings.update { it.copy(status = st) }
                                hint = "Статус: ${st.name} (сохранён)"
                            }
                            .padding(10.dp),
                    ) {
                        StatusSprite(status = st, size = 28.dp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(st.name, color = Color.White, fontSize = 10.sp)
                    }
                }
            }

            Text("Все статусы темы (просмотр)", color = Muted, fontSize = 13.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IcStatus.entries.forEach { st ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { hint = "Иконка статуса: ${st.name}" }
                            .padding(4.dp),
                    ) {
                        StatusSprite(status = st, size = 24.dp)
                        Text(st.name, color = Muted, fontSize = 8.sp)
                    }
                }
            }

            Text("Смайлы темы (${IcAtlas.EMOTICON_COUNT})", color = Muted, fontSize = 13.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IcEmoticon.All.forEach { emot ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                hint = "Смайл: ${emot.resourceName}"
                            }
                            .border(1.dp, Color(0x33445566), RoundedCornerShape(4.dp))
                            .padding(4.dp),
                    ) {
                        EmoticonSprite(index = emot.index, size = 28.dp)
                    }
                }
            }

            Text("Иконки 16×16", color = Muted, fontSize = 13.sp)
            val iconsAtlas = rememberIcons16Atlas()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IcAtlas.icons16.frames.forEach { (name, frame) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { hint = "Иконка: $name" }
                            .padding(4.dp),
                    ) {
                        if (iconsAtlas != null) {
                            AtlasSprite(atlas = iconsAtlas, frame = frame, size = 24.dp)
                        } else {
                            Canvas(modifier = Modifier.size(24.dp)) {
                                drawCircle(Color(0xFF7EB5E6), radius = size.minDimension / 2.4f)
                            }
                        }
                        Text(name, color = Muted, fontSize = 8.sp)
                    }
                }
            }

            Text(
                "Это спрайты старой темы ICQ. Полная смена оболочки — позже.",
                color = Muted,
                fontSize = 11.sp,
            )
        }
    }
}
