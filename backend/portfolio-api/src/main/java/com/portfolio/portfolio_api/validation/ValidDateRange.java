package com.portfolio.portfolio_api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Class-level constraint for a {@link DateRange}:
 * <ul>
 *   <li>end date must not be before start date</li>
 *   <li>if {@link #ongoingField()} is set: ongoing -> no end date; finished -> end date required</li>
 * </ul>
 * Violations are reported on the end-date field so clients see them in fieldErrors.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateRangeValidator.class)
public @interface ValidDateRange {

    String message() default "Invalid date range";

    /** JSON name of the start date field, e.g. "issueDate". */
    String startField() default "startDate";

    /** JSON name of the end date field, e.g. "expiryDate". Violations are attached to it. */
    String endField() default "endDate";

    /** JSON name of the ongoing flag, e.g. "currentlyWorking". Empty = no ongoing rules. */
    String ongoingField() default "";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
