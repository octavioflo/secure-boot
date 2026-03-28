package com.example.validation.validators;

import com.example.validation.annotations.CreditCard;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates credit card numbers using the Luhn (mod-10) algorithm.
 *
 * <p>Strips spaces and dashes before validation, then checks:
 *
 * <ol>
 *   <li>The stripped value contains only digits.
 *   <li>The length is between 13 and 19 digits (covers all major networks).
 *   <li>The Luhn checksum passes.
 * </ol>
 */
public class CreditCardValidator implements ConstraintValidator<CreditCard, String> {

  private static final int MIN_LENGTH = 13;
  private static final int MAX_LENGTH = 19;

  @Override
  public void initialize(CreditCard annotation) {
    // No initialization required
  }

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null) {
      return true; // null is valid — use @NotNull separately
    }

    // Strip common separator characters
    String digits = value.replaceAll("[\\s\\-]", "");

    if (!digits.matches("\\d+")) {
      return false; // non-digit characters remain
    }

    if (digits.length() < MIN_LENGTH || digits.length() > MAX_LENGTH) {
      return false;
    }

    return passesLuhn(digits);
  }

  /**
   * Luhn algorithm (mod-10 check).
   *
   * <p>Traverses the digit string right-to-left, doubling every second digit. If the doubled value
   * exceeds 9, subtract 9. Sum all values; a valid card number produces a total divisible by 10.
   */
  private boolean passesLuhn(String digits) {
    int sum = 0;
    boolean alternate = false;

    for (int i = digits.length() - 1; i >= 0; i--) {
      int n = digits.charAt(i) - '0';

      if (alternate) {
        n *= 2;
        if (n > 9) {
          n -= 9;
        }
      }

      sum += n;
      alternate = !alternate;
    }

    return sum % 10 == 0;
  }
}
