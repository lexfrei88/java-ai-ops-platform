package com.example.triage.domain;
import java.util.List;
public record IncidentTriageReport(AssessedSeverity assessedSeverity, String suspectedService, String probableRootCause,
    List<String> immediateVerificationSteps, boolean likelyCausedByRecentDeploy, String sourceMode) {
  public enum AssessedSeverity { CRITICAL, HIGH, MEDIUM, LOW }
}
