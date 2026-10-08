package org.connecttag.lib.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PlatformResultTest {

    @Test
    fun resultToPlatformResultReturnsSuccessData() {
        val result = Result.success("value").toPlatformResult()

        assertEquals("value", result.dataOrNull())
    }

    @Test
    fun resultToPlatformResultMapsFailureToSafeError() {
        val error = IllegalStateException("technical failure")
        val result = Result.failure<String>(error).toPlatformResult()

        assertTrue(result is PlatformResult.Failure)
        assertEquals(AppErrorKeys.UNKNOWN, result.error.key)
        assertEquals("technical failure", result.error.message)
        assertSame(error, result.error.throwable)
    }

    @Test
    fun loadingStateReportsLoading() {
        assertTrue(PlatformResult.Loading().isLoading)
    }

    @Test
    fun nonFailureHasNoMessageKey() {
        assertNull(PlatformResult.Empty.errorMessageKeyOrNull())
    }

    @Test
    fun foldVisitsMatchingBranch() {
        val result = PlatformResult.Success("value").fold(
            onIdle = { "idle" },
            onEmpty = { "empty" },
            onLoading = { "loading" },
            onSuccess = { data -> data },
            onFailure = { "failure" },
        )

        assertEquals("value", result)
    }

    @Test
    fun mapTransformsSuccessAndPreservesFailure() {
        val success = PlatformResult.Success("value").map { it.length }
        val failure: PlatformResult<String> = PlatformResult.Failure(AppError(key = "failed", message = "failed"))
        val mappedFailure = failure.map { value -> value.length }

        assertTrue(success is PlatformResult.Success)
        assertEquals(5, success.data)
        assertTrue(mappedFailure is PlatformResult.Failure)
        assertEquals("failed", mappedFailure.error.message)
    }

    @Test
    fun mapErrorTransformsOnlyFailure() {
        val result = PlatformResult.Failure(AppError(key = "old", message = "old")).mapError { error ->
            error.copy(message = "new")
        }

        assertTrue(result is PlatformResult.Failure)
        assertEquals("new", result.error.message)
    }

    @Test
    fun recoverConvertsFailureToSuccess() {
        val result = PlatformResult.Failure(AppError(key = "failed", message = "failed")).recover { error ->
            error.message ?: ""
        }

        assertTrue(result is PlatformResult.Success)
        assertEquals("failed", result.data)
    }

    @Test
    fun getOrElseReturnsFallbackForNonSuccess() {
        val result = PlatformResult.Empty.getOrElse { error ->
            error?.message ?: "fallback"
        }

        assertEquals("fallback", result)
    }
}
