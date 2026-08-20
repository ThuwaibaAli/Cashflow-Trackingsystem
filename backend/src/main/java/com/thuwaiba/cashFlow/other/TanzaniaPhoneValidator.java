package com.thuwaiba.cashFlow.other;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class TanzaniaPhoneValidator implements ConstraintValidator<ValidTanzaniaPhone, String> {
    private static final String PHONE_REGEX = "^(\\+?255|0)(61|62|63|65|66|67|68|69|71|73|74|75|76|77|78|79)[0-9]{7}$";
    private static final Pattern PATTERN = Pattern.compile(PHONE_REGEX);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }
        return PATTERN.matcher(value).matches();
    }
}
