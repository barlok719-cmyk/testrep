package icq.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.packs.PackIcqAnimated
import icq.packs.PackSmileySprite
import icq.resources.Res
import icq.resources.pack_icq_animated_preview
import org.jetbrains.compose.resources.imageResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PackPreviewScreen(onBack: () -> Unit) {
    val atlas = imageResource(Res.drawable.pack_icq_animated_preview)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(PackIcqAnimated.NAME) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Text("←") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "${PackIcqAnimated.COUNT} smileys · first frame preview (GIF animation later)",
                fontSize = 12.sp,
                color = Color(0xFF8BA3B8),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PackIcqAnimated.entries.forEach { entry ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(2.dp),
                    ) {
                        PackSmileySprite(
                            atlas = atlas,
                            entry = entry,
                            size = 44.dp,
                            modifier = Modifier.border(1.dp, Color(0x33445566)),
                        )
                        Text(
                            text = entry.codes.firstOrNull().orEmpty(),
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
