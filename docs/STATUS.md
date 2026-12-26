# Status (honest ledger)
| Lab | State | Evidence |
|---|---|---|
| 0 Sandbox | DONE, verified | stack up, DLQ=15, reader purge->401, publish refused, `promtool check rules` OK |
| 1 ADLC | Ticket 1 implemented + 7 tests pass (fork branch `feature/visit-date-filter`). Baseline avg 185 min is an ESTIMATE; ADLC times not clocked; tickets 2-3 pending | see `docs/LAB1-RESULTS.md` |
| 2 MCP server | **Built + verified live** (Boot 4.1.0, Spring AI 2.0.2): `mvn package` OK, 2 auth tests pass, `scripts/mcp-smoke.sh` against real RabbitMQ/Alertmanager: 401 without token, tools/list, getQueueHealth (DLQ=15), getFiringAlerts, audit JSON lines. Not yet: MCP Inspector, Claude Code registration | smoke script output |
| 3 Triage service | **Builds and runs.** Fixed-key-less run verified: flag-off and LLM-error paths return FALLBACK_RULES, `ai_triage_fallback_total` metric increments. Real LLM call, token/cost metrics, load test, Grafana not verified (no model key) | curl output |
| 4 Evals | 40 cases + runner done. Gate harness verified offline: `--mock` 40/40 pass; `--mock-vulnerable` (simulated regression) fails injection gate. NO real-LLM results, NO cost table | needs model key |
| 5 CI agent | Workflow written, never run | needs personal GitHub + API key |
| 6 Portfolio | README + checklist done; no CV claims yet | CV bullet requires real numbers |

## Needs the human
1. VPN on -> `./mvnw -q verify` in this repo and in the petclinic clone; fix compile errors.
2. Personal GitHub account (not the Ocado EMU one) -> fork petclinic, push this repo.
3. API key (or Ollama) with a $10 cap -> run real evals, record before/after cost, grab Grafana screenshot.
4. Do the 3 baseline + 3 ADLC tickets with a stopwatch.
