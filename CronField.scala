import scala.collection.mutable

/** One parsed cron field: sorted allowed values plus whether the source began with '*'. */
final case class CronField(allowed: Vector[Int], star: Boolean)

object CronField {
  val monthNames: Map[String, Int] = Map("jan" -> 1, "feb" -> 2, "mar" -> 3, "apr" -> 4, "may" -> 5, "jun" -> 6,
    "jul" -> 7, "aug" -> 8, "sep" -> 9, "oct" -> 10, "nov" -> 11, "dec" -> 12)
  val dayNames: Map[String, Int] = Map("sun" -> 0, "mon" -> 1, "tue" -> 2, "wed" -> 3, "thu" -> 4, "fri" -> 5, "sat" -> 6)

  def parse(expr: String, min: Int, max: Int, names: Map[String, Int] = Map.empty, dow: Boolean = false): CronField = {
    val raw = expr.trim.toLowerCase
    if (raw.isEmpty) throw new IllegalArgumentException("empty cron field")
    val allowed = mutable.TreeSet.empty[Int]
    raw.split(",", -1).foreach { part =>
      if (part.isEmpty) throw new IllegalArgumentException("empty list item in '" + expr + "'")
      val slash = part.split("/", -1)
      if (slash.length > 2) throw new IllegalArgumentException("too many '/' in '" + part + "'")
      val rangePart = slash(0)
      val step = if (slash.length == 2) parseValue(slash(1), Map.empty, "step") else 1
      if (step <= 0) throw new IllegalArgumentException("step must be positive in '" + part + "'")
      val (lo, hi) = if (rangePart == "*") (min, max)
      else {
        val dash = rangePart.split("-", -1)
        if (dash.length == 1) {
          val v = parseValue(dash(0), names, "value")
          if (slash.length == 2) (v, max) else (v, v)
        } else if (dash.length == 2) {
          (parseValue(dash(0), names, "range start"), parseValue(dash(1), names, "range end"))
        } else throw new IllegalArgumentException("malformed range '" + rangePart + "'")
      }
      if (lo < min || hi > max || lo > hi) throw new IllegalArgumentException("out-of-range '" + part + "' expected " + min + ".." + max)
      var v = lo
      while (v <= hi) { allowed += normalize(v, dow); v += step }
    }
    CronField(allowed.toVector, raw.startsWith("*"))
  }

  private def parseValue(token: String, names: Map[String, Int], label: String): Int = {
    names.get(token) match {
      case Some(v) => v
      case None => try token.toInt catch { case _: NumberFormatException => throw new IllegalArgumentException("bad " + label + " '" + token + "'") }
    }
  }

  private def normalize(v: Int, dow: Boolean): Int = if (dow && v == 7) 0 else v
}
