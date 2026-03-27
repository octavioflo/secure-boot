package com.example.validation.validators;

import com.example.validation.annotations.AlphaOnly;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import static com.example.validation.Patterns.ALPHA;

public class AlphaValidator implements ConstraintValidator<AlphaOnly, String> {
  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    return new StringValidator(value).patternCheck(ALPHA).validate();
  }
}
