package com.perfumaria.dto.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SenhaForteValidator.class)
public @interface SenhaForte {
    String message() default "Use no mínimo 6 caracteres (máximo de 72 bytes).";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}