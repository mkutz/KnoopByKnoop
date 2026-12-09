package com.knoopbyknoop.core

/**
 * An arrow on the leg ahead while navigating: at [point], pointing along the course with [bearing]
 * (clockwise from north), shown from zoom 17 less its [level], see `knot-navigation` "Leg ahead on
 * the map".
 */
data class LegArrow(val point: GeoPoint, val bearing: Double, val level: Int)

/**
 * The arrows on the leg ahead, at fixed places along its course, so they stay where they are while
 * the rider moves instead of sliding along with the start of the line ahead.
 */
object LegArrows {

  /** How far apart the arrows are along the course, about 50 pixels at zoom 17. */
  const val ARROW_METERS = 20.0

  /** The zoom from which every arrow shows; each level shows from one zoom further out. */
  const val ALL_ZOOM = 17

  /** The highest level, of the arrows that show at any zoom. */
  const val MAX_LEVEL = 7

  /**
   * The arrows on [line] beyond [from] meters along it, one every [ARROW_METERS] counted from its
   * start, none at its end. An arrow's level is how often its number is divisible by two, up to
   * [MAX_LEVEL], so each zoom step out hides every other arrow and the rest keep their places.
   */
  internal fun along(line: Polyline, from: Double): List<LegArrow> {
    if (line.points.size < 2 || line.length <= 0.0) return listOf()
    val first = maxOf(0, kotlin.math.floor(from / ARROW_METERS).toInt())
    return generateSequence(first) { it + 1 }
      .map { it to it * ARROW_METERS }
      .takeWhile { (_, at) -> at < line.length }
      .filter { (_, at) -> at > from }
      .map { (number, at) -> LegArrow(line.pointAt(at), line.bearingAt(at), levelOf(number)) }
      .toList()
  }

  internal fun levelOf(number: Int): Int {
    if (number == 0) return MAX_LEVEL
    var level = 0
    var rest = number
    while (rest % 2 == 0 && level < MAX_LEVEL) {
      rest /= 2
      level++
    }
    return level
  }

  /**
   * The arrows' icon opacity as a map style expression: an arrow shows from zoom [ALL_ZOOM] less
   * its level. An opacity rather than a filter, as filters are only evaluated at whole tile zooms.
   */
  val OPACITY: String
    get() {
      fun shown(level: Int) =
        if (level == 0) "1" else """["case", [">=", ["get", "level"], $level], 1, 0]"""
      val stops = (MAX_LEVEL - 1 downTo 0).joinToString(", ") { "${ALL_ZOOM - it}, ${shown(it)}" }
      return """["step", ["zoom"], ${shown(MAX_LEVEL)}, $stops]"""
    }
}
