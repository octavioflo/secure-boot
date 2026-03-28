package com.example.logging.config;

import jakarta.annotation.PostConstruct;
import com.example.logging.RequestLoggingInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableConfigurationProperties(LoggingProperties.class)
// @ConditionalOnProperty(
//    prefix = "secure.boot.logging",
//    name = "enabled",
//    havingValue = "true",
//    matchIfMissing = true)
public class LoggingAutoConfiguration implements WebMvcConfigurer {

  private final LoggingProperties props;
  private final Environment environment;

  //  static {
  //    // Ensure the defaults are loaded at class-load time
  //    new LoggingDefaults();
  //  }

  public LoggingAutoConfiguration(LoggingProperties props, Environment environment) {
    this.props = props;
    this.environment = environment;
  }

  /** Automatically set ECS JSON logging if the app hasn't overridden it. */
  @PostConstruct
  public void setDefaultJsonLogging() {
    //    if (environment.getProperty("logging.structured.format.console") == null) {
    System.setProperty("logging.structured.format.console", "ecs");
    //    }
  }

  @Bean
  public RequestLoggingInterceptor requestLoggingInterceptor() {
    return new RequestLoggingInterceptor(props);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(requestLoggingInterceptor());
  }
}
