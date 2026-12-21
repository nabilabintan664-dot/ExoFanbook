package com.example.exofanbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val Pink = Color(0xFFD81B60)

@Composable
fun LoginScreen(vm: MemberViewModel) {
    val s by vm.state.collectAsStateWithLifecycle()
    var tampilPassword by remember { mutableStateOf(false) }
    val valid = s.emailInput.contains("@") && s.passwordInput.length >= 6

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF0F5))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "🎀 EXO Fanbook",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Pink
        )
        Text("Masuk untuk melihat katalog member", color = Color(0xFFAD4A6B))
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = s.emailInput,
            onValueChange = vm::onEmail,
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Pink,
                focusedLabelColor = Pink,
                cursorColor = Pink
            )
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = s.passwordInput,
            onValueChange = vm::onPassword,
            label = { Text("Password (min. 6 karakter)") },
            singleLine = true,
            visualTransformation = if (tampilPassword) VisualTransformation.None
            else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(onClick = { tampilPassword = !tampilPassword }) {
                    Text(if (tampilPassword) "Sembunyi" else "Lihat", color = Pink)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Pink,
                focusedLabelColor = Pink,
                cursorColor = Pink
            )
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = vm::login,
            enabled = valid && !s.sedangProses,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Pink),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (s.sedangProses) "Memproses..." else "Login") }

        OutlinedButton(
            onClick = vm::registrasi,
            enabled = valid && !s.sedangProses,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Daftar akun baru", color = Pink) }

        s.pesanAuth?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                it,
                color = if (it.contains("berhasil") || it.contains("keluar")) Pink
                else MaterialTheme.colorScheme.error
            )
        }
    }
}