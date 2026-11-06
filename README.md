# CronNext: Timezone-Aware Cron Schedule Explorer

> When a cron job misbehaves around weekends, month ends, or daylight-saving switches, staring at the five-field expression rarely explains what will happen next. CronNext parses standard cron syntax with Vixie day semantics, jumps field by field through a timezone, and prints upcoming fire times while skipping nonexistent DST gaps and duplicate fall-back wall times.

**Stack:** Scala

**Status:** v0.19.0 development checkpoint (2026-11-06)

## Recent checkpoints
- v0.14.0 (2026-01-22): add CLI help optional from timestamp and count bounds
- v0.15.0 (2026-09-25): replace minute scan with field-jumping DST-safe next-runs engine
- v0.16.0 (2026-09-29): capture add parser matcher and timezone next-run regression tests implementation notes in DEVLOG
- v0.17.0 (2026-10-17): add parser matcher and timezone next-run regression tests
- v0.18.0 (2026-11-01): harden field syntax whitespace handling and count horizon checks
- v0.19.0 (2026-11-06): tighten finalize CronNext batch mode IO error handling and sample validation implementation notes in DEVLOG

## Next milestone
- v1.0.0: finalize CronNext batch mode IO error handling and sample validation
