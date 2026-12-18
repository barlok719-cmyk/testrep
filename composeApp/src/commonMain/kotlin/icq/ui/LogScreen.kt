package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.log.InMemoryAppLogger
import icq.log.LogLevel
import icq.log.LogLocator

@Composable
fun LogScreen(
    onBack: () -> Unit,
    logger: InMemoryAppLogger = LogLocator.logger,
) {
    val entries = logger.observable().asReversed()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A121C)),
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
            Text(
                "Лог (${logger.entries.size})",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { logger.clear() }) {
                Text("Очистить", color = Color(0xFF8BA3B8), fontSize = 12.sp)
            }
        }

        if (entries.isEmpty()) {
            Text(
                "Пока пусто. Действия в чате появятся здесь.",
                color = Color(0xFF6B7C8A),
                fontSize = 13.sp,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(8.dp),
            ) {
                items(entries, key = { it.id }) { e ->
                    val color = when (e.level) {
                        LogLevel.Error -> Color(0xFFFF8A80)
                        LogLevel.Warn -> Color(0xFFFFCC80)
                        LogLevel.Info -> Color(0xFFB0BEC5)
                        LogLevel.Debug -> Color(0xFF78909C)
                    }
                    Text(
                        text = e.format(),
                        color = color,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                    )
                }
            }
        }
    }
}
