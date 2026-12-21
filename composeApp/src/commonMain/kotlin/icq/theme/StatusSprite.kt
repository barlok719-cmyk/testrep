package icq.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Neon status badge drawn in Canvas — no drawable resources (avoids launch crash).
 */
@Composable
fun StatusSprite(
    status: IcStatus,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    val fill = when (status) {
        IcStatus.Available -> Color(0xFF50DC5A)
        IcStatus.Away -> Color(0xFFFFAA28)
        IcStatus.Busy -> Color(0xFFE64646)
        IcStatus.Na -> Color(0xFF8C6EDC)
        IcStatus.Offline -> Color(0xFF5A5F69)
        else -> Color(0xFF7A8490)
    }
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        // soft glow
        drawCircle(color = fill.copy(alpha = 0.25f), radius = r * 0.95f, center = c)
        drawCircle(color = fill, radius = r * 0.72f, center = c)
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = r * 0.72f,
            center = c,
            style = Stroke(width = r * 0.08f),
        )
        val mark = r * 0.38f
        when (status) {
            IcStatus.Available -> {
                val p = Path().apply {
                    moveTo(c.x - mark * 0.7f, c.y)
                    lineTo(c.x - mark * 0.15f, c.y + mark * 0.65f)
                    lineTo(c.x + mark * 0.85f, c.y - mark * 0.55f)
                }
                drawPath(p, Color.White, style = Stroke(width = r * 0.14f, cap = StrokeCap.Round))
            }
            IcStatus.Away -> {
                drawCircle(Color.White, radius = mark * 0.85f, center = c, style = Stroke(width = r * 0.1f))
                drawLine(Color.White, c, Offset(c.x, c.y - mark * 0.55f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
                drawLine(Color.White, c, Offset(c.x + mark * 0.45f, c.y + mark * 0.25f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
            }
            IcStatus.Busy -> {
                drawLine(
                    Color.White,
                    Offset(c.x - mark * 0.75f, c.y),
                    Offset(c.x + mark * 0.75f, c.y),
                    strokeWidth = r * 0.16f,
                    cap = StrokeCap.Round,
                )
            }
            IcStatus.Na -> {
                drawLine(Color.White, Offset(c.x - mark * 0.55f, c.y - mark * 0.35f), Offset(c.x + mark * 0.35f, c.y - mark * 0.35f), strokeWidth = r * 0.08f)
                drawLine(Color.White, Offset(c.x + mark * 0.35f, c.y - mark * 0.35f), Offset(c.x - mark * 0.55f, c.y + mark * 0.15f), strokeWidth = r * 0.08f)
                drawLine(Color.White, Offset(c.x - mark * 0.55f, c.y + mark * 0.15f), Offset(c.x + mark * 0.35f, c.y + mark * 0.15f), strokeWidth = r * 0.08f)
            }
            IcStatus.Offline -> {
                drawLine(Color.White, Offset(c.x - mark * 0.55f, c.y - mark * 0.55f), Offset(c.x + mark * 0.55f, c.y + mark * 0.55f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(c.x + mark * 0.55f, c.y - mark * 0.55f), Offset(c.x - mark * 0.55f, c.y + mark * 0.55f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
            }
            else -> {
                drawRect(
                    Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(c.x - mark * 0.35f, c.y - mark * 0.12f),
                    size = Size(mark * 0.7f, mark * 0.24f),
                )
            }
        }
    }
}
