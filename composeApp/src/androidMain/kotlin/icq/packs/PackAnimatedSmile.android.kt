package icq.packs

import android.os.Build
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest

@Composable
actual fun PackAnimatedSmile(
    index: Int,
    modifier: Modifier,
    size: Dp,
) {
    val context = LocalContext.current
    val safe = index.coerceIn(0, PackIcqAnimated.COUNT - 1)
    val file = PackIcqAnimated.letterPairFile(safe)
    val data = "file:///android_asset/smiles/$file"

    val imageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(data)
            .crossfade(false)
            .build(),
        contentDescription = file,
        imageLoader = imageLoader,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size),
    )
}
