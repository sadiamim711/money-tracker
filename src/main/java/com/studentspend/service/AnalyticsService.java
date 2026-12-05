package com.studentspend.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studentspend.dto.CategoryBreakdown;
import com.studentspend.dto.DateRange;
import com.studentspend.dto.WeekSpend;
import com.studentspend.entity.User;
import com.studentspend.util.WeekUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final DateTimeFormatter DAY_MONTH =
            DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private final ExpenseService expenseService;

    @Transactional(readOnly = true)
    public List<CategoryBreakdown> categoryBreakdown(User user, YearMonth month, double monthlySpent) {
        return expenseService.categoryBreakdown(
                user, month.atDay(1), month.atEndOfMonth(), monthlySpent);
    }

    @Transactional(readOnly = true)
    public List<WeekSpend> weekSpending(User user, YearMonth month) {
        List<DateRange> weeks = WeekUtils.weeksCoveringMonth(month);
        List<WeekSpend> result = new ArrayList<>(weeks.size());

        for (int i = 0; i < weeks.size(); i++) {
            DateRange week = weeks.get(i);
            double total = expenseService.sumBetween(user, week.getStart(), week.getEnd());
            String range = formatRange(week.getStart(), week.getEnd());
            result.add(new WeekSpend("Wk " + (i + 1), range, week.getStart(), week.getEnd(), total));
        }
        return result;
    }

    private String formatRange(LocalDate start, LocalDate end) {
        if (start.getMonth() == end.getMonth()) {
            return start.getDayOfMonth() + "–" + end.getDayOfMonth() + " "
                    + end.format(DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH));
        }
        return start.format(DAY_MONTH) + " – " + end.format(DAY_MONTH);
    }
}
