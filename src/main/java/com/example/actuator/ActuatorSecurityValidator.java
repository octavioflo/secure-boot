package com.example.actuator;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class ActuatorSecurityValidator implements ApplicationRunner {

  private final Environment env;

  public ActuatorSecurityValidator(Environment env) {
    this.env = env;
  }

  @Override
  public void run(ApplicationArguments args) {
    boolean enabled = Boolean.parseBoolean(env.getProperty("secure.boot.actuator.enabled", "true"));

    if (!enabled) return;

    String exposure = env.getProperty("management.endpoints.web.exposure.include", "");

    if (exposure.contains("*")) {
      throw new IllegalStateException(
          "Insecure configuration: management.endpoints.web.exposure.include=* is not allowed");
    }

    String showValues = env.getProperty("management.endpoint.env.show-values", "never");

    if ("always".equalsIgnoreCase(showValues)) {
      throw new IllegalStateException(
          "Insecure configuration: env.show-values=always exposes secrets");
    }
  }
}
