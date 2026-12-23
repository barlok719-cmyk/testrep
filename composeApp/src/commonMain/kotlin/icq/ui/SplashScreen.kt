package icq.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    val bg = Color(0xFF0A0A12)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A0A12), Color(0xFF12182A), Color(0xFF0A0A12))),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Neon zombie-flower mark (placeholder until compose resource logo wires in)
            Canvas(modifier = Modifier.size(120.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.28f
                val neon = Color(0xFF39FF14)
                val purple = Color(0xFFB026FF)
                // petals
                for (i in 0 until 8) {
                    val a = (i / 8f) * (Math.PI * 2).toFloat()
                    val px = cx + kotlin.math.cos(a) * r * 1.35f
                    val py = cy + kotlin.math.sin(a) * r * 1.35f
                    drawCircle(color = purple.copy(alpha = 0.55f), radius = r * 0.42f, center = Offset(px, py))
                    drawCircle(
                        color = neon.copy(alpha = 0.9f),
                        radius = r * 0.42f,
                        center = Offset(px, py),
                        style = Stroke(width = 3f),
                    )
                }
                drawCircle(color = Color(0xFF1A1A24), radius = r * 0.9f, center = Offset(cx, cy))
                drawCircle(color = neon, radius = r * 0.9f, center = Offset(cx, cy), style = Stroke(width = 4f))
                // simple face
                drawCircle(color = neon, radius = 4f, center = Offset(cx - r * 0.28f, cy - r * 0.12f))
                drawCircle(color = neon, radius = 4f, center = Offset(cx + r * 0.28f, cy - r * 0.12f))
                val mouth = Path().apply {
                    moveTo(cx - r * 0.3f, cy + r * 0.25f)
                    quadraticBezierTo(cx, cy + r * 0.45f, cx + r * 0.3f, cy + r * 0.25f)
                }
                drawPath(mouth, color = neon, style = Stroke(width = 3f))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                "ZombiQ",
                color = Color(0xFF39FF14),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "дух классического ICQ",
                color = Color(0xFF9AA3B5),
                fontSize = 13.sp,
            )
        }
    }
}
