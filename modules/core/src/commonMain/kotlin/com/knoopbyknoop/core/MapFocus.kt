package com.knoopbyknoop.core

/** Which rule decides what the map shows while following the rider, see "Zoom while following". */
enum class MapFocusKind {
  /** The navigation zoom of the platform. */
  BASE,

  /** Close before and on a tricky stretch of the route, see "Zoom at a tricky spot". */
  TRICKY_SPOT,

  /**
   * Off route: the rider, the end of the way to the route and the next turn of a guided way, see
   * "Way to the route on the map" and "Off-route view at most 1.5 km".
   */
  OFF_ROUTE,
}

/**
 * What the map shows while following the rider, see `knot-navigation` "Zoom while following": a
 * circle around the rider reaching the farthest of [points], no closer than [closestMeters] and no
 * farther than [farthestMeters] across the screen's narrower side, and for [BASE] the navigation
 * zoom. The platform sets that zoom when [kind] or [key] change; while they stay the same, it zooms
 * in one step at a time whenever the view fits a step closer and never out, and otherwise only
 * pans, see "Smooth zoom changes".
 *
 * @property key tells apart two foci of the same kind, e.g. two knots in a row
 * @property points what has to be in view with the rider
 */
data class MapFocus(
  val kind: MapFocusKind,
  val key: Int,
  val points: List<GeoPoint>,
  val closestMeters: Double?,
  val farthestMeters: Double?,
) {
  /**
   * How much the view spans across the narrower side of the map with the rider at [rider]: twice
   * the distance to the farthest of [points], within the limits; `null` for the navigation zoom.
   */
  fun acrossMeters(rider: Fix): Double? {
    if (kind == MapFocusKind.BASE) return null
    val radius =
      points.maxOfOrNull {
        distanceMeters(rider.latitude, rider.longitude, it.latitude, it.longitude)
      } ?: return null
    var across = radius * 2
    closestMeters?.let { across = maxOf(across, it) }
    farthestMeters?.let { across = minOf(across, it) }
    return across
  }

  /**
   * Whether the view with the rider at [rider] is as close as this focus comes, [closestMeters]
   * across: the platform then zooms all the way to it, even by less than its usual step, so a
   * tricky spot ends at its closest view, see "Zoom at a tricky spot".
   */
  fun isClosest(rider: Fix): Boolean {
    val closest = closestMeters ?: return false
    return acrossMeters(rider) == closest
  }

  /**
   * The square of [acrossMeters] around [rider], for the platform to fit its zoom to, so its own
   * screen units apply; `null` for the navigation zoom.
   */
  fun viewAround(rider: Fix): GeoBounds? {
    val half = (acrossMeters(rider) ?: return null) / 2
    return boxAround(rider.point, half)
  }

  companion object {
    internal val BASE = MapFocus(MapFocusKind.BASE, 0, listOf(), null, null)

    /** The closest view at a tricky spot. */
    const val TRICKY_CLOSEST_METERS = 150.0

    /** From this far before a tricky spot, the map zooms in on it. */
    const val TRICKY_AHEAD_METERS = 150.0

    /** Until this far past a tricky spot, the map stays zoomed in. */
    const val TRICKY_PAST_METERS = 20.0

    /** How much of the way after a tricky spot is shown. */
    const val TRICKY_AFTER_METERS = 30.0

    /** A tricky spot beginning at most this far after the one before follows on in one zoom. */
    const val TRICKY_FOLLOW_ON_METERS = 100.0

    /** The farthest view off route. */
    const val OFF_ROUTE_FARTHEST_METERS = 1_500.0
  }
}

/**
 * A tricky spot on the route, see `knot-navigation` "Tricky spots on the route": from [start] to
 * [end] along the route as [Navigation]'s places, with [points] to keep in view: the spot and the
 * [MapFocus.TRICKY_AFTER_METERS] after it.
 */
internal class RouteTricky(val start: Double, val end: Double, val points: List<GeoPoint>)

/**
 * The tricky stretches of the route's legs' [courses], zigzags and turn-backs, placed along the
 * route, and the knots at [turningKnots] (their positions in the route), where the route turns, at
 * [offsets]; sorted along the route. [drawnCourses] give the knots' places and the way after them.
 */
internal fun routeTricky(
  courses: List<List<GeoPoint>>?,
  drawnCourses: List<List<GeoPoint>>,
  offsets: List<Double>,
  turningKnots: List<Int>,
): List<RouteTricky> {
  courses ?: return listOf()
  val stretches = courses.flatMapIndexed { leg, course ->
    val length = lengthOf(course)
    if (length <= 0) return@flatMapIndexed listOf()
    val legLength = offsets[leg + 1] - offsets[leg]
    val line = Polyline(course)
    trickyStretches(course).map {
      RouteTricky(
        offsets[leg] + it.startMeters / length * legLength,
        offsets[leg] + it.endMeters / length * legLength,
        line.stretch(it.startMeters, it.endMeters + MapFocus.TRICKY_AFTER_METERS),
      )
    }
  }
  val knots = turningKnots.mapNotNull { index ->
    val at = drawnCourses.getOrNull(index - 1)?.lastOrNull() ?: return@mapNotNull null
    val after =
      pointAlong(
        (index..drawnCourses.lastIndex).asSequence().flatMap { drawnCourses[it] },
        MapFocus.TRICKY_AFTER_METERS,
      )
    RouteTricky(offsets[index], offsets[index], listOfNotNull(at, after))
  }
  return (stretches + knots).sortedBy { it.start }
}

/**
 * [spots] joined where one begins within [MapFocus.TRICKY_FOLLOW_ON_METERS] after the end of the
 * one before, so the map stays zoomed in between them, see "Zoom at a tricky spot".
 */
internal fun joinedTricky(spots: List<RouteTricky>): List<RouteTricky> {
  val joined = mutableListOf<RouteTricky>()
  for (spot in spots) {
    val last = joined.lastOrNull()
    if (last != null && spot.start - last.end <= MapFocus.TRICKY_FOLLOW_ON_METERS) {
      joined[joined.lastIndex] =
        RouteTricky(last.start, maxOf(last.end, spot.end), last.points + spot.points)
    } else joined += spot
  }
  return joined
}
