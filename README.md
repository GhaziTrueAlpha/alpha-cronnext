# CronNext: Timezone-Aware Cron Schedule Explorer

> When a cron job misbehaves around weekends, month ends, or daylight-saving switches, staring at the five-field expression rarely explains what will happen next. CronNext parses standard cron syntax with Vixie day semantics, jumps field by field through a timezone, and prints upcoming fire times while skipping nonexistent DST gaps and duplicate fall-back wall times.

**Stack:** Scala

**Status:** v0.16.0 development checkpoint (2026-09-29)

## Recent checkpoints
- v0.11.0 (2025-11-09): add copy-paste sample cron schedules for weekday and leap-day cases
- v0.12.0 (2025-11-12): polish add CLI help optional from timestamp and count bounds implementation notes in DEVLOG
- v0.13.0 (2025-11-27): capture add CLI help optional from timestamp and count bounds implementation notes in DEVLOG
- v0.14.0 (2026-01-22): add CLI help optional from timestamp and count bounds
- v0.15.0 (2026-09-25): replace minute scan with field-jumping DST-safe next-runs engine
- v0.16.0 (2026-09-29): capture add parser matcher and timezone next-run regression tests implementation notes in DEVLOG

## Next milestone
- v0.17.0: add parser matcher and timezone next-run regression tests
