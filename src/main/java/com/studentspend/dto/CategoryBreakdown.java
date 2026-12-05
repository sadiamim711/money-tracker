package com.studentspend.dto;

import com.studentspend.entity.ExpenseCategory;

import lombok.Getter;

@Getter
public class CategoryBreakdown {

    private final ExpenseCategory category;
    private final double total;
    private final double percentage;

    public CategoryBreakdown(ExpenseCategory category, double total, double percentage) {
        this.category = category;
        this.total = total;
        this.percentage = percentage;
    }
}
