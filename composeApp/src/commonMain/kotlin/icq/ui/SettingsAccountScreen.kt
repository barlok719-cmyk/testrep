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
import androidx.compose.material3.AlertDialog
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

@Composable
fun SettingsAccountScreen(
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    val skin = appSkin
    val s = appStrings
    val ru = s.locale.name == "Ru"
    val scope = rememberCoroutineScope()
    val session = AccountSession.current

    var nameDraft by remember(session?.account?.displayName) {
        mutableStateOf(session?.account?.displayName ?: "")
    }
    var curPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var newPw2 by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf<String?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var confirmExit by remember { mutableStateOf(false) }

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
            .verticalScroll(rememberScrollState()),
    ) {
        RowHeader(title = if (ru) "Аккаунт" else "Account", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(skin.surface, RoundedCornerShape(12.dp))
                .padding(14.dp),
        ) {
            Label(if (ru) "Публичный UIN" else "Public UIN")
            Text(
                session?.account?.publicUin ?: "—",
                color = skin.accent,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                if (ru) "Выдаётся при регистрации, не меняется" else "Assigned at registration",
                color = skin.muted,
                fontSize = 11.sp,
            )

            Spacer(Modifier.height(12.dp))
            Label("Email")
            Text(
                session?.account?.email?.ifBlank { "—" } ?: "—",
                color = skin.onBackground,
                fontSize = 16.sp,
            )

            Spacer(Modifier.height(8.dp))
            Text(NetworkSession.statusText, color = skin.muted, fontSize = 12.sp)
        }

        Text(
            if (ru) "Имя в профиле" else "Display name",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp),
        )
        OutlinedTextField(
            value = nameDraft,
            onValueChange = { nameDraft = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            singleLine = true,
            colors = fieldColors,
        )
        Button(
            onClick = {
                scope.launch {
                    when (val r = AccountSession.updateDisplayName(nameDraft)) {
                        is AccountResult.Ok -> {
                            SettingsLocator.settings.update { it.copy(displayName = r.value.displayName) }
                            msg = if (ru) "Имя сохранено" else "Name saved"
                            err = null
                        }
                        is AccountResult.Err -> {
                            err = r.message
                            msg = null
                        }
                    }
                }
            },
            modifier = Modifier.padding(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = skin.header),
        ) {
            Text(if (ru) "Сохранить имя" else "Save name", color = skin.accent)
        }

        Text(
            if (ru) "Смена пароля" else "Change password",
            color = skin.muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp),
        )
        OutlinedTextField(
            value = curPw,
            onValueChange = { curPw = it },
            label = { Text(if (ru) "Текущий пароль" else "Current password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            colors = fieldColors,
        )
        OutlinedTextField(
            value = newPw,
            onValueChange = { newPw = it },
            label = { Text(if (ru) "Новый пароль" else "New password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            colors = fieldColors,
        )
        OutlinedTextField(
            value = newPw2,
            onValueChange = { newPw2 = it },
            label = { Text(if (ru) "Повтор нового" else "Confirm new") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            colors = fieldColors,
        )
        Button(
            onClick = {
                if (newPw != newPw2) {
                    err = if (ru) "Пароли не совпадают" else "Passwords do not match"
                    return@Button
                }
                scope.launch {
                    when (val r = AccountSession.changePassword(curPw, newPw)) {
                        is AccountResult.Ok -> {
                            msg = if (ru) "Пароль изменён" else "Password changed"
                            err = null
                            curPw = ""
                            newPw = ""
                            newPw2 = ""
                        }
                        is AccountResult.Err -> {
                            err = r.message
                            msg = null
                        }
                    }
                }
            },
            modifier = Modifier.padding(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = skin.header),
        ) {
            Text(if (ru) "Сменить пароль" else "Update password", color = skin.accent)
        }

        msg?.let { Text(it, color = skin.accent, modifier = Modifier.padding(horizontal = 16.dp)) }
        err?.let { Text(it, color = skin.danger, modifier = Modifier.padding(horizontal = 16.dp)) }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { confirmExit = true }, modifier = Modifier.padding(12.dp)) {
            Text(if (ru) "Выйти из аккаунта" else "Sign out", color = skin.danger)
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = {
                Text(if (ru) "Выйти из профиля?" else "Sign out?")
            },
            text = {
                Text(
                    if (ru)
                        "Сессия на этом устройстве будет сброшена. Сообщения в чатах останутся."
                    else
                        "Session on this device will be cleared. Chat history stays.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmExit = false
                    onSignOut()
                }) {
                    Text(if (ru) "Да, выйти" else "Yes, sign out", color = skin.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExit = false }) {
                    Text(if (ru) "Нет" else "No", color = skin.accent)
                }
            },
        )
    }
}

@Composable
private fun RowHeader(title: String, onBack: () -> Unit) {
    val skin = appSkin
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(skin.header)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onBack) { Text("←", color = skin.accent, fontSize = 18.sp) }
        Text(title, color = skin.onBackground, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
private fun Label(text: String) {
    Text(text, color = appSkin.muted, fontSize = 12.sp)
}
