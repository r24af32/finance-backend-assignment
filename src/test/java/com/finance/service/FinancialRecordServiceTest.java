package com.finance.service;

import com.finance.dto.FinancialRecordRequest;
import com.finance.dto.FinancialRecordResponse;
import com.finance.entity.FinancialRecord;
import com.finance.entity.Role;
import com.finance.entity.User;
import com.finance.exception.ResourceNotFoundException;
import com.finance.exception.UnauthorizedException;
import com.finance.repository.FinancialRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FinancialRecordServiceTest {

    @Mock
    private FinancialRecordRepository financialRecordRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private FinancialRecordService financialRecordService;

    private User testUser;
    private FinancialRecordRequest recordRequest;

    @BeforeEach
    void setUp() {
        // Setup test user with ANALYST role
        Role analystRole = new Role();
        analystRole.setId(2L);
        analystRole.setName(Role.RoleType.ANALYST);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setRoles(new HashSet<>(Set.of(analystRole)));

        // Setup test record request
        recordRequest = FinancialRecordRequest.builder()
                .amount(100.0)
                .type("INCOME")
                .category("Salary")
                .date(LocalDate.now())
                .description("Monthly salary")
                .build();
    }

    @Test
    void testCreateRecordSuccessfully() {
        when(userService.getCurrentAuthenticatedUser()).thenReturn(testUser);
        when(userService.hasAnalystOrAdminRole(testUser)).thenReturn(true);

        FinancialRecord savedRecord = new FinancialRecord();
        savedRecord.setId(1L);
        savedRecord.setAmount(100.0);
        savedRecord.setType(FinancialRecord.RecordType.INCOME);
        savedRecord.setCategory("Salary");
        savedRecord.setDate(LocalDate.now());
        savedRecord.setDescription("Monthly salary");
        savedRecord.setUser(testUser);

        when(financialRecordRepository.save(any(FinancialRecord.class))).thenReturn(savedRecord);

        FinancialRecordResponse response = financialRecordService.createRecord(recordRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(100.0, response.getAmount());
        assertEquals("INCOME", response.getType());
        assertEquals("Salary", response.getCategory());

        verify(financialRecordRepository, times(1)).save(any(FinancialRecord.class));
    }

    @Test
    void testCreateRecordFailsForViewer() {
        Role viewerRole = new Role();
        viewerRole.setId(1L);
        viewerRole.setName(Role.RoleType.VIEWER);

        testUser.setRoles(new HashSet<>(Set.of(viewerRole)));

        when(userService.getCurrentAuthenticatedUser()).thenReturn(testUser);
        when(userService.hasAnalystOrAdminRole(testUser)).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> {
            financialRecordService.createRecord(recordRequest);
        });

        verify(financialRecordRepository, times(0)).save(any(FinancialRecord.class));
    }

    @Test
    void testGetRecordByIdNotFound() {
        when(userService.getCurrentAuthenticatedUser()).thenReturn(testUser);
        when(financialRecordRepository.findByIdAndUser(999L, testUser)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> {
            financialRecordService.getRecordById(999L);
        });
    }

    @Test
    void testUpdateRecordSuccessfully() {
        FinancialRecord existingRecord = new FinancialRecord();
        existingRecord.setId(1L);
        existingRecord.setAmount(100.0);
        existingRecord.setType(FinancialRecord.RecordType.INCOME);
        existingRecord.setCategory("Salary");
        existingRecord.setDate(LocalDate.now());
        existingRecord.setUser(testUser);
        existingRecord.setDeleted(false);

        when(userService.getCurrentAuthenticatedUser()).thenReturn(testUser);
        when(userService.hasAnalystOrAdminRole(testUser)).thenReturn(true);
        when(financialRecordRepository.findByIdAndUser(1L, testUser)).thenReturn(existingRecord);

        FinancialRecordRequest updateRequest = FinancialRecordRequest.builder()
                .amount(200.0)
                .type("EXPENSE")
                .category("Food")
                .date(LocalDate.now())
                .description("Groceries")
                .build();

        existingRecord.setAmount(200.0);
        existingRecord.setType(FinancialRecord.RecordType.EXPENSE);
        existingRecord.setCategory("Food");

        when(financialRecordRepository.save(any(FinancialRecord.class))).thenReturn(existingRecord);

        FinancialRecordResponse response = financialRecordService.updateRecord(1L, updateRequest);

        assertNotNull(response);
        assertEquals(200.0, response.getAmount());
        assertEquals("EXPENSE", response.getType());

        verify(financialRecordRepository, times(1)).save(any(FinancialRecord.class));
    }

    @Test
    void testSoftDeleteRecordSuccessfully() {
        FinancialRecord record = new FinancialRecord();
        record.setId(1L);
        record.setUser(testUser);
        record.setDeleted(false);

        when(userService.getCurrentAuthenticatedUser()).thenReturn(testUser);
        when(userService.hasAnalystOrAdminRole(testUser)).thenReturn(true);
        when(financialRecordRepository.findByIdAndUser(1L, testUser)).thenReturn(record);
        when(financialRecordRepository.save(any(FinancialRecord.class))).thenReturn(record);

        financialRecordService.softDeleteRecord(1L);

        verify(financialRecordRepository, times(1)).save(any(FinancialRecord.class));
    }
}
