import scala.collection.mutable

/** One parsed cron field: sorted allowed values plus whether the source was a bare wildcard. */
final case class CronField(allowed: Vector[Int], star: Boolean)

object CronField {
  def parse(expr: String, min: Int, max: Int, names: Map[String, Int] = Map.empty, dow: Boolean = false): CronField = {
    val raw = expr.trim
    if (raw.isEmpty) throw new IllegalArgumentException("empty cron field")
    val allowed = mutable.TreeSet.empty[Int]
    raw.split(",", -1).foreach { part =>
      if (part.isEmpty) throw new IllegalArgumentException("empty list item in '" + expr + "'")
      if (part == "*") {
        var v = min
        while (v <= max) { allowed += normalize(v, dow); v += 1 }
      } else if (part.contains("-")) {
        val bounds = part.split("-", -1)
        if (bounds.length != 2) throw new IllegalArgumentException("malformed range '" + part + "'")
        val lo = bounds(0).toInt
        val hi = bounds(1).toInt
        if (lo < min || hi > max || lo > hi) throw new IllegalArgumentException("out-of-range '" + part + "'")
        var v = lo
        while (v <= hi) { allowed += normalize(v, dow); v += 1 }
      } else {
        val v = part.toInt
        if (v < min || v > max) throw new IllegalArgumentException("out-of-range '" + part + "'")
        allowed += normalize(v, dow)
      }
    }
    CronField(allowed.toVector, raw == "*")
  }

  private def normalize(v: Int, dow: Boolean): Int = if (dow && v == 7) 0 else v
}
