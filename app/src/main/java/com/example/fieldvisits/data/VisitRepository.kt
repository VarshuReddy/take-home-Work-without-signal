package com.example.fieldvisits.data

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.fieldvisits.sync.SyncVisitWorker
import javax.inject.Inject
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow

class VisitRepository @Inject constructor(
    private val dao: VisitDao,
    private val workManager: WorkManager,
) {

    fun observeToday(): Flow<List<Visit>> {
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(
            Calendar.SECOND, 0
        ); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = Calendar.getInstance()
            .apply { timeInMillis = start; add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
        return dao.observeToday(start, end)
    }

    suspend fun addVisit(
        shopName: String,
        outcome: String,
        note: String) {
        val id =
            dao.insert(Visit(shopName = shopName.trim(), outcome = outcome, note = note.trim()))
        enqueueSync(id)
    }

    fun retry(visitId: Long) = enqueueSync(visitId, replace = true)

    private fun enqueueSync(visitId: Long, replace: Boolean = false) {
        val request =
            OneTimeWorkRequestBuilder<SyncVisitWorker>().
            setInputData(SyncVisitWorker.input(visitId))
                .setConstraints(
                    Constraints.Builder().
                    setRequiredNetworkType(NetworkType.CONNECTED).build()
                ).setBackoffCriteria(BackoffPolicy.EXPONENTIAL,
                    10, TimeUnit.SECONDS).build()
        workManager.enqueueUniqueWork(
            "sync-visit-$visitId",
            if (replace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            request,
        )
    }

    suspend fun visit(id: Long) = dao.getById(id)

    suspend fun synced(id: Long) = dao.markSynced(id)

    suspend fun failed(id: Long, error: String) = dao.recordFailure(id, error)
}
