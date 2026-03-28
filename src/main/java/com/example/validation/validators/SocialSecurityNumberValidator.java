package com.example.validation.validators;

import com.example.validation.annotations.SocialSecurityNumber;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/**
 * Validates US Social Security Numbers.
 *
 * <p>Accepts {@code "123-45-6789"} (hyphenated) or {@code "123456789"} (plain digits). Applies SSA
 * business rules to reject known-invalid number patterns.
 */
public class SocialSecurityNumberValidator
    implements ConstraintValidator<SocialSecurityNumber, String> {

  /** Matches both hyphenated (XXX-XX-XXXX) and plain (XXXXXXXXX) digit formats. */
  private static final Pattern SSN_PATTERN =
      Pattern.compile("^(?:(\\d{3})-(\\d{2})-(\\d{4})|(\\d{9}))$");

  /** The notorious "wallet bio" SSN used in advertising — always invalid. */
  private static final String ADVERTISING_SSN = "078051120";

  @Override
  public void initialize(SocialSecurityNumber annotation) {
    // No initialization required
  }

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null) {
      return true; // null is valid — use @NotNull separately
    }

    var matcher = SSN_PATTERN.matcher(value.trim());
    if (!matcher.matches()) {
      return false;
    }

    // Normalize to plain 9-digit string for business-rule checks
    String digits = value.replaceAll("-", "");

    return isValidSsnDigits(digits);
  }

  private boolean isValidSsnDigits(String digits) {
    String area = digits.substring(0, 3);
    String group = digits.substring(3, 5);
    String serial = digits.substring(5, 9);

    // Area number must not be 000
    if ("000".equals(area)) return false;

    // Area number 666 is not assigned
    if ("666".equals(area)) return false;

    // Area numbers 900-999 are reserved (ITIN range)
    if (Integer.parseInt(area) >= 900) return false;

    // Group number must not be 00
    if ("00".equals(group)) return false;

    // Serial number must not be 0000
    if ("0000".equals(serial)) return false;

    // Reject the famous advertising SSN
    if (ADVERTISING_SSN.equals(digits)) return false;

    return true;
  }
}
