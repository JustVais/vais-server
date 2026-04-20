package com.vais.server.finance.loan

import com.vais.server.common.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

@Tag(name = "Finance / Issued Loans")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/finance/loans/issued")
class IssuedLoanController(private val service: IssuedLoanService) {

    @Operation(summary = "List all issued loans")
    @GetMapping
    fun getAll() = ResponseEntity.ok(ApiResponse.success(service.findAll().map { it.toResponse() }))

    @Operation(summary = "Get issued loan by ID")
    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) =
        ResponseEntity.ok(ApiResponse.success(service.findById(id).toResponse()))

    @Operation(summary = "Create loan (optionally generates payment schedule from recurrence)")
    @PostMapping
    fun create(@Valid @RequestBody req: IssuedLoanRequest) =
        ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(service.create(req).toResponse()))

    @Operation(summary = "Update loan details")
    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Valid @RequestBody req: IssuedLoanRequest) =
        ResponseEntity.ok(ApiResponse.success(service.update(id, req).toResponse()))

    @Operation(summary = "Mark payment as paid")
    @PutMapping("/{loanId}/payments/{paymentId}/pay")
    fun markPaid(
        @PathVariable loanId: UUID,
        @PathVariable paymentId: UUID,
        @Valid @RequestBody req: MarkPaidRequest,
    ) = ResponseEntity.ok(ApiResponse.success(service.markPaymentPaid(loanId, paymentId, req).toResponse()))
}
