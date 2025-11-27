# CronNext: Timezone-Aware Cron Schedule Explorer

> When a cron job misbehaves around weekends, month ends, or daylight-saving switches, staring at the five-field expression rarely explains what will happen next. CronNext parses standard cron syntax with Vixie day semantics, jumps field by field through a timezone, and prints upcoming fire times while skipping nonexistent DST gaps and duplicate fall-back wall times.

**Stack:** Scala

**Status:** v0.13.0 development checkpoint (2025-11-27)

## Recent checkpoints
- v0.8.0 (2023-03-05): capture add CronNext command printing upcoming runs in a timezone implementation notes in DEVLOG
- v0.9.0 (2025-02-01): add CronNext command printing upcoming runs in a timezone
- v0.10.0 (2025-02-06): expand add copy-paste sample cron schedules for weekday and leap-day cases implementation notes in DEVLOG
- v0.11.0 (2025-11-09): add copy-paste sample cron schedules for weekday and leap-day cases
- v0.12.0 (2025-11-12): polish add CLI help optional from timestamp and count bounds implementation notes in DEVLOG
- v0.13.0 (2025-11-27): capture add CLI help optional from timestamp and count bounds implementation notes in DEVLOG

## Next milestone
- v0.14.0: add CLI help optional from timestamp and count bounds
