package com.expensetracker;

import com.expensetracker.dto.ExpenseDTO;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.service.ExpenseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ExpenseService expenseService;

    private Category groceries;

    @BeforeEach
    void setUp() {
        groceries = new Category("Groceries", "#2F6F4E");
        groceries.setId(1L);
    }

    @Test
    void create_savesExpenseAndReturnsDto() {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setAmount(new BigDecimal("42.50"));
        dto.setDescription("Weekly shop");
        dto.setDate(LocalDate.of(2026, 1, 15));
        dto.setCategoryId(1L);

        Expense saved = new Expense(dto.getAmount(), dto.getDescription(), dto.getDate(), groceries);
        saved.setId(100L);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(groceries));
        when(expenseRepository.save(any(Expense.class))).thenReturn(saved);

        ExpenseDTO result = expenseService.create(dto);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getAmount()).isEqualByComparingTo("42.50");
        assertThat(result.getCategoryName()).isEqualTo("Groceries");
    }

    @Test
    void create_throwsWhenCategoryMissing() {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setAmount(BigDecimal.TEN);
        dto.setDate(LocalDate.now());
        dto.setCategoryId(999L);

        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> expenseService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void delete_throwsWhenExpenseMissing() {
        when(expenseRepository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> expenseService.delete(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findById_returnsMappedDto() {
        Expense expense = new Expense(new BigDecimal("19.99"), "Coffee", LocalDate.of(2026, 2, 1), groceries);
        expense.setId(7L);
        when(expenseRepository.findById(7L)).thenReturn(Optional.of(expense));

        ExpenseDTO result = expenseService.findById(7L);

        assertThat(result.getDescription()).isEqualTo("Coffee");
        assertThat(result.getCategoryId()).isEqualTo(1L);
    }
}
