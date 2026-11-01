import java.time.ZonedDateTime

/** Parsed five-field cron schedule with Vixie-style DOM/DOW combination. */
final case class CronSchedule(minute: CronField, hour: CronField, dom: CronField, month: CronField, dow: CronField) {
  private def domOk(zt: ZonedDateTime): Boolean = dom.allowed.contains(zt.getDayOfMonth)
  private def dowOk(zt: ZonedDateTime): Boolean = dow.allowed.contains(zt.getDayOfWeek.getValue % 7)

  /** If either day field starts with '*', both must match; otherwise DOM and DOW combine with OR. */
  def matchesDay(zt: ZonedDateTime): Boolean = {
    if (dom.star || dow.star) domOk(zt) && dowOk(zt)
    else domOk(zt) || dowOk(zt)
  }

  def matches(zt: ZonedDateTime): Boolean =
    minute.allowed.contains(zt.getMinute) &&
      hour.allowed.contains(zt.getHour) &&
      month.allowed.contains(zt.getMonthValue) &&
      matchesDay(zt)
}

object CronSchedule {
  def parse(expr: String): CronSchedule = {
    val parts = expr.trim.split("\\s+").filter(_.nonEmpty)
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
