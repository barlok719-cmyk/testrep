package icq.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.theme.AtlasSprite
import icq.theme.EmoticonSprite
import icq.theme.IcAtlas
import icq.theme.IcEmoticon
import icq.theme.IcStatus
import icq.theme.StatusSprite
import icq.theme.rememberIcons16Atlas

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AtlasGalleryScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Theme atlas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Emoticons (${IcAtlas.EMOTICON_COUNT})", fontSize = 18.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IcEmoticon.All.forEach { emot ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        EmoticonSprite(
                            index = emot.index,
                            size = 40.dp,
                            modifier = Modifier.border(1.dp, Color(0x33445566)),
                        )
                        Text(emot.resourceName, fontSize = 9.sp)
                    }
                }
            }

            Text("Statuses (${IcStatus.entries.size})", fontSize = 18.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IcStatus.entries.forEach { st ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        StatusSprite(status = st, size = 36.dp)
                        Text(st.name, fontSize = 9.sp)
                    }
                }
            }

            Text("Icons 16×16 (${IcAtlas.icons16.frames.size})", fontSize = 18.sp)
            val iconsAtlas = rememberIcons16Atlas()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IcAtlas.icons16.frames.forEach { (name, frame) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AtlasSprite(
                            atlas = iconsAtlas,
                            frame = frame,
                            size = 36.dp,
                        )
                        Text(name, fontSize = 9.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = buildString {
                    appendLine("emoticons sheet: ${IcAtlas.emoticons.columns}×${IcAtlas.emoticons.rows}")
                    appendLine("statuses sheet:  ${IcAtlas.statuses.columns}×${IcAtlas.statuses.rows}")
                    appendLine("FilterQuality.None — pixel-perfect scale")
                },
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )
        }
    }
}
