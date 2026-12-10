package com.knoopbyknoop.core

import kotlin.math.abs

/**
 * A stretch of a course with two or more sharp turns close together, or a turn-back on its own, see
 * `knot-navigation` "Tricky spots on the route".
 *
 * @property startMeters where its first turn is, along the course
 * @property endMeters where its last turn is, along the course
 * @property turns how many sharp turns it has
 */
data class TrickyStretch(val startMeters: Double, val endMeters: Double, val turns: Int)

/** The tricky stretches of each leg's course, empty for every leg without [courses]. */
internal fun trickyStretchesOf(
  courses: List<List<GeoPoint>>?,
  legs: Int,
): List<List<TrickyStretch>> = courses?.map(::trickyStretches) ?: List(legs) { listOf() }

/**
 * The tricky stretches along [course]: the turn at each of its points is measured between the
 * direction over the [TRICKY_SPAN_METERS] before it and after it, which smooths out small zigzags
 * of the data. Neighbouring points that measure one turn count once, and turns of [degrees] or more
 * within [gapMeters] of each other make one stretch, by default [TRICKY_DEGREES] and
 * [TRICKY_GAP_METERS]. A turn-back (see [turnBacks]) makes a stretch on its own.
 */
fun trickyStretches(
  course: List<GeoPoint>,
  degrees: Double = TRICKY_DEGREES,
  gapMeters: Double = TRICKY_GAP_METERS,
): List<TrickyStretch> {
  val turns = sharpTurns(course, degrees)
  val length = if (course.size < 2) 0.0 else Polyline(course).length
  val stretches = mutableListOf<TrickyStretch>()
  var first = 0
  for (index in 1..turns.size) {
    if (index == turns.size || turns[index].at - turns[index - 1].at > gapMeters) {
      val count = index - first
      // A turn-back alone is tricky too, see "Turn-backs on the route".
      if (count >= 2 || (count == 1 && turns[first].isTurnBack(length)))
        stretches += TrickyStretch(turns[first].at, turns[index - 1].at, count)
      first = index
    }
  }
  return stretches
}

/**
 * The turn-backs along [course], in metres along it, see `knot-navigation` "Turn-backs on the
 * route": turns of [TURN_BACK_DEGREES] or more, measured as for [trickyStretches], more than
 * [TURN_BACK_KNOT_METERS] from either end of the course, where its knots are.
 */
fun turnBacks(course: List<GeoPoint>): List<Double> {
  val length = if (course.size < 2) 0.0 else Polyline(course).length
  return sharpTurns(course, TURN_BACK_DEGREES).filter { it.isTurnBack(length) }.map { it.at }
}

/**
 * A turn-back on a leg's course, see `knot-navigation` "Turn-back notice on the route".
 *
 * @property at where it is, in metres along the course
 * @property afterBridge whether the course is on a bridge within [TURN_BACK_BRIDGE_METERS] before
 *   it
 */
internal class LegTurnBack(val at: Double, val afterBridge: Boolean)

/** The turn-backs along [course] (see [turnBacks]), with the bridges before them in [geometry]. */
internal fun legTurnBacks(course: List<GeoPoint>, geometry: NetworkGeometry): List<LegTurnBack> {
  val backs = turnBacks(course)
  if (backs.isEmpty()) return listOf()
  val along = Polyline(course).meters
  return backs.map { at ->
    val bridge =
      course.indices.drop(1).any { index ->
        along[index] > at - TURN_BACK_BRIDGE_METERS &&
          along[index - 1] < at &&
          geometry.isOnBridge(course[index - 1], course[index])
      }
    LegTurnBack(at, bridge)
  }
}

/** A turn of a course: where it is along the course, and its sharpest measured angle. */
private class Turn(val at: Double, val degrees: Double) {
  /** Whether it turns back away from the knots at the ends of a course [length] long. */
  fun isTurnBack(length: Double) =
    degrees >= TURN_BACK_DEGREES &&
      at > TURN_BACK_KNOT_METERS &&
      length - at > TURN_BACK_KNOT_METERS
}

/**
 * The turns of [degrees] or more along [course]: the turn at each of its points is measured between
 * the direction over the [TRICKY_SPAN_METERS] before it and after it, which smooths out small
 * zigzags of the data. Neighbouring points that measure one turn count once, at the first of them,
 * with the sharpest of their angles.
 */
private fun sharpTurns(course: List<GeoPoint>, degrees: Double): List<Turn> {
  if (course.size < 3) return listOf()
  val line = Polyline(course)
  val along = line.meters
  val length = line.length
  val sharp = mutableListOf<Turn>()
  for (index in 1 until course.lastIndex) {
    val at = along[index]
    if (at < TRICKY_SPAN_METERS || length - at < TRICKY_SPAN_METERS) continue
    val before = line.pointAt(at - TRICKY_SPAN_METERS)
    val after = line.pointAt(at + TRICKY_SPAN_METERS)
    val angle = abs(signedAngle(bearing(before, course[index]), bearing(course[index], after)))
    if (angle >= degrees) sharp += Turn(at, angle)
  }
  // Points closer than the two spans of a measurement see the same bend.
  val turns = mutableListOf<Turn>()
  for ((index, turn) in sharp.withIndex()) {
    if (index == 0 || turn.at - sharp[index - 1].at > 2 * TRICKY_SPAN_METERS) turns += turn
    else if (turn.degrees > turns.last().degrees)
      turns[turns.lastIndex] = Turn(turns.last().at, turn.degrees)
  }
  return turns
}

/** How far before and after a point its turn is measured. */
const val TRICKY_SPAN_METERS = 10.0

/** A turn at least this sharp counts for a tricky stretch. */
const val TRICKY_DEGREES = 60.0

/** Sharp turns at most this far apart make one stretch. */
const val TRICKY_GAP_METERS = 100.0

/** A turn at least this sharp is a turn-back, see "Turn-backs on the route". */
const val TURN_BACK_DEGREES = 150.0

/** Turn-backs closer than this to either end of a leg's course are at its knots. */
const val TURN_BACK_KNOT_METERS = 20.0

/** A bridge this close before a turn-back is named in its notice. */
const val TURN_BACK_BRIDGE_METERS = 50.0
