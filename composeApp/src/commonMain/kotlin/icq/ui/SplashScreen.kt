package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import icq.account.AccountResult
import icq.account.AccountSession
import icq.brand.BrandLogoImage
import icq.net.NetworkSession
import icq.settings.SettingsLocator
import kotlinx.coroutines.delay

/**
 * TikTok-style splash: logo only.
 * If a session was saved — restore account + network and go to chats;
 * otherwise go to sign-in.
 */
@Composable
fun SplashScreen(
    onGoContacts: () -> Unit,
    onGoSignIn: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(1200)
        when (val restored = AccountSession.restore()) {
            is AccountResult.Ok -> {
                val acc = restored.value.account
                SettingsLocator.settings.update {
                    it.copy(displayName = acc.displayName.ifBlank { it.displayName })
                }
                // Session resume: no user password stored — synthetic key for Loopback crypto only
                val sessionKey = "session:${restored.value.token.value}"
                val ok = NetworkSession.connect(acc.publicUin, sessionKey)
                if (ok) onGoContacts() else onGoSignIn()
            }
            is AccountResult.Err -> onGoSignIn()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000)),
        contentAlignment = Alignment.Center,
    ) {
        BrandLogoImage(modifier = Modifier.size(220.dp))
    }
}
