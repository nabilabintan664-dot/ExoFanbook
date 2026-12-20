package com.example.exofanbook.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MemberApi {
    @GET("api/member")
    suspend fun ambilSemua(): List<Member>

    @POST("api/member")
    suspend fun tambah(@Body input: MemberInput): Member

    @PUT("api/member/{id}")
    suspend fun ubah(@Path("id") id: Long, @Body input: MemberInput): Member

    @DELETE("api/member/{id}")
    suspend fun hapus(@Path("id") id: Long)
}