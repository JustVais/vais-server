package com.vais.server.finance.account

import com.vais.server.common.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@Tag(name = "Finance / Accounts")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/finance/accounts")
class AccountController(private val service: AccountService) {

    @Operation(summary = "List all active accounts")
    @GetMapping
    fun getAll() = ResponseEntity.ok(ApiResponse.success(service.findAll().map { it.toResponse() }))

    @Operation(summary = "Get account by ID")
    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) =
        ResponseEntity.ok(ApiResponse.success(service.findById(id).toResponse()))

    @Operation(summary = "Create account")
    @PostMapping
    fun create(@Valid @RequestBody req: AccountRequest) =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(service.create(req).toResponse()))

    @Operation(summary = "Update account")
    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Valid @RequestBody req: AccountRequest) =
        ResponseEntity.ok(ApiResponse.success(service.update(id, req).toResponse()))

    @Operation(summary = "Archive account")
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): ResponseEntity<ApiResponse<Nothing>> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
