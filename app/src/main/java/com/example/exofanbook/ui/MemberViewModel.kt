package com.example.exofanbook.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.exofanbook.data.Member
import com.example.exofanbook.data.MemberRepository
import com.example.exofanbook.data.PesanResponse
import com.example.exofanbook.data.RetrofitClient
import com.example.exofanbook.security.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

data class MemberUiState(
    val daftar: List<Member> = emptyList(),
    val sedangMemuat: Boolean = false,
    val error: String? = null,
    val namaInput: String = "",
    val posisiInput: String = "",
    val diedit: Member? = null,
    val pesan: String? = null,
    val sudahLogin: Boolean = false,
    val emailLogin: String = "",
    val emailInput: String = "",
    val passwordInput: String = "",
    val sedangProses: Boolean = false,
    val pesanAuth: String? = null
)

class MemberViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val repo = MemberRepository(RetrofitClient.createApi(tokenManager))
    private val json = Json { ignoreUnknownKeys = true }

    private val _state: MutableStateFlow<MemberUiState>
    val state: StateFlow<MemberUiState>

    init {
        val login = !tokenManager.getToken().isNullOrBlank()
        _state = MutableStateFlow(
            MemberUiState(
                sudahLogin = login,
                emailLogin = tokenManager.getEmail().orEmpty(),
                sedangMemuat = login
            )
        )
        state = _state.asStateFlow()
        if (login) muat()
    }

    // ---------- Autentikasi ----------
    fun onEmail(v: String) = _state.update { it.copy(emailInput = v, pesanAuth = null) }
    fun onPassword(v: String) = _state.update { it.copy(passwordInput = v, pesanAuth = null) }

    private fun inputValid(): Boolean {
        val s = _state.value
        if (!s.emailInput.contains("@") || s.passwordInput.length < 6) {
            _state.update { it.copy(pesanAuth = "Email tidak valid atau password kurang dari 6 karakter") }
            return false
        }
        return true
    }

    fun login() {
        if (!inputValid()) return
        val email = _state.value.emailInput.trim()
        val password = _state.value.passwordInput
        _state.update { it.copy(sedangProses = true, pesanAuth = null) }
        viewModelScope.launch {
            repo.login(email, password)
                .onSuccess { r ->
                    tokenManager.saveToken(r.token)
                    tokenManager.saveEmail(r.email)
                    _state.value = MemberUiState(
                        sudahLogin = true,
                        emailLogin = r.email,
                        sedangMemuat = true
                    )
                    muat()
                }
                .onFailure { e ->
                    _state.update { it.copy(sedangProses = false, pesanAuth = pesanAuthDari(e)) }
                }
        }
    }

    fun registrasi() {
        if (!inputValid()) return
        val email = _state.value.emailInput.trim()
        val password = _state.value.passwordInput
        _state.update { it.copy(sedangProses = true, pesanAuth = null) }
        viewModelScope.launch {
            repo.register(email, password)
                .onSuccess {
                    _state.update {
                        it.copy(sedangProses = false, pesanAuth = "Akun berhasil dibuat, silakan login")
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(sedangProses = false, pesanAuth = pesanAuthDari(e)) }
                }
        }
    }

    fun logout() {
        tokenManager.clearToken()
        _state.value = MemberUiState(pesanAuth = "Kamu sudah keluar")
    }

    private fun sesiHabis(e: Throwable): Boolean {
        if (e is HttpException && e.code() == 401) {
            tokenManager.clearToken()
            _state.value = MemberUiState(pesanAuth = "Sesi habis, silakan login ulang")
            return true
        }
        return false
    }

    // ---------- Data member ----------
    fun muat() {
        _state.update { it.copy(sedangMemuat = true, error = null) }
        viewModelScope.launch {
            repo.ambilSemua()
                .onSuccess { d -> _state.update { it.copy(daftar = d, sedangMemuat = false) } }
                .onFailure { e ->
                    if (!sesiHabis(e)) {
                        _state.update { it.copy(sedangMemuat = false, error = pesanDari(e)) }
                    }
                }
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
                .onFailure { e ->
                    if (!sesiHabis(e)) _state.update { it.copy(pesan = pesanDari(e)) }
                }
        }
    }

    fun hapus(m: Member) {
        viewModelScope.launch {
            repo.hapus(m.id)
                .onSuccess {
                    if (_state.value.diedit?.id == m.id) batalUbah()
                    muat()
                }
                .onFailure { e ->
                    if (!sesiHabis(e)) _state.update { it.copy(pesan = pesanDari(e)) }
                }
        }
    }

    // ---------- Pesan error ----------
    private fun pesanServer(e: HttpException): String? = try {
        val isi = e.response()?.errorBody()?.string().orEmpty()
        json.decodeFromString(PesanResponse.serializer(), isi).error
    } catch (_: Exception) {
        null
    }

    private fun pesanAuthDari(e: Throwable): String = when (e) {
        is HttpException -> pesanServer(e) ?: "Server bermasalah (kode ${e.code()})."
        is IOException -> "Tidak ada koneksi internet. Periksa jaringanmu."
        else -> "Terjadi kesalahan."
    }

    private fun pesanDari(e: Throwable): String = when (e) {
        is IOException -> "Tidak ada koneksi internet. Periksa jaringanmu."
        is HttpException ->
            if (e.code() == 403) "Server menolak: kamu tidak berhak mengubah data ini."
            else "Server bermasalah (kode ${e.code()})."
        is SerializationException -> "Data dari server tidak bisa dibaca."
        else -> "Terjadi kesalahan."
    }
}