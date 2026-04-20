package com.vais.server.config

import com.vais.server.common.ApiResponse
import com.vais.server.domain.user.AuthResponse
import com.vais.server.domain.user.LoginRequest
import com.vais.server.domain.user.UserService
import com.vais.server.domain.user.toResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirements
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Auth", description = "Authentication endpoints")
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val userService: UserService,
    private val jwtService: JwtService,
    private val authenticationManager: AuthenticationManager,
) {

    @Operation(
        summary = "Login",
        description = "Authenticate with email and password. Returns a JWT Bearer token valid for `expiresIn` seconds."
    )
    @ApiResponses(
        SwaggerResponse(responseCode = "200", description = "Authenticated successfully"),
        SwaggerResponse(
            responseCode = "401", description = "Invalid credentials",
            content = [Content(schema = Schema(implementation = ApiResponse::class))]
        ),
        SwaggerResponse(
            responseCode = "400", description = "Validation error",
            content = [Content(schema = Schema(implementation = ApiResponse::class))]
        ),
    )
    @SecurityRequirements
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.email, request.password)
        )
        val user = userService.findByEmail(request.email)
        val token = jwtService.generateToken(user)
        return ResponseEntity.ok(
            ApiResponse.success(
                AuthResponse(
                    token = token,
                    expiresIn = jwtService.expirationSeconds,
                    user = user.toResponse(),
                )
            )
        )
    }
}
