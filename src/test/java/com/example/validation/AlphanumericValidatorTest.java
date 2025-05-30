package com.example.validation;

import com.example.validation.annotations.Alphanumeric;
import jakarta.validation.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AlphanumericValidatorTest {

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
  void testValidAlphanumeric() {
    assertTrue(validate("abc123").isEmpty());
  }

  @Test
  void testValidEmptyOrNull() {
    assertTrue(validate("").isEmpty());
    assertTrue(validate(null).isEmpty());
  }

  @Test
  void testInvalidNonAlphanumeric() {
    var violations = validate("abc$123");
    assertFalse(violations.isEmpty());
    assertEquals("Must be alphanumeric", violations.iterator().next().getMessage());
  }

  // Sample DTO bundled inside the test class
  private static class TestDto {
    @Alphanumeric(message = "Must be alphanumeric")
    private final String value;

    TestDto(String value) {
      this.value = value;
    }
  }
}
