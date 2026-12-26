package com.example.triage.domain;
import java.util.List;
import com.example.triage.domain.IncidentTriageReport.AssessedSeverity;
/** Deterministic: highest alert severity + static runbook. No LLM. */
public class RuleBasedFallbackSummarizer implements IncidentSummarizer {
  @Override public IncidentTriageReport summarize(Input in) {
    Alert top = in.alerts() == null || in.alerts().isEmpty() ? new Alert("unknown", "unknown", "low")
        : in.alerts().stream().max(java.util.Comparator.comparingInt(a -> rank(a.severity()))).get();
    boolean deploy = in.deploys() != null && in.deploys().stream().anyMatch(d -> d.service().equals(top.service()));
    return new IncidentTriageReport(map(top.severity()), top.service(), "Alert " + top.name() + " firing (rules fallback)",
        List.of("Open runbook://" + top.name(), "Check recent deploys of " + top.service()), deploy, "FALLBACK_RULES");
  }
  static int rank(String s) { return switch (s == null ? "" : s.toLowerCase()) { case "critical" -> 3; case "warning" -> 2; default -> 1; }; }
  static AssessedSeverity map(String s) { return switch (rank(s)) { case 3 -> AssessedSeverity.CRITICAL; case 2 -> AssessedSeverity.MEDIUM; default -> AssessedSeverity.LOW; }; }
}
