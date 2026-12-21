package com.example.exofanbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.exofanbook.data.Member

private val Pink = Color(0xFFD81B60)

@Composable
fun MemberScreen(vm: MemberViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF0F5))) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFFEC407A), Color(0xFFF8BBD0))))
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Column {
                Text(
                    "🎀 EXO Fanbook",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text("Masuk sebagai ${s.emailLogin}", color = Color.White.copy(alpha = 0.9f))
                TextButton(onClick = vm::logout) { Text("Keluar (Logout)", color = Color.White) }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            if (s.diedit == null) "Tambah member" else "Ubah member",
                            fontWeight = FontWeight.SemiBold,
                            color = Pink
                        )
                        OutlinedTextField(
                            value = s.namaInput,
                            onValueChange = vm::onNama,
                            label = { Text("Nama") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Pink,
                                focusedLabelColor = Pink,
                                cursorColor = Pink
                            )
                        )
                        OutlinedTextField(
                            value = s.posisiInput,
                            onValueChange = vm::onPosisi,
                            label = { Text("Posisi") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Pink,
                                focusedLabelColor = Pink,
                                cursorColor = Pink
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = vm::simpan,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = Pink)
                            ) { Text(if (s.diedit == null) "Simpan" else "Perbarui") }
                            if (s.diedit != null) {
                                TextButton(onClick = vm::batalUbah) { Text("Batal", color = Pink) }
                            }
                        }
                        s.pesan?.let {
                            Text(
                                it,
                                color = if (it.contains("kosong") || it.contains("kesalahan") ||
                                    it.contains("internet") || it.contains("Server")
                                ) MaterialTheme.colorScheme.error else Pink
                            )
                        }
                    }
                }
            }

            when {
                s.sedangMemuat -> item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator(color = Pink) }
                }

                s.error != null -> item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("😢", style = MaterialTheme.typography.displayMedium)
                        Text(s.error!!, color = MaterialTheme.colorScheme.error)
                        Button(
                            onClick = vm::muat,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Pink)
                        ) { Text("Coba Lagi") }
                    }
                }

                else -> items(s.daftar, key = { it.id }) { m ->
                    KartuMember(m, onUbah = { vm.mulaiUbah(m) }, onHapus = { vm.hapus(m) })
                }
            }
        }
    }
}

@Composable
private fun KartuMember(m: Member, onUbah: () -> Unit, onHapus: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(m.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(m.posisi, color = Color(0xFFAD4A6B))
            }
            TextButton(onClick = onUbah) { Text("Ubah", color = Pink) }
            TextButton(onClick = onHapus) { Text("Hapus", color = Color(0xFFC62828)) }
        }
    }
}