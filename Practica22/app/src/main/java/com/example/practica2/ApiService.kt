package com.example.practica2

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// ─── Modelos ───────────────────────────────────────
data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(val username: String, val password: String)
data class AuthResponse(val token: String?, val message: String?, val error: String?)
data class Task(val id: String = "", val title: String, val description: String, val done: Boolean = false)
data class MessageResponse(val message: String?)

// ─── Interfaz API ──────────────────────────────────
interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @GET("tasks")
    suspend fun getTasks(@Header("Authorization") token: String): Response<List<Task>>

    @POST("tasks")
    suspend fun createTask(@Header("Authorization") token: String, @Body task: Task): Response<Task>

    @PUT("tasks/{id}")
    suspend fun updateTask(@Header("Authorization") token: String, @Path("id") id: String, @Body task: Task): Response<Task>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(@Header("Authorization") token: String, @Path("id") id: String): Response<MessageResponse>
}

// ─── Singleton Retrofit ────────────────────────────
object RetrofitClient {
    // 10.0.2.2 = localhost desde el emulador de Android
    private const val BASE_URL = "http://10.0.2.2:3000/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}