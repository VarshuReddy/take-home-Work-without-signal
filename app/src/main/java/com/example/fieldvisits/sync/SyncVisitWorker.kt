package com.example.fieldvisits.sync

import android.content.Context
import androidx.work.Data
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.hilt.work.HiltWorker
import com.example.fieldvisits.data.VisitRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/** A local stand-in for an API. Its first call fails to demonstrate durable retry; the next succeeds. */
@HiltWorker
class SyncVisitWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: VisitRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val id = inputData.getLong(KEY_VISIT_ID, -1L)
        if (id < 0) return Result.failure()
        val visit = repository.visit(id) ?: return Result.success()
        if (visit.synced) return Result.success()

        // Simulated transient failure on first attempt, then a successful local stub response.
        return if (DemoSyncPolicy.shouldFailThisAttempt(visit.syncAttempts)) {
            repository.failed(id, "Temporary simulated connection failure")
            Result.retry()
        } else {
            repository.synced(id)
            Result.success()
        }
    }

    companion object {
        private const val KEY_VISIT_ID = "visit_id"
        fun input(visitId: Long) = Data.Builder().putLong(KEY_VISIT_ID, visitId).build()
    }
}

/** Keeps the fake endpoint predictable so retry behavior is easy to demo and test. */
object DemoSyncPolicy {
    fun shouldFailThisAttempt(previousAttempts: Int): Boolean = previousAttempts == 0
}
