package com.studentspend.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;

import com.studentspend.dto.DateRange;

class WeekUtilsTest {

    @Test
    void currentWeekStartsOnSaturdayAndEndsOnFriday() {
        DateRange week = WeekUtils.currentWeek(LocalDate.of(2026, 12, 2)); // Wednesday

        assertThat(week.getStart()).isEqualTo(LocalDate.of(2026, 11, 28));
        assertThat(week.getEnd()).isEqualTo(LocalDate.of(2026, 12, 4));
    }

    @Test
    void weeksCoveringMonthAreClippedToMonthBoundaries() {
        YearMonth month = YearMonth.of(2026, 12);
        var weeks = WeekUtils.weeksCoveringMonth(month);

        assertThat(weeks).isNotEmpty();
        assertThat(weeks.get(0).getStart()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(weeks.get(weeks.size() - 1).getEnd()).isEqualTo(LocalDate.of(2026, 12, 31));
    }
}
