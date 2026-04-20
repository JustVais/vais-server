package com.vais.server.finance.grid

import com.vais.server.common.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.UUID

@Tag(name = "Finance / Grid")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/finance/grid")
class GridController(private val service: GridService) {

    @Operation(
        summary = "Build plan/actual grid",
        description = "granularity=MONTH — columns are months; granularity=DAY — columns are individual days"
    )
    @GetMapping
    fun getGrid(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        from: LocalDate = LocalDate.now().withDayOfMonth(1),
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        to: LocalDate = LocalDate.now().withDayOfMonth(1).plusMonths(11).let {
            it.withDayOfMonth(it.lengthOfMonth())
        },
        @RequestParam(defaultValue = "MONTH") granularity: Granularity,
        @RequestParam(required = false) accounts: List<UUID>? = null,
    ) = ResponseEntity.ok(ApiResponse.success(service.buildGrid(from, to, granularity, accounts)))

    @Operation(
        summary = "Write a grid cell",
        description = "plan → upserts planned_values; actual → creates a transaction"
    )
    @PutMapping("/cell")
    fun writeCell(@Valid @RequestBody req: GridCellWriteRequest): ResponseEntity<ApiResponse<Nothing>> {
        service.writeCell(req)
        return ResponseEntity.noContent().build()
    }
}
