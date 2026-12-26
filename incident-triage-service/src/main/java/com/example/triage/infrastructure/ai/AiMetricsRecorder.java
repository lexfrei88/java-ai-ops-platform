package com.example.triage.infrastructure.ai;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.concurrent.atomic.DoubleAdder;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiMetricsRecorder {
  private final MeterRegistry reg; private final double pin, pout, budget;
  private final DoubleAdder spend = new DoubleAdder(); private volatile java.time.LocalDate day = java.time.LocalDate.now();
  public AiMetricsRecorder(MeterRegistry reg, @Value("${triage.ai.price-per-mtok-in-usd}") double pin,
      @Value("${triage.ai.price-per-mtok-out-usd}") double pout, @Value("${triage.ai.daily-budget-usd}") double budget) {
    this.reg = reg; this.pin = pin; this.pout = pout; this.budget = budget;
    reg.gauge("ai.cost.daily.usd", spend, DoubleAdder::sum);
  }
  public void recordUsage(String promptVersion, Usage u) {
    long in = u.getPromptTokens(), out = u.getCompletionTokens();
    double cost = in * pin / 1e6 + out * pout / 1e6;
    reg.counter("ai.tokens.input.total", "prompt", promptVersion).increment(in);
    reg.counter("ai.tokens.output.total", "prompt", promptVersion).increment(out);
    reg.counter("ai.cost.estimated.usd", "prompt", promptVersion).increment(cost);
    rollDay(); spend.add(cost);
  }
  public boolean budgetExceeded() { rollDay(); return spend.sum() >= budget; }
  public void fallback(String reason) { reg.counter("ai.triage.fallback.total", "reason", reason).increment(); }
  private synchronized void rollDay() { var d = java.time.LocalDate.now(); if (!d.equals(day)) { day = d; spend.reset(); } }
}
