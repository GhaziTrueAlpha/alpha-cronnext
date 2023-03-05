# CronNext: Timezone-Aware Cron Schedule Explorer

> When a cron job misbehaves around weekends, month ends, or daylight-saving switches, staring at the five-field expression rarely explains what will happen next. CronNext parses standard cron syntax with Vixie day semantics, jumps field by field through a timezone, and prints upcoming fire times while skipping nonexistent DST gaps and duplicate fall-back wall times.

**Stack:** Scala

**Status:** v0.8.0 development checkpoint (2023-03-05)

## Recent checkpoints
- v0.3.0 (2022-06-28): add five-field schedule parser with basic field matching
- v0.4.0 (2022-06-30): polish implement Vixie day-of-month and day-of-week matching semantics implementation notes in DEVLOG
- v0.5.0 (2022-07-09): outline implement Vixie day-of-month and day-of-week matching semantics implementation notes in DEVLOG
- v0.6.0 (2022-09-23): implement Vixie day-of-month and day-of-week matching semantics
- v0.7.0 (2023-02-25): add minute-scanning next-runs engine with timezone horizon
- v0.8.0 (2023-03-05): capture add CronNext command printing upcoming runs in a timezone implementation notes in DEVLOG

## Next milestone
- v0.9.0: add CronNext command printing upcoming runs in a timezone
