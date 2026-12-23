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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.i18n.appStrings
import icq.log.InMemoryAppLogger
import icq.log.LogLevel
import icq.log.LogLocator
import icq.theme.appSkin

@Composable
fun LogScreen(
    onBack: () -> Unit,
    logger: InMemoryAppLogger = LogLocator.logger,
) {
    val skin = appSkin
    val s = appStrings
    val entries = logger.observable().asReversed()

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
                "${s.logTitle} (${logger.entries.size})",
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = { logger.clear() }) {
                Text(s.logClear, color = skin.muted, fontSize = 12.sp)
            }
        }

        if (entries.isEmpty()) {
            Text(
                s.logEmpty,
                color = skin.muted,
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
                        LogLevel.Error -> skin.danger
                        LogLevel.Warn -> skin.unread
                        LogLevel.Info -> skin.muted
                        LogLevel.Debug -> skin.muted.copy(alpha = 0.7f)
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
