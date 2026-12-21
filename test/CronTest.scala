import java.time.{LocalDateTime, ZoneId, ZonedDateTime}

object CronTest {
  private var checks = 0

  private def check(cond: Boolean, label: String): Unit = {
    if (!cond) throw new AssertionError("FAIL: " + label)
    checks += 1
  }

  private def zt(s: String, zone: String = "UTC"): ZonedDateTime =
    LocalDateTime.parse(s).atZone(ZoneId.of(zone))

  private def expectError(label: String, thunk: => Any): Unit = {
    try {
      thunk
      throw new AssertionError("FAIL: expected error: " + label)
    } catch {
      case _: IllegalArgumentException => checks += 1
    }
  }

  def main(args: Array[String]): Unit = {
    val s = CronSchedule.parse("  */15\t9-17 * * 1-5  ")
    check(s.matches(zt("2026-01-05T09:00:00")), "Monday 09:00 matches")
    check(s.matches(zt("2026-01-05T17:45:00")), "Monday 17:45 matches")
    check(!s.matches(zt("2026-01-05T18:00:00")), "18:00 excluded")
    check(!s.matches(zt("2026-01-04T09:00:00")), "Sunday excluded")
    check(!s.matches(zt("2026-01-05T09:07:00")), "minute step excludes 09:07")

    val named = CronSchedule.parse("0 6 * JAN-MAR MON-FRI")
    check(named.matches(zt("2026-02-02T06:00:00")), "names and ranges match")
    check(!named.matches(zt("2026-04-06T06:00:00")), "April excluded from JAN-MAR")

    val vixie = CronSchedule.parse("0 0 13 * 5")
    check(vixie.matches(zt("2026-02-13T00:00:00")), "13th matches via DOM")
    check(vixie.matches(zt("2026-02-06T00:00:00")), "Friday matches via DOW")
    check(!vixie.matches(zt("2026-02-05T00:00:00")), "ordinary Thursday excluded")

    val everyOther = CronSchedule.parse("0 0 */2 * *")
    check(everyOther.matches(zt("2026-02-03T00:00:00")), "*/2 DOM includes odd day 3")
    check(!everyOther.matches(zt("2026-02-02T00:00:00")), "*/2 DOM excludes even day 2")

    val berlin = ZoneId.of("Europe/Berlin")
    val runs = ZonedCron.nextRuns(s, 4, berlin, zt("2026-01-05T08:50:00", "Europe/Berlin"))
    check(runs.map(_.toLocalDateTime.toString) == Vector("2026-01-05T09:00", "2026-01-05T09:15", "2026-01-05T09:30", "2026-01-05T09:45"), "next four weekday quarter-hours")
    check(runs.forall(z => !z.isBefore(zt("2026-01-05T08:50:00", "Europe/Berlin"))), "runs are strictly after from")

    val sun = CronSchedule.parse("30 2 * * 7")
    check(sun.matches(zt("2026-01-04T02:30:00")), "day 7 means Sunday")

    val leap = ZonedCron.nextRuns(CronSchedule.parse("0 0 29 2 *"), 2, ZoneId.of("UTC"), zt("2025-01-01T00:00:00"))
    check(leap.map(_.getYear) == Vector(2028, 2032), "leap day fires in 2028 and 2032")

    val ny = ZoneId.of("America/New_York")
    val spring = ZonedCron.nextRuns(CronSchedule.parse("30 2 * * *"), 1, ny, zt("2026-03-07T03:00:00", "America/New_York"))
    check(spring.length == 1 && spring.head.toLocalDateTime.toString == "2026-03-09T02:30", "spring-forward gap skips nonexistent 02:30")

    val fall = ZonedCron.nextRuns(CronSchedule.parse("30 1 * * *"), 2, ny, zt("2026-11-01T00:00:00", "America/New_York"))
    check(fall.length == 2, "fall-back yields two daily runs")
    check(fall(0).toLocalDateTime.toString == "2026-11-01T01:30" && fall(0).getOffset.toString == "-04:00", "first fall-back run uses daylight offset")
    check(fall(1).toLocalDateTime.toString == "2026-11-02T01:30" && fall(1).getOffset.toString == "-05:00", "second run is next day standard time")

    val impossible = ZonedCron.nextRuns(CronSchedule.parse("0 0 31 2 *"), 1, ZoneId.of("UTC"), zt("2026-01-01T00:00:00"))
    check(impossible.isEmpty, "February 31 never fires within horizon")

    expectError("out-of-range minute", CronSchedule.parse("60 * * * *"))
    expectError("bad field count", CronSchedule.parse("* * * *"))
    expectError("trailing comma", CronSchedule.parse("1, * * * *"))
    expectError("too many slashes", CronSchedule.parse("*/2/3 * * * *"))
    expectError("zero step", CronSchedule.parse("*/0 * * * *"))
    expectError("reversed range", CronSchedule.parse("10-5 * * * *"))
    expectError("unknown name", CronSchedule.parse("0 0 * FOO *"))
    expectError("low count", ZonedCron.nextRuns(s, 0, berlin, zt("2026-01-05T08:50:00", "Europe/Berlin")))
    expectError("high count", ZonedCron.nextRuns(s, 1001, berlin, zt("2026-01-05T08:50:00", "Europe/Berlin")))
    expectError("null zone", ZonedCron.nextRuns(s, 1, null, zt("2026-01-05T08:50:00", "Europe/Berlin")))

    val source = scala.io.Source.fromFile("sample/schedules.txt", "UTF-8")
    val samples = try source.getLines().map(_.trim).filter(l => l.nonEmpty && !l.startsWith("#")).toVector finally source.close()
    check(samples.length == 4, "sample file lists four schedules")
    samples.foreach(expr => CronSchedule.parse(expr))
    check(samples.contains("*/15 9-17 * * 1-5"), "sample includes weekday quarter-hours")
    check(samples.contains("0 0 29 2 *"), "sample includes leap-day schedule")
    println("ok - " + checks + " checks")
  }
}
