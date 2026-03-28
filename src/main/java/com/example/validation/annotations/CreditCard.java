package com.example.validation.annotations;

import com.example.validation.validators.CreditCardValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Validates that the annotated {@link String} is a well-formed credit card number according to the
 * Luhn algorithm.
 *
 * <p>The value may contain digits only, or digits with spaces/dashes as separators (e.g., {@code
 * "4111 1111 1111 1111"} or {@code "4111-1111-1111-1111"}). Separator characters are stripped
 * before validation.
 *
 * <p>Supported card types (determined by Luhn + length, not issuer lookup): Visa, Mastercard,
 * American Express, Discover, and other major networks.
 *
 * <p>{@code null} values are considered valid — combine with {@code @NotNull} if a value is
 * required.
 *
 * <p>Usage example:
 *
 * <pre>{@code
 * public class PaymentRequest {
 *
 *     @NotNull
 *     @CreditCard
 *     private String cardNumber;
 * }
 * }</pre>
 */
@Documented
@Constraint(validatedBy = CreditCardValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CreditCard {

  String message() default "Invalid credit card number";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
