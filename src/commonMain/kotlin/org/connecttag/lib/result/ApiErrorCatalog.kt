package org.connecttag.lib.result

data class ApiErrorDefinition(
    val code: String,
    val httpStatus: Int,
    val messageKey: String,
    val kind: ErrorKind,
    val retryable: Boolean,
)

/** Generated projection of the canonical backend ERROR_CATALOG. */
object ApiErrorCatalog {
    val definitions: Map<String, ApiErrorDefinition> = listOf(
        ApiErrorDefinition("BAD_REQUEST", 400, "errors.bad_request", ErrorKind.Validation, false),
        ApiErrorDefinition("UNAUTHORIZED", 401, "errors.unauthorized", ErrorKind.Authentication, false),
        ApiErrorDefinition("FORBIDDEN", 403, "errors.forbidden", ErrorKind.Authorization, false),
        ApiErrorDefinition("NOT_FOUND", 404, "errors.not_found", ErrorKind.NotFound, false),
        ApiErrorDefinition("METHOD_NOT_ALLOWED", 405, "errors.method_not_allowed", ErrorKind.Validation, false),
        ApiErrorDefinition("GONE", 410, "errors.gone", ErrorKind.NotFound, false),
        ApiErrorDefinition("CONTENT_TOO_LARGE", 413, "errors.content_too_large", ErrorKind.Validation, false),
        ApiErrorDefinition("VALIDATION_FAILED", 422, "errors.validation_failed", ErrorKind.Validation, false),
        ApiErrorDefinition("UPLOAD_INTENT_EXPIRED", 422, "errors.upload_intent_expired", ErrorKind.Validation, false),
        ApiErrorDefinition("UPLOAD_INTENT_INACTIVE", 422, "errors.upload_intent_inactive", ErrorKind.Validation, false),
        ApiErrorDefinition("TOO_MANY_REQUESTS", 429, "errors.too_many_requests", ErrorKind.Server, true),
        ApiErrorDefinition("INTERNAL_SERVER_ERROR", 500, "errors.internal_server_error", ErrorKind.Server, true),
        ApiErrorDefinition("NOT_IMPLEMENTED", 501, "errors.not_implemented", ErrorKind.Server, false),
        ApiErrorDefinition("PROFILE_AVATAR_INVALID_TYPE", 422, "errors.profile_avatar_invalid_type", ErrorKind.Validation, false),
        ApiErrorDefinition("PROFILE_AVATAR_TOO_LARGE", 413, "errors.profile_avatar_too_large", ErrorKind.Validation, false),
        ApiErrorDefinition("DOCUMENT_TOO_LARGE", 413, "errors.document_too_large", ErrorKind.Validation, false),
        ApiErrorDefinition("PASSKEY_VERIFICATION_FAILED", 401, "errors.passkey_verification_failed", ErrorKind.Authentication, false),
    ).associateBy(ApiErrorDefinition::code)

    fun definition(code: String): ApiErrorDefinition? = definitions[code]
}
