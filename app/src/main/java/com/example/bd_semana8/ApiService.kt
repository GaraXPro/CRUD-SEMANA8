package com.example.bd_semana8

// ═══════════════════════════════════════════════════════════════
//  ApiService.kt  —  Interfaz Retrofit
// ═══════════════════════════════════════════════════════════════

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api.php")
    suspend fun getAllUsers(): Response<List<User>>

    @POST("api.php")
    suspend fun createUser(@Body user: User): Response<ApiResponse>

    @PUT("api.php")
    suspend fun updateUser(
        @Query("id") id: Int,
        @Body user: User
    ): Response<ApiResponse>

    @DELETE("api.php")
    suspend fun deleteUser(@Query("id") id: Int): Response<ApiResponse>
}
