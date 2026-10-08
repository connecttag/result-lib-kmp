package org.connecttag.lib.result

/**
 * Base interface for all domain-specific errors.
 * Provides machine-readable keys and optional human-readable messages.
 */
interface DomainError {
    val key: String
    val message: String?
    val messageKey: String? get() = null
    val throwable: Throwable?
    val kind: ErrorKind get() = ErrorKind.Unknown
    val severity: ErrorSeverity get() = ErrorSeverity.Error
    val retryable: Boolean get() = true

    /**
     * Converts this domain error to a standard [AppError].
     */
    fun toAppError(): AppError = AppError(
        key = key,
        message = message,
        messageKey = messageKey,
        throwable = throwable,
        kind = kind,
        severity = severity,
        retryable = retryable
    )
}

/**
 * Common domain errors shared across multiple modules.
 */
object CommonDomainErrors {
    data class Network(override val throwable: Throwable? = null) : DomainError {
        override val key: String = AppErrorKeys.NETWORK_ERROR
        override val message: String? = null
        override val kind: ErrorKind = ErrorKind.Network
    }

    data class Unauthorized(override val message: String? = null) : DomainError {
        override val key: String = AppErrorKeys.AUTH_REQUIRED
        override val throwable: Throwable? = null
        override val kind: ErrorKind = ErrorKind.Authentication
    }

    data class Unknown(override val throwable: Throwable? = null) : DomainError {
        override val key: String = AppErrorKeys.UNKNOWN
        override val message: String? = throwable?.message
        override val kind: ErrorKind = ErrorKind.Unknown
    }
}
