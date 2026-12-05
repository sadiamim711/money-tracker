package com.studentspend.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import com.studentspend.dto.DateRange;

public final class WeekUtils {

    private WeekUtils() {
    }

    /**
     * Bangladesh's standard week runs Saturday through Friday.
     */
    public static DateRange currentWeek(LocalDate date) {
        LocalDate start = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY));
        return new DateRange(start, start.plusDays(6));
    }

    public static List<DateRange> weeksCoveringMonth(YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEnd = month.atEndOfMonth();
        LocalDate weekStart = monthStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY));

        List<DateRange> weeks = new ArrayList<>();
        while (!weekStart.isAfter(monthEnd)) {
            LocalDate weekEnd = weekStart.plusDays(6);
            LocalDate clippedStart = weekStart.isBefore(monthStart) ? monthStart : weekStart;
            LocalDate clippedEnd = weekEnd.isAfter(monthEnd) ? monthEnd : weekEnd;
            weeks.add(new DateRange(clippedStart, clippedEnd));
            weekStart = weekStart.plusWeeks(1);
        }
        return weeks;
    }
}
