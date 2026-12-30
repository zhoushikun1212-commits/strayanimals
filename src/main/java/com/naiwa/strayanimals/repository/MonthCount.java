package com.naiwa.strayanimals.repository;

import java.time.YearMonth;

/** One line of the monthly summary report. */
public record MonthCount(int year, int month, long total) {

    public YearMonth getYearMonth() {
        return YearMonth.of(year, month);
    }
}
