package com.vais.server.finance.scheduled

import com.vais.server.common.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@Tag(name = "Finance / Scheduled Operations")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/finance/scheduled")
class ScheduledOperationController(private val service: ScheduledOperationService) {

    @Operation(summary = "List all active scheduled operations")
    @GetMapping
    fun getAll() = ResponseEntity.ok(ApiResponse.success(service.findAll().map { it.toResponse() }))

    @Operation(summary = "Get scheduled operation by ID")
    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) =
        ResponseEntity.ok(ApiResponse.success(service.findById(id).toResponse()))

    @Operation(summary = "Upcoming occurrences in next N days")
    @GetMapping("/upcoming")
    fun upcoming(@RequestParam(defaultValue = "30") days: Int) =
        ResponseEntity.ok(ApiResponse.success(service.upcoming(days)))

    @Operation(summary = "Create scheduled operation")
    @PostMapping
    fun create(@Valid @RequestBody req: ScheduledOperationRequest) =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(service.create(req).toResponse()))

    @Operation(summary = "Update scheduled operation")
    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Valid @RequestBody req: ScheduledOperationRequest) =
        ResponseEntity.ok(ApiResponse.success(service.update(id, req).toResponse()))

    @Operation(summary = "Archive scheduled operation")
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): ResponseEntity<ApiResponse<Nothing>> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Execute now — creates transaction, advances next_occurrence")
    @PostMapping("/{id}/execute")
    fun execute(@PathVariable id: UUID) =
        ResponseEntity.ok(ApiResponse.success(mapOf("transactionId" to service.execute(id))))
}
