package com.studentspend.dto;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import com.studentspend.entity.ExpenseCategory;

import lombok.Getter;

/**
 * Resolves the analytics/expense-history filters. A month is always available
 * for the charts, while explicit date fields narrow the history table when
 * supplied.
 */
@Getter
public class ExpenseFilter {

    private final YearMonth month;
    private final ExpenseCategory category;
    private final LocalDate from;
    private final LocalDate to;
    private final LocalDate rangeStart;
    private final LocalDate rangeEnd;

    private ExpenseFilter(YearMonth month, ExpenseCategory category, LocalDate from, LocalDate to,
                          LocalDate rangeStart, LocalDate rangeEnd) {
        this.month = month;
        this.category = category;
        this.from = from;
        this.to = to;
        this.rangeStart = rangeStart;
        this.rangeEnd = rangeEnd;
    }

    public static ExpenseFilter resolve(String monthValue, ExpenseCategory category,
                                        LocalDate from, LocalDate to, LocalDate today) {
        YearMonth month = parseMonth(monthValue, today);
        LocalDate rangeStart;
        LocalDate rangeEnd;

        if (from != null || to != null) {
            rangeStart = from != null ? from : month.atDay(1);
            rangeEnd = to != null ? to : month.atEndOfMonth();
            if (rangeStart.isAfter(rangeEnd)) {
                LocalDate swap = rangeStart;
                rangeStart = rangeEnd;
                rangeEnd = swap;
            }
        } else {
            rangeStart = month.atDay(1);
            rangeEnd = month.atEndOfMonth();
        }

        return new ExpenseFilter(month, category, from, to, rangeStart, rangeEnd);
    }

    public static YearMonth parseMonth(String value, LocalDate today) {
        if (value == null || value.isBlank()) {
            return YearMonth.from(today);
        }
        try {
            return YearMonth.parse(value.trim());
        } catch (DateTimeParseException ex) {
            return YearMonth.from(today);
        }
    }

    public String getMonthValue() {
        return month.toString();
    }

    public boolean isDateRangeFiltered() {
        return from != null || to != null;
    }
}
