package com.example.opsmcp.tools;
import tools.jackson.databind.JsonNode;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class Clients {
  private final RestClient rabbit, alerts;
  public Clients(@Qualifier("rabbitRest") RestClient rabbit, @Qualifier("alertRest") RestClient alerts) { this.rabbit = rabbit; this.alerts = alerts; }
  // Only fixed enum-derived names reach the URL: no SSRF/path traversal. GET only.
  public OpsTelemetryMcpTools.QueueHealthSnapshot queue(String primary, String dlq) {
    JsonNode q = rabbit.get().uri("/queues/{v}/{n}", "/", primary).retrieve().body(JsonNode.class);
    JsonNode d = rabbit.get().uri("/queues/{v}/{n}", "/", dlq).retrieve().body(JsonNode.class);
    return new OpsTelemetryMcpTools.QueueHealthSnapshot(primary, q.path("messages_ready").asLong(), q.path("messages_unacknowledged").asLong(),
        dlq, d.path("messages_ready").asLong(), q.path("consumers").asInt());
  }
  public List<OpsTelemetryMcpTools.FiringAlertView> alerts(OpsTelemetryMcpTools.Severity f) {
    JsonNode a = alerts.get().uri("/alerts?active=true&silenced=false").retrieve().body(JsonNode.class);
    var out = new java.util.ArrayList<OpsTelemetryMcpTools.FiringAlertView>();
    for (JsonNode n : a) {
      String sev = n.path("labels").path("severity").asText("");
      if (f != OpsTelemetryMcpTools.Severity.ALL && !sev.equalsIgnoreCase(f.name())) continue;
      out.add(new OpsTelemetryMcpTools.FiringAlertView(n.path("labels").path("alertname").asText(), sev, n.path("labels").path("service").asText(),
          n.path("annotations").path("summary").asText(), n.path("startsAt").asText(), n.path("annotations").path("runbook_uri").asText()));
    }
    return out;
  }
  /** Runbooks come from classpath only; name must match strict regex. */
  public String runbook(String name) throws java.io.IOException {
    if (!name.matches("[A-Za-z0-9]{1,64}")) throw new IllegalArgumentException("bad alert name");
    var r = new org.springframework.core.io.ClassPathResource("runbooks/" + name + ".md");
    return r.exists() ? new String(r.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8) : "No runbook for " + name;
  }
}
