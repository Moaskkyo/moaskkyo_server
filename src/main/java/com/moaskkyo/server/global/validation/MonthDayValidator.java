package com.moaskkyo.server.global.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class MonthDayValidator implements ConstraintValidator<ValidMonthDay, String> {

    public static final int BIRTH_YEAR = 2000;

    private static final Pattern FORMAT = Pattern.compile("^\\d{2}-\\d{2}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        if (!FORMAT.matcher(value).matches()) {
            return false;
        }
        try {
            LocalDate.of(BIRTH_YEAR, Integer.parseInt(value.substring(0, 2)), Integer.parseInt(value.substring(3, 5)));
            return true;
        } catch (DateTimeException e) {
            return false;
        }
    }
}
