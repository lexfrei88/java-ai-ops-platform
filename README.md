# java-ai-ops-platform
Read-only MCP server + LLM incident triage (Spring AI) + eval quality gate, over RabbitMQ DLQ / Alertmanager.

```mermaid
flowchart LR
  RMQ[RabbitMQ DLQ] --> MCP[ops-mcp-server<br/>read-only MCP, bearer auth, audit]
  AM[Alertmanager] --> MCP
  AM --> TRI[incident-triage-service<br/>Spring AI + scrubber + fallback + budget]
  TRI --> PROM[Prometheus / Grafana]
  EV[evals: 40 cases, python gate] -->|CI| TRI
```
Run: `docker compose up -d && scripts/seed-incident.sh`. Evals: `python evals/run_evals.py [--mock]`.
Status and what is verified vs not: see `docs/STATUS.md`.
