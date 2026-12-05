package com.studentspend.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;

import com.studentspend.entity.ExpenseCategory;

import lombok.Getter;
import lombok.Setter;

/**
 * Backs the shared quick-add modal. A single category uses the main amount
 * field, while two or more categories use one split amount per category.
 */
@Getter
@Setter
public class QuickExpenseForm {

    private List<ExpenseCategory> categories = new ArrayList<>();

    private Map<String, Double> categoryAmounts = new HashMap<>();

    /** "combined" (default) or "split" when multiple categories are selected. */
    private String mode;

    private Double amount;

    private String note;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expenseDate;
}
