package icq.brand

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Logo variants without text (user assets). */
enum class LogoVariant(val id: String) {
    Normal("normal"),
    Snow("snow"),
    Christmas("christmas"),
    ;

    companion object {
        fun fromId(id: String): LogoVariant =
            entries.find { it.id == id } ?: Normal
    }
}

object BrandLogoPrefs {
    @Volatile
    var variant: LogoVariant = LogoVariant.Normal
}

/** App logo mark (splash / sign-in). Platform provides the bitmap source. */
@Composable
expect fun BrandLogoImage(
    modifier: Modifier = Modifier,
    variant: LogoVariant = BrandLogoPrefs.variant,
)
