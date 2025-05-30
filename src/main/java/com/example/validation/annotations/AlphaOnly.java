package com.example.validation.annotations;

import com.example.validation.validators.AlphaValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AlphaValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface AlphaOnly {
  String message() default "Must contain only letters";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
