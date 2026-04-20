package com.vais.server.domain.user

import com.vais.server.common.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Users", description = "User management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/users")
class UserController(private val userService: UserService) {

    @Operation(summary = "Get current user", description = "Returns profile of the authenticated user.")
    @ApiResponses(
        SwaggerResponse(responseCode = "200", description = "User profile"),
        SwaggerResponse(
            responseCode = "401", description = "Not authenticated",
            content = [Content(schema = Schema(implementation = ApiResponse::class))]
        ),
    )
    @GetMapping("/me")
    fun me(@AuthenticationPrincipal user: User): ResponseEntity<ApiResponse<UserResponse>> =
        ResponseEntity.ok(ApiResponse.success(user.toResponse()))

    @Operation(summary = "Get user by ID", description = "Requires ADMIN role.")
    @ApiResponses(
        SwaggerResponse(responseCode = "200", description = "User found"),
        SwaggerResponse(
            responseCode = "403", description = "Access denied",
            content = [Content(schema = Schema(implementation = ApiResponse::class))]
        ),
        SwaggerResponse(
            responseCode = "404", description = "User not found",
            content = [Content(schema = Schema(implementation = ApiResponse::class))]
        ),
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun getById(
        @Parameter(description = "User UUID") @PathVariable id: UUID
    ): ResponseEntity<ApiResponse<UserResponse>> =
        ResponseEntity.ok(ApiResponse.success(userService.findById(id).toResponse()))

    @Operation(summary = "Get all users", description = "Requires ADMIN role.")
    @ApiResponses(
        SwaggerResponse(responseCode = "200", description = "List of users"),
        SwaggerResponse(
            responseCode = "403", description = "Access denied",
            content = [Content(schema = Schema(implementation = ApiResponse::class))]
        ),
    )
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    fun getAll(): ResponseEntity<ApiResponse<List<UserResponse>>> =
        ResponseEntity.ok(ApiResponse.success(userService.findAll().map { it.toResponse() }))
}
