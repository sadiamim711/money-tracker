package com.studentspend.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component("dates")
public class DisplayDates {

    private static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_YEAR =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_MONTH =
            DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    public String shortDate(LocalDate date) {
        return date == null ? "" : date.format(SHORT_DATE);
    }

    public String dayMonth(LocalDate date) {
        return date == null ? "" : date.format(DAY_MONTH);
    }

    public String monthYear(YearMonth month) {
        return month == null ? "" : month.atDay(1).format(MONTH_YEAR);
    }

    public String time(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(TIME);
    }

    public String dateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(SHORT_DATE) + " · " + dateTime.format(TIME);
    }
}
