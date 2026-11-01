import java.time.{LocalDateTime, ZoneId, ZonedDateTime}
import scala.collection.mutable

/** Timezone-aware cron advance engine with DST-safe field jumps. */
object ZonedCron {
  val MaxYears: Long = 8L

  /** Return up to count fire times strictly after from, within the 8-year horizon. */
  def nextRuns(schedule: CronSchedule, count: Int, zone: ZoneId, from: ZonedDateTime): Vector[ZonedDateTime] = {
    if (count < 1 || count > 1000) throw new IllegalArgumentException("count must be between 1 and 1000")
    if (zone == null || from == null) throw new IllegalArgumentException("zone and from are required")
    val start = from.withZoneSameInstant(zone)
    val limit = start.plusYears(MaxYears)
    val out = Vector.newBuilder[ZonedDateTime]
    val firedLocal = mutable.HashSet.empty[LocalDateTime]
    var cursor = start.withSecond(0).withNano(0).plusMinutes(1)
    var produced = 0
    while (produced < count && !cursor.isAfter(limit)) {
      if (!schedule.month.allowed.contains(cursor.getMonthValue)) {
        cursor = cursor.toLocalDate.withDayOfMonth(1).plusMonths(1).atStartOfDay(zone)
      } else if (!schedule.matchesDay(cursor)) {
        cursor = cursor.toLocalDate.plusDays(1).atStartOfDay(zone)
      } else if (!schedule.hour.allowed.contains(cursor.getHour)) {
        cursor = cursor.plusHours(1).withMinute(0)
      } else if (!schedule.minute.allowed.contains(cursor.getMinute)) {
        cursor = cursor.plusMinutes(1)
      } else {
        val local = cursor.toLocalDateTime
        if (!firedLocal.contains(local)) {
          out += cursor
          firedLocal += local
          produced += 1
        }
        cursor = cursor.plusMinutes(1)
      }
    }
    out.result()
  }
}
