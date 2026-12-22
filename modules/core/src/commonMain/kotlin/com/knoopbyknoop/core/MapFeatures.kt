package com.knoopbyknoop.core

import kotlin.math.floor
import kotlin.math.roundToInt

/** What the planner shows next to the map, see `map-planning`. */
sealed interface RouteDescription {

  /** No waypoint yet: the next tap sets the start. */
  data object Empty : RouteDescription

  /**
   * Only the start is set: the next tap sets the end.
   *
   * @property start the start's number, empty for a route point
   * @property routePoint whether the waypoint is a route point, which has no number
   * @property endFirst whether it is an end chosen before any start, so the next tap sets the
   *   start, see `map-planning` "End before the start"
   * @property waypoint the waypoint itself, for its badge and place in the panel, see
   *   `map-planning` "Panel before a route"
   */
  data class StartOnly(
    val start: String,
    val routePoint: Boolean = false,
    val endFirst: Boolean = false,
    val waypoint: Knot,
  ) : RouteDescription

  /**
   * The route's [knots] in riding order with their roles, e.g. the distance `3.5 km`, the time it
   * takes at the assumed pace, e.g. `about 13 min`, and the [ferries] the route takes in the order
   * it reaches them, see `map-planning` "Show the route" and "Ferries on the route".
   */
  data class Complete(
    val knots: List<RouteKnot>,
    val distance: String,
    val ferries: List<RouteFerry> = listOf(),
    val duration: String = "",
  ) : RouteDescription {

    /** The positions of the stops in [knots], for `Navigation.start`. */
    val stopPositions: Set<Int>
      get() = knots.indices.filter { knots[it].role == KnotRole.STOP }.toSet()
  }

  /** The legs that cannot be ridden, e.g. `45 → 99`. */
  data class Unreachable(val legs: List<String>) : RouteDescription
}

/** How a knot takes part in a route, see `map-planning`. */
enum class KnotRole {
  START,
  STOP,
  END,

  /** On the route between two waypoints. */
  PASSED,

  /** Start and end of a round trip, which share one marker on the map. */
  ROUND_TRIP,
}

data class RouteKnot(val knot: Knot, val role: KnotRole)

/** Whether a ferry is open now, and the [text] that tells it, e.g. `Open until 19:00`. */
data class FerryStatus(val open: Boolean, val text: String)

/**
 * A ferry the route takes, between the knots at [fromPosition] and [fromPosition] + 1 of
 * [RouteDescription.Complete.knots], with the texts the planner shows for it.
 *
 * @property place where the ferry is on the route: the numbers of the knots on both sides in riding
 *   order, e.g. `76 → 02`
 */
data class RouteFerry(
  val ferry: Ferry,
  val fromPosition: Int,
  val place: String = "",
  val language: Language = Language.EN,
) {

  private val texts = language.texts

  /** The ferry's name, or just "Ferry". */
  val title: String = ferry.name ?: texts.ferry

  /** Whether OpenStreetMap has the ferry's operating times. */
  val timesKnown: Boolean = ferry.openingHours != null

  /**
   * The operating times as tagged, e.g. `Apr-Oct: Mo-Su 07:00-19:00`, or a note to check them,
   * which tells whether the ferry only runs in some seasons.
   */
  val times: String =
    ferry.openingHours
      ?: when (val seasonal = ferry.seasonal) {
        null,
        "no" -> texts.unknownTimes
        "yes" -> "${texts.seasonal} ${texts.unknownTimes}"
        else -> "${texts.seasonalIn(seasonal)} ${texts.unknownTimes}"
      }

  /** e.g. `Fee: 1.50 EUR`, `Free` or `Fee charged`, or `null` if OpenStreetMap does not know. */
  val fee: String? =
    ferry.charge?.let { texts.fee(it) }
      ?: when (ferry.fee) {
        "no" -> texts.free
        "yes" -> texts.feeCharged
        else -> null
      }

  private val openingHours = ferry.openingHours?.let(OpeningHours::parse)

  /**
   * Whether the ferry is open at [now], in the ferry's local time, and when that changes, e.g.
   * `Open until 19:00` or `Closed until tomorrow 07:00`; `null` when the operating times do not
   * tell, see `map-planning` "Ferry open now".
   */
  fun statusAt(now: LocalMoment): FerryStatus? {
    val status = openingHours?.statusAt(now) ?: return null
    return FerryStatus(status.open, statusText(status, now, language))
  }

  companion object {

    /**
     * [status] at [now] in words, e.g. `Open until 19:00`, `Closed until tomorrow 07:00` or `Closed
     * until 1 April 07:00`.
     */
    internal fun statusText(
      status: OpeningStatus,
      now: LocalMoment,
      language: Language = Language.EN,
    ): String {
      val texts = language.texts
      val next = status.next
      return if (status.open) {
        val closing = next?.let(::endOfDayBefore)
        when {
          next == null || closing == null -> texts.open
          now.minutesUntil(next) <= MINUTES_PER_DAY -> texts.openUntil(clock(closing))
          else -> texts.openUntil("${date(closing, language)} ${clock(closing)}")
        }
      } else {
        when {
          next == null -> texts.closed
          next.day == now.day -> texts.closedUntil(clock(next))
          next.day == now.day.plusDays(1) -> texts.closedUntilTomorrow(clock(next))
          else -> texts.closedUntil("${date(next, language)} ${clock(next)}")
        }
      }
    }

    val UNKNOWN_TIMES = EnglishTexts.unknownTimes

    /** A closing at midnight reads as the end of the day before, e.g. `24:00`. */
    internal fun endOfDayBefore(moment: LocalMoment) =
      if (moment.minute == 0) LocalMoment(moment.day.plusDays(-1), MINUTES_PER_DAY) else moment

    internal fun clock(moment: LocalMoment): String {
      val minute = moment.minute
      return "${(minute / 60).toString().padStart(2, '0')}:${(minute % 60).toString().padStart(2, '0')}"
    }

    internal fun date(moment: LocalMoment, language: Language = Language.EN): String =
      language.texts.date(moment.day.day, moment.day.month)
  }
}

/**
 * The map layers and texts of the planner. Layers are GeoJSON feature collections with coordinates
 * in `[longitude, latitude]` order, ready for the map SDKs' GeoJSON sources.
 */
object MapFeatures {

  /**
   * Points with the properties `id` and `ref` (the knot's number), one at every place a knot is
   * signposted, see `map-planning` "Knots signposted at several places".
   */
  fun knots(graph: NetworkGraph): String = buildString { knots(graph, this) }

  /**
   * [knots] written into [out], e.g. straight into a file, so that the layer never has to fit into
   * memory as a whole, see `map-planning` "Map layers built within little memory".
   */
  fun knots(graph: NetworkGraph, out: Appendable) =
    knotPositions(graph.knots.values.flatMap { knot -> knot.positions.map { knot to it } }, out)

  /** The points of [knots] at their positions, with the properties of [knots]. */
  internal fun knotPositions(knots: Collection<Pair<Knot, GeoPoint>>, out: Appendable) =
    writeFeatureCollection(out, knots) { (knot, position) ->
      point(position)
      properties {
        property("id", knot.id.toString())
        property("ref", quoted(knot.ref))
      }
    }

  /**
   * One line per connection along its course, split where it runs on a bridge, with the property
   * `bridge`, see `map-planning` "Route and bridges".
   */
  fun connections(geometry: NetworkGeometry): String = buildString { connections(geometry, this) }

  /**
   * [connections] written into [out], e.g. straight into a file, so that the layer never has to fit
   * into memory as a whole, see `map-planning` "Map layers built within little memory".
   */
  fun connections(geometry: NetworkGeometry, out: Appendable) =
    connectionPieces(geometry.courses.flatMap { pieces(it, geometry) }, out)

  /** The lines of [pieces] with the property `bridge`, as in [connections]. */
  internal fun connectionPieces(
    pieces: Collection<Pair<List<GeoPoint>, Boolean>>,
    out: Appendable,
  ) =
    writeFeatureCollection(out, pieces) { (line, bridge) ->
      lineString(line)
      properties { property("bridge", bridge.toString()) }
    }

  /**
   * All connections of [geometry] for the map zoomed out, below [MapSquares.DETAIL_ZOOM]:
   * simplified to within [OVERVIEW_TOLERANCE_METERS], which is less than a pixel there, and merged
   * into one line feature per [OVERVIEW_SQUARES_PER_DEGREE] square, without properties, see
   * `map-planning` "Memory use".
   */
  fun overview(geometry: NetworkGeometry): String = buildString { overview(geometry, this) }

  /** [overview] written into [out], e.g. straight into a file. */
  fun overview(geometry: NetworkGeometry, out: Appendable) {
    val cells =
      geometry.courses.groupBy { course ->
        val first = course.first()
        floor(first.latitude * OVERVIEW_SQUARES_PER_DEGREE).toInt() to
          floor(first.longitude * OVERVIEW_SQUARES_PER_DEGREE).toInt()
      }
    writeFeatureCollection(out, cells.values) { courses ->
      multiLineStringGeometry(courses.map { simplified(it, OVERVIEW_TOLERANCE_METERS) })
      properties {}
    }
  }

  /**
   * How far the lines of [overview] may stray from the courses: half a pixel just below zoom 10
   * (~95 m a pixel in the Netherlands). 15 m kept ~140 MB in MapLibre for hiking (2026-12-21).
   */
  internal const val OVERVIEW_TOLERANCE_METERS = 50.0

  /** The size of the squares [overview] merges the lines in: a quarter degree. */
  internal const val OVERVIEW_SQUARES_PER_DEGREE = 4

  /**
   * [line] in pieces that each run entirely on a bridge or entirely off one, according to
   * [geometry]; the whole line off a bridge without bridge stretches.
   */
  internal fun pieces(
    line: List<GeoPoint>,
    geometry: NetworkGeometry?,
  ): List<Pair<List<GeoPoint>, Boolean>> {
    if (geometry == null || !geometry.hasBridges || line.size < 2) return listOf(line to false)
    val pieces = mutableListOf<Pair<List<GeoPoint>, Boolean>>()
    var start = 0
    var onBridge = geometry.isOnBridge(line[0], line[1])
    for (index in 1 until line.lastIndex) {
      val next = geometry.isOnBridge(line[index], line[index + 1])
      if (next != onBridge) {
        pieces += line.subList(start, index + 1) to onBridge
        start = index
        onBridge = next
      }
    }
    pieces += line.subList(start, line.size) to onBridge
    return pieces
  }

  /**
   * One line per leg of the route along its course, with the property `reachable`. Unreachable legs
   * are straight lines between their waypoints.
   */
  fun route(session: PlanningSession, geometry: NetworkGeometry): String {
    val legs = session.route?.legs.orEmpty()
    // With the route points' courses, see `route-planning` "Route from waypoints".
    val courses = legCourses(legs.map { it.path }, geometry.withRoutePoints(session.routeGraph))
    val pieces =
      legs.withIndex().flatMap { (index, leg) ->
        val line = courses[index]
        if (line == null) listOf(Triple(listOf(leg.from, leg.to).map(::pointOf), false, leg))
        else pieces(line, geometry).map { (piece, bridge) -> Triple(piece, bridge, leg) }
      }
    return featureCollection(pieces) { (line, bridge, leg) ->
      lineString(line)
      properties {
        property("reachable", leg.isReachable.toString())
        property("bridge", bridge.toString())
      }
    }
  }

  /**
   * The route's courses as one GeoJSON geometry, for the map to tell which places are close to the
   * route, see `map-planning` "Places useful on a ride"; `null` without a route. Each leg's course
   * is simplified to within [CLOSE_LINE_TOLERANCE_METERS], which keeps it small for the map on long
   * routes; an unreachable leg is the straight line between its waypoints.
   */
  fun closeLine(session: PlanningSession, geometry: NetworkGeometry): String? =
    closeLine(session.route?.legs.orEmpty(), session.routeGraph, geometry)

  /** The line of [closeLine] for [legs] on [routeGraph]. */
  internal fun closeLine(
    legs: List<com.knoopbyknoop.core.Leg>,
    routeGraph: NetworkGraph,
    geometry: NetworkGeometry,
  ): String? {
    if (legs.isEmpty()) return null
    val courses = legCourses(legs.map { it.path }, geometry.withRoutePoints(routeGraph))
    // A leg without length has no line, and MapLibre cannot read a line of one point, see
    // `map-planning` "No waypoint twice in a row".
    val lines =
      legs
        .mapIndexed { index, leg ->
          simplified(courses[index] ?: listOf(pointOf(leg.from), pointOf(leg.to)))
        }
        .filter { line -> line.distinct().size >= 2 }
    if (lines.isEmpty()) return null
    return buildString { FeatureWriter(this).multiLineString(lines) }
  }

  /** How far the simplified line of [closeLine] may stray from the course. */
  internal const val CLOSE_LINE_TOLERANCE_METERS = 20.0

  /**
   * [line] with the points left out that lie within [toleranceMeters] of the line between the
   * points kept (Douglas-Peucker).
   */
  internal fun simplified(
    line: List<GeoPoint>,
    toleranceMeters: Double = CLOSE_LINE_TOLERANCE_METERS,
  ): List<GeoPoint> {
    if (line.size < 3) return line
    val keep = BooleanArray(line.size)
    keep[0] = true
    keep[line.lastIndex] = true
    val spans = ArrayDeque<Pair<Int, Int>>()
    spans.addLast(0 to line.lastIndex)
    while (spans.isNotEmpty()) {
      val (first, last) = spans.removeLast()
      var farthest = -1
      var farthestMeters = toleranceMeters
      for (index in first + 1 until last) {
        val point = line[index]
        val meters = distanceToLine(point.latitude, point.longitude, line[first], line[last])
        if (meters > farthestMeters) {
          farthest = index
          farthestMeters = meters
        }
      }
      if (farthest >= 0) {
        keep[farthest] = true
        spans.addLast(first to farthest)
        spans.addLast(farthest to last)
      }
    }
    return line.filterIndexed { index, _ -> keep[index] }
  }

  /**
   * The line of each path along [geometry], chosen over the paths that follow each other, so a stop
   * at a knot is drawn like a knot passed; `null` for a missing path.
   */
  private fun legCourses(paths: List<Path?>, geometry: NetworkGeometry): List<List<GeoPoint>?> {
    val lines = arrayOfNulls<List<GeoPoint>>(paths.size)
    var index = 0
    while (index < paths.size) {
      if (paths[index] == null) {
        index++
        continue
      }
      val first = index
      while (index < paths.size && paths[index] != null) index++
      val run = paths.subList(first, index).filterNotNull()
      val knots = run.flatMapIndexed { position, path ->
        if (position == 0) path.knots else path.knots.drop(1)
      }
      val courses = geometry.courses(knots).iterator()
      run.forEachIndexed { position, path ->
        val line =
          (1 until path.knots.size).fold(listOf<GeoPoint>()) { line, _ ->
            val leg = courses.next()
            if (line.isEmpty()) leg else line + leg.drop(1)
          }
        lines[first + position] = line.ifEmpty { listOf(pointOf(path.start)) }
      }
    }
    return lines.toList()
  }

  /**
   * The ways of the route points away from the network, from each point to the course, with the
   * property `straight`: a straight line is drawn differently from a way along paths, see
   * `map-planning` "The line on the map".
   */
  fun routePointWays(session: PlanningSession): String =
    featureCollection(
      session.routePoints.mapNotNull { it.routePoint?.takeIf { point -> point.way.size >= 2 } }
    ) { routePoint ->
      lineString(routePoint.way)
      properties { property("straight", routePoint.straight.toString()) }
    }

  /**
   * The line of [course], the leg ahead while navigating, or none, split where it runs on a bridge
   * of [geometry], with the property `bridge`.
   */
  fun legAhead(course: List<GeoPoint>?, geometry: NetworkGeometry? = null): String =
    featureCollection(course?.let { pieces(it, geometry) }.orEmpty()) { (line, bridge) ->
      lineString(line)
      properties { property("bridge", bridge.toString()) }
    }

  /**
   * Points for [arrows], the arrows on the leg ahead, with the properties `rotate` (the icon's
   * rotation, as the arrow image points east) and `level` (see [LegArrows.OPACITY]).
   */
  fun legArrows(arrows: List<LegArrow>): String =
    featureCollection(arrows) { arrow ->
      point(arrow.point)
      properties {
        property("rotate", (((arrow.bearing - 90) % 360 + 360) % 360).toString())
        property("level", arrow.level.toString())
      }
    }

  /**
   * The lines of [ridden], the route ridden so far while navigating, drawn muted under the ridden
   * track, see `knot-navigation` "Ridden part of the route muted"; none for an empty list. Split
   * where they run on a bridge of [geometry], with the property `bridge`, as [legAhead].
   */
  fun riddenRoute(ridden: List<List<GeoPoint>>, geometry: NetworkGeometry? = null): String =
    featureCollection(ridden.filter { it.size >= 2 }.flatMap { pieces(it, geometry) }) {
      (line, bridge) ->
      lineString(line)
      properties { property("bridge", bridge.toString()) }
    }

  /**
   * Points with the properties `position`, `role` (`start`, `stop` or `end`) and `point`, whether
   * it is a route point.
   */
  fun waypoints(session: PlanningSession): String =
    featureCollection(
      session.waypoints.withIndex().filterNot { session.isTemporaryStop(it.index) }
    ) { (index, knot) ->
      point(knot)
      properties {
        property("position", index.toString())
        property("role", quoted(session.roleOf(index).name.lowercase()))
        property("point", knot.isRoutePoint.toString())
      }
    }

  /**
   * The knots of the complete route in riding order with their roles. Waypoints keep their role,
   * also where the route passes them again. Without a complete route, only the waypoints.
   */
  fun routeKnots(session: PlanningSession): List<RouteKnot> {
    val ridden = ridden(session)
    val waypointRoles =
      ridden
        .filter { it.role != KnotRole.PASSED }
        .groupBy { it.knot.id }
        .mapValues { (_, knots) ->
          // The start and end of a round trip, passed between them, shows as the round trip.
          val roles = knots.map { it.role }.toSet()
          if (KnotRole.START in roles && KnotRole.END in roles) KnotRole.ROUND_TRIP
          else knots.first().role
        }
    return ridden.map {
      if (it.role == KnotRole.PASSED)
        waypointRoles[it.knot.id]?.let { role -> RouteKnot(it.knot, role) } ?: it
      else it
    }
  }

  /** The knots of the complete route as ridden: waypoints in their role, all others passed. */
  internal fun ridden(session: PlanningSession): List<RouteKnot> {
    val legs = session.route?.legs ?: return waypointKnots(session)
    if (legs.any { !it.isReachable }) return waypointKnots(session)
    val lastLeg = legs.lastIndex
    return legs.flatMapIndexed { index, leg ->
      val knots = leg.path!!.knots
      val passed = knots.drop(1).dropLast(1).map { RouteKnot(it, KnotRole.PASSED) }
      val role =
        when {
          index == 0 -> KnotRole.START
          // Knots added to ride around a closed ferry are ordinary knots of the route.
          session.isTemporaryStop(index) -> KnotRole.PASSED
          else -> KnotRole.STOP
        }
      val start = RouteKnot(knots.first(), role)
      val end = if (index == lastLeg) listOf(RouteKnot(knots.last(), KnotRole.END)) else listOf()
      listOf(start) + passed + end
    }
  }

  /**
   * The planner's route list, see `web-planner` "Route summary in the planner": the waypoints in
   * riding order with their distance from the start, and between two of them the leg with its
   * length and the knots it passes, each with its own distance from the start. Knots added to ride
   * around a closed ferry count as passed. Without a complete route, the waypoints only, without
   * distances.
   */
  fun routeList(session: PlanningSession): List<RouteListItem> {
    val legs = session.route?.legs
    val roles = waypointKnots(session)
    if (legs == null || legs.any { !it.isReachable }) {
      return roles.mapIndexed { index, routeKnot ->
        RouteListItem.Waypoint(routeKnot.knot, routeKnot.role, index, metersFromStart = null)
      }
    }
    val items =
      mutableListOf<RouteListItem>(RouteListItem.Waypoint(roles[0].knot, roles[0].role, 0, 0))
    var legStart = 0
    var legFrom = roles[0].knot
    var meters = 0
    val passed = mutableListOf<RouteListItem.Passed>()
    legs.forEachIndexed { index, leg ->
      val path = leg.path!!
      var along = meters
      path.knots.zipWithNext().forEachIndexed { step, (from, to) ->
        along += session.routeGraph.connectionBetween(from.id, to.id)?.lengthMeters ?: 0
        if (step < path.knots.lastIndex - 1) {
          passed += RouteListItem.Passed(to, minOf(along, meters + path.lengthMeters))
        }
      }
      meters += path.lengthMeters
      val position = index + 1
      if (session.isTemporaryStop(position)) {
        passed += RouteListItem.Passed(leg.to, meters)
      } else {
        items +=
          RouteListItem.Leg(legFrom, roles[position].knot, meters - legStart, passed.toList())
        legFrom = roles[position].knot
        items +=
          RouteListItem.Waypoint(roles[position].knot, roles[position].role, position, meters)
        passed.clear()
        legStart = meters
      }
    }
    return items
  }

  /** The waypoints with their roles, for the waypoint list. */
  fun waypointKnots(session: PlanningSession): List<RouteKnot> =
    session.waypoints.mapIndexed { index, knot ->
      val role =
        when (session.roleOf(index)) {
          WaypointRole.START -> KnotRole.START
          WaypointRole.STOP -> KnotRole.STOP
          WaypointRole.END -> KnotRole.END
        }
      RouteKnot(knot, role)
    }

  /**
   * The route's knots as markers on the map: like [routeKnots], but the start and end of a round
   * trip share one marker with the role [KnotRole.ROUND_TRIP], since they are at the same place.
   */
  fun routeKnotMarkers(session: PlanningSession): List<RouteKnot> {
    // A waypoint the route also passes shows as a waypoint only, see "Route knots stand out": the
    // map would otherwise keep whichever marker comes first, e.g. a passed one before the stop.
    val ridden = ridden(session)
    val waypointIds = ridden.filter { it.role != KnotRole.PASSED }.map { it.knot.id }.toSet()
    val knots = ridden.filterNot { it.role == KnotRole.PASSED && it.knot.id in waypointIds }
    val start = knots.firstOrNull()
    val end = knots.lastOrNull()
    if (knots.size < 2 || start?.role != KnotRole.START || end?.role != KnotRole.END) return knots
    if (start.knot != end.knot) return knots
    return listOf(RouteKnot(start.knot, KnotRole.ROUND_TRIP)) + knots.subList(1, knots.lastIndex)
  }

  /**
   * Points of the route's markers with the properties `ref`, `role` (lowercase) and `plate` (the
   * [KnotPlate.key] of the knot's sign region), one at every place a knot is signposted, see
   * `map-planning` "Knots signposted at several places" and "Route knots stand out".
   */
  fun routeKnotsLayer(session: PlanningSession): String =
    featureCollection(
      routeKnotMarkers(session).flatMap { routeKnot ->
        routeKnot.knot.positions.map { routeKnot to it }
      }
    ) { (routeKnot, position) ->
      point(position)
      properties {
        property("ref", quoted(routeKnot.knot.ref))
        property("role", quoted(routeKnot.role.name.lowercase()))
        property("plate", quoted(KnotPlate.of(routeKnot.knot.signRegion).key))
        property("point", routeKnot.knot.isRoutePoint.toString())
        // See `map-planning` "Route points from a place".
        property("place", quoted(routeKnot.knot.routePoint?.placeKind ?: ""))
      }
    }

  fun describe(session: PlanningSession, language: Language = Language.EN): RouteDescription {
    val route =
      session.route
        ?: return session.waypoints.firstOrNull()?.let {
          RouteDescription.StartOnly(it.ref, it.isRoutePoint, session.endFirst, it)
        } ?: RouteDescription.Empty
    return when (val summary = route.summary) {
      is RouteSummary.Complete -> {
        val knots = routeKnots(session)
        RouteDescription.Complete(
          knots = knots,
          distance = formatDistance(summary.lengthMeters, language),
          duration =
            language.texts.about(
              RouteProgress.formatDuration(
                summary.lengthMeters / RouteProgress.assumedMetersPerSecond(session.graph.network)
              )
            ),
          ferries =
            knots.zipWithNext().mapIndexedNotNull { position, (from, to) ->
              session.graph.ferryBetween(from.knot, to.knot)?.let {
                RouteFerry(it, position, "${from.knot.ref} → ${to.knot.ref}", language)
              }
            },
        )
      }
      is RouteSummary.Incomplete ->
        RouteDescription.Unreachable(
          summary.unreachableLegs.map { leg ->
            val index = route.legs.indexOf(leg)
            val texts = language.texts
            "${texts.name(Spot.at(route.waypoints, index))} → " +
              texts.name(Spot.at(route.waypoints, index + 1))
          }
        )
    }
  }

  /**
   * e.g. `800 m` below one kilometer, `3.5 km` below ten, `200 km` above, see `knot-navigation`
   * "Rounded times and distances".
   */
  fun formatDistance(meters: Int, language: Language = Language.EN): String {
    if (meters < 1000) return "$meters m"
    return "${kilometers(meters, language.texts.decimalSeparator)} km"
  }

  /** The number of kilometers as written, e.g. `1.7`, or `12` from 10 km on. */
  internal fun kilometers(meters: Int, separator: Char): String {
    val tenthsOfKilometers = (meters / 100.0).roundToInt()
    if (tenthsOfKilometers >= 100) return "${(meters / 1000.0).roundToInt()}"
    return "${tenthsOfKilometers / 10}$separator${tenthsOfKilometers % 10}"
  }

  private fun pointOf(knot: Knot) = GeoPoint(knot.latitude, knot.longitude)

  // GeoJSON is written as text directly: networks have hundreds of thousands of points, and an
  // object tree for them takes seconds to build on a phone.

  private fun <T> featureCollection(
    items: Collection<T>,
    feature: FeatureWriter.(T) -> Unit,
  ): String =
    StringBuilder(items.size * 64).also { writeFeatureCollection(it, items, feature) }.toString()

  private fun <T> writeFeatureCollection(
    out: Appendable,
    items: Collection<T>,
    feature: FeatureWriter.(T) -> Unit,
  ) {
    val writer = FeatureWriter(out)
    out.append("""{"type":"FeatureCollection","features":[""")
    items.forEachIndexed { index, item ->
      if (index > 0) out.append(',')
      out.append("""{"type":"Feature",""")
      writer.feature(item)
      out.append('}')
    }
    out.append("]}")
  }

  private class FeatureWriter(val text: Appendable) {

    private var hasProperty = false

    fun point(knot: Knot) = point(GeoPoint(knot.latitude, knot.longitude))

    fun point(position: GeoPoint) {
      text.append(""""geometry":{"type":"Point","coordinates":""")
      coordinates(position.longitude, position.latitude)
      text.append("},")
    }

    fun lineString(course: List<GeoPoint>) {
      text.append(""""geometry":{"type":"LineString","coordinates":[""")
      course.forEachIndexed { index, point ->
        if (index > 0) text.append(',')
        coordinates(point.longitude, point.latitude)
      }
      text.append("]},")
    }

    /** A GeoJSON MultiLineString geometry of [lines], on its own, not as a feature's. */
    fun multiLineString(lines: List<List<GeoPoint>>) {
      text.append("""{"type":"MultiLineString","coordinates":[""")
      lines.forEachIndexed { lineIndex, line ->
        if (lineIndex > 0) text.append(',')
        text.append('[')
        line.forEachIndexed { index, point ->
          if (index > 0) text.append(',')
          coordinates(point.longitude, point.latitude)
        }
        text.append(']')
      }
      text.append("]}")
    }

    /** A feature's MultiLineString geometry of [lines]. */
    fun multiLineStringGeometry(lines: List<List<GeoPoint>>) {
      text.append(""""geometry":""")
      multiLineString(lines)
      text.append(',')
    }

    fun properties(block: FeatureWriter.() -> Unit) {
      text.append(""""properties":{""")
      hasProperty = false
      block()
      text.append('}')
    }

    /** Writes a property whose [value] is already JSON, e.g. a number or a quoted string. */
    fun property(name: String, value: String) {
      if (hasProperty) text.append(',')
      text.append('"').append(name).append("\":").append(value)
      hasProperty = true
    }

    private fun coordinates(longitude: Double, latitude: Double) {
      text.append('[')
      appendDegrees(longitude)
      text.append(',')
      appendDegrees(latitude)
      text.append(']')
    }

    /** Degrees with six decimals (about 0.1 m), the precision of the data. */
    private fun appendDegrees(degrees: Double) {
      val microdegrees = toMicrodegrees(degrees)
      if (microdegrees < 0) text.append('-')
      val absolute = if (microdegrees < 0) -microdegrees else microdegrees
      text.append((absolute / 1_000_000).toString()).append('.')
      val fraction = (absolute % 1_000_000).toString()
      repeat(6 - fraction.length) { text.append('0') }
      text.append(fraction)
    }
  }

  private fun quoted(value: String): String = buildString {
    append('"')
    value.forEach { character ->
      when {
        character == '"' || character == '\\' -> append('\\').append(character)
        character < ' ' -> append("\\u").append(character.code.toString(16).padStart(4, '0'))
        else -> append(character)
      }
    }
    append('"')
  }
}

/** One line of the planner's route list, see [MapFeatures.routeList]. */
sealed interface RouteListItem {

  /**
   * A waypoint at [position] among the session's waypoints, [metersFromStart] along the route, or
   * `null` while the route is incomplete.
   */
  data class Waypoint(
    val knot: Knot,
    val role: KnotRole,
    val position: Int,
    val metersFromStart: Int?,
  ) : RouteListItem

  /**
   * The way between the waypoints at [from] and [to], [meters] long, passing [passed] in riding
   * order.
   */
  data class Leg(val from: Knot, val to: Knot, val meters: Int, val passed: List<Passed>) :
    RouteListItem

  /** A knot passed on a leg, [metersFromStart] along the route. */
  data class Passed(val knot: Knot, val metersFromStart: Int)
}
