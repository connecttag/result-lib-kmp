package org.connecttag.lib.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ApiResponseTest {
    @Test
    fun `toResult accepts canonical ok envelope`() {
        val response = ApiResponse(result = "value", ok = true)

        assertEquals("value", response.toResult().getOrThrow())
    }

    @Test
    fun `api response exception uses server message when present`() {
        val exception = ApiResponseException(code = 500, serverMessage = "Server error")

        assertEquals("Server error", exception.message)
    }

    @Test
    fun `toResult returns result value when response is successful`() {
        val result = ApiResponse(
            success = true,
            result = "value"
        ).toResult()

        assertTrue(result.isSuccess)
        assertEquals("value", result.getOrNull())
    }

    @Test
    fun `toResult maps unsuccessful API response to typed network failure`() {
        val result = ApiResponse<String>(
            success = false,
            error = ApiErrorResponse(code = 500, message = "Server error")
        ).toResult()

        assertTrue(result.isFailure)
        assertIs<DataFailure.Network>(result.exceptionOrNull())
    }

    @Test
    fun `toResult fails when successful response has no result value`() {
        val result = ApiResponse<String>(
            success = true,
            result = null
        ).toResult(emptyMessage = "Missing result")

        assertTrue(result.isFailure)
        val failure = assertIs<DataFailure.Validation>(result.exceptionOrNull())
        assertEquals("EMPTY_RESPONSE", failure.failureCode)
    }

    @Test
    fun `list toResult validates result before success`() {
        val result = MainResponseList(
            success = true,
            result = emptyList<String>(),
            messages = "Empty list"
        ).toResult(validator = { it.isNotEmpty() })

        assertTrue(result.isFailure)
        val failure = assertIs<DataFailure.Validation>(result.exceptionOrNull())
        assertEquals("INVALID_RESPONSE", failure.failureCode)
    }

    @Test
    fun `toRemoteResult maps successful result`() {
        val result = ApiResponse(
            success = true,
            result = "value",
        ).toRemoteResult { it.uppercase() }

        assertEquals("VALUE", result.result)
    }

    @Test
    fun `toRemoteResult maps failure metadata`() {
        val result = ApiResponse<String>(
            success = false,
            error = ApiErrorResponse(errorCode = "SERVER_ERROR", message = "Server error"),
        ).toRemoteResult { it }

        assertEquals("SERVER_ERROR", result.errorCode)
        assertEquals("Server error", result.message)
    }
}
