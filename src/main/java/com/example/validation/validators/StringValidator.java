package com.example.validation.validators;

import java.util.ArrayList;
import java.util.List;

public class StringValidator {
  private List<Boolean> isValid;
  private String input;

  public StringValidator(String input) {

    // Constructor implementation
    if (input == null) {
      throw new IllegalArgumentException("Input cannot be null");
    }

    this.input = input;
    this.isValid = new ArrayList<>();
  }

  public StringValidator lengthCheck(int minLength, int maxLength) {
    if (input.length() >= minLength && input.length() <= maxLength) {
      isValid.add(true);
    } else {
      isValid.add(false);
    }
    return this;
  }

  public StringValidator patternCheck(String pattern) {
    if (input.matches(pattern)) {
      isValid.add(true);
    } else {
      isValid.add(false);
    }
    return this;
  }

  public StringValidator notEmptyCheck() {
    if (!input.isEmpty()) {
      isValid.add(true);
    } else {
      isValid.add(false);
    }
    return this;
  }

  public StringValidator noWhitespaceCheck() {
    if (!input.matches(".*\\s+.*")) {
      isValid.add(true);
    } else {
      isValid.add(false);
    }
    return this;
  }

  public boolean validate() {
    return isValid != null && !isValid.isEmpty() && isValid.stream().allMatch(Boolean.TRUE::equals);
  }
}
