package org.connecttag.lib.result

import kotlin.test.Test
import kotlin.test.assertEquals

class ErrorCodeTest {
    @Test
    fun `fromKey maps known key`() {
        assertEquals(ErrorCode.INVALID_CREDENTIALS, ErrorCode.fromKey("INVALID_CREDENTIALS"))
    }

    @Test
    fun `fromKey maps server alias`() {
        assertEquals(ErrorCode.SESSION_EXPIRED, ErrorCode.fromKey("token_expired"))
    }

    @Test
    fun `fromKey falls back to unknown`() {
        assertEquals(ErrorCode.UNKNOWN, ErrorCode.fromKey("SOMETHING_ELSE"))
    }
}
