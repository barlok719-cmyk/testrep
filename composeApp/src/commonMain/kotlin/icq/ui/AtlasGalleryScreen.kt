package icq.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.theme.IcAtlas
import icq.theme.IcEmoticon
import icq.theme.IcStatus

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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IcEmoticon.All.forEach { emot ->
                    FrameChip(label = emot.resourceName, meta = emot.frame.let { "${it.x},${it.y}" })
                }
            }

            Text("Statuses (${IcStatus.entries.size})", fontSize = 18.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IcStatus.entries.forEach { st ->
                    FrameChip(label = st.name, meta = st.resourceName)
                }
            }

            Text("Atlas files", fontSize = 18.sp)
            Text(
                text = buildString {
                    appendLine("emoticons: ${IcAtlas.emoticons.columns}x${IcAtlas.emoticons.rows} cell=${IcAtlas.emoticons.cell}")
                    appendLine("statuses:  ${IcAtlas.statuses.columns}x${IcAtlas.statuses.rows}")
                    appendLine("icons16:   ${IcAtlas.icons16.frames.size} frames")
                },
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun FrameChip(label: String, meta: String) {
    Card(modifier = Modifier.size(width = 96.dp, height = 56.dp)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(PaddingValues(8.dp)),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(label, fontSize = 11.sp, maxLines = 1)
            Text(meta, fontSize = 9.sp, maxLines = 1)
        }
    }
}
