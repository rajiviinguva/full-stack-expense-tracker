package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("""
            SELECT e FROM Expense e
            WHERE (:categoryId IS NULL OR e.category.id = :categoryId)
              AND (:startDate IS NULL OR e.date >= :startDate)
              AND (:endDate IS NULL OR e.date <= :endDate)
            ORDER BY e.date DESC, e.id DESC
            """)
    Page<Expense> search(@Param("categoryId") Long categoryId,
                          @Param("startDate") LocalDate startDate,
                          @Param("endDate") LocalDate endDate,
                          Pageable pageable);

    @Query("""
            SELECT e.category.name AS categoryName, e.category.colorHex AS colorHex, SUM(e.amount) AS total
            FROM Expense e
            WHERE (:startDate IS NULL OR e.date >= :startDate)
              AND (:endDate IS NULL OR e.date <= :endDate)
            GROUP BY e.category.name, e.category.colorHex
            ORDER BY total DESC
            """)
    List<CategoryTotal> totalsByCategory(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT FUNCTION('DATE_FORMAT', e.date, '%Y-%m') AS month, SUM(e.amount) AS total
            FROM Expense e
            GROUP BY FUNCTION('DATE_FORMAT', e.date, '%Y-%m')
            ORDER BY month
            """)
    List<MonthTotal> totalsByMonth();

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.date >= :startDate AND e.date <= :endDate")
    BigDecimal sumBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    interface CategoryTotal {
        String getCategoryName();
        String getColorHex();
        BigDecimal getTotal();
    }

    interface MonthTotal {
        String getMonth();
        BigDecimal getTotal();
    }
}
