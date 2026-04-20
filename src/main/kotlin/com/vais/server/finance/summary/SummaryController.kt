package com.vais.server.finance.summary

import com.vais.server.common.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Finance / Summary")
@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/finance")
class SummaryController(private val service: SummaryService) {

    @Operation(
        summary = "Capital summary",
        description = "Net worth = cash + liquid assets + issued loans − debt. Forecast covers next 30 days of scheduled operations."
    )
    @GetMapping("/summary")
    fun summary() = ResponseEntity.ok(ApiResponse.success(service.getSummary()))
}
