package com.portfolio.finance.report;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

/**
 * Reports are read-only views over the transactions, so this controller only has GETs.
 *
 * GET /api/reports/monthly?month=2026-11&accountId=1
 * Spring converts "2026-11" into a YearMonth by itself; an invalid value ("2026-13", "nov")
 * becomes a 400 ProblemDetail through GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Summaries calculated from the transactions")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/monthly")
    @Operation(summary = "Income, expenses, balance and total per category for one month")
    public MonthlyReport monthly(
            @Parameter(description = "Month in the format yyyy-MM; defaults to the current month", example = "2026-11")
            @RequestParam(required = false) YearMonth month,
            @Parameter(description = "Only transactions of this account; defaults to all accounts")
            @RequestParam(required = false) Long accountId) {
        return service.monthly(month, accountId);
    }
}
