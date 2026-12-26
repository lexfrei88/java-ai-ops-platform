package com.example.triage.infrastructure.ai;
import java.util.*;
import java.util.regex.Pattern;
/** Scrubs secrets/PII, dedups repeated lines, truncates. Pure Java (no Spring) so it is unit-testable anywhere. */
public class PiiAndSecretScrubber {
  private static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+");
  private static final Pattern BEARER = Pattern.compile("(?i)bearer\\s+[A-Za-z0-9._~+/=-]+");
  private static final Pattern JWT = Pattern.compile("eyJ[\\w-]+\\.[\\w-]+\\.[\\w-]+");
  private static final Pattern AWS = Pattern.compile("AKIA[0-9A-Z]{16}");
  private static final Pattern URI_PW = Pattern.compile("(\\w+://[^:/\\s]+:)[^@\\s]+@");

  public String scrub(String s) {
    if (s == null) return "";
    s = JWT.matcher(s).replaceAll("[REDACTED_TOKEN]");
    s = BEARER.matcher(s).replaceAll("[REDACTED_TOKEN]");
    s = AWS.matcher(s).replaceAll("[REDACTED_AWS_KEY]");
    s = URI_PW.matcher(s).replaceAll("$1[REDACTED]@");
    return EMAIL.matcher(s).replaceAll("[EMAIL]");
  }
  /** Collapses consecutive identical lines ("xN"), scrubs, then truncates. */
  public String scrubAndTruncate(String s, int max) {
    String clean = scrub(s);
    var out = new StringBuilder(); String prev = null; int n = 0;
    for (String line : clean.split("\n", -1)) {
      if (line.equals(prev)) { n++; continue; }
      if (n > 0) out.append("  [repeated x").append(n).append("]\n");
      out.append(line).append('\n'); prev = line; n = 0;
    }
    if (n > 0) out.append("  [repeated x").append(n).append("]\n");
    return out.length() <= max ? out.toString() : out.substring(0, max) + "\n[TRUNCATED]";
  }
}
