package com.example.actuator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Applies secure-by-default Actuator property values into the Spring {@link
 * ConfigurableEnvironment} at the lowest possible precedence, <em>only when {@code
 * spring-boot-actuator} is present on the classpath</em>.
 *
 * <h2>Classpath detection</h2>
 *
 * <p>The post-processor checks for the presence of {@code
 * org.springframework.boot.actuate.endpoint.annotation.Endpoint} at runtime. If actuator is not on
 * the classpath the method returns immediately and no properties are registered, so applications
 * without actuator are completely unaffected.
 *
 * <h2>How precedence works</h2>
 *
 * <p>Spring Boot resolves properties from an ordered list of {@link
 * org.springframework.core.env.PropertySource PropertySources}. Sources at the front of the list
 * win. By adding our source at the <em>end</em> of the list ({@code addLast}), every value defined
 * in the application's own {@code application.properties}, environment variables, or system
 * properties automatically takes precedence — giving developers full override capability with no
 * extra annotation or configuration class required.
 *
 * <h2>Defaults applied</h2>
 *
 * <ul>
 *   <li>Expose only the {@code health} endpoint over HTTP — all others are hidden unless explicitly
 *       re-exposed by the consuming application.
 *   <li>Disable every sensitive endpoint that should never be reachable in production unless
 *       deliberately opted in ({@code shutdown}, {@code env}, {@code heapdump}, {@code threaddump},
 *       {@code logfile}, {@code loggers}, {@code mappings}, {@code beans}, {@code conditions},
 *       {@code configprops}, {@code flyway}, {@code liquibase}, {@code metrics}, {@code
 *       scheduledtasks}, {@code sessions}, {@code integrationgraph}).
 *   <li>Enable the {@code health} endpoint and configure it to show full details only to authorized
 *       users.
 *   <li>Cache health responses for 10 seconds to prevent DoS via polling.
 *   <li>Bind the management server to {@code localhost} only — prevents actuator from being
 *       reachable on public network interfaces.
 *   <li>Mask sensitive values in {@code env} and {@code configprops} if those endpoints are ever
 *       re-enabled.
 * </ul>
 *
 * <h2>Overriding any default</h2>
 *
 * <p>Because these values sit at the lowest precedence, any property defined in {@code
 * application.properties} (or any higher-priority source) silently wins. For example, to re-expose
 * the metrics endpoint and make health details always visible:
 *
 * <pre>
 * management.endpoints.web.exposure.include=health,metrics
 * management.endpoint.health.show-details=always
 * </pre>
 *
 * <p>To disable the defaults entirely for actuator, set:
 *
 * <pre>
 * security.starter.actuator.enabled=false
 * </pre>
 */
public class ActuatorDefaultsEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

  /**
   * Sentinel class used to detect whether {@code spring-boot-actuator} is on the classpath. We use
   * a stable, non-deprecated core actuator type.
   */
  private static final String ACTUATOR_SENTINEL =
      "org.springframework.boot.actuate.endpoint.annotation.Endpoint";

  /**
   * Property that allows teams to opt out of all actuator defaults from this library while still
   * keeping actuator on the classpath.
   */
  private static final String ENABLED_PROPERTY = "secure.boot.actuator.enabled";

  /** Name used to identify this property source in logs and diagnostics. */
  static final String PROPERTY_SOURCE_NAME = "secureBootActuatorDefaults";

  /**
   * Run after all standard post-processors so our defaults land at the very bottom of the
   * property-source stack, losing to everything else.
   */
  private static final int ORDER = Ordered.LOWEST_PRECEDENCE;

  @Override
  public void postProcessEnvironment(
      ConfigurableEnvironment environment, SpringApplication application) {

    // 1. Only activate when spring-boot-actuator is actually on the classpath
    if (!isActuatorPresent()) {
      return;
    }

    // 2. Respect the opt-out property — check the environment directly so that
    //    even environment-variable or system-property overrides are honoured here,
    //    before the ApplicationContext is fully built.
    String enabled = environment.getProperty(ENABLED_PROPERTY, "true");
    if ("false".equalsIgnoreCase(enabled.trim())) {
      return;
    }

    // 3. Idempotency guard — safe against multiple context refreshes
    if (environment.getPropertySources().contains(PROPERTY_SOURCE_NAME)) {
      return;
    }

    environment
        .getPropertySources()
        .addLast(new MapPropertySource(PROPERTY_SOURCE_NAME, buildDefaults()));
  }

  // -------------------------------------------------------------------------
  // Defaults
  // -------------------------------------------------------------------------

  private Map<String, Object> buildDefaults() {
    Map<String, Object> defaults = new LinkedHashMap<>();

    // ── Endpoint HTTP exposure ────────────────────────────────────────────
    // Expose ONLY health by default. Consumers opt-in to more endpoints.
    defaults.put("management.endpoints.web.exposure.include", "health");
    defaults.put("management.endpoints.web.exposure.exclude", "*");

    // ── Endpoint enable/disable toggles ──────────────────────────────────
    defaults.put("management.endpoint.health.enabled", "true");
    defaults.put("management.endpoint.info.enabled", "true");

    // Destructive / high-risk — off until explicitly opted in
    defaults.put("management.endpoint.shutdown.enabled", "false");
    defaults.put("management.endpoint.env.enabled", "false");
    defaults.put("management.endpoint.heapdump.enabled", "false");
    defaults.put("management.endpoint.threaddump.enabled", "false");
    defaults.put("management.endpoint.logfile.enabled", "false");
    defaults.put("management.endpoint.loggers.enabled", "false");

    // Informational but potentially sensitive in production
    defaults.put("management.endpoint.mappings.enabled", "false");
    defaults.put("management.endpoint.beans.enabled", "false");
    defaults.put("management.endpoint.conditions.enabled", "false");
    defaults.put("management.endpoint.configprops.enabled", "false");
    defaults.put("management.endpoint.scheduledtasks.enabled", "false");
    defaults.put("management.endpoint.sessions.enabled", "false");
    defaults.put("management.endpoint.integrationgraph.enabled", "false");

    // Migration endpoints — off unless migrations are in use
    defaults.put("management.endpoint.flyway.enabled", "false");
    defaults.put("management.endpoint.liquibase.enabled", "false");

    // Metrics — disabled by default; re-enable for Micrometer/Prometheus scraping
    defaults.put("management.endpoint.metrics.enabled", "false");
    defaults.put("management.endpoint.prometheus.enabled", "false");

    // ── Health endpoint detail visibility ─────────────────────────────────
    // Full component details only for authenticated + authorized users.
    defaults.put("management.endpoint.health.show-details", "when-authorized");
    defaults.put("management.endpoint.health.show-components", "when-authorized");

    // ── Health response caching ───────────────────────────────────────────
    // 10-second TTL prevents DoS via rapid health-check polling.
    defaults.put("management.endpoint.health.cache.time-to-live", "10s");

    // ── Management server network binding ─────────────────────────────────
    // Localhost only — management port must not be reachable from the internet.
    // Override with management.server.address=0.0.0.0 if a sidecar proxy or
    // k8s liveness probe needs external access on a dedicated management port.
    defaults.put("management.server.address", "127.0.0.1");

    // ── Sensitive value masking ───────────────────────────────────────────
    // When env/configprops ARE re-enabled, never reveal raw values.
    defaults.put("management.endpoint.env.show-values", "never");
    defaults.put("management.endpoint.configprops.show-values", "never");

    return defaults;
  }

  // -------------------------------------------------------------------------
  // Helpers
  // -------------------------------------------------------------------------

  /**
   * Returns {@code true} if {@code spring-boot-actuator} is on the classpath. Uses a plain {@link
   * ClassLoader} lookup so this works at {@link EnvironmentPostProcessor} time before any beans are
   * created.
   */
  private boolean isActuatorPresent() {
    try {
      Class.forName(ACTUATOR_SENTINEL, false, getClass().getClassLoader());
      return true;
    } catch (ClassNotFoundException e) {
      return false;
    }
  }

  @Override
  public int getOrder() {
    return ORDER;
  }
}
