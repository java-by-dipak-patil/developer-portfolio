package com.portfolio.portfolio_api.validation;

import java.time.LocalDate;

/**
 * Implemented by request DTOs that have a start date, an optional end date and,
 * optionally, an "ongoing" flag (e.g. currentlyWorking). Checked by {@link ValidDateRange}.
 */
public interface DateRange {

    LocalDate startDate();

    LocalDate endDate();

    /** True while the period is still running (no end date allowed). */
    default boolean ongoing() {
        return false;
    }
}
