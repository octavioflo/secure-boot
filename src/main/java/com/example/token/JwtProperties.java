package com.example.token;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "secure.boot.jwt")
public class JwtProperties {

  //  /** URL to fetch JWKs */
  private String jwkSetUri;

  //
  //  /** Expected issuer */
  //  private String issuer;

  /** Allowed JWT signing algorithms (default: RS256, RS384, RS512) */
  private List<String> allowedAlgorithms = new ArrayList<>(List.of("RS256", "RS384", "RS512"));

  public String getJwkSetUri() {
    return jwkSetUri;
  }

  //
  //  public void setJwkSetUri(String jwkSetUri) {
  //    this.jwkSetUri = jwkSetUri;
  //  }
  //
  //  public String getIssuer() {
  //    return issuer;
  //  }
  //
  //  public void setIssuer(String issuer) {
  //    this.issuer = issuer;
  //  }

  public List<String> getAllowedAlgorithms() {
    return allowedAlgorithms;
  }

  public void setAllowedAlgorithms(List<String> allowedAlgorithms) {
    this.allowedAlgorithms = allowedAlgorithms;
  }
}
