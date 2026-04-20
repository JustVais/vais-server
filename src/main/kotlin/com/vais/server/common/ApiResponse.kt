package com.vais.server.common

data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
    val errors: List<String>? = null,
) {
    companion object {
        fun <T> success(data: T) = ApiResponse(success = true, data = data)
        fun error(message: String, errors: List<String>? = null) =
            ApiResponse<Nothing>(success = false, message = message, errors = errors)
    }
}
