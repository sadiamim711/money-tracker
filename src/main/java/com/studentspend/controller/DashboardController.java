package com.studentspend.controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.studentspend.dto.DateRange;
import com.studentspend.dto.WeeklySummary;
import com.studentspend.entity.Expense;
import com.studentspend.entity.User;
import com.studentspend.service.ExpenseService;
import com.studentspend.service.PageSupport;
import com.studentspend.util.WeekUtils;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final PageSupport pageSupport;
    private final ExpenseService expenseService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        User user = pageSupport.currentUser(authentication);
        LocalDate today = pageSupport.today();
        DateRange week = WeekUtils.currentWeek(today);

        double weeklySpent = expenseService.sumBetween(user, week.getStart(), week.getEnd());
        WeeklySummary weeklySummary = WeeklySummary.of(
                week.getStart(), week.getEnd(), user.getWeeklyGoal(), weeklySpent);

        List<Expense> todayExpenses = expenseService.findForDate(user, today);
        double todayTotal = todayExpenses.stream()
                .mapToDouble(expense -> expense.getAmount() == null ? 0.0 : expense.getAmount())
                .sum();

        YearMonth month = YearMonth.from(today);
        double monthlySpent = expenseService.sumBetween(user, month.atDay(1), month.atEndOfMonth());
        double monthlyBudget = user.getMonthlyBudget() == null ? 0.0 : user.getMonthlyBudget();
        double monthlyUsage = monthlyBudget > 0
                ? Math.min((monthlySpent / monthlyBudget) * 100.0, 100.0)
                : 0.0;

        model.addAttribute("weeklySummary", weeklySummary);
        model.addAttribute("today", today);
        model.addAttribute("todayExpenses", todayExpenses);
        model.addAttribute("todayTotal", todayTotal);
        model.addAttribute("monthlySpent", monthlySpent);
        model.addAttribute("monthlyBudget", monthlyBudget);
        model.addAttribute("monthlyUsage", monthlyUsage);
        model.addAttribute("currentMonth", month);
        model.addAttribute("weekRange", week);

        pageSupport.addQuickExpenseForm(model);
        return "dashboard";
    }
}
