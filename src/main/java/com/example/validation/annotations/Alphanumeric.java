package com.example.validation.annotations;

import com.example.validation.validators.AlphanumericValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AlphanumericValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Alphanumeric {
  String message() default "Must contain only letters and numbers";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
