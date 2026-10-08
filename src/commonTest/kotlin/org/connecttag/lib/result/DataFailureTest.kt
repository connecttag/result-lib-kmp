package org.connecttag.lib.result

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DataFailureTest {
    @Test
    fun taxonomyContainsOnlyPortableFailureTypes() {
        val failures = listOf(
            DataFailure.Network("NETWORK_CODE"),
            DataFailure.Timeout("TIMEOUT_CODE"),
            DataFailure.Unauthorized("AUTH_CODE"),
            DataFailure.Validation("VALIDATION_CODE"),
            DataFailure.NotFound("NOT_FOUND_CODE"),
            DataFailure.LocalStorage("STORAGE_CODE"),
        )

        assertEquals(6, failures.map { it::class }.toSet().size)
        assertTrue(failures.all { it.failureCode != null })
        assertTrue(failures.all { it.messageKey?.startsWith("errors.") == true })
        assertTrue(failures.all { it.message == null })
        assertTrue(failures.all { it.throwable == null })
    }

    @Test
    fun platformThrowableCannotBeRetainedByFailure() {
        val failure = DataFailure.LocalStorage("WRITE_FAILED")

        assertNull(failure.message)
        assertNull(failure.throwable)
    }
}
