package org.connecttag.lib.result

import kotlinx.coroutines.CancellationException

enum class DataFailureSource {
    Remote,
    LocalStorage,
}

sealed class DataFailure(
    key: String,
    messageKey: String,
    val failureCode: String? = null,
    kind: ErrorKind,
    retryable: Boolean,
) : AppError(
    key = key,
    message = null,
    messageKey = messageKey,
    throwable = null,
    kind = kind,
    retryable = retryable,
) {
    class Network(
        failureCode: String? = null,
    ) : DataFailure(
        key = AppErrorKeys.NETWORK_ERROR,
        messageKey = "errors.network",
        failureCode = failureCode,
        kind = ErrorKind.Network,
        retryable = true,
    )

    class Timeout(
        failureCode: String? = null,
    ) : DataFailure(
        key = AppErrorKeys.TIMEOUT,
        messageKey = "errors.timeout",
        failureCode = failureCode,
        kind = ErrorKind.Timeout,
        retryable = true,
    )

    class Unauthorized(
        failureCode: String? = null,
    ) : DataFailure(
        key = AppErrorKeys.UNAUTHORIZED,
        messageKey = "errors.unauthorized",
        failureCode = failureCode,
        kind = ErrorKind.Authentication,
        retryable = false,
    )

    class Validation(
        failureCode: String? = null,
    ) : DataFailure(
        key = AppErrorKeys.INVALID_DATA,
        messageKey = "errors.validation",
        failureCode = failureCode,
        kind = ErrorKind.Validation,
        retryable = false,
    )

    class NotFound(
        failureCode: String? = null,
    ) : DataFailure(
        key = AppErrorKeys.NOT_FOUND,
        messageKey = "errors.notFound",
        failureCode = failureCode,
        kind = ErrorKind.NotFound,
        retryable = false,
    )

    class LocalStorage(
        failureCode: String? = null,
    ) : DataFailure(
        key = AppErrorKeys.LOCAL_STORAGE,
        messageKey = "errors.localStorage",
        failureCode = failureCode,
        kind = ErrorKind.LocalData,
        retryable = true,
    )
}

fun interface DataFailureMapper {
    fun map(error: Throwable, source: DataFailureSource): DataFailure
}

fun Throwable.asDataFailureOrNull(): DataFailure? = this as? DataFailure

inline fun <T> Result<T>.withDataFailure(
    fallback: () -> DataFailure,
): Result<T> = fold(
    onSuccess = { Result.success(it) },
    onFailure = { error ->
        if (error is CancellationException) throw error
        Result.failure(error as? DataFailure ?: fallback())
    },
)

inline fun Throwable.asDataFailureOr(
    fallback: () -> DataFailure,
): DataFailure {
    if (this is CancellationException) throw this
    return this as? DataFailure ?: fallback()
}
