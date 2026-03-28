package com.example.logging.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashSet;
import java.util.Set;

@ConfigurationProperties(prefix = "secure.boot.logging")
public class LoggingProperties {

  private boolean enabled = true;

  private Include include = new Include();
  private Mask mask = new Mask();

  private Set<String> safeHeaders = new HashSet<>();

  private Custom custom = new Custom();

  public static class Include {
    private boolean headers = true;
    private boolean queryString = true;
    private boolean user = true;
    private boolean remoteAddress = true;

    // getters + setters
    public boolean isHeaders() {
      return headers;
    }

    public void setHeaders(boolean headers) {
      this.headers = headers;
    }

    public boolean isQueryString() {
      return queryString;
    }

    public void setQueryString(boolean queryString) {
      this.queryString = queryString;
    }

    public boolean isUser() {
      return user;
    }

    public void setUser(boolean user) {
      this.user = user;
    }

    public boolean isRemoteAddress() {
      return remoteAddress;
    }

    public void setRemoteAddress(boolean remoteAddress) {
      this.remoteAddress = remoteAddress;
    }
  }

  public static class Mask {
    private boolean enabled = true;
    private Set<String> fields = new HashSet<>();

    public boolean isEnabled() {
      return enabled;
    }

    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }

    public Set<String> getFields() {
      return fields;
    }

    public void setFields(Set<String> fields) {
      this.fields = fields;
    }
  }

  public static class Custom {
    private boolean enabled = true;

    public boolean isEnabled() {
      return enabled;
    }

    public void setEnabled(boolean enabled) {
      this.enabled = enabled;
    }
  }

  // getters + setters
  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public Include getInclude() {
    return include;
  }

  public void setInclude(Include include) {
    this.include = include;
  }

  public Mask getMask() {
    return mask;
  }

  public void setMask(Mask mask) {
    this.mask = mask;
  }

  public Set<String> getSafeHeaders() {
    return safeHeaders;
  }

  public void setSafeHeaders(Set<String> safeHeaders) {
    this.safeHeaders = safeHeaders;
  }

  public Custom getCustom() {
    return custom;
  }

  public void setCustom(Custom custom) {
    this.custom = custom;
  }
}
