package com.example.bd_semana8
// ═══════════════════════════════════════════════════════════════
//  RetrofitClient.kt  —  Cliente HTTP
//  10.0.2.2 es la IP del PC host desde el emulador de Android
// ═══════════════════════════════════════════════════════════════
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
object RetrofitClient {

    // ⚠️ 10.0.2.2 = tu PC desde el emulador Android (equivale a localhost)
    // Cambia 80 si XAMPP usa otro puerto
    private const val BASE_URL = "http://10.0.2.2/usermanager/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
