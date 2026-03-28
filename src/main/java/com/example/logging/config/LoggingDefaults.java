package com.example.logging.config;

public final class LoggingDefaults {

  private static final String LOGGING_PROPERTY = "logging.structured.format.console";
  private static final String DEFAULT_VALUE = "ecs";

  static {
    // Only set the property if the consumer hasn’t explicitly set it
    if (System.getProperty(LOGGING_PROPERTY) == null
        && System.getenv(LOGGING_PROPERTY.replace('.', '_').toUpperCase()) == null) {
      System.setProperty(LOGGING_PROPERTY, DEFAULT_VALUE);
    }
  }

  //  private LoggingDefaults() {
  //    // prevent instantiation
  //  }
}
