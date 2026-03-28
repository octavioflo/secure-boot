package com.example.token;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.List;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtDecoderAutoConfiguration {

  private final JwtProperties jwtProperties;

  @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}")
  private String issuerUri;

  public JwtDecoderAutoConfiguration(JwtProperties jwtProperties) {
    this.jwtProperties = jwtProperties;
  }

  /**
   * Auto-configures a JwtDecoder bean with algorithm validation.
   * Uses the issuer-uri from the consuming app's configuration.
   * Consumers can override this bean if they need custom configuration.
   */
  @Bean
  @ConditionalOnMissingBean
  public JwtDecoder jwtDecoder() {
    if (issuerUri == null || issuerUri.isEmpty()) {
      throw new IllegalArgumentException(
          "spring.security.oauth2.resourceserver.jwt.issuer-uri must be configured");
    }

    NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(issuerUri).build();

    // Compose validators: issuer validation + algorithm validation
    OAuth2TokenValidator<Jwt> issuerValidator =
        JwtValidators.createDefaultWithIssuer(issuerUri);
    OAuth2TokenValidator<Jwt> algorithmValidator =
        new JwtAlgorithmValidator(jwtProperties.getAllowedAlgorithms());

    decoder.setJwtValidator(
        new DelegatingOAuth2TokenValidator(issuerValidator, algorithmValidator));

    return decoder;
  }

  /**
   * Provides an algorithm validator bean for manual use if needed.
   */
  @Bean
  @ConditionalOnMissingBean(name = "jwtAlgorithmValidator")
  public OAuth2TokenValidator<Jwt> jwtAlgorithmValidator() {
    return new JwtAlgorithmValidator(jwtProperties.getAllowedAlgorithms());
  }

  /**
   * Composite validator that chains multiple validators together.
   */
  private static class DelegatingOAuth2TokenValidator implements OAuth2TokenValidator<Jwt> {
    private final List<OAuth2TokenValidator<Jwt>> validators;

    public DelegatingOAuth2TokenValidator(OAuth2TokenValidator<Jwt>... validators) {
      this.validators = java.util.Arrays.asList(validators);
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
      for (OAuth2TokenValidator<Jwt> validator : validators) {
        OAuth2TokenValidatorResult result = validator.validate(token);
        if (result.hasErrors()) {
          return result;
        }
      }
      return OAuth2TokenValidatorResult.success();
    }
  }

  /**
   * Custom validator to enforce only allowed JWT signing algorithms. Prevents algorithm
   * substitution attacks (e.g., "none" algorithm, weak algorithms).
   */
  private static class JwtAlgorithmValidator implements OAuth2TokenValidator<Jwt> {
    private static final Logger logger = LoggerFactory.getLogger(JwtAlgorithmValidator.class);

    private final List<String> allowedAlgorithms;

    public JwtAlgorithmValidator(List<String> allowedAlgorithms) {
      this.allowedAlgorithms = allowedAlgorithms;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
      Object algHeader = token.getHeaders().get("alg");

      if (algHeader == null) {
        String description = "JWT algorithm header is missing";
        return OAuth2TokenValidatorResult.failure(
            new OAuth2Error("invalid_token", description, null));
      }

      String algorithm = algHeader.toString().trim();

      if (!allowedAlgorithms.contains(algorithm)) {
        String description =
            String.format(
                "JWT algorithm '%s' is not allowed. Allowed algorithms: %s",
                algorithm, allowedAlgorithms);
        logger.warn("JWT validation failed: {}", description);
        return OAuth2TokenValidatorResult.failure(
            new OAuth2Error("invalid_token", description, null));
      }

      return OAuth2TokenValidatorResult.success();
    }
  }
}
