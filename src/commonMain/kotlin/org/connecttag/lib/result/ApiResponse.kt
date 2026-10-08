package org.connecttag.lib.result

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val result: T? = null,
    val success: Boolean? = false,
    val ok: Boolean? = null,
    val error: ApiErrorResponse? = null,
    val messages: String? = null,
)

@Serializable
data class MainResponseList<T>(
    val result: List<T>? = null,
    val success: Boolean? = false,
    val ok: Boolean? = null,
    val error: ApiErrorResponse? = null,
    val messages: String? = null,
)

@Serializable
data class ApiErrorResponse(
    val code: Int? = null,
    val errorCode: String? = null,
    val key: String? = null,
    val message: String? = null,
    val messageKey: String? = null,
    val kind: String? = null,
    val retryable: Boolean? = null,
)

class ApiResponseException(
    val code: Int? = null,
    val errorCode: String? = null,
    val serverMessage: String? = null,
) : IllegalStateException(serverMessage ?: "API request failed: ${errorCode ?: code ?: "unknown"}")

data class RemoteResult<T>(
    val result: T? = null,
    val message: String? = null,
    val errorCode: String? = null,
    val errorMessageKey: String? = null,
    val errorRetryable: Boolean? = null,
    val notModified: Boolean = false,
) {
    fun <R> toDomainResult(transform: (T) -> R): Result<R> {
        val data = result
        if (data != null) {
            return Result.success(transform(data))
        }
        return Result.failure(
            apiAppError(
                errorKey = errorCode,
                messageKey = errorMessageKey,
                retryable = errorRetryable,
            )
        )
    }
}

fun <T> ApiResponse<T>.toResult(
    emptyMessage: String = "Empty response body",
    validator: (T) -> Boolean = { true },
): Result<T> {
    val value = result
    return when {
        !isSuccessful -> Result.failure(error.toDataFailure(messages))
        value == null -> Result.failure(DataFailure.Validation(failureCode = "EMPTY_RESPONSE"))
        !validator(value) -> Result.failure(DataFailure.Validation(failureCode = "INVALID_RESPONSE"))
        else -> Result.success(value)
    }
}

fun <T> MainResponseList<T>.toResult(
    emptyMessage: String = "Empty response body",
    validator: (List<T>) -> Boolean = { true },
): Result<List<T>> {
    val value = result
    return when {
        !isSuccessful -> Result.failure(error.toDataFailure(messages))
        value == null -> Result.failure(DataFailure.Validation(failureCode = "EMPTY_RESPONSE"))
        !validator(value) -> Result.failure(DataFailure.Validation(failureCode = "INVALID_RESPONSE"))
        else -> Result.success(value)
    }
}

fun ApiResponse<*>.toException(): Exception {
    return ApiResponseException(
        code = error?.code,
        errorCode = error?.errorKey,
        serverMessage = error?.message ?: messages,
    )
}

fun MainResponseList<*>.toException(): Exception {
    return ApiResponseException(
        code = error?.code,
        errorCode = error?.errorKey,
        serverMessage = error?.message ?: messages,
    )
}

/**
 * Maps the API response to a domain [Result].
 * Uses [AppError] for failures to decouple from platform-specific resources.
 */
fun <T, R> ApiResponse<T>.toDomainResult(
    transform: (T) -> R
): Result<R> {
    val value = result
    if (isSuccessful && value != null) {
        return Result.success(transform(value))
    }
    return Result.failure(
        error.toAppError()
    )
}

fun <T, R> ApiResponse<T>.toRemoteResult(
    transform: (T) -> R,
): RemoteResult<R> {
    val value = result
    return if (isSuccessful && value != null) {
        RemoteResult(result = transform(value))
    } else {
        toRemoteFailure()
    }
}

fun <T> ApiResponse<*>.toRemoteFailure(): RemoteResult<T> {
    return RemoteResult(
        message = error?.message ?: messages,
        errorCode = error?.errorKey,
        errorMessageKey = error?.messageKey,
        errorRetryable = error?.retryable,
    )
}

suspend fun <T, R> remoteResultOf(
    request: suspend () -> ApiResponse<T>,
    transform: (T) -> R,
    exceptionMessage: (Throwable) -> String? = { it.message },
    exceptionCode: (Throwable) -> String? = { "REMOTE_EXCEPTION" },
): RemoteResult<R> {
    return try {
        request().toRemoteResult(transform)
    } catch (error: Throwable) {
        RemoteResult(
            message = exceptionMessage(error),
            errorCode = exceptionCode(error),
        )
    }
}

/**
 * Maps a list API response to a domain [Result].
 */
fun <T, R> MainResponseList<T>.toDomainResult(
    transform: (List<T>) -> R
): Result<R> {
    val value = result
    if (isSuccessful && value != null) {
        return Result.success(transform(value))
    }
    return Result.failure(
        error.toAppError()
    )
}

private val ApiErrorResponse.errorKey: String?
    get() = errorCode ?: key

private fun ApiErrorResponse?.toAppError(): AppError = apiAppError(
    errorKey = this?.errorKey,
    messageKey = this?.messageKey,
    retryable = this?.retryable,
    statusCode = this?.code,
)

private fun ApiErrorResponse?.toDataFailure(fallbackMessage: String?): DataFailure = apiAppError(
    errorKey = this?.errorKey,
    messageKey = this?.messageKey,
    retryable = this?.retryable,
    statusCode = this?.code,
)

private fun apiAppError(
    errorKey: String?,
    messageKey: String?,
    retryable: Boolean?,
    statusCode: Int? = null,
): DataFailure {
    val code = ErrorCode.fromKey(errorKey)
    val normalizedKey = errorKey?.trim()?.uppercaseStable().orEmpty()
    val failureCode = normalizedKey.takeIf { it.isNotBlank() }
    return when {
        statusCode == 401 || normalizedKey in UNAUTHORIZED_KEYS -> DataFailure.Unauthorized(
            failureCode = failureCode,
        )
        statusCode == 404 || normalizedKey == AppErrorKeys.NOT_FOUND -> DataFailure.NotFound(
            failureCode = failureCode,
        )
        statusCode == 408 || normalizedKey == AppErrorKeys.TIMEOUT -> DataFailure.Timeout(
            failureCode = failureCode,
        )
        statusCode == 400 || normalizedKey in VALIDATION_KEYS || code.kind == ErrorKind.Validation ->
            DataFailure.Validation(
                failureCode = failureCode,
            )
        else -> DataFailure.Network(
            failureCode = failureCode,
        )
    }
}

val ApiResponse<*>.isSuccessful: Boolean
    get() = success == true || ok == true

val MainResponseList<*>.isSuccessful: Boolean
    get() = success == true || ok == true

private val UNAUTHORIZED_KEYS = setOf(
    AppErrorKeys.UNAUTHORIZED,
    AppErrorKeys.AUTH_REQUIRED,
    AppErrorKeys.SESSION_EXPIRED,
    AppErrorKeys.INVALID_CREDENTIALS,
)
private val VALIDATION_KEYS = setOf(
    AppErrorKeys.BAD_REQUEST,
    AppErrorKeys.VALIDATION_FAILED,
    AppErrorKeys.INVALID_DATA,
)
