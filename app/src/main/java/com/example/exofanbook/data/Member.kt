package com.example.exofanbook.data

import kotlinx.serialization.Serializable

@Serializable
data class Member(val id: Long, val nama: String, val posisi: String)

@Serializable
data class MemberInput(val nama: String, val posisi: String)