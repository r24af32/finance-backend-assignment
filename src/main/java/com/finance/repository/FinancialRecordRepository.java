package com.finance.repository;

import com.finance.entity.FinancialRecord;
import com.finance.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false ORDER BY f.date DESC")
    Page<FinancialRecord> findByUserAndNotDeleted(@Param("user") User user, Pageable pageable);

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false " +
           "AND f.type = :type ORDER BY f.date DESC")
    Page<FinancialRecord> findByUserAndType(@Param("user") User user, 
                                            @Param("type") FinancialRecord.RecordType type, 
                                            Pageable pageable);

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false " +
           "AND f.category = :category ORDER BY f.date DESC")
    Page<FinancialRecord> findByUserAndCategory(@Param("user") User user, 
                                                @Param("category") String category, 
                                                Pageable pageable);

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false " +
           "AND f.date BETWEEN :startDate AND :endDate ORDER BY f.date DESC")
    Page<FinancialRecord> findByUserAndDateRange(@Param("user") User user, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate, 
                                                 Pageable pageable);

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false " +
           "AND (f.category LIKE %:searchTerm% OR f.description LIKE %:searchTerm%) " +
           "ORDER BY f.date DESC")
    Page<FinancialRecord> searchByUserAndTerm(@Param("user") User user, 
                                              @Param("searchTerm") String searchTerm, 
                                              Pageable pageable);

    @Query("SELECT COALESCE(SUM(f.amount), 0.0) FROM FinancialRecord f " +
           "WHERE f.user = :user AND f.deleted = false AND f.type = 'INCOME'")
    Double getTotalIncome(@Param("user") User user);

    @Query("SELECT COALESCE(SUM(f.amount), 0.0) FROM FinancialRecord f " +
           "WHERE f.user = :user AND f.deleted = false AND f.type = 'EXPENSE'")
    Double getTotalExpense(@Param("user") User user);

    @Query("SELECT f.category, COALESCE(SUM(f.amount), 0.0) FROM FinancialRecord f " +
           "WHERE f.user = :user AND f.deleted = false " +
           "GROUP BY f.category ORDER BY SUM(f.amount) DESC")
    List<Object[]> getCategoryTotals(@Param("user") User user);

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false " +
           "ORDER BY f.date DESC LIMIT 5")
    List<FinancialRecord> getRecentRecords(@Param("user") User user);

    @Query("SELECT COUNT(f) FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false")
    long countByUserAndNotDeleted(@Param("user") User user);

    @Query("SELECT f FROM FinancialRecord f WHERE f.user = :user AND f.deleted = false AND f.id = :id")
    FinancialRecord findByIdAndUser(@Param("id") Long id, @Param("user") User user);
}
