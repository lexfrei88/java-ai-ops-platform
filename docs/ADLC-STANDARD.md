# ADLC Standard (1 page)
1. **Spec first**: commit `docs/specs/NNN-*.md` (goal, acceptance, edge cases, out of scope, risks) before code.
2. **Plan (read-only)** agent pass; correct wrong assumptions.
3. **Implement** with tests; agent runs `./mvnw test`.
4. **Independent review**: fresh context reviews `git diff main...HEAD` against CLAUDE.md + spec.
5. **Human gate**: read every line; log defects by finder (AI vs human); merge.
Metrics per ticket: spec-to-merge minutes, review rounds, defects (AI/human), post-merge regressions.

## Results
See `docs/LAB1-RESULTS.md` (to be filled with real measurements).
