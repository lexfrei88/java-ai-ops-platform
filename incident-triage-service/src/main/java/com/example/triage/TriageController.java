package com.example.triage;
import com.example.triage.domain.*;
import com.example.triage.infrastructure.ai.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Feature flag + budget + fallback gate. Spring AI client timeout (8s) / 1 retry on 429,5xx set via spring.ai.retry in yml. */
@RestController
class TriageController {
  private final SpringAiIncidentSummarizer llm; private final RuleBasedFallbackSummarizer rules = new RuleBasedFallbackSummarizer();
  private final AiMetricsRecorder metrics; private final boolean enabled; private final List<String> services;
  TriageController(SpringAiIncidentSummarizer llm, AiMetricsRecorder m, @Value("${triage.ai.enabled}") boolean enabled,
      @Value("${triage.ai.enabled-services}") List<String> services) { this.llm = llm; this.metrics = m; this.enabled = enabled; this.services = services; }

  @PostMapping("/triage")
  IncidentTriageReport triage(@RequestBody IncidentSummarizer.Input in) {
    String svc = in.alerts().isEmpty() ? "" : in.alerts().get(0).service();
    if (!enabled || !services.contains(svc)) { metrics.fallback("flag_off"); return rules.summarize(in); }
    if (metrics.budgetExceeded()) { metrics.fallback("budget"); return rules.summarize(in); }
    try { return llm.summarize(in); }
    catch (RuntimeException e) { metrics.fallback("error"); return rules.summarize(in); }
  }
}
