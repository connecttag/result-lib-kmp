package org.connecttag.lib.result

/**
 * Categorizes errors to help the presentation layer decide how to display or recover.
 */
enum class ErrorKind {
    Network,
    Authentication,
    Authorization,
    Timeout,
    Validation,
    NotFound,
    Server,
    LocalData,
    Permission,
    SessionExpired,
    Unknown,
}

/**
 * Indicates the priority or impact of the error.
 */
enum class ErrorSeverity {
    Info,
    Warning,
    Error,
    Critical,
}

/**
 * Represents a domain-level error with a machine-readable key.
 */
open class AppError(
    open val key: String,
    override val message: String? = null,
    open val messageKey: String? = null,
    open val throwable: Throwable? = null,
    open val kind: ErrorKind = ErrorKind.Unknown,
    open val severity: ErrorSeverity = ErrorSeverity.Error,
    open val retryable: Boolean = true,
) : Exception(message, throwable) {

    fun copy(
        key: String = this.key,
        message: String? = this.message,
        messageKey: String? = this.messageKey,
        throwable: Throwable? = this.throwable,
        kind: ErrorKind = this.kind,
        severity: ErrorSeverity = this.severity,
        retryable: Boolean = this.retryable,
    ): AppError = AppError(key, message, messageKey, throwable, kind, severity, retryable)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AppError) return false
        return key == other.key &&
                message == other.message &&
                messageKey == other.messageKey &&
                throwable == other.throwable &&
                kind == other.kind &&
                severity == other.severity &&
                retryable == other.retryable
    }

    override fun hashCode(): Int {
        var result = key.hashCode()
        result = 31 * result + (message?.hashCode() ?: 0)
        result = 31 * result + (messageKey?.hashCode() ?: 0)
        result = 31 * result + (throwable?.hashCode() ?: 0)
        result = 31 * result + kind.hashCode()
        result = 31 * result + severity.hashCode()
        result = 31 * result + retryable.hashCode()
        return result
    }

    override fun toString(): String {
        return "AppError(key='$key', messageKey=$messageKey, kind=$kind, severity=$severity, retryable=$retryable, message=$message, throwable=$throwable)"
    }
}

/**
 * Common error keys used across the application.
 * These keys act as the "Source of Truth" for error identification.
 */
object AppErrorKeys {
    const val UNKNOWN = "UNKNOWN_ERROR"
    const val NETWORK_ERROR = "NETWORK_ERROR"
    const val TIMEOUT = "TIMEOUT"
    const val NOT_FOUND = "NOT_FOUND"
    const val ACCESS_DENIED = "ACCESS_DENIED"
    const val SERVER_UNAVAILABLE = "SERVER_UNAVAILABLE"
    const val INVALID_DATA = "INVALID_DATA"
    const val LOCAL_STORAGE = "LOCAL_STORAGE"

    // Canonical backend API contract
    const val BAD_REQUEST = "BAD_REQUEST"
    const val UNAUTHORIZED = "UNAUTHORIZED"
    const val FORBIDDEN = "FORBIDDEN"
    const val GONE = "GONE"
    const val METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED"
    const val VALIDATION_FAILED = "VALIDATION_FAILED"
    const val CONTENT_TOO_LARGE = "CONTENT_TOO_LARGE"
    const val NOT_IMPLEMENTED = "NOT_IMPLEMENTED"
    const val TOO_MANY_REQUESTS = "TOO_MANY_REQUESTS"
    const val INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR"
    const val UPLOAD_INTENT_EXPIRED = "UPLOAD_INTENT_EXPIRED"
    const val UPLOAD_INTENT_INACTIVE = "UPLOAD_INTENT_INACTIVE"
    const val PROFILE_AVATAR_INVALID_TYPE = "PROFILE_AVATAR_INVALID_TYPE"
    const val PROFILE_AVATAR_TOO_LARGE = "PROFILE_AVATAR_TOO_LARGE"
    const val DOCUMENT_TOO_LARGE = "DOCUMENT_TOO_LARGE"
    const val PASSKEY_VERIFICATION_FAILED = "PASSKEY_VERIFICATION_FAILED"

    // Auth & Account
    const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
    const val ACCOUNT_LOCKED = "ACCOUNT_LOCKED"
    const val ACCOUNT_DISABLED = "ACCOUNT_DISABLED"
    const val USERNAME_TAKEN = "USERNAME_TAKEN"
    const val SESSION_EXPIRED = "SESSION_EXPIRED"
    const val AUTH_REQUIRED = "AUTH_REQUIRED"
    const val SECURITY_QUESTION_REQUIRED = "SECURITY_QUESTION_REQUIRED"
    const val PROFILE_VALIDATION_FAILED = "PROFILE_VALIDATION_FAILED"
    const val PASSWORD_CHANGE_FAILED = "PASSWORD_CHANGE_FAILED"
    const val INVITE_CODE_INVALID = "INVITE_CODE_INVALID"

    // App Specific
    const val MOBILE_ADS_INIT_FAILED = "MOBILE_ADS_INIT_FAILED"
    const val ACCOUNT_POLICY_APPLY_FAILED = "ACCOUNT_POLICY_APPLY_FAILED"
    const val FIREBASE_POLICY_SYNC_FAILED = "FIREBASE_POLICY_SYNC_FAILED"
    const val REQUEST_LANGUAGE_HEADERS_FAILED = "REQUEST_LANGUAGE_HEADERS_FAILED"
}
