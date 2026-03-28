package com.example.logging;

import com.example.logging.config.LoggingProperties;
import com.example.logging.util.LoggingUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Enumeration;
import java.util.UUID;

import static com.example.logging.util.LoggingUtils.sanitize;

public class RequestLoggingInterceptor implements HandlerInterceptor {

  private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
  private static final String REQUEST_ID_HEADER = "X-Request-ID";

  private final LoggingProperties props;

  public RequestLoggingInterceptor(LoggingProperties props) {
    this.props = props;
  }

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {

    if (!props.isEnabled()) return true;

    String requestId = request.getHeader(REQUEST_ID_HEADER);
    if (requestId == null || requestId.isEmpty()) {
      requestId = UUID.randomUUID().toString();
    }

    MDC.put("request.id", sanitize(requestId));
    response.setHeader(REQUEST_ID_HEADER, requestId);

    MDC.put("request.method", request.getMethod());
    MDC.put("request.path", request.getRequestURI());
    MDC.put("request.dest", sanitize(request.getRemoteAddr()));
    MDC.put("request.dest_port", String.valueOf(request.getRemotePort()));
    MDC.put("request.http_content_type", sanitize(request.getContentType()));
    MDC.put("request.http_method", sanitize(request.getMethod()));
    MDC.put("request.src", sanitize(request.getRemoteAddr()));
    MDC.put("request.uri_path", sanitize(request.getRequestURI()));

    if (props.getInclude().isQueryString()) {
      MDC.put("request.query", sanitize(request.getQueryString()));
    }

    if (props.getInclude().isRemoteAddress()) {
      MDC.put("client.ip", request.getRemoteAddr());
    }

    if (props.getInclude().isUser()) {
      String user =
          request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "anonymous";
      MDC.put("user.name", user);
    }

    // Headers
    if (props.getInclude().isHeaders()) {
      Enumeration<String> headers = request.getHeaderNames();
      while (headers.hasMoreElements()) {
        String name = headers.nextElement().toLowerCase();

        if (props.getSafeHeaders().contains(name)) {
          String value = request.getHeader(name);

          value =
              LoggingUtils.maskIfSensitive(
                  name, value, props.getMask().isEnabled(), props.getMask().getFields());

          MDC.put("http.request.header." + name, value);
        }
      }
    }

    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {

    if (!props.isEnabled()) return;

    try {
      MDC.put("response.status_code", String.valueOf(response.getStatus()));
      for (String name : response.getHeaderNames()) {
        MDC.put(
            "response.header." + sanitize(name.toLowerCase()), sanitize(response.getHeader(name)));
      }

      if (ex != null) {
        MDC.put("error.type", ex.getClass().getSimpleName());
        log.error("Request failed");
      } else {
        log.info("Request completed");
      }

    } finally {
      MDC.clear();
    }
  }
}
