package com.syfe.finance.controller;

import com.syfe.finance.dto.CategorySummaryResponse;
import com.syfe.finance.dto.MonthlySummaryResponse;
import com.syfe.finance.entity.User;
import com.syfe.finance.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly-summary")
    @Operation(summary = "Get income/expense summary for a month (format: YYYY-MM)")
    public ResponseEntity<MonthlySummaryResponse> monthlySummary(
            @AuthenticationPrincipal User user,
            @RequestParam String month) {
        return ResponseEntity.ok(reportService.getMonthlySummary(user, month));
    }

    @GetMapping("/category-summary")
    @Operation(summary = "Get expense breakdown by category for a month")
    public ResponseEntity<List<CategorySummaryResponse>> categorySummary(
            @AuthenticationPrincipal User user,
            @RequestParam String month) {
        return ResponseEntity.ok(reportService.getCategorySummary(user, month));
    }
}
