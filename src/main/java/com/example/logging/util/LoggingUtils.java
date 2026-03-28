package com.example.logging.util;

import java.util.Set;

public class LoggingUtils {

  public static String sanitize(String value) {
    if (value == null) return null;
    return value.replaceAll("[\\r\\n]", "");
  }

  public static String maskIfSensitive(
      String key, String value, boolean enabled, Set<String> sensitiveFields) {
    if (!enabled || value == null) {
      return sanitize(value);
    }

    if (sensitiveFields.contains(key.toLowerCase())) {
      return "****";
    }

    return sanitize(value);
  }
}
