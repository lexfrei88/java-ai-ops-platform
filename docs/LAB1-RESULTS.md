# Lab 1 results

**Baseline = estimated, not stopwatch-measured.** Midpoint of senior-engineer estimates per ticket. Replace with real minutes if you time them.
ADLC times are real only where marked; the rest are not yet run.

| Ticket | Mode | Active min | Basis | Review rounds | AI defects | Human defects | Regressions |
|---|---|---|---|---|---|---|---|
| 1 Visit date filter | Manual baseline | 105 | estimate (1.5-2 h) | - | - | - | - |
| 2 Gateway timeout fix | Manual baseline | 210 | estimate (3-4 h) | - | - | - | - |
| 3 Records refactor | Manual baseline | 240 | estimate (3-5 h) | - | - | - | - |
| **Baseline avg** | Manual | **185** | estimate | | | | |
| 1 Visit date filter | Spec-first ADLC | not clocked | code+7 tests green, Maven 41 s (`feature/visit-date-filter`) | pending | pending | pending | 0 so far |
| 2 Gateway timeout fix | Spec-first ADLC | pending | not run | | | | |
| 3 Records refactor | Spec-first ADLC | pending | not run | | | | |

No speedup ratio is claimed until ADLC times are clocked.
