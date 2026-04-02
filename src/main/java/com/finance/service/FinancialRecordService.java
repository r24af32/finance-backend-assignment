package com.finance.service;

import com.finance.dto.DashboardResponse;
import com.finance.dto.FinancialRecordRequest;
import com.finance.dto.FinancialRecordResponse;
import com.finance.entity.FinancialRecord;
import com.finance.entity.Role;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.exception.UnauthorizedException;
import com.finance.repository.FinancialRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class FinancialRecordService {

    @Autowired
    private FinancialRecordRepository financialRecordRepository;

    @Autowired
    private UserService userService;

    public FinancialRecordResponse createRecord(FinancialRecordRequest request) {
        User currentUser = userService.getCurrentAuthenticatedUser();

        // VIEWER cannot create records
        if (!userService.hasAnalystOrAdminRole(currentUser)) {
            throw new UnauthorizedException("Only analysts and admins can create records");
        }

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(FinancialRecord.RecordType.valueOf(request.getType().toUpperCase()))
                .category(request.getCategory())
                .date(request.getDate())
                .description(request.getDescription())
                .user(currentUser)
                .deleted(false)
                .build();

        record = financialRecordRepository.save(record);
        log.info("Financial record created for user: {} with id: {}", currentUser.getUsername(), record.getId());
        return convertToResponse(record);
    }

    public FinancialRecordResponse getRecordById(Long recordId) {
        User currentUser = userService.getCurrentAuthenticatedUser();

        FinancialRecord record = financialRecordRepository.findByIdAndUser(recordId, currentUser);
        if (record == null || record.getDeleted()) {
            throw new ResourceNotFoundException("FinancialRecord", "id", recordId);
        }

        return convertToResponse(record);
    }

    public Page<FinancialRecordResponse> getAllRecords(Pageable pageable) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        return financialRecordRepository.findByUserAndNotDeleted(currentUser, pageable)
                .map(this::convertToResponse);
    }

    public Page<FinancialRecordResponse> getRecordsByType(String type, Pageable pageable) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        FinancialRecord.RecordType recordType = FinancialRecord.RecordType.valueOf(type.toUpperCase());
        return financialRecordRepository.findByUserAndType(currentUser, recordType, pageable)
                .map(this::convertToResponse);
    }

    public Page<FinancialRecordResponse> getRecordsByCategory(String category, Pageable pageable) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        return financialRecordRepository.findByUserAndCategory(currentUser, category, pageable)
                .map(this::convertToResponse);
    }

    public Page<FinancialRecordResponse> getRecordsByDateRange(LocalDate startDate, LocalDate endDate, Pageable pageable) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        return financialRecordRepository.findByUserAndDateRange(currentUser, startDate, endDate, pageable)
                .map(this::convertToResponse);
    }

    public Page<FinancialRecordResponse> searchRecords(String searchTerm, Pageable pageable) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        return financialRecordRepository.searchByUserAndTerm(currentUser, searchTerm, pageable)
                .map(this::convertToResponse);
    }

    public FinancialRecordResponse updateRecord(Long recordId, FinancialRecordRequest request) {
        User currentUser = userService.getCurrentAuthenticatedUser();

        // VIEWER cannot update records
        if (!userService.hasAnalystOrAdminRole(currentUser)) {
            throw new UnauthorizedException("Only analysts and admins can update records");
        }

        FinancialRecord record = financialRecordRepository.findByIdAndUser(recordId, currentUser);
        if (record == null || record.getDeleted()) {
            throw new ResourceNotFoundException("FinancialRecord", "id", recordId);
        }

        record.setAmount(request.getAmount());
        record.setType(FinancialRecord.RecordType.valueOf(request.getType().toUpperCase()));
        record.setCategory(request.getCategory());
        record.setDate(request.getDate());
        record.setDescription(request.getDescription());

        record = financialRecordRepository.save(record);
        log.info("Financial record updated: {}", recordId);
        return convertToResponse(record);
    }

    public void softDeleteRecord(Long recordId) {
        User currentUser = userService.getCurrentAuthenticatedUser();

        // VIEWER cannot delete records
        if (!userService.hasAnalystOrAdminRole(currentUser)) {
            throw new UnauthorizedException("Only analysts and admins can delete records");
        }

        FinancialRecord record = financialRecordRepository.findByIdAndUser(recordId, currentUser);
        if (record == null || record.getDeleted()) {
            throw new ResourceNotFoundException("FinancialRecord", "id", recordId);
        }

        record.setDeleted(true);
        financialRecordRepository.save(record);
        log.info("Financial record soft deleted: {}", recordId);
    }

    public DashboardResponse getDashboardSummary() {
        User currentUser = userService.getCurrentAuthenticatedUser();

        Double totalIncome = financialRecordRepository.getTotalIncome(currentUser);
        Double totalExpense = financialRecordRepository.getTotalExpense(currentUser);
        Double netBalance = totalIncome - totalExpense;

        // Get category totals
        List<Object[]> categoryTotalsData = financialRecordRepository.getCategoryTotals(currentUser);
        Map<String, Double> categoryTotals = new LinkedHashMap<>();
        for (Object[] row : categoryTotalsData) {
            categoryTotals.put((String) row[0], (Double) row[1]);
        }

        // Get recent activity
        List<FinancialRecord> recentRecords = financialRecordRepository.getRecentRecords(currentUser);
        List<FinancialRecordResponse> recentActivity = recentRecords.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        // Get total records count
        long totalRecords = financialRecordRepository.countByUserAndNotDeleted(currentUser);

        return DashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .netBalance(netBalance)
                .categoryTotals(categoryTotals)
                .recentActivity(recentActivity)
                .totalRecords(totalRecords)
                .build();
    }

    private FinancialRecordResponse convertToResponse(FinancialRecord record) {
        return FinancialRecordResponse.builder()
                .id(record.getId())
                .amount(record.getAmount())
                .type(record.getType().name())
                .category(record.getCategory())
                .date(record.getDate())
                .description(record.getDescription())
                .userId(record.getUser().getId())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
