package icq.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppSkin(
    val id: String,
    val name: String,
    val description: String,
    val background: Color,
    val header: Color,
    val surface: Color,
    val row: Color,
    val accent: Color,
    val muted: Color,
    val onBackground: Color,
    val unread: Color,
    val bubbleIn: Color,
    val bubbleOut: Color,
    val danger: Color,
    val fieldBg: Color,
)

object BuiltinSkins {
    val classicDark = AppSkin(
        id = "classic_dark",
        name = "Classic Dark",
        description = "Тёмная оболочка ZombiQ",
        background = Color(0xFF0D1B2A),
        header = Color(0xFF1B3A5F),
        surface = Color(0xFF152A40),
        row = Color(0xFF0F2030),
        accent = Color(0xFF7EB5E6),
        muted = Color(0xFF8BA3B8),
        onBackground = Color(0xFFE8E8E8),
        unread = Color(0xFFE8A838),
        bubbleIn = Color(0xFF1A3050),
        bubbleOut = Color(0xFF2A4A6A),
        danger = Color(0xFFE86A5A),
        fieldBg = Color(0xFF0A1520),
    )

    val icqBlue = AppSkin(
        id = "icq_blue",
        name = "ICQ Blue",
        description = "Синяя классика в духе ICQ 2000-х",
        background = Color(0xFF1A2B4A),
        header = Color(0xFF2B5AA8),
        surface = Color(0xFF243A66),
        row = Color(0xFF1E3358),
        accent = Color(0xFF9EC9FF),
        muted = Color(0xFFA0B4D0),
        onBackground = Color(0xFFF0F4FA),
        unread = Color(0xFFFFC107),
        bubbleIn = Color(0xFF2A4570),
        bubbleOut = Color(0xFF3A6AAA),
        danger = Color(0xFFFF6B6B),
        fieldBg = Color(0xFF152240),
    )

    val graphite = AppSkin(
        id = "graphite",
        name = "Graphite",
        description = "Серый минимализм",
        background = Color(0xFF1A1A1A),
        header = Color(0xFF2C2C2C),
        surface = Color(0xFF252525),
        row = Color(0xFF222222),
        accent = Color(0xFFB0B0B0),
        muted = Color(0xFF888888),
        onBackground = Color(0xFFECECEC),
        unread = Color(0xFFD4A017),
        bubbleIn = Color(0xFF2A2A2A),
        bubbleOut = Color(0xFF3A3A3A),
        danger = Color(0xFFCF6679),
        fieldBg = Color(0xFF141414),
    )

    val nightGreen = AppSkin(
        id = "night_green",
        name = "Night Green",
        description = "Тёмно-зелёный акцент",
        background = Color(0xFF0D1A14),
        header = Color(0xFF1B3D2F),
        surface = Color(0xFF152A22),
        row = Color(0xFF0F2018),
        accent = Color(0xFF7EC8A3),
        muted = Color(0xFF8BA89A),
        onBackground = Color(0xFFE6F0EA),
        unread = Color(0xFFE8C547),
        bubbleIn = Color(0xFF1A3028),
        bubbleOut = Color(0xFF2A4A3A),
        danger = Color(0xFFE87A6A),
        fieldBg = Color(0xFF0A1510),
    )

    val all: List<AppSkin> = listOf(classicDark, icqBlue, graphite, nightGreen)

    fun byId(id: String): AppSkin = all.find { it.id == id } ?: classicDark
}

val LocalAppSkin = staticCompositionLocalOf { BuiltinSkins.classicDark }

val appSkin: AppSkin
    @Composable
    @ReadOnlyComposable
    get() = LocalAppSkin.current
