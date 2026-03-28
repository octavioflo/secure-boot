package com.example.logging;

import org.slf4j.MDC;

public class CustomLogContext {

  public static void put(String key, String value) {
    MDC.put("custom." + key, value);
  }

  public static void remove(String key) {
    MDC.remove("custom." + key);
  }

  public static void clear() {
    MDC.clear();
  }
}
