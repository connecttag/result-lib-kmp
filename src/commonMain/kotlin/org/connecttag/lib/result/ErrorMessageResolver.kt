package org.connecttag.lib.result

/**
 * Portable string extension for locale-independent uppercase mapping.
 */
fun String.uppercaseStable(): String = uppercase()

interface ErrorMessageResolver {
    fun resolve(code: ErrorCode, fallback: String): String
}

enum class ErrorCode(
    val key: String,
    val httpStatus: Int? = null,
    val messageKey: String? = null,
    val kind: ErrorKind = ErrorKind.Unknown,
    val severity: ErrorSeverity = ErrorSeverity.Error,
    val retryable: Boolean = true,
) {
    UNKNOWN(AppErrorKeys.UNKNOWN),
    NETWORK_ERROR(AppErrorKeys.NETWORK_ERROR, kind = ErrorKind.Network),
    TIMEOUT(AppErrorKeys.TIMEOUT, kind = ErrorKind.Timeout),
    INVALID_DATA(AppErrorKeys.INVALID_DATA, kind = ErrorKind.Validation, retryable = false),
    MOBILE_ADS_INIT_FAILED(AppErrorKeys.MOBILE_ADS_INIT_FAILED, kind = ErrorKind.Server, severity = ErrorSeverity.Warning),
    ACCOUNT_POLICY_APPLY_FAILED(AppErrorKeys.ACCOUNT_POLICY_APPLY_FAILED, kind = ErrorKind.Server, severity = ErrorSeverity.Warning),
    FIREBASE_POLICY_SYNC_FAILED(AppErrorKeys.FIREBASE_POLICY_SYNC_FAILED, kind = ErrorKind.Server, severity = ErrorSeverity.Warning),
    REQUEST_LANGUAGE_HEADERS_FAILED(AppErrorKeys.REQUEST_LANGUAGE_HEADERS_FAILED, kind = ErrorKind.Server, severity = ErrorSeverity.Warning),
    INVALID_CREDENTIALS(AppErrorKeys.INVALID_CREDENTIALS, kind = ErrorKind.Authentication, retryable = false),
    ACCOUNT_LOCKED(AppErrorKeys.ACCOUNT_LOCKED, kind = ErrorKind.Authentication, severity = ErrorSeverity.Critical, retryable = false),
    ACCOUNT_DISABLED(AppErrorKeys.ACCOUNT_DISABLED, kind = ErrorKind.Authentication, severity = ErrorSeverity.Critical, retryable = false),
    USERNAME_TAKEN(AppErrorKeys.USERNAME_TAKEN, kind = ErrorKind.Validation, retryable = false),
    SESSION_EXPIRED(AppErrorKeys.SESSION_EXPIRED, kind = ErrorKind.Authentication, retryable = false),
    AUTH_REQUIRED(AppErrorKeys.AUTH_REQUIRED, kind = ErrorKind.Authentication, retryable = false),
    SECURITY_QUESTION_REQUIRED(AppErrorKeys.SECURITY_QUESTION_REQUIRED, kind = ErrorKind.Authentication, retryable = false),
    PROFILE_VALIDATION_FAILED(AppErrorKeys.PROFILE_VALIDATION_FAILED, kind = ErrorKind.Validation, retryable = false),
    PASSWORD_CHANGE_FAILED(AppErrorKeys.PASSWORD_CHANGE_FAILED, kind = ErrorKind.Validation, retryable = false),
    INVITE_CODE_INVALID(AppErrorKeys.INVITE_CODE_INVALID, kind = ErrorKind.Validation, retryable = false),

    BAD_REQUEST(ApiErrorCatalog.definitions.getValue(AppErrorKeys.BAD_REQUEST)),
    UNAUTHORIZED(ApiErrorCatalog.definitions.getValue(AppErrorKeys.UNAUTHORIZED)),
    FORBIDDEN(ApiErrorCatalog.definitions.getValue(AppErrorKeys.FORBIDDEN)),
    NOT_FOUND(ApiErrorCatalog.definitions.getValue(AppErrorKeys.NOT_FOUND)),
    GONE(ApiErrorCatalog.definitions.getValue(AppErrorKeys.GONE)),
    METHOD_NOT_ALLOWED(ApiErrorCatalog.definitions.getValue(AppErrorKeys.METHOD_NOT_ALLOWED)),
    VALIDATION_FAILED(ApiErrorCatalog.definitions.getValue(AppErrorKeys.VALIDATION_FAILED)),
    CONTENT_TOO_LARGE(ApiErrorCatalog.definitions.getValue(AppErrorKeys.CONTENT_TOO_LARGE)),
    NOT_IMPLEMENTED(ApiErrorCatalog.definitions.getValue(AppErrorKeys.NOT_IMPLEMENTED)),
    TOO_MANY_REQUESTS(ApiErrorCatalog.definitions.getValue(AppErrorKeys.TOO_MANY_REQUESTS)),
    INTERNAL_SERVER_ERROR(ApiErrorCatalog.definitions.getValue(AppErrorKeys.INTERNAL_SERVER_ERROR)),
    UPLOAD_INTENT_EXPIRED(ApiErrorCatalog.definitions.getValue(AppErrorKeys.UPLOAD_INTENT_EXPIRED)),
    UPLOAD_INTENT_INACTIVE(ApiErrorCatalog.definitions.getValue(AppErrorKeys.UPLOAD_INTENT_INACTIVE)),
    PROFILE_AVATAR_INVALID_TYPE(ApiErrorCatalog.definitions.getValue(AppErrorKeys.PROFILE_AVATAR_INVALID_TYPE)),
    PROFILE_AVATAR_TOO_LARGE(ApiErrorCatalog.definitions.getValue(AppErrorKeys.PROFILE_AVATAR_TOO_LARGE)),
    DOCUMENT_TOO_LARGE(ApiErrorCatalog.definitions.getValue(AppErrorKeys.DOCUMENT_TOO_LARGE)),
    PASSKEY_VERIFICATION_FAILED(ApiErrorCatalog.definitions.getValue(AppErrorKeys.PASSKEY_VERIFICATION_FAILED)),
    ;

    private constructor(definition: ApiErrorDefinition) : this(
        key = definition.code,
        httpStatus = definition.httpStatus,
        messageKey = definition.messageKey,
        kind = definition.kind,
        retryable = definition.retryable,
    )

    companion object {
        private val keyToCode = entries.associateBy { it.key }
        private val aliases = mapOf(
            "ERROR_UNKNOWN" to UNKNOWN,
            "ACCOUNT_IDENTIFIER_TAKEN" to USERNAME_TAKEN,
            "TOKEN_INVALID" to SESSION_EXPIRED,
            "TOKEN_EXPIRED" to SESSION_EXPIRED,
            "LOGIN_ATTEMPTS_LIMITED" to ACCOUNT_LOCKED,
            "INVALID_CONTENT" to VALIDATION_FAILED,
        )

        fun fromKey(key: String?): ErrorCode {
            val normalized = key?.trim()?.uppercaseStable()
            if (normalized.isNullOrEmpty()) return UNKNOWN
            return keyToCode[normalized] ?: aliases[normalized] ?: UNKNOWN
        }
    }
}

/**
 * Interface to resolve error keys to localized strings.
 */
interface ErrorResolver {
    fun resolveKey(key: String, fallback: String): String
}

/**
 * Global registry for error resolvers.
 */
object AppErrorRegistry {
    private val resolvers = mutableListOf<ErrorResolver>()

    fun register(resolver: ErrorResolver) {
        resolvers.add(resolver)
    }

    fun resolve(key: String, fallback: String): String {
        for (resolver in resolvers) {
            val result = resolver.resolveKey(key, fallback)
            if (result != fallback) return result
        }
        return fallback
    }
}

fun ErrorMessageResolver.asErrorResolver(): ErrorResolver = object : ErrorResolver {
    override fun resolveKey(key: String, fallback: String): String {
        return resolve(code = ErrorCode.fromKey(key), fallback = fallback)
    }
}

fun ErrorMessageResolver.resolve(error: DomainError, fallback: String): String {
    val code = ErrorCode.fromKey(error.key)
    return resolve(code, error.message ?: fallback)
}
