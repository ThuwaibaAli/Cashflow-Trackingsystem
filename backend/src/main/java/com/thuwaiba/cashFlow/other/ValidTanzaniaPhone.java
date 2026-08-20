package com.thuwaiba.cashFlow.other;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TanzaniaPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTanzaniaPhone {
    String message() default "The phone number is unrecognized or the network is not valid in Tanzania.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
