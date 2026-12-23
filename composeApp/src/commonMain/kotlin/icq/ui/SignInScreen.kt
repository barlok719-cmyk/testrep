package icq.ui

import androidx.compose.foundation.background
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
import icq.net.NetworkSession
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
    var uin by remember { mutableStateOf("123456") }
    var password by remember { mutableStateOf("") }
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
            Text("ZombiQ", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = skin.accent)
            Text("Classic ICQ spirit", fontSize = 14.sp, color = skin.muted)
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
                label = { Text("UIN / email") },
                singleLine = true,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password (пусто ок, fail = ошибка)") },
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
                            val ok = NetworkSession.connect(uin, password)
                            busy = false
                            if (ok) onContinue() else error = NetworkSession.lastError ?: "Ошибка входа"
                        } catch (t: Throwable) {
                            busy = false
                            error = t.message ?: "Crash on connect"
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
            ) { Text(if (busy) "Подключение…" else "Sign In") }
            TextButton(onClick = onOpenPack, enabled = !busy) { Text("Smiley pack", color = skin.accent) }
            TextButton(onClick = onOpenAtlas, enabled = !busy) { Text("Theme atlas", color = skin.accent) }
            Spacer(modifier = Modifier.height(8.dp))
            Text("AES-GCM loopback · fail = 401", fontSize = 12.sp, color = skin.muted)
        }
    }
}
