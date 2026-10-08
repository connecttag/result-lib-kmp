package org.connecttag.lib.result

/**
 * Creates a successful [Result] if [data] is not null,
 * otherwise returns a failure [Result] with [AppError] using [errorCode].
 */
fun <T, R> mapToDomainResult(
    data: T?,
    errorCode: String?,
    errorMessage: String?,
    transform: (T) -> R
): Result<R> {
    return if (data != null) {
        Result.success(transform(data))
    } else {
        Result.failure(
            AppError(
                key = errorCode ?: AppErrorKeys.UNKNOWN,
                message = errorMessage
            )
        )
    }
}
