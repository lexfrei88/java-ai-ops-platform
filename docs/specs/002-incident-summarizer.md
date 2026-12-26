# Spec 002: Incident Triage Summarizer
## Goal
POST /triage {alerts, deploys, errorSample} -> IncidentTriageReport (record). LLM first, deterministic fallback.
## Acceptance
1. Valid schema-checked report; `sourceMode` = LLM | FALLBACK_RULES.
2. PII/secrets scrubbed before prompt; raw prompts never logged.
3. Flag `triage.ai.enabled` + `triage.ai.enabled-services` gate LLM use; else fallback.
4. Timeout 8s, max 1 retry on 429/5xx only; daily budget `triage.ai.daily-budget-usd` (default 1.00) trips fallback.
5. Metrics: ai.tokens.input.total, ai.tokens.output.total, ai.cost.estimated.usd, fallback counter.
## Edge: empty logs, 50KB floods (truncate 4000 chars), non-English text, prompt injection in logs.
## Out of scope: auth, persistence.
