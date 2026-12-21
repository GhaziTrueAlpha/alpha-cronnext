import java.time.{LocalDateTime, ZoneId, ZonedDateTime}
import java.time.format.DateTimeFormatter

object CronNext {
  private val OutFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm zzz (EEE)")

  def main(args: Array[String]): Unit = {
    if (args.length == 1 && (args(0) == "-h" || args(0) == "--help")) {
      println(usage)
      return
    }
    val batch = args.headOption.contains("--batch")
    if ((batch && (args.length < 4 || args.length > 5)) || (!batch && (args.length < 3 || args.length > 4))) {
      System.err.println(usage)
      sys.exit(2)
    }
    val exitCode = try {
      val specs = if (batch) readBatch(args(1)) else Vector(args(0))
      val count = parseCount(if (batch) args(2) else args(1))
      val zone = ZoneId.of(if (batch) args(3) else args(2))
      val fromArg = if (batch) args.lift(4) else args.lift(3)
      val from = fromArg.map(parseFrom(_, zone)).getOrElse(ZonedDateTime.now(zone))
      var code = 0
      specs.foreach { spec =>
        val schedule = CronSchedule.parse(spec)
        val runs = ZonedCron.nextRuns(schedule, count, zone, from)
        if (batch) println("# " + spec)
        if (runs.isEmpty) {
          System.err.println("error: no fire time within " + ZonedCron.MaxYears + " years for: " + spec)
          code = 3
        } else {
          runs.foreach(z => println(OutFmt.format(z)))
          if (runs.length < count) {
            System.err.println("note: only " + runs.length + " of " + count + " runs fit within " + ZonedCron.MaxYears + " years for: " + spec)
            code = 3
          }
        }
      }
      code
    } catch {
      case e: IllegalArgumentException => System.err.println("error: " + e.getMessage); 1
      case e: java.time.DateTimeException => System.err.println("error: " + e.getMessage); 1
      case e: java.io.IOException => System.err.println("error: " + e.getMessage); 1
    }
    if (exitCode != 0) sys.exit(exitCode)
  }

  private def readBatch(path: String): Vector[String] = {
    val source = scala.io.Source.fromFile(path, "UTF-8")
    try {
      val lines = source.getLines().map(_.trim).filter(l => l.nonEmpty && !l.startsWith("#")).toVector
      if (lines.isEmpty) throw new IllegalArgumentException("batch file has no cron expressions: " + path)
      lines
    } finally source.close()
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
    "       CronNext --batch <schedules.txt> <count> <zone> [fromISO]\n" +
    "  e.g. CronNext '*/15 9-17 * * 1-5' 5 Europe/Berlin 2026-01-05T08:50:00"
}
