package com.example.opsmcp;
import com.example.opsmcp.tools.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

@Configuration
class Config {
  @Bean SecurityFilterChain chain(HttpSecurity http, @Value("${ops.mcp.api-token}") String token) throws Exception {
    byte[] expected = ("Bearer " + token).getBytes(StandardCharsets.UTF_8);
    return http.csrf(c -> c.disable())
      .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(a -> a.requestMatchers("/actuator/health").permitAll().anyRequest().authenticated())
      .addFilterBefore((req, res, fc) -> {
          String h = ((jakarta.servlet.http.HttpServletRequest) req).getHeader(HttpHeaders.AUTHORIZATION);
          boolean ok = h != null && MessageDigest.isEqual(h.getBytes(StandardCharsets.UTF_8), expected); // constant time
          if (!ok && !((jakarta.servlet.http.HttpServletRequest) req).getRequestURI().startsWith("/actuator/health")) {
            ((jakarta.servlet.http.HttpServletResponse) res).sendError(401); return; }
          if (ok) org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(
              new org.springframework.security.authentication.UsernamePasswordAuthenticationToken("claude-cli", null, java.util.List.of()));
          fc.doFilter(req, res);
        }, org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class)
      .build();
  }
  @Bean RestClient rabbitRest(@Value("${ops.rabbitmq.management-url}") String url, @Value("${ops.rabbitmq.username}") String u, @Value("${ops.rabbitmq.password}") String p) {
    return RestClient.builder().baseUrl(url).defaultHeaders(h -> h.setBasicAuth(u, p)).requestFactory(timeouts()).build();
  }
  @Bean RestClient alertRest(@Value("${ops.alertmanager.url}") String url) { return RestClient.builder().baseUrl(url).requestFactory(timeouts()).build(); }
  private static SimpleClientHttpRequestFactory timeouts() { var f = new SimpleClientHttpRequestFactory(); f.setConnectTimeout(2000); f.setReadTimeout(5000); return f; }
}
