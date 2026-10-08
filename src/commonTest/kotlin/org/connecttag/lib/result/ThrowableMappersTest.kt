package org.connecttag.lib.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ThrowableMappersTest {

    class FakeConnectException(message: String) : Exception(message)
    class FakeTimeoutException(message: String) : Exception(message)

    @Test
    fun `toAppError maps unknown exception to unknown key`() {
        val exception = Exception("Something went wrong")
        val error = exception.toAppError()

        assertEquals(AppErrorKeys.UNKNOWN, error.key)
        assertEquals("Something went wrong", error.message)
        assertEquals(ErrorKind.Unknown, error.kind)
    }

    @Test
    fun `toAppError maps network like exception to network key`() {
        val exception = FakeConnectException("Connection failed")
        val error = exception.toAppError()

        assertEquals(AppErrorKeys.NETWORK_ERROR, error.key)
        assertEquals(ErrorKind.Network, error.kind)
        assertTrue(error.retryable)
    }

    @Test
    fun `toAppError maps timeout exception to timeout key`() {
        val exception = FakeTimeoutException("Timed out")
        val error = exception.toAppError()

        assertEquals(AppErrorKeys.TIMEOUT, error.key)
        assertEquals(ErrorKind.Timeout, error.kind)
        assertTrue(error.retryable)
    }
}
