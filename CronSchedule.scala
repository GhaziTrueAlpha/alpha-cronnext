import java.time.ZonedDateTime

/** Parsed five-field cron schedule (minute hour day-of-month month day-of-week). */
final case class CronSchedule(minute: CronField, hour: CronField, dom: CronField, month: CronField, dow: CronField) {
  def matches(zt: ZonedDateTime): Boolean = {
    val dowValue = zt.getDayOfWeek.getValue % 7
    minute.allowed.contains(zt.getMinute) &&
      hour.allowed.contains(zt.getHour) &&
      dom.allowed.contains(zt.getDayOfMonth) &&
      month.allowed.contains(zt.getMonthValue) &&
      dow.allowed.contains(dowValue)
  }
}

object CronSchedule {
  def parse(expr: String): CronSchedule = {
    val parts = expr.split("\\s+")
    if (parts.length != 5) throw new IllegalArgumentException("expected 5 fields, got " + parts.length)
    CronSchedule(
      CronField.parse(parts(0), 0, 59),
      CronField.parse(parts(1), 0, 23),
      CronField.parse(parts(2), 1, 31),
      CronField.parse(parts(3), 1, 12, CronField.monthNames),
      CronField.parse(parts(4), 0, 7, CronField.dayNames, dow = true)
    )
  }
}
