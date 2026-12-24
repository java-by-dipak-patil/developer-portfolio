package com.portfolio.portfolio_api.validation;

import com.portfolio.portfolio_api.dto.request.ExperienceRequest;
import com.portfolio.portfolio_api.entity.EmploymentType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Plain Bean Validation tests (no Spring) for the date rules on ExperienceRequest.
 */
class DateRangeValidatorTest {

    private static final LocalDate TODAY = LocalDate.now();

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void finishedJobWithValidDatesIsValid() {
        assertThat(validate(TODAY.minusYears(3), TODAY.minusYears(1), false)).isEmpty();
    }

    @Test
    void currentJobWithoutEndDateIsValid() {
        assertThat(validate(TODAY.minusYears(1), null, true)).isEmpty();
    }

    @Test
    void jobStartedAndEndedTodayIsValid() {
        assertThat(validate(TODAY, TODAY, false)).isEmpty();
    }

    @Test
    void currentJobWithEndDateIsRejected() {
        assertEndDateError(validate(TODAY.minusYears(1), TODAY.minusMonths(1), true),
                "End date must be empty when currentlyWorking is true");
    }

    @Test
    void finishedJobWithoutEndDateIsRejected() {
        assertEndDateError(validate(TODAY.minusYears(1), null, false),
                "End date is required when currentlyWorking is false");
    }

    @Test
    void endDateBeforeStartDateIsRejected() {
        assertEndDateError(validate(TODAY.minusYears(1), TODAY.minusYears(2), false),
                "End date cannot be before start date");
    }

    @Test
    void futureDatesAreRejected() {
        Set<ConstraintViolation<ExperienceRequest>> violations =
                validate(TODAY.plusDays(1), TODAY.plusDays(2), false);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString() + ": " + v.getMessage())
                .contains("startDate: Start date cannot be in the future",
                        "endDate: End date cannot be in the future");
    }

    @Test
    void missingStartDateIsReportedOnceOnStartDate() {
        Set<ConstraintViolation<ExperienceRequest>> violations = validate(null, null, true);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString() + ": " + v.getMessage())
                .containsExactly("startDate: Start date is required");
    }

    private static void assertEndDateError(Set<ConstraintViolation<ExperienceRequest>> violations, String message) {
        assertThat(violations).hasSize(1);
        ConstraintViolation<ExperienceRequest> violation = violations.iterator().next();
        assertThat(violation.getPropertyPath().toString()).isEqualTo("endDate");
        assertThat(violation.getMessage()).isEqualTo(message);
    }

    private static Set<ConstraintViolation<ExperienceRequest>> validate(
            LocalDate start, LocalDate end, boolean currentlyWorking) {
        return validator.validate(new ExperienceRequest(
                "Acme", "Java Developer", EmploymentType.FULL_TIME, "Pune",
                start, end, currentlyWorking, null, null));
    }
}
