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
 * Neon status badge (Canvas). Default size enlarged for readability.
 */
@Composable
fun StatusSprite(
    status: IcStatus,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
) {
    val fill = when (status) {
        IcStatus.Available, IcStatus.FreeForChat -> Color(0xFF50DC5A)
        IcStatus.Away, IcStatus.Lunch -> Color(0xFFFFAA28)
        IcStatus.Busy, IcStatus.Occupied, IcStatus.Angry -> Color(0xFFE64646)
        IcStatus.Na, IcStatus.Dnd, IcStatus.Meeting -> Color(0xFF8C6EDC)
        IcStatus.Invisible -> Color(0xFF5BC0DE)
        IcStatus.Offline -> Color(0xFF5A5F69)
        IcStatus.Depression, IcStatus.Sick -> Color(0xFF6B9BD1)
        IcStatus.AtHome -> Color(0xFF7EC8A3)
        IcStatus.AtWork -> Color(0xFF5B9BD5)
    }
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(color = fill.copy(alpha = 0.28f), radius = r * 0.98f, center = c)
        drawCircle(color = fill, radius = r * 0.74f, center = c)
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = r * 0.74f,
            center = c,
            style = Stroke(width = r * 0.09f),
        )
        val mark = r * 0.4f
        when (status) {
            IcStatus.Available, IcStatus.FreeForChat -> {
                val p = Path().apply {
                    moveTo(c.x - mark * 0.7f, c.y)
                    lineTo(c.x - mark * 0.12f, c.y + mark * 0.68f)
                    lineTo(c.x + mark * 0.88f, c.y - mark * 0.55f)
                }
                drawPath(p, Color.White, style = Stroke(width = r * 0.15f, cap = StrokeCap.Round))
            }
            IcStatus.Away, IcStatus.Lunch -> {
                drawCircle(Color.White, radius = mark * 0.88f, center = c, style = Stroke(width = r * 0.11f))
                drawLine(Color.White, c, Offset(c.x, c.y - mark * 0.58f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
                drawLine(Color.White, c, Offset(c.x + mark * 0.48f, c.y + mark * 0.22f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
            }
            IcStatus.Busy, IcStatus.Occupied -> {
                drawLine(
                    Color.White,
                    Offset(c.x - mark * 0.78f, c.y),
                    Offset(c.x + mark * 0.78f, c.y),
                    strokeWidth = r * 0.18f,
                    cap = StrokeCap.Round,
                )
            }
            IcStatus.Na -> {
                drawLine(Color.White, Offset(c.x - mark * 0.55f, c.y - mark * 0.35f), Offset(c.x + mark * 0.35f, c.y - mark * 0.35f), strokeWidth = r * 0.09f)
                drawLine(Color.White, Offset(c.x + mark * 0.35f, c.y - mark * 0.35f), Offset(c.x - mark * 0.55f, c.y + mark * 0.15f), strokeWidth = r * 0.09f)
                drawLine(Color.White, Offset(c.x - mark * 0.55f, c.y + mark * 0.15f), Offset(c.x + mark * 0.35f, c.y + mark * 0.15f), strokeWidth = r * 0.09f)
            }
            IcStatus.Dnd -> {
                drawCircle(Color.White, radius = mark * 0.75f, center = c, style = Stroke(width = r * 0.1f))
                drawLine(
                    Color.White,
                    Offset(c.x - mark * 0.55f, c.y),
                    Offset(c.x + mark * 0.55f, c.y),
                    strokeWidth = r * 0.14f,
                    cap = StrokeCap.Round,
                )
            }
            IcStatus.Invisible -> {
                drawCircle(Color.White.copy(alpha = 0.35f), radius = mark * 0.9f, center = c, style = Stroke(width = r * 0.1f))
                drawCircle(Color.White.copy(alpha = 0.9f), radius = mark * 0.35f, center = c)
            }
            IcStatus.Offline -> {
                drawLine(Color.White, Offset(c.x - mark * 0.55f, c.y - mark * 0.55f), Offset(c.x + mark * 0.55f, c.y + mark * 0.55f), strokeWidth = r * 0.15f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(c.x + mark * 0.55f, c.y - mark * 0.55f), Offset(c.x - mark * 0.55f, c.y + mark * 0.55f), strokeWidth = r * 0.15f, cap = StrokeCap.Round)
            }
            IcStatus.Depression, IcStatus.Sick -> {
                // soft down curve (sad)
                val p = Path().apply {
                    moveTo(c.x - mark * 0.55f, c.y + mark * 0.15f)
                    quadraticTo(c.x, c.y + mark * 0.55f, c.x + mark * 0.55f, c.y + mark * 0.15f)
                }
                drawPath(p, Color.White, style = Stroke(width = r * 0.1f, cap = StrokeCap.Round))
                drawCircle(Color.White, radius = r * 0.06f, center = Offset(c.x - mark * 0.28f, c.y - mark * 0.25f))
                drawCircle(Color.White, radius = r * 0.06f, center = Offset(c.x + mark * 0.28f, c.y - mark * 0.25f))
            }
            IcStatus.Angry -> {
                drawLine(Color.White, Offset(c.x - mark * 0.45f, c.y - mark * 0.35f), Offset(c.x - mark * 0.15f, c.y - mark * 0.15f), strokeWidth = r * 0.08f)
                drawLine(Color.White, Offset(c.x + mark * 0.45f, c.y - mark * 0.35f), Offset(c.x + mark * 0.15f, c.y - mark * 0.15f), strokeWidth = r * 0.08f)
                val p = Path().apply {
                    moveTo(c.x - mark * 0.5f, c.y + mark * 0.35f)
                    quadraticTo(c.x, c.y + mark * 0.05f, c.x + mark * 0.5f, c.y + mark * 0.35f)
                }
                drawPath(p, Color.White, style = Stroke(width = r * 0.1f, cap = StrokeCap.Round))
            }
            IcStatus.AtHome -> {
                // simple house roof
                val p = Path().apply {
                    moveTo(c.x, c.y - mark * 0.65f)
                    lineTo(c.x - mark * 0.65f, c.y)
                    lineTo(c.x + mark * 0.65f, c.y)
                    close()
                }
                drawPath(p, Color.White)
                drawRect(
                    Color.White,
                    topLeft = Offset(c.x - mark * 0.35f, c.y),
                    size = Size(mark * 0.7f, mark * 0.45f),
                )
            }
            IcStatus.AtWork, IcStatus.Meeting -> {
                drawRect(
                    Color.White,
                    topLeft = Offset(c.x - mark * 0.55f, c.y - mark * 0.15f),
                    size = Size(mark * 1.1f, mark * 0.55f),
                )
                drawRect(
                    Color.White,
                    topLeft = Offset(c.x - mark * 0.25f, c.y - mark * 0.45f),
                    size = Size(mark * 0.5f, mark * 0.3f),
                )
            }
        }
    }
}
