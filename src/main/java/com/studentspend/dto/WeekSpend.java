package com.studentspend.dto;

import java.time.LocalDate;

import lombok.Getter;

@Getter
public class WeekSpend {

    private final String label;
    private final String rangeLabel;
    private final LocalDate start;
    private final LocalDate end;
    private final double total;

    public WeekSpend(String label, String rangeLabel, LocalDate start, LocalDate end, double total) {
        this.label = label;
        this.rangeLabel = rangeLabel;
        this.start = start;
        this.end = end;
        this.total = total;
    }
}
