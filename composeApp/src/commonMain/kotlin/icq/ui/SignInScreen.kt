package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.account.AccountResult
import icq.account.AccountSession
import icq.brand.BrandLogoImage
import icq.i18n.appStrings
import icq.net.NetworkSession
import icq.settings.SettingsLocator
import icq.theme.appSkin
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(
    onContinue: () -> Unit,
    onOpenRegister: () -> Unit = {},
    onOpenAtlas: () -> Unit = {},
    onOpenPack: () -> Unit = {},
) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale.name == "Ru"
    val scope = rememberCoroutineScope()

    var login by remember { mutableStateOf("demo@zombiq.local") }
    var password by remember { mutableStateOf("demo") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = skin.onBackground,
        unfocusedTextColor = skin.onBackground,
        focusedBorderColor = skin.accent,
        unfocusedBorderColor = skin.muted.copy(alpha = 0.4f),
        focusedLabelColor = skin.accent,
        unfocusedLabelColor = skin.muted,
        cursorColor = skin.accent,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(skin.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        BrandLogoImage(modifier = Modifier.size(96.dp))
        Spacer(Modifier.height(12.dp))
        Text("ZombiQ", color = skin.onBackground, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(
            if (ru) "Вход в аккаунт" else "Sign in",
            color = skin.muted,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 20.dp),
        )

        OutlinedTextField(
            value = login,
            onValueChange = { login = it; error = null },
            label = { Text(if (ru) "Email или UIN" else "Email or UIN") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text(if (ru) "Пароль" else "Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
        )

        error?.let {
            Text(it, color = skin.danger, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        }

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                if (busy) return@Button
                busy = true
                error = null
                scope.launch {
                    when (val acc = AccountSession.login(login.trim(), password)) {
                        is AccountResult.Err -> {
                            error = acc.message
                            busy = false
                        }
                        is AccountResult.Ok -> {
                            val uin = acc.value.account.publicUin
                            SettingsLocator.settings.update {
                                it.copy(displayName = acc.value.account.displayName.ifBlank { it.displayName })
                            }
                            val ok = NetworkSession.connect(uin, password)
                            busy = false
                            if (ok) onContinue()
                            else {
                                AccountSession.logout()
                                error = if (ru) "Сеть: не удалось войти" else "Network sign-in failed"
                            }
                        }
                    }
                }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = skin.accent),
        ) {
            Text(
                if (busy) (if (ru) "Вход…" else "Signing in…")
                else (if (ru) "Войти" else "Sign in"),
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
            )
        }

        TextButton(onClick = onOpenRegister) {
            Text(
                if (ru) "Создать аккаунт" else "Create account",
                color = skin.accent,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            if (ru) "Демо: demo@zombiq.local / demo (UIN 123456)" else "Demo: demo@zombiq.local / demo",
            color = skin.muted,
            fontSize = 11.sp,
        )
    }
}
