package com.example.validation.validators;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StringValidatorTest {

  @Test
  void lengthCheck() {
    String input = "testString";
    // within range
    boolean actual = new StringValidator(input).lengthCheck(5, 15).validate();
    assertTrue(actual);
    // under min length
    actual = new StringValidator(input).lengthCheck(11, 20).validate();
    assertFalse(actual);
    // over max length
    actual = new StringValidator(input).lengthCheck(1, 9).validate();
    assertFalse(actual);
    // at min length
    actual = new StringValidator(input).lengthCheck(10, 20).validate();
    assertTrue(actual);
    // at max length
    actual = new StringValidator(input).lengthCheck(1, 10).validate();
    assertTrue(actual);
  }

  @Test
  void patternCheck() {
    String input = "abc123";
    // matches pattern
    boolean actual = new StringValidator(input).patternCheck("^[a-zA-Z0-9]+$").validate();
    assertTrue(actual);
    // does not match pattern
    actual = new StringValidator(input).patternCheck("^[a-zA-Z]+$").validate();
    assertFalse(actual);
  }

  @Test
  void notEmptyCheck() {
    String input = "notEmpty";
    // not empty
    boolean actual = new StringValidator(input).notEmptyCheck().validate();
    assertTrue(actual);
    // empty
    actual = new StringValidator("").notEmptyCheck().validate();
    assertFalse(actual);
    // null input should throw exception
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              new StringValidator(null).notEmptyCheck().validate();
            });
    assertEquals("Input cannot be null", exception.getMessage());
  }

  @Test
  void noWhitespaceCheck() {}

  @Test
  void validate() {}
}
