
package com.example.android1.api

import com.example.android1.data.PaintingDao
import com.example.android1.data.toEntity
import com.example.android1.data.toPainting
import com.example.android1.model.Painting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class PaintingRepository(
    private val api: PaintingApi,
    private val tokenManager: TokenManager,
    private val paintingDao: PaintingDao
) {

    suspend fun login(username: String, password: String) {
        val response = api.login(LoginRequest(username, password))
        tokenManager.saveToken(response.token)
    }

    suspend fun register(username: String, password: String) {
        val response = api.register(LoginRequest(username, password))
        tokenManager.saveToken(response.token)
    }

    // Fetch from server and update local database.
    // If the server is unreachable, use locally cached data.
    suspend fun getPaintings(): List<Painting> {
        return try {
            val paintings = api.getPaintings()
            paintingDao.replaceAll(paintings.map { it.toEntity() })
            paintings
        } catch (exception: IOException) {
            val cachedPaintings = paintingDao.getAll()

            if (cachedPaintings.isEmpty()) {
                throw exception
            }

            cachedPaintings.map { it.toPainting() }
        }
    }

    // Observe local database changes.
    fun observePaintings(): Flow<List<Painting>> {
        return paintingDao.observeAll().map { entities ->
            entities.map { it.toPainting() }
        }
    }

    suspend fun getPainting(id: Long): Painting {
        val painting = api.getPainting(id)
        paintingDao.insert(painting.toEntity())
        return painting
    }

    suspend fun createPainting(painting: Painting): Painting {
        val createdPainting = api.createPainting(painting)
        paintingDao.insert(createdPainting.toEntity())
        return createdPainting
    }

    suspend fun updatePainting(painting: Painting): Painting {
        val id = painting.id
            ?: throw IllegalArgumentException("Painting ID is missing")

        val updatedPainting = api.updatePainting(id, painting)
        paintingDao.insert(updatedPainting.toEntity())
        return updatedPainting
    }

    suspend fun deletePainting(id: Long) {
        api.deletePainting(id)
        paintingDao.deleteById(id)
    }

    suspend fun logout() {
        tokenManager.clearToken()
        paintingDao.deleteAll()
    }
}
