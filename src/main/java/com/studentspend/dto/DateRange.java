package com.studentspend.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DateRange {

    private final LocalDate start;
    private final LocalDate end;
}
