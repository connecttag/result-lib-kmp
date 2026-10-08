package org.connecttag.lib.result

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

data class ConsistencyCommit<T>(
    val value: T,
    val committedAtMillis: Long,
)

class ConsistencyCoordinator(
    private val clock: ClockProvider = SystemClockProvider,
    dispatchers: DispatcherProvider = DefaultDispatcherProvider,
    private val transactionCoordinator: PersistenceTransactionCoordinator =
        SerializedPersistenceTransactionCoordinator(dispatchers),
) {
    suspend fun <T> commit(
        previous: T?,
        next: T,
        writeCache: suspend (T) -> Unit,
        updateSyncMarkers: suspend (T) -> Unit,
        rollbackCache: suspend (T?) -> Unit,
        rollbackSyncMarkers: suspend (T?) -> Unit = {},
    ): Result<ConsistencyCommit<T>> = transactionCoordinator.execute {
        try {
            writeCache(next)
            updateSyncMarkers(next)
            Result.success(ConsistencyCommit(next, clock.nowMillis()))
        } catch (error: CancellationException) {
            withContext(NonCancellable) {
                compensate(previous, rollbackCache, rollbackSyncMarkers)
            }
            throw error
        } catch (error: Throwable) {
            val rollbackError = compensate(previous, rollbackCache, rollbackSyncMarkers)
            Result.failure(
                DataFailure.LocalStorage(
                    failureCode = if (rollbackError == null) {
                        "CONSISTENCY_COMMIT_FAILED"
                    } else {
                        "CONSISTENCY_ROLLBACK_FAILED"
                    },
                )
            )
        }
    }

    private suspend fun <T> compensate(
        previous: T?,
        rollbackCache: suspend (T?) -> Unit,
        rollbackSyncMarkers: suspend (T?) -> Unit,
    ): Throwable? {
        var firstError: Throwable? = null
        try {
            rollbackSyncMarkers(previous)
        } catch (error: Throwable) {
            firstError = error
        }
        try {
            rollbackCache(previous)
        } catch (error: Throwable) {
            if (firstError == null) firstError = error
        }
        return firstError
    }
}
