package com.studentspend.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.studentspend.dto.CategoryBreakdown;
import com.studentspend.dto.ExpenseFilter;
import com.studentspend.dto.WeekSpend;
import com.studentspend.entity.Expense;
import com.studentspend.entity.ExpenseCategory;
import com.studentspend.entity.User;
import com.studentspend.service.AnalyticsService;
import com.studentspend.service.ExpenseService;
import com.studentspend.service.PageSupport;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AnalyticsController {

    private final PageSupport pageSupport;
    private final ExpenseService expenseService;
    private final AnalyticsService analyticsService;

    @GetMapping("/analytics")
    public String analytics(@RequestParam(required = false) String month,
                            @RequestParam(required = false) ExpenseCategory category,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                            Model model,
                            Authentication authentication) {
        User user = pageSupport.currentUser(authentication);
        ExpenseFilter filter = ExpenseFilter.resolve(month, category, from, to, pageSupport.today());
        YearMonth selectedMonth = filter.getMonth();

        LocalDate monthStart = selectedMonth.atDay(1);
        LocalDate monthEnd = selectedMonth.atEndOfMonth();
        double monthlySpent = expenseService.sumBetween(user, monthStart, monthEnd);
        double monthlyBudget = user.getMonthlyBudget() == null ? 0.0 : user.getMonthlyBudget();
        boolean overBudget = monthlySpent > monthlyBudget;
        double budgetDifference = Math.abs(monthlySpent - monthlyBudget);
        double budgetUsage = monthlyBudget > 0
                ? Math.min((monthlySpent / monthlyBudget) * 100.0, 100.0)
                : 0.0;

        List<CategoryBreakdown> breakdown = analyticsService.categoryBreakdown(user, selectedMonth, monthlySpent);
        List<WeekSpend> weeklySpending = analyticsService.weekSpending(user, selectedMonth);

        List<Expense> filteredExpenses = expenseService.findFiltered(
                user, filter.getRangeStart(), filter.getRangeEnd(), filter.getCategory());
        double filteredTotal = filteredExpenses.stream()
                .mapToDouble(expense -> expense.getAmount() == null ? 0.0 : expense.getAmount())
                .sum();

        model.addAttribute("filter", filter);
        model.addAttribute("selectedMonth", selectedMonth);
        model.addAttribute("monthLabel", selectedMonth);
        model.addAttribute("monthlySpent", monthlySpent);
        model.addAttribute("monthlyBudget", monthlyBudget);
        model.addAttribute("budgetConfigured", monthlyBudget > 0);
        model.addAttribute("overBudget", overBudget);
        model.addAttribute("budgetDifference", budgetDifference);
        model.addAttribute("budgetUsage", budgetUsage);

        model.addAttribute("categoryBreakdown", breakdown);
        model.addAttribute("categoryLabels", breakdown.stream()
                .map(item -> item.getCategory().getLabel()).toList());
        model.addAttribute("categoryTotals", breakdown.stream()
                .map(CategoryBreakdown::getTotal).toList());
        model.addAttribute("categoryColors", breakdown.stream()
                .map(item -> item.getCategory().getChartColor()).toList());

        model.addAttribute("weekSpending", weeklySpending);
        model.addAttribute("weekLabels", weeklySpending.stream().map(WeekSpend::getLabel).toList());
        model.addAttribute("weekRanges", weeklySpending.stream().map(WeekSpend::getRangeLabel).toList());
        model.addAttribute("weekTotals", weeklySpending.stream().map(WeekSpend::getTotal).toList());

        model.addAttribute("filteredExpenses", filteredExpenses);
        model.addAttribute("filteredTotal", filteredTotal);
        model.addAttribute("filteredCount", filteredExpenses.size());
        model.addAttribute("hasData", monthlySpent > 0);

        pageSupport.addQuickExpenseForm(model);
        return "analytics";
    }
}
