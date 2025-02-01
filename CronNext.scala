import java.time.{LocalDateTime, ZoneId, ZonedDateTime}
import java.time.format.DateTimeFormatter

object CronNext {
  private val OutFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm zzz (EEE)")

  def main(args: Array[String]): Unit = {
    if (args.length != 3) {
      System.err.println(usage)
      sys.exit(2)
    }
    try {
      val schedule = CronSchedule.parse(args(0))
      val count = args(1).toInt
      val zone = ZoneId.of(args(2))
      val runs = ZonedCron.nextRuns(schedule, count, zone, ZonedDateTime.now(zone))
      if (runs.isEmpty) {
        System.err.println("error: no fire time within " + ZonedCron.MaxYears + " years")
        sys.exit(3)
      }
      runs.foreach(z => println(OutFmt.format(z)))
    } catch {
      case e: IllegalArgumentException => System.err.println("error: " + e.getMessage); sys.exit(1)
      case e: java.time.DateTimeException => System.err.println("error: " + e.getMessage); sys.exit(1)
    }
  }

  private def usage: String = "Usage: CronNext '<minute hour dom month dow>' <count> <zone> [fromISO]"
}
