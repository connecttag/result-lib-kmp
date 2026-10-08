package org.connecttag.lib.result

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ConsistencyCoordinatorTest {
    @Test
    fun transactionCoordinatorWrapsCacheAndMarkerCommit() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        var executions = 0
        val events = mutableListOf<String>()
        val transactionCoordinator = object : PersistenceTransactionCoordinator {
            override suspend fun <T> execute(block: suspend () -> T): T {
                executions += 1
                return block()
            }
        }
        val coordinator = ConsistencyCoordinator(
            clock = FakeClockProvider(initialMillis = 7_000L),
            dispatchers = TestDispatcherProvider(dispatcher),
            transactionCoordinator = transactionCoordinator,
        )

        val result = coordinator.commit(
            previous = "old",
            next = "new",
            writeCache = { events += "cache:$it" },
            updateSyncMarkers = { events += "marker:$it" },
            rollbackCache = {},
        )

        assertTrue(result.isSuccess)
        assertEquals(1, executions)
        assertEquals(listOf("cache:new", "marker:new"), events)
    }

    @Test
    fun markerFailureRestoresPreviousCacheAndMarker() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val coordinator = ConsistencyCoordinator(
            clock = FakeClockProvider(initialMillis = 5_000L),
            dispatchers = TestDispatcherProvider(dispatcher),
        )
        var cache = "old"
        var marker = "old-marker"

        val result = coordinator.commit(
            previous = "old",
            next = "new",
            writeCache = { cache = it },
            updateSyncMarkers = {
                marker = "new-marker"
                error("marker write failed")
            },
            rollbackCache = { cache = it.orEmpty() },
            rollbackSyncMarkers = { marker = "old-marker" },
        )

        assertTrue(result.isFailure)
        assertIs<DataFailure.LocalStorage>(result.exceptionOrNull())
        assertEquals("old", cache)
        assertEquals("old-marker", marker)
    }

    @Test
    fun partialCacheFailureStillRunsCompensation() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val coordinator = ConsistencyCoordinator(
            clock = FakeClockProvider(),
            dispatchers = TestDispatcherProvider(dispatcher),
        )
        var cache = "old"

        val result = coordinator.commit(
            previous = "old",
            next = "new",
            writeCache = {
                cache = it
                error("partial cache write")
            },
            updateSyncMarkers = {},
            rollbackCache = { cache = it.orEmpty() },
        )

        assertTrue(result.isFailure)
        assertEquals("old", cache)
    }

    private class TestDispatcherProvider(
        private val dispatcher: CoroutineDispatcher,
    ) : DispatcherProvider {
        override val main: CoroutineDispatcher = dispatcher
        override val io: CoroutineDispatcher = dispatcher
        override val default: CoroutineDispatcher = dispatcher
        override val unconfined: CoroutineDispatcher = dispatcher
    }
}
