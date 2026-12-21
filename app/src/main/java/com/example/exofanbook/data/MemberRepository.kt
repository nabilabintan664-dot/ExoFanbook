package com.example.exofanbook.data

import kotlinx.coroutines.CancellationException

class MemberRepository(private val api: MemberApi) {

    private suspend fun <T> aman(blok: suspend () -> T): Result<T> =
        try {
            Result.success(blok())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    suspend fun login(email: String, password: String) = aman { api.login(AuthRequest(email, password)) }
    suspend fun register(email: String, password: String) = aman { api.register(AuthRequest(email, password)) }
    suspend fun ambilSemua() = aman { api.ambilSemua() }
    suspend fun tambah(nama: String, posisi: String) = aman { api.tambah(MemberInput(nama, posisi)) }
    suspend fun ubah(id: Long, nama: String, posisi: String) = aman { api.ubah(id, MemberInput(nama, posisi)) }
    suspend fun hapus(id: Long) = aman { api.hapus(id) }
}