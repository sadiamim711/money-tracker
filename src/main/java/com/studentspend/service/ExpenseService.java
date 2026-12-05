package com.studentspend.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentspend.dto.CategoryBreakdown;
import com.studentspend.dto.ExpenseForm;
import com.studentspend.entity.Expense;
import com.studentspend.entity.ExpenseCategory;
import com.studentspend.entity.User;
import com.studentspend.exception.ResourceNotFoundException;
import com.studentspend.repository.ExpenseRepository;
import com.studentspend.repository.projection.CategoryTotal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    @Transactional
    public Expense addExpense(User user, ExpenseForm form) {
        Expense expense = new Expense();
        expense.setUser(user);
        applyForm(expense, form);
        return expenseRepository.save(expense);
    }

    @Transactional
    public List<Expense> addExpenses(User user, Map<ExpenseCategory, Double> amounts, String note, LocalDate expenseDate) {
        String cleanNote = note == null || note.isBlank() ? null : note.trim();
        return amounts.entrySet().stream()
                .map(entry -> {
                    Expense expense = new Expense();
                    expense.setUser(user);
                    expense.setAmount(entry.getValue());
                    expense.setCategory(entry.getKey());
                    expense.setCategories(entry.getKey().name());
                    expense.setNote(cleanNote);
                    expense.setExpenseDate(expenseDate);
                    return expenseRepository.save(expense);
                })
                .toList();
    }

    /**
     * Saves one expense for a combined total, tagged with every selected
     * category. The first category is also kept as the primary category so
     * existing totals and breakdowns stay consistent.
     */
    @Transactional
    public Expense addCombinedExpense(User user, double amount, List<ExpenseCategory> categories,
                                      String note, LocalDate expenseDate) {
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("At least one category is required");
        }
        String cleanNote = note == null || note.isBlank() ? null : note.trim();
        Expense expense = new Expense();
        expense.setUser(user);
        expense.setAmount(amount);
        expense.setCategory(categories.get(0));
        expense.setCategories(String.join(",",
                categories.stream().map(ExpenseCategory::name).distinct().toList()));
        expense.setNote(cleanNote);
        expense.setExpenseDate(expenseDate);
        return expenseRepository.save(expense);
    }

    @Transactional
    public Expense updateExpense(User user, Long id, ExpenseForm form) {
        Expense expense = requireOwned(user, id);
        applyForm(expense, form);
        return expenseRepository.save(expense);
    }

    @Transactional(readOnly = true)
    public Expense requireOwned(User user, Long id) {
        return expenseRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
    }

    @Transactional
    public void deleteExpense(User user, Long id) {
        Expense expense = requireOwned(user, id);
        expenseRepository.delete(expense);
    }

    @Transactional(readOnly = true)
    public List<Expense> findForDate(User user, LocalDate date) {
        return expenseRepository.findByUserAndExpenseDateOrderByCreatedAtDesc(user, date);
    }

    @Transactional(readOnly = true)
    public List<Expense> findBetween(User user, LocalDate start, LocalDate end) {
        return expenseRepository.findByUserAndExpenseDateBetweenOrderByExpenseDateDescCreatedAtDesc(user, start, end);
    }

    @Transactional(readOnly = true)
    public double sumBetween(User user, LocalDate start, LocalDate end) {
        Double total = expenseRepository.sumByUserAndDateBetween(user, start, end);
        return total == null ? 0.0 : total;
    }

    @Transactional(readOnly = true)
    public List<Expense> findFiltered(User user, LocalDate start, LocalDate end, ExpenseCategory category) {
        Specification<Expense> specification = (root, query, cb) -> cb.equal(root.get("user"), user);
        specification = specification.and(
                (root, query, cb) -> cb.between(root.get("expenseDate"), start, end));
        if (category != null) {
            specification = specification.and(
                    (root, query, cb) -> cb.or(
                            cb.equal(root.get("category"), category),
                            cb.like(root.get("categories"), "%" + category.name() + "%")));
        }

        Sort sort = Sort.by(Sort.Order.desc("expenseDate"), Sort.Order.desc("createdAt"));
        return expenseRepository.findAll(specification, sort);
    }

    @Transactional(readOnly = true)
    public List<CategoryBreakdown> categoryBreakdown(User user, LocalDate start, LocalDate end, double totalSpent) {
        List<CategoryTotal> totals = expenseRepository.sumByCategoryBetween(user, start, end);
        return totals.stream()
                .map(row -> {
                    double total = row.getTotal() == null ? 0.0 : row.getTotal();
                    double percentage = totalSpent > 0 ? (total / totalSpent) * 100.0 : 0.0;
                    return new CategoryBreakdown(row.getCategory(), total, percentage);
                })
                .toList();
    }

    private void applyForm(Expense expense, ExpenseForm form) {
        expense.setAmount(form.getAmount());
        expense.setCategory(form.getCategory());
        expense.setCategories(form.getCategory() == null ? null : form.getCategory().name());
        expense.setNote(form.getNote() == null || form.getNote().isBlank() ? null : form.getNote().trim());
        expense.setExpenseDate(form.getExpenseDate());
    }
}
