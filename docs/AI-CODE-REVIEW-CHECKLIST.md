# AI Code Review Checklist
1. Committed spec exists; tests cover every listed edge case?
2. Timeouts, bounded retries, fallbacks verified for external/LLM calls?
3. Can untrusted input reach a prompt, SQL query or shell without sanitization?
4. Metrics, PII-free structured logs, cost ceilings wired?
5. Can the author explain every generated line?
