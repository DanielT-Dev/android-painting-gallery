
package com.example.android1.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.android1.api.ApiClient
import com.example.android1.api.PaintingRepository
import com.example.android1.api.TokenManager
import com.example.android1.data.PaintingDatabase
import com.example.android1.worker.SyncNotification

class PaintingSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val context = applicationContext
            val tokenManager = TokenManager(context)

            if (tokenManager.getToken() == null) {
                return Result.failure()
            }

            val database = PaintingDatabase.getDatabase(context)

            val repository = PaintingRepository(
                ApiClient.create(context),
                tokenManager,
                database.paintingDao()
            )

            repository.getPaintings()

            SyncNotification.show(context)

            Result.success()

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
