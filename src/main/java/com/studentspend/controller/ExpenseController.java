package com.studentspend.controller;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.studentspend.dto.ExpenseFilter;
import com.studentspend.dto.ExpenseForm;
import com.studentspend.dto.QuickExpenseForm;
import com.studentspend.dto.WeeklySummary;
import com.studentspend.entity.Expense;
import com.studentspend.entity.ExpenseCategory;
import com.studentspend.entity.User;
import com.studentspend.service.ExpenseService;
import com.studentspend.service.PageSupport;
import com.studentspend.util.WeekUtils;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ExpenseController {

    private final PageSupport pageSupport;
    private final ExpenseService expenseService;

    @GetMapping("/expenses")
    public String expenses(@RequestParam(required = false) String month,
                           @RequestParam(required = false) ExpenseCategory category,
                           @RequestParam(required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @RequestParam(required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           Model model,
                           Authentication authentication) {
        User user = pageSupport.currentUser(authentication);
        ExpenseFilter filter = ExpenseFilter.resolve(month, category, from, to, pageSupport.today());
        List<Expense> expenses = expenseService.findFiltered(
                user, filter.getRangeStart(), filter.getRangeEnd(), filter.getCategory());
        double filteredTotal = expenses.stream()
                .mapToDouble(expense -> expense.getAmount() == null ? 0.0 : expense.getAmount())
                .sum();

        model.addAttribute("expenses", expenses);
        model.addAttribute("filter", filter);
        model.addAttribute("filteredTotal", filteredTotal);
        model.addAttribute("filteredCount", expenses.size());

        pageSupport.addQuickExpenseForm(model);
        return "expenses/index";
    }

    @GetMapping("/expenses/new")
    public String newExpense(Model model) {
        ExpenseForm form = new ExpenseForm();
        form.setExpenseDate(pageSupport.today());
        model.addAttribute("expenseForm", form);
        model.addAttribute("formMode", "add");
        return "expenses/form";
    }

    @GetMapping("/expenses/{id}/edit")
    public String editExpense(@PathVariable Long id, Model model, Authentication authentication) {
        User user = pageSupport.currentUser(authentication);
        Expense expense = expenseService.requireOwned(user, id);
        model.addAttribute("expenseForm", ExpenseForm.from(expense));
        model.addAttribute("formMode", "edit");
        model.addAttribute("expenseId", id);
        return "expenses/form";
    }

    @PostMapping("/expenses")
    public String createExpense(@Valid @ModelAttribute("expenseForm") ExpenseForm form,
                                BindingResult bindingResult,
                                Model model,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        model.addAttribute("formMode", "add");
        if (bindingResult.hasErrors()) {
            return "expenses/form";
        }

        User user = pageSupport.currentUser(authentication);
        expenseService.addExpense(user, form);

        LocalDate today = pageSupport.today();
        var week = WeekUtils.currentWeek(today);
        double weeklySpent = expenseService.sumBetween(user, week.getStart(), week.getEnd());
        WeeklySummary weekly = WeeklySummary.of(week.getStart(), week.getEnd(), user.getWeeklyGoal(), weeklySpent);

        redirectAttributes.addFlashAttribute("success",
                weekly.isOver()
                        ? "Expense added. Your weekly budget is now over the limit."
                        : "Expense added successfully.");
        if (weekly.isOver()) {
            redirectAttributes.addFlashAttribute("redSignalTriggered", true);
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/expenses/quick")
    public String createQuickExpense(@ModelAttribute QuickExpenseForm form,
                                     Authentication authentication,
                                     RedirectAttributes redirectAttributes) {
        if (form.getExpenseDate() == null) {
            redirectAttributes.addFlashAttribute("error", "Choose the date for this expense.");
            return "redirect:/dashboard";
        }

        List<ExpenseCategory> selected = form.getCategories() == null
                ? List.of()
                : form.getCategories().stream().filter(Objects::nonNull).distinct().toList();
        if (selected.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Choose at least one category.");
            return "redirect:/dashboard";
        }

        User user = pageSupport.currentUser(authentication);
        int savedCount;
        if (selected.size() == 1) {
            ExpenseCategory category = selected.get(0);
            Double amount = form.getAmount();
            if (amount == null || amount <= 0) {
                amount = form.getCategoryAmounts() == null ? null : form.getCategoryAmounts().get(category.name());
            }
            if (amount == null || amount <= 0) {
                redirectAttributes.addFlashAttribute("error", "Enter an amount greater than zero.");
                return "redirect:/dashboard";
            }
            Map<ExpenseCategory, Double> amounts = new LinkedHashMap<>();
            amounts.put(category, amount);
            expenseService.addExpenses(user, amounts, form.getNote(), form.getExpenseDate());
            savedCount = 1;
        } else if ("split".equalsIgnoreCase(form.getMode())) {
            Map<ExpenseCategory, Double> amounts = new LinkedHashMap<>();
            for (ExpenseCategory category : selected) {
                Double amount = form.getCategoryAmounts() == null ? null : form.getCategoryAmounts().get(category.name());
                if (amount == null || amount <= 0) {
                    redirectAttributes.addFlashAttribute("error",
                            "Enter an amount greater than zero for " + category.getLabel() + ".");
                    return "redirect:/dashboard";
                }
                amounts.put(category, amount);
            }
            expenseService.addExpenses(user, amounts, form.getNote(), form.getExpenseDate());
            savedCount = amounts.size();
        } else {
            Double total = form.getAmount();
            if (total == null || total <= 0) {
                redirectAttributes.addFlashAttribute("error", "Enter a combined amount greater than zero.");
                return "redirect:/dashboard";
            }
            expenseService.addCombinedExpense(user, total, selected, form.getNote(), form.getExpenseDate());
            savedCount = 1;
        }

        LocalDate today = pageSupport.today();
        var week = WeekUtils.currentWeek(today);
        double weeklySpent = expenseService.sumBetween(user, week.getStart(), week.getEnd());
        WeeklySummary weekly = WeeklySummary.of(week.getStart(), week.getEnd(), user.getWeeklyGoal(), weeklySpent);

        String success = savedCount == 1
                ? "Expense added successfully."
                : savedCount + " expenses added successfully.";
        redirectAttributes.addFlashAttribute("success",
                weekly.isOver()
                        ? success + " Your weekly budget is now over the limit."
                        : success);
        if (weekly.isOver()) {
            redirectAttributes.addFlashAttribute("redSignalTriggered", true);
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/expenses/{id}")
    public String updateExpense(@PathVariable Long id,
                                @Valid @ModelAttribute("expenseForm") ExpenseForm form,
                                BindingResult bindingResult,
                                Model model,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        model.addAttribute("formMode", "edit");
        model.addAttribute("expenseId", id);
        if (bindingResult.hasErrors()) {
            return "expenses/form";
        }

        User user = pageSupport.currentUser(authentication);
        expenseService.updateExpense(user, id, form);
        redirectAttributes.addFlashAttribute("success", "Expense updated successfully.");
        return "redirect:/expenses";
    }

    @PostMapping("/expenses/{id}/delete")
    public String deleteExpense(@PathVariable Long id,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User user = pageSupport.currentUser(authentication);
        expenseService.deleteExpense(user, id);
        redirectAttributes.addFlashAttribute("success", "Expense deleted.");
        return "redirect:/expenses";
    }
}
