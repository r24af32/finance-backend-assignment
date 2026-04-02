package com.finance.controller;

import com.finance.dto.DashboardResponse;
import com.finance.dto.FinancialRecordRequest;
import com.finance.dto.FinancialRecordResponse;
import com.finance.service.FinancialRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/records")
@Tag(name = "Financial Records", description = "CRUD operations for financial records")
@SecurityRequirement(name = "Bearer Authentication")
public class FinancialRecordController {

    @Autowired
    private FinancialRecordService financialRecordService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Create financial record", description = "Create a new financial record (ANALYST and ADMIN only)")
    public ResponseEntity<FinancialRecordResponse> createRecord(@Valid @RequestBody FinancialRecordRequest request) {
        FinancialRecordResponse response = financialRecordService.createRecord(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get record by ID", description = "Retrieve a specific financial record by ID")
    public ResponseEntity<FinancialRecordResponse> getRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(financialRecordService.getRecordById(id));
    }

    @GetMapping
    @Operation(summary = "Get all records", description = "Retrieve paginated list of all financial records for current user")
    public ResponseEntity<Page<FinancialRecordResponse>> getAllRecords(Pageable pageable) {
        return ResponseEntity.ok(financialRecordService.getAllRecords(pageable));
    }

    @GetMapping("/filter/type")
    @Operation(summary = "Filter by type", description = "Retrieve records filtered by type (INCOME or EXPENSE)")
    public ResponseEntity<Page<FinancialRecordResponse>> getRecordsByType(
            @RequestParam String type,
            Pageable pageable) {
        return ResponseEntity.ok(financialRecordService.getRecordsByType(type, pageable));
    }

    @GetMapping("/filter/category")
    @Operation(summary = "Filter by category", description = "Retrieve records filtered by category")
    public ResponseEntity<Page<FinancialRecordResponse>> getRecordsByCategory(
            @RequestParam String category,
            Pageable pageable) {
        return ResponseEntity.ok(financialRecordService.getRecordsByCategory(category, pageable));
    }

    @GetMapping("/filter/date-range")
    @Operation(summary = "Filter by date range", description = "Retrieve records within a date range")
    public ResponseEntity<Page<FinancialRecordResponse>> getRecordsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Pageable pageable) {
        return ResponseEntity.ok(financialRecordService.getRecordsByDateRange(startDate, endDate, pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search records", description = "Search records by category or description")
    public ResponseEntity<Page<FinancialRecordResponse>> searchRecords(
            @RequestParam String searchTerm,
            Pageable pageable) {
        return ResponseEntity.ok(financialRecordService.searchRecords(searchTerm, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Update record", description = "Update an existing financial record (ANALYST and ADMIN only)")
    public ResponseEntity<FinancialRecordResponse> updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody FinancialRecordRequest request) {
        FinancialRecordResponse response = financialRecordService.updateRecord(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ANALYST', 'ADMIN')")
    @Operation(summary = "Delete record", description = "Soft delete a financial record (ANALYST and ADMIN only)")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long id) {
        financialRecordService.softDeleteRecord(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard/summary")
    @Operation(summary = "Get dashboard summary", description = "Retrieve dashboard analytics: total income, expenses, net balance, category breakdown, and recent activity")
    public ResponseEntity<DashboardResponse> getDashboardSummary() {
        return ResponseEntity.ok(financialRecordService.getDashboardSummary());
    }
}
