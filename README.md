# CronNext: Timezone-Aware Cron Schedule Explorer

When a cron job misbehaves around weekends, month ends, or daylight-saving switches, staring at the five-field expression rarely explains what will happen next. CronNext parses standard cron syntax with Vixie day semantics, jumps field by field through a timezone, and prints upcoming fire times while skipping nonexistent DST gaps and duplicate fall-back wall times.

**Stack:** Scala  
**Edition:** Public  
**Maintainer:** Alpha Insiders

## Features
- Five-field cron parser with lists, ranges, steps, month and weekday names
- Vixie-style day-of-month and day-of-week combination semantics
- Field-jumping advance engine with DST gap and fall-back de-duplication
- Single-expression or batch CLI with deterministic timezone-aware output

## Quick start
```bash
scalac CronField.scala CronSchedule.scala ZonedCron.scala CronNext.scala && scala -cp . CronNext "*/15 9-17 * * 1-5" 5 Europe/Berlin 2026-01-05T08:50:00   (tests: scalac test/CronTest.scala && scala -cp . CronTest)
```

## Project layout
- `CHANGELOG.md`
- `CronField.scala`
- `CronNext.scala`
- `CronSchedule.scala`
- `LICENSE`
- `README.md`
- `VERSION`
- `ZonedCron.scala`
- `docs/DEVLOG.md`
- `sample/schedules.txt`
- `test/CronTest.scala`

## Versioning
This repository follows a versioned commit timeline: each commit in the history records a concrete milestone, starting from 0.1.0 up to v1.0.0. See `CHANGELOG.md` for the full release timeline.

## License
MIT © 2026 Alpha Insiders
