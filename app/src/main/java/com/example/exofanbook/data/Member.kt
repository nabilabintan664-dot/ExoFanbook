package com.example.exofanbook.data

import kotlinx.serialization.Serializable

@Serializable
data class Member(val id: Long, val nama: String, val posisi: String)

@Serializable
data class MemberInput(val nama: String, val posisi: String)

@Serializable
data class AuthRequest(val email: String, val password: String)

@Serializable
data class LoginResponse(val token: String, val email: String)

@Serializable
data class PesanResponse(val pesan: String? = null, val error: String? = null)