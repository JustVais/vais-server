package com.vais.server.finance.asset

import com.vais.server.common.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@Tag(name = "Finance / Liquid Assets")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/finance/assets")
class LiquidAssetController(private val service: LiquidAssetService) {

    @Operation(summary = "List all liquid assets")
    @GetMapping
    fun getAll() = ResponseEntity.ok(ApiResponse.success(service.findAll().map { it.toResponse() }))

    @Operation(summary = "Get asset by ID")
    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) =
        ResponseEntity.ok(ApiResponse.success(service.findById(id).toResponse()))

    @Operation(summary = "Create liquid asset")
    @PostMapping
    fun create(@Valid @RequestBody req: LiquidAssetRequest) =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(service.create(req).toResponse()))

    @Operation(summary = "Update liquid asset")
    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Valid @RequestBody req: LiquidAssetRequest) =
        ResponseEntity.ok(ApiResponse.success(service.update(id, req).toResponse()))

    @Operation(summary = "Delete liquid asset")
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): ResponseEntity<ApiResponse<Nothing>> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
