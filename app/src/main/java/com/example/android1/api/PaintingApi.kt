
package com.example.android1.api

import com.example.android1.model.Painting
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface PaintingApi {

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): AuthResponse

    @POST("api/auth/register")
    suspend fun register(
        @Body request: LoginRequest
    ): AuthResponse

    @GET("api/paintings")
    suspend fun getPaintings(): List<Painting>

    @GET("api/paintings/{id}")
    suspend fun getPainting(
        @Path("id") id: Long
    ): Painting

    @POST("api/paintings")
    suspend fun createPainting(
        @Body painting: Painting
    ): Painting

    @PUT("api/paintings/{id}")
    suspend fun updatePainting(
        @Path("id") id: Long,
        @Body painting: Painting
    ): Painting

    @DELETE("api/paintings/{id}")
    suspend fun deletePainting(
        @Path("id") id: Long
    )
}
