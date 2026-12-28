package icq.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import icq.i18n.appStrings
import icq.net.NetworkSession
import icq.settings.SettingsLocator
import icq.theme.appSkin
import kotlinx.coroutines.launch

/**
 * Registration: email + password + name → system assigns public UIN.
 */
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    onBackToLogin: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale.name == "Ru"
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var password2 by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var assignedUin by remember { mutableStateOf<String?>(null) }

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
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.align(Alignment.Start),
        ) {
            Text("← " + if (ru) "Ко входу" else "Back to sign in", color = skin.accent)
        }

        Text(
            if (ru) "Регистрация" else "Create account",
            color = skin.onBackground,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
        )
        Text(
            if (ru)
                "Укажите email и пароль. Публичный UIN выдаст система — он появится в профиле."
            else
                "Enter email and password. A public UIN is assigned automatically.",
            color = skin.muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; error = null },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(if (ru) "Имя (ник)" else "Display name") },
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
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password2,
            onValueChange = { password2 = it; error = null },
            label = { Text(if (ru) "Пароль ещё раз" else "Confirm password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
        )

        error?.let {
            Text(it, color = skin.danger, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        }
        assignedUin?.let {
            Text(
                if (ru) "Ваш UIN: $it" else "Your UIN: $it",
                color = skin.accent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 12.dp),
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (busy) return@Button
                when {
                    email.isBlank() -> error = if (ru) "Введите email" else "Enter email"
                    password != password2 -> error = if (ru) "Пароли не совпадают" else "Passwords do not match"
                    password.length < 4 -> error = if (ru) "Пароль слишком короткий" else "Password too short"
                    else -> {
                        busy = true
                        error = null
                        scope.launch {
                            when (val reg = AccountSession.register(email, password, name)) {
                                is AccountResult.Err -> {
                                    error = reg.message
                                    busy = false
                                }
                                is AccountResult.Ok -> {
                                    val uin = reg.value.account.publicUin
                                    assignedUin = uin
                                    SettingsLocator.settings.update {
                                        it.copy(displayName = reg.value.account.displayName)
                                    }
                                    // Network session with assigned UIN (mock password still needed for protocol)
                                    val ok = NetworkSession.connect(uin, password)
                                    busy = false
                                    if (ok) onRegistered()
                                    else {
                                        error = if (ru)
                                            "Аккаунт создан (UIN $uin), но сеть не подключилась"
                                        else
                                            "Account created (UIN $uin), network failed"
                                    }
                                }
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
                if (busy) (if (ru) "Создаём…" else "Creating…")
                else (if (ru) "Создать аккаунт" else "Create account"),
                color = skin.onBackground,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Text(
            if (ru)
                "Пока без письма на почту (Mock). На сервере сюда добавится подтверждение email."
            else
                "No email verification yet (Mock). Real server will add verification.",
            color = skin.muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}
