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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import icq.theme.EmoticonSprite
import icq.theme.IcStatus
import icq.theme.StatusSprite

@Composable
fun SignInScreen(
    onContinue: () -> Unit,
    onOpenAtlas: () -> Unit,
    onOpenPack: () -> Unit = {},
) {
    var uin by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1B2A)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "ZombiQ",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7EB5E6),
            )
            Text(
                text = "Classic ICQ spirit",
                fontSize = 14.sp,
                color = Color(0xFF8BA3B8),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 1, 2, 3, 4).forEach { EmoticonSprite(index = it, size = 20.dp) }
                StatusSprite(IcStatus.Available, size = 16.dp)
                StatusSprite(IcStatus.Away, size = 16.dp)
                StatusSprite(IcStatus.Busy, size = 16.dp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(
                value = uin,
                onValueChange = { uin = it },
                label = { Text("UIN / email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text("Sign In (demo)")
            }
            TextButton(onClick = onOpenPack) {
                Text("Smiley pack (210)")
            }
            TextButton(onClick = onOpenAtlas) {
                Text("Theme atlas")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pack: Smiles for ICQ · server stub",
                fontSize = 12.sp,
                color = Color(0xFF6B7C8A),
            )
        }
    }
}
