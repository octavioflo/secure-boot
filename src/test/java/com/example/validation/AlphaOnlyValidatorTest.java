package com.example.validation;

import com.example.validation.annotations.AlphaOnly;
import jakarta.validation.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AlphaOnlyValidatorTest {

  private Validator validator;

  @BeforeEach
  void setup() {
    ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
  }

  private Set<ConstraintViolation<TestDto>> validate(String input) {
    return validator.validate(new TestDto(input));
  }

  @Test
  void testValidAlpha() {
    assertTrue(validate("abc").isEmpty());
  }

  @Test
  void testValidEmptyOrNull() {
    assertFalse(validate("").isEmpty());
    assertTrue(validate(null).isEmpty());
  }

  @Test
  void testInvalidNonAlpha() {
    var violations = validate("abc$123");
    assertFalse(violations.isEmpty());
    assertEquals("Must contain only letters", violations.iterator().next().getMessage());
  }

  // Sample DTO bundled inside the test class
  private static class TestDto {
    @AlphaOnly(message = "Must contain only letters")
    private final String value;

    TestDto(String value) {
      this.value = value;
    }
  }
}
