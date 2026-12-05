package com.studentspend.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.studentspend.entity.Expense;
import com.studentspend.entity.ExpenseCategory;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpenseForm {

    @NotNull(message = "Enter an amount")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Enter a valid amount")
    private Double amount;

    @NotNull(message = "Choose a category")
    private ExpenseCategory category;

    @Size(max = 255, message = "Note must be 255 characters or fewer")
    private String note;

    @NotNull(message = "Expense date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expenseDate;

    public static ExpenseForm from(Expense expense) {
        ExpenseForm form = new ExpenseForm();
        form.setAmount(expense.getAmount());
        form.setCategory(expense.getCategory());
        form.setNote(expense.getNote());
        form.setExpenseDate(expense.getExpenseDate());
        return form;
    }
}
