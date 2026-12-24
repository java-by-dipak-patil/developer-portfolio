package com.portfolio.portfolio_api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, DateRange> {

    private String startField;
    private String endField;
    private String ongoingField;

    @Override
    public void initialize(ValidDateRange annotation) {
        this.startField = annotation.startField();
        this.endField = annotation.endField();
        this.ongoingField = annotation.ongoingField();
    }

    @Override
    public boolean isValid(DateRange range, ConstraintValidatorContext context) {
        if (range == null) {
            return true;
        }

        LocalDate start = range.startDate();
        LocalDate end = range.endDate();

        if (!ongoingField.isEmpty()) {
            if (range.ongoing() && end != null) {
                return violation(context, label(endField) + " must be empty when " + ongoingField + " is true");
            }
            if (!range.ongoing() && end == null) {
                return violation(context, label(endField) + " is required when " + ongoingField + " is false");
            }
        }
        // A missing start date is reported by @NotNull on the field itself.
        if (start != null && end != null && end.isBefore(start)) {
            return violation(context,
                    label(endField) + " cannot be before " + label(startField).toLowerCase());
        }
        return true;
    }

    // Replace the generic class-level message with a specific one attached to the end-date field.
    private boolean violation(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(endField)
                .addConstraintViolation();
        return false;
    }

    // "expiryDate" -> "Expiry date"
    private static String label(String field) {
        String spaced = field.replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase();
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }
}
