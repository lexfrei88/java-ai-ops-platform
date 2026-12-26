package com.example.triage.domain;
import java.util.List;
public interface IncidentSummarizer {
  record Alert(String name, String service, String severity) {}
  record Deploy(String service, String version, int minutesAgo) {}
  record Input(List<Alert> alerts, List<Deploy> deploys, String errorSample) {}
  IncidentTriageReport summarize(Input in);
}
