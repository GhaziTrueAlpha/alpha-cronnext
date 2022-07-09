# CronNext: Timezone-Aware Cron Schedule Explorer

> When a cron job misbehaves around weekends, month ends, or daylight-saving switches, staring at the five-field expression rarely explains what will happen next. CronNext parses standard cron syntax with Vixie day semantics, jumps field by field through a timezone, and prints upcoming fire times while skipping nonexistent DST gaps and duplicate fall-back wall times.

**Stack:** Scala

**Status:** v0.5.0 development checkpoint (2022-07-09)

## Recent checkpoints
- v0.1.0 (2019-11-28): bootstrap cron field parser for wildcards lists and ranges
- v0.2.0 (2020-09-09): add cron step syntax month and weekday names and star flag
- v0.3.0 (2022-06-28): add five-field schedule parser with basic field matching
- v0.4.0 (2022-06-30): polish implement Vixie day-of-month and day-of-week matching semantics implementation notes in DEVLOG
- v0.5.0 (2022-07-09): outline implement Vixie day-of-month and day-of-week matching semantics implementation notes in DEVLOG

## Next milestone
- v0.6.0: implement Vixie day-of-month and day-of-week matching semantics
