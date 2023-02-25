import java.time.{ZoneId, ZonedDateTime}

/** Advance a parsed schedule through instants in a target timezone. */
object ZonedCron {
  val MaxYears: Long = 8L

  /** Return fire times strictly after from, scanning minutes up to the horizon. */
  def nextRuns(schedule: CronSchedule, count: Int, zone: ZoneId, from: ZonedDateTime): Vector[ZonedDateTime] = {
    if (count < 1) throw new IllegalArgumentException("count must be positive")
    val start = from.withZoneSameInstant(zone)
    val limit = start.plusYears(MaxYears)
    var cursor = start.withSecond(0).withNano(0).plusMinutes(1)
    val out = Vector.newBuilder[ZonedDateTime]
    var produced = 0
    while (produced < count && !cursor.isAfter(limit)) {
      if (schedule.matches(cursor)) {
        out += cursor
        produced += 1
      }
      cursor = cursor.plusMinutes(1)
    }
    out.result()
  }
}
