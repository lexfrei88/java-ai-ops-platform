package com.example.opsmcp.tools;
import java.util.List;
import org.springaicommunity.mcp.annotation.McpResource;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

// NOTE: annotation package may differ per Spring AI 2.0.x minor; verify in IDE.
@Service
public class OpsTelemetryMcpTools {
  public enum ManagedQueue { CATALOG_UPDATES("catalog.updates.queue", "catalog.updates.dlq"), PRICE_SYNC("price.sync.queue", "price.sync.dlq");
    final String primary, dlq; ManagedQueue(String p, String d) { primary = p; dlq = d; } }
  public enum Severity { CRITICAL, WARNING, ALL }
  public record QueueHealthSnapshot(String queueName, long readyMessages, long unackedMessages, String dlqName, long deadLetterCount, int activeConsumers) {}
  public record FiringAlertView(String alertName, String severity, String service, String summary, String startedAt, String runbookUri) {}

  private final Clients clients;
  public OpsTelemetryMcpTools(Clients c) { this.clients = c; }

  @McpTool(description = "Read queue depth, consumers and DLQ count for a managed queue. Read-only; never mutates or purges.")
  public QueueHealthSnapshot getQueueHealth(@McpToolParam(description = "Managed queue", required = true) ManagedQueue queue) {
    return clients.queue(queue.primary, queue.dlq);
  }
  @McpTool(description = "List firing alerts with severity, service and runbook URI.")
  public List<FiringAlertView> getFiringAlerts(@McpToolParam(description = "CRITICAL, WARNING or ALL", required = true) Severity severity) {
    return clients.alerts(severity);
  }
  @McpResource(uri = "runbooks://{alertName}", name = "Operational Runbook", description = "Markdown runbook for an alert name")
  public String runbook(String alertName) throws java.io.IOException { return clients.runbook(alertName); }
}
