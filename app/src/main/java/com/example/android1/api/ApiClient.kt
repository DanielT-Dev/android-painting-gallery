
package com.example.android1.api

import android.content.Context
import android.util.Log
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val BASE_URL = "http://127.0.0.1:8080/"

    fun create(context: Context): PaintingApi {
        val tokenManager = TokenManager(context)

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                val path = request.url.encodedPath

                val isAuthRequest =
                    path.endsWith("/api/auth/login") ||
                            path.endsWith("/api/auth/register")

                val requestBuilder = request.newBuilder()

                if (!isAuthRequest) {
                    val token = runBlocking {
                        tokenManager.getToken()
                    }

                    if (token != null) {
                        requestBuilder.header(
                            "Authorization",
                            "Bearer $token"
                        )
                    }
                }

                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PaintingApi::class.java)
    }
}
