package com.example.exofanbook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exofanbook.data.Member
import com.example.exofanbook.data.MemberRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

data class MemberUiState(
    val daftar: List<Member> = emptyList(),
    val sedangMemuat: Boolean = true,
    val error: String? = null,
    val namaInput: String = "",
    val posisiInput: String = "",
    val diedit: Member? = null,
    val pesan: String? = null
)

class MemberViewModel : ViewModel() {
    private val repo = MemberRepository()
    private val _state = MutableStateFlow(MemberUiState())
    val state: StateFlow<MemberUiState> = _state.asStateFlow()

    init { muat() }

    fun muat() {
        _state.update { it.copy(sedangMemuat = true, error = null) }
        viewModelScope.launch {
            repo.ambilSemua()
                .onSuccess { d -> _state.update { it.copy(daftar = d, sedangMemuat = false) } }
                .onFailure { e -> _state.update { it.copy(sedangMemuat = false, error = pesanDari(e)) } }
        }
    }

    fun onNama(v: String) = _state.update { it.copy(namaInput = v, pesan = null) }
    fun onPosisi(v: String) = _state.update { it.copy(posisiInput = v, pesan = null) }

    fun mulaiUbah(m: Member) = _state.update {
        it.copy(diedit = m, namaInput = m.nama, posisiInput = m.posisi, pesan = null)
    }

    fun batalUbah() = _state.update {
        it.copy(diedit = null, namaInput = "", posisiInput = "", pesan = null)
    }

    fun simpan() {
        val s = _state.value
        val nama = s.namaInput.trim()
        val posisi = s.posisiInput.trim()
        if (nama.isEmpty() || posisi.isEmpty()) {
            _state.update { it.copy(pesan = "Nama dan posisi tidak boleh kosong") }
            return
        }
        viewModelScope.launch {
            val lama = s.diedit
            val hasil = if (lama == null) repo.tambah(nama, posisi) else repo.ubah(lama.id, nama, posisi)
            hasil
                .onSuccess {
                    _state.update {
                        it.copy(namaInput = "", posisiInput = "", diedit = null, pesan = "Berhasil disimpan")
                    }
                    muat()
                }
                .onFailure { e -> _state.update { it.copy(pesan = pesanDari(e)) } }
        }
    }

    fun hapus(m: Member) {
        viewModelScope.launch {
            repo.hapus(m.id)
                .onSuccess {
                    if (_state.value.diedit?.id == m.id) batalUbah()
                    muat()
                }
                .onFailure { e -> _state.update { it.copy(pesan = pesanDari(e)) } }
        }
    }

    private fun pesanDari(e: Throwable): String = when (e) {
        is IOException -> "Tidak ada koneksi internet. Periksa jaringanmu."
        is HttpException -> "Server bermasalah (kode ${e.code()})."
        is SerializationException -> "Data dari server tidak bisa dibaca."
        else -> "Terjadi kesalahan."
    }
}