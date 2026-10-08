package org.connecttag.lib.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class ErrorMessageResolverBridgeTest {
    @Test
    fun `error resolver delegates key mapping to error code`() {
        val resolver = object : ErrorMessageResolver {
            override fun resolve(code: ErrorCode, fallback: String): String {
                return "${code.key}:$fallback"
            }
        }.asErrorResolver()

        val resolved = resolver.resolveKey("token_expired", "fallback")

        assertEquals("${ErrorCode.SESSION_EXPIRED.key}:fallback", resolved)
    }

    @Test
    fun `every backend catalog code resolves without unknown fallback`() {
        ApiErrorCatalog.definitions.forEach { (key, definition) ->
            val code = ErrorCode.fromKey(key)
            assertNotEquals(ErrorCode.UNKNOWN, code, key)
            assertEquals(definition.httpStatus, code.httpStatus, key)
            assertEquals(definition.messageKey, code.messageKey, key)
            assertEquals(definition.kind, code.kind, key)
            assertEquals(definition.retryable, code.retryable, key)
        }
    }
}
