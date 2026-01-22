import java.time.{LocalDateTime, ZoneId, ZonedDateTime}
import java.time.format.DateTimeFormatter

object CronNext {
  private val OutFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm zzz (EEE)")

  def main(args: Array[String]): Unit = {
    if (args.length == 1 && (args(0) == "-h" || args(0) == "--help")) {
      println(usage)
      return
    }
    if (args.length < 3 || args.length > 4) {
      System.err.println(usage)
      sys.exit(2)
    }
    val exitCode = try {
      val schedule = CronSchedule.parse(args(0))
      val count = parseCount(args(1))
      val zone = ZoneId.of(args(2))
      val from = if (args.length == 4) parseFrom(args(3), zone) else ZonedDateTime.now(zone)
      val runs = ZonedCron.nextRuns(schedule, count, zone, from)
      if (runs.isEmpty) {
        System.err.println("error: no fire time within " + ZonedCron.MaxYears + " years")
        3
      } else {
        runs.foreach(z => println(OutFmt.format(z)))
        if (runs.length < count) {
          System.err.println("note: only " + runs.length + " of " + count + " runs fit within " + ZonedCron.MaxYears + " years")
          3
        } else 0
      }
    } catch {
      case e: IllegalArgumentException => System.err.println("error: " + e.getMessage); 1
      case e: java.time.DateTimeException => System.err.println("error: " + e.getMessage); 1
    }
    if (exitCode != 0) sys.exit(exitCode)
  }

  private def parseCount(s: String): Int = {
    val n = try s.toInt catch { case _: NumberFormatException => throw new IllegalArgumentException("count must be an integer") }
    if (n < 1 || n > 1000) throw new IllegalArgumentException("count must be between 1 and 1000")
    n
  }

  private def parseFrom(s: String, zone: ZoneId): ZonedDateTime = {
    val base = try LocalDateTime.parse(s.trim) catch {
      case _: java.time.format.DateTimeParseException => throw new IllegalArgumentException("from must be an ISO local date-time like 2026-01-05T08:50:00")
    }
    base.atZone(zone)
  }

  private def usage: String =
    "Usage: CronNext '<minute hour dom month dow>' <count> <zone> [fromISO]\n" +
    "  e.g. CronNext '*/15 9-17 * * 1-5' 5 Europe/Berlin 2026-01-05T08:50:00"
}
