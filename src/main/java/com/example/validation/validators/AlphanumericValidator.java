package com.example.validation.validators;

import com.example.validation.annotations.Alphanumeric;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.example.validation.Patterns.ALPHANUMERIC;

public class AlphanumericValidator implements ConstraintValidator<Alphanumeric, String> {
  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    return value == null || value.matches(ALPHANUMERIC) || value.isEmpty();
  }
}
