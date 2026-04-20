package com.vais.server.domain.user

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import java.time.OffsetDateTime
import java.util.UUID

@Schema(description = "Login credentials")
data class LoginRequest(
    @field:Email @field:NotBlank
    @Schema(description = "User email address", example = "user@example.com")
    val email: String,

    @field:NotBlank
    @Schema(description = "User password", example = "secret123")
    val password: String,
)

@Schema(description = "Successful authentication response")
data class AuthResponse(
    @Schema(description = "JWT access token")
    val token: String,

    @Schema(description = "Token type", example = "Bearer")
    val tokenType: String = "Bearer",

    @Schema(description = "Token lifetime in seconds", example = "86400")
    val expiresIn: Long,

    @Schema(description = "Authenticated user info")
    val user: UserResponse,
)

@Schema(description = "User public profile")
data class UserResponse(
    @Schema(description = "User UUID")
    val id: UUID,

    @Schema(description = "Email address", example = "user@example.com")
    val email: String,

    @Schema(description = "First name", example = "John")
    val firstName: String?,

    @Schema(description = "Last name", example = "Doe")
    val lastName: String?,

    @Schema(description = "User role")
    val role: Role,

    @Schema(description = "Account creation timestamp")
    val createdAt: OffsetDateTime,
)

fun User.toResponse() = UserResponse(
    id = id,
    email = email,
    firstName = firstName,
    lastName = lastName,
    role = role,
    createdAt = createdAt,
)
