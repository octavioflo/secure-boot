package com.example.validation.annotations;

import com.example.validation.validators.SocialSecurityNumberValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validates that the annotated {@link String} is a properly formatted United States Social Security
 * Number (SSN).
 *
 * <p>Accepted formats:
 *
 * <ul>
 *   <li>{@code "123-45-6789"} — hyphen-separated (canonical format)
 *   <li>{@code "123456789"} — nine consecutive digits
 * </ul>
 *
 * <p>The following values are explicitly rejected as invalid per SSA rules:
 *
 * <ul>
 *   <li>Area numbers {@code 000} or {@code 666}
 *   <li>Area numbers {@code 900}–{@code 999} (reserved for ITINs)
 *   <li>Group number {@code 00}
 *   <li>Serial number {@code 0000}
 *   <li>The advertising SSN {@code 078-05-1120}
 * </ul>
 *
 * <p>{@code null} values are considered valid — combine with {@code @NotNull} if a value is
 * required.
 *
 * <p>Usage example:
 *
 * <pre>{@code
 * public class EmployeeOnboarding {
 *
 *     @NotNull
 *     @SocialSecurityNumber
 *     private String ssn;
 * }
 * }</pre>
 */
@Documented
@Constraint(validatedBy = SocialSecurityNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SocialSecurityNumber {

  String message() default "Invalid Social Security Number";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
