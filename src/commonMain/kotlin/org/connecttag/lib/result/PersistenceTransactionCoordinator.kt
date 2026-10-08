package org.connecttag.lib.result

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Serializes a logical persistence transaction without exposing a platform database type.
 */
interface PersistenceTransactionCoordinator {
    suspend fun <T> execute(block: suspend () -> T): T
}

class SerializedPersistenceTransactionCoordinator(
    private val dispatchers: DispatcherProvider = DefaultDispatcherProvider,
) : PersistenceTransactionCoordinator {
    private val mutex = Mutex()

    override suspend fun <T> execute(block: suspend () -> T): T =
        withContext(dispatchers.io) {
            mutex.withLock { block() }
        }
}
