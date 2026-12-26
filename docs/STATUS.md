# Status (honest ledger)
| Lab | State | Evidence |
|---|---|---|
| 0 Sandbox | DONE, verified | stack up, DLQ=15, reader purge->401, publish refused, `promtool check rules` OK |
| 1 ADLC | Ticket 1 implemented + 7 tests pass (fork branch `feature/visit-date-filter`). Baseline avg 185 min is an ESTIMATE; ADLC times not clocked; tickets 2-3 pending | see `docs/LAB1-RESULTS.md` |
| 2 MCP server | Code + test written, NOT compiled | Maven unreachable (corp Nexus); Spring AI 2.0 annotation package unverified |
| 3 Triage service | Pure-Java parts (scrubber, dedup, fallback) compiled + checked (`ScrubberCheck`). Spring AI adapter NOT compiled; never ran against a model | no API key / Ollama |
| 4 Evals | 40 cases + runner done. Gate harness verified offline: `--mock` 40/40 pass; `--mock-vulnerable` (simulated regression) fails injection gate. NO real-LLM results, NO cost table | needs model key |
| 5 CI agent | Workflow written, never run | needs personal GitHub + API key |
| 6 Portfolio | README + checklist done; no CV claims yet | CV bullet requires real numbers |

## Needs the human
1. VPN on -> `./mvnw -q verify` in this repo and in the petclinic clone; fix compile errors.
2. Personal GitHub account (not the Ocado EMU one) -> fork petclinic, push this repo.
3. API key (or Ollama) with a $10 cap -> run real evals, record before/after cost, grab Grafana screenshot.
4. Do the 3 baseline + 3 ADLC tickets with a stopwatch.
