package icq.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.i18n.AppLocale
import icq.i18n.appStrings
import icq.account.AccountResult
import icq.resources.Res
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.size
import icq.account.AccountSession
import icq.net.NetworkSession
import icq.settings.InMemorySettingsStore
import icq.settings.PersistentSettingsStore
import icq.settings.SettingsLocator
import icq.theme.IcStatus
import icq.theme.StatusSprite
import icq.theme.appSkin
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
    onContinue: () -> Unit,
    onOpenAtlas: () -> Unit,
    onOpenPack: () -> Unit = {},
) {
    val skin = appSkin
    val s = appStrings
    val store = SettingsLocator.settings
    val live = when (store) {
        is PersistentSettingsStore -> store.current
        is InMemorySettingsStore -> store.current
        else -> store.get()
    }

    var uin by remember { mutableStateOf("123456") }
    var password by remember { mutableStateOf("demo") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(Res.drawable.zombiq_logo),
                contentDescription = "ZombiQ",
                modifier = Modifier.size(88.dp),
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("ZombiQ", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = skin.accent)
            Text(s.appTagline, fontSize = 14.sp, color = skin.muted)
            Spacer(modifier = Modifier.height(12.dp))

            // Language toggle on main screen
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(AppLocale.Ru to "RU", AppLocale.En to "EN").forEach { (loc, label) ->
                    val sel = live.locale == loc
                    Text(
                        text = label,
                        color = if (sel) skin.onBackground else skin.muted,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .background(
                                if (sel) skin.header else skin.surface,
                                RoundedCornerShape(6.dp),
                            )
                            .border(
                                if (sel) 2.dp else 1.dp,
                                if (sel) skin.accent else skin.muted.copy(alpha = 0.3f),
                                RoundedCornerShape(6.dp),
                            )
                            .clickable { store.update { it.copy(locale = loc) } }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusSprite(IcStatus.Available, size = 32.dp)
                StatusSprite(IcStatus.Away, size = 32.dp)
                StatusSprite(IcStatus.Busy, size = 32.dp)
                StatusSprite(IcStatus.Sick, size = 32.dp)
                StatusSprite(IcStatus.Offline, size = 32.dp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = uin,
                onValueChange = { uin = it },
                label = { Text(s.uinLabel) },
                singleLine = true,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(s.passwordLabel) },
                singleLine = true,
                enabled = !busy,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            if (error != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = error!!, color = skin.danger, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            // 1) Account contract (ТЗ §17) — independent of Mock/Loopback network
                            when (val acc = AccountSession.login(uin, password)) {
                                is AccountResult.Err -> {
                                    busy = false
                                    error = acc.message
                                    return@launch
                                }
                                is AccountResult.Ok -> Unit
                            }
                            // 2) Network session (Mock / Loopback / Real)
                            val ok = NetworkSession.connect(uin, password)
                            busy = false
                            if (ok) onContinue() else {
                                error = NetworkSession.lastError ?: s.signInError
                                AccountSession.logout()
                            }
                        } catch (t: Throwable) {
                            busy = false
                            error = t.message ?: s.signInError
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
            ) { Text(if (busy) s.connecting else s.signIn) }
            TextButton(onClick = onOpenPack, enabled = !busy) { Text(s.smileyPack, color = skin.accent) }
            TextButton(onClick = onOpenAtlas, enabled = !busy) { Text(s.themeAtlas, color = skin.accent) }
            Spacer(modifier = Modifier.height(8.dp))
            Text(s.loopbackHint, fontSize = 12.sp, color = skin.muted)
        }
    }
}
