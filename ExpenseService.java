package com.expensetracker.service;

import com.expensetracker.dto.ExpenseDTO;
import com.expensetracker.dto.ExpenseSummaryDTO;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.model.Category;
import com.expensetracker.model.Expense;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.ExpenseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;

    public ExpenseService(ExpenseRepository expenseRepository, CategoryRepository categoryRepository) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<ExpenseDTO> search(Long categoryId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return expenseRepository.search(categoryId, startDate, endDate, pageable).map(this::toDto);
    }

    public ExpenseDTO findById(Long id) {
        return toDto(getOrThrow(id));
    }

    public ExpenseDTO create(ExpenseDTO dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category " + dto.getCategoryId() + " not found"));
        Expense expense = new Expense(dto.getAmount(), dto.getDescription(), dto.getDate(), category);
        return toDto(expenseRepository.save(expense));
    }

    public ExpenseDTO update(Long id, ExpenseDTO dto) {
        Expense expense = getOrThrow(id);
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category " + dto.getCategoryId() + " not found"));
        expense.setAmount(dto.getAmount());
        expense.setDescription(dto.getDescription());
        expense.setDate(dto.getDate());
        expense.setCategory(category);
        return toDto(expenseRepository.save(expense));
    }

    public void delete(Long id) {
        if (!expenseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Expense " + id + " not found");
        }
        expenseRepository.deleteById(id);
    }

    public ExpenseSummaryDTO summary(LocalDate startDate, LocalDate endDate) {
        BigDecimal total = expenseRepository.sumBetween(startDate, endDate);

        List<ExpenseSummaryDTO.CategoryTotalDTO> byCategory = expenseRepository
                .totalsByCategory(startDate, endDate).stream()
                .map(row -> new ExpenseSummaryDTO.CategoryTotalDTO(row.getCategoryName(), row.getColorHex(), row.getTotal()))
                .toList();

        List<ExpenseSummaryDTO.MonthTotalDTO> byMonth = expenseRepository
                .totalsByMonth().stream()
                .map(row -> new ExpenseSummaryDTO.MonthTotalDTO(row.getMonth(), row.getTotal()))
                .toList();

        return new ExpenseSummaryDTO(total, byCategory, byMonth);
    }

    private Expense getOrThrow(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense " + id + " not found"));
    }

    private ExpenseDTO toDto(Expense e) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(e.getId());
        dto.setAmount(e.getAmount());
        dto.setDescription(e.getDescription());
        dto.setDate(e.getDate());
        dto.setCategoryId(e.getCategory().getId());
        dto.setCategoryName(e.getCategory().getName());
        dto.setCategoryColorHex(e.getCategory().getColorHex());
        return dto;
    }
}
