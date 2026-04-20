package com.vais.server.finance.transaction

import com.vais.server.common.ApiResponse
import com.vais.server.finance.common.Category
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.LocalDate
import java.util.UUID

@Tag(name = "Finance / Transactions")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/finance/transactions")
class TransactionController(private val service: TransactionService) {

    @Operation(summary = "List transactions with filters")
    @GetMapping
    fun getAll(
        @RequestParam accountId: UUID? = null,
        @RequestParam category: Category? = null,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) from: LocalDate = LocalDate.now().withDayOfMonth(1),
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) to: LocalDate = LocalDate.now(),
    ) = ResponseEntity.ok(ApiResponse.success(service.filter(accountId, category, from, to).map { it.toResponse() }))

    @Operation(summary = "Create transaction")
    @PostMapping
    fun create(@Valid @RequestBody req: TransactionRequest) =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(service.create(req).toResponse()))

    @Operation(summary = "Delete transaction (reverses balance)")
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): ResponseEntity<ApiResponse<Nothing>> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
