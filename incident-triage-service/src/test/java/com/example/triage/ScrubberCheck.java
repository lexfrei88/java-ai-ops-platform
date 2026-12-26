package com.example.triage;
import com.example.triage.infrastructure.ai.PiiAndSecretScrubber;
import com.example.triage.domain.*;
import java.util.List;
/** Plain-Java check (run with `java`), also fine as JUnit later. */
public class ScrubberCheck {
  public static void main(String[] a) {
    var s = new PiiAndSecretScrubber();
    String o = s.scrub("mail bob@x.com Authorization: Bearer abc.def AKIAABCDEFGHIJKLMNOP jdbc://u:pw123@host");
    check(!o.contains("bob@") && !o.contains("abc.def") && !o.contains("AKIA") && !o.contains("pw123"), "scrub: " + o);
    String flood = "\tat Foo.bar(Foo.java:1)\n".repeat(1500);
    String t = s.scrubAndTruncate(flood, 4000);
    check(t.length() < 200 && t.contains("repeated x1499"), "dedup: " + t.length());
    check(s.scrubAndTruncate("x".repeat(9000), 4000).length() < 4100, "truncate");
    var r = new RuleBasedFallbackSummarizer().summarize(new IncidentSummarizer.Input(
        List.of(new IncidentSummarizer.Alert("A", "catalog-service", "critical")), List.of(), ""));
    check(r.assessedSeverity() == IncidentTriageReport.AssessedSeverity.CRITICAL && r.sourceMode().equals("FALLBACK_RULES"), "fallback");
    System.out.println("ALL OK");
  }
  static void check(boolean b, String m) { if (!b) throw new AssertionError(m); }
}
