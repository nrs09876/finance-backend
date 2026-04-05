package com.finance.backend.repository;

import com.finance.backend.entity.Transaction;
import com.finance.backend.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Paginated list — exclude soft-deleted
    Page<Transaction> findByDeletedFalse(Pageable pageable);

    // Filter by type
    Page<Transaction> findByTypeAndDeletedFalse(TransactionType type, Pageable pageable);

    // Filter by category
    Page<Transaction> findByCategoryIgnoreCaseAndDeletedFalse(String category, Pageable pageable);

    // Filter by date range
    Page<Transaction> findByDateBetweenAndDeletedFalse(LocalDate start, LocalDate end, Pageable pageable);

    // Combined filter: type + category + date range
    @Query("""
            SELECT t FROM Transaction t
            WHERE t.deleted = false
              AND (:type IS NULL OR t.type = :type)
              AND (:category IS NULL OR LOWER(t.category) = LOWER(:category))
              AND (:startDate IS NULL OR t.date >= :startDate)
              AND (:endDate IS NULL OR t.date <= :endDate)
            """)
    Page<Transaction> findWithFilters(
            @Param("type") TransactionType type,
            @Param("category") String category,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    // Dashboard: total by type
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type = :type AND t.deleted = false")
    BigDecimal sumByType(@Param("type") TransactionType type);

    // Dashboard: category-wise totals
    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t WHERE t.deleted = false GROUP BY t.category")
    List<Object[]> sumByCategory();

    // Dashboard: monthly trend
    @Query("""
            SELECT MONTH(t.date), YEAR(t.date), t.type, SUM(t.amount)
            FROM Transaction t
            WHERE t.deleted = false AND YEAR(t.date) = :year
            GROUP BY YEAR(t.date), MONTH(t.date), t.type
            ORDER BY YEAR(t.date), MONTH(t.date)
            """)
    List<Object[]> monthlyTrend(@Param("year") int year);

    // Recent transactions
    List<Transaction> findTop10ByDeletedFalseOrderByCreatedAtDesc();
}
