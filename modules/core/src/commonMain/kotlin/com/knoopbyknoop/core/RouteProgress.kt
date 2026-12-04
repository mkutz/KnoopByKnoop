package com.knoopbyknoop.core

import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** What a mark on the progress strip stands for, see `knot-navigation` "Progress strip". */
enum class ProgressMarkKind {
  START,
  STOP,
  END,
  FERRY,

  /** A knot the route only passes, drawn as a small mark. */
  KNOT,

  /** A border the route crosses, only in the coming knots, see `knot-navigation` "Coming knots". */
  BORDER,
}

/**
 * A mark on the progress strip.
 *
 * @property label the knot's number, or `⛴` for a ferry
 * @property fraction where along the route, from 0 at the start to 1 at the end
 * @property distance for a stop, ferry or the end still ahead, the distance to it along the route,
 *   e.g. `5.2 km`, see `knot-navigation` "Distances and arrivals on the strip"
 * @property arrival when the rider gets there, e.g. `18:40`, where the local time is known
 * @property position for a ferry, the route position of the knot before it, as
 *   [RouteFerry.fromPosition]
 * @property state for a ferry ahead, whether it runs when the rider gets there, see
 *   `knot-navigation` "Ferries on the strip"
 */
data class ProgressMark(
  val kind: ProgressMarkKind,
  val label: String,
  val fraction: Double,
  val distance: String? = null,
  val arrival: String? = null,
  val position: Int? = null,
  val state: FerryArrivalState? = null,
  /** Whether this is a route point, drawn with a flag in place of its empty [label]. */
  val routePoint: Boolean = false,
  /**
   * For a route point made from a place, its kind, drawn with the place's icon in place of the
   * flag, see `map-planning` "Route points from a place".
   */
  val place: String? = null,
  /** The plate of a knot's sign region, see `map-planning` "Route knots stand out". */
  val plate: KnotPlate = KnotPlate.NONE,
  /** A knot's position on the route. */
  val knotIndex: Int? = null,
  /**
   * Whether the knot is in the header, the next knot or the number to follow there, so the strip
   * shows its badge too, see `knot-navigation` "Progress strip".
   */
  val inHeader: Boolean = false,
) {
  /**
   * How important the mark is where its badge or its distance would overlap another's, lower first:
   * the end, then the knots of the header, see `knot-navigation` "Progress strip", then ferries
   * with a warning, stops, the start and other ferries.
   */
  val rank: Int
    get() =
      when {
        kind == ProgressMarkKind.END -> 0
        inHeader -> 1
        kind == ProgressMarkKind.FERRY && state == FerryArrivalState.WARNING -> 2
        kind == ProgressMarkKind.STOP -> 3
        kind == ProgressMarkKind.START -> 4
        kind == ProgressMarkKind.FERRY -> 5
        else -> Int.MAX_VALUE
      }
}

/**
 * The route drawn to scale with the rider on it, see `knot-navigation` "Progress strip".
 *
 * @property rider where the rider is along the route, from 0 to 1; ridden up to there
 * @property description what screen readers say, e.g. `4.0 of 12.4 km ridden, next knot 12`
 */
data class ProgressStrip(
  val marks: List<ProgressMark>,
  val rider: Double,
  val offRoute: Boolean,
  val description: String,
)

/**
 * A knot or ferry still ahead on the route, see `knot-navigation` "Coming knots".
 *
 * @property knot the knot, to show it on the map; `null` for a ferry
 * @property label the knot's number, or `⛴` for a ferry
 * @property distance the distance to it along the route, e.g. `5.2 km`, as on the strip
 * @property arrival when the rider gets there, e.g. `18:40`, where the local time is known
 * @property position for a ferry, the route position of the knot before it, as
 *   [RouteFerry.fromPosition]
 * @property state for a ferry, whether it runs when the rider gets there
 * @property description what screen readers say, e.g. `Knot 30, stop, 5.2 km, 18:40`
 * @property placeName for a knot, the place it lies in, e.g. `Liège (Lüttich)`, see `network-data`
 *   "Place of each knot"
 * @property border for a border, what lies beyond, e.g. `Belgium, Limburg`
 */
data class ComingKnot(
  val kind: ProgressMarkKind,
  val knot: Knot?,
  val label: String,
  val distance: String,
  val arrival: String?,
  val position: Int? = null,
  val state: FerryArrivalState? = null,
  val description: String,
  val placeName: String? = null,
  val border: String? = null,
)

/**
 * What the panel shows about the rider's progress while navigating.
 *
 * @property nextKnotDistance the distance to the next knot, along the route or straight while off
 *   route, e.g. `800 m`, see `knot-navigation` "Number to follow"
 * @property coming the knots and ferries ahead in riding order, from the next knot to the end
 * @property nextKnotTime the time to the next knot at the rider's pace, e.g. `6 min`, see
 *   `knot-navigation` "Number to follow"
 */
data class ProgressView(
  val strip: ProgressStrip,
  val nextKnotDistance: String,
  val coming: List<ComingKnot> = listOf(),
  val nextKnotTime: String = "",
)

/**
 * A navigated route measured along its connections: where each knot is, which knots are stops, and
 * where on the route a position is, see `knot-navigation` "Progress strip" and "Distances and times
 * ahead". Immutable.
 *
 * @property offsets the route distance of each knot from the first, along the connections
 * @property stops the positions of the stops in [knots], without the start and the end
 * @property headedFor per position in [knots], the signpost the route's line uses there, see
 *   `knot-navigation` "Straight ways to a knot with several signposts"
 */
internal class RouteProgress
private constructor(
  val knots: List<Knot>,
  val offsets: List<Double>,
  private val courses: List<List<GeoPoint>>?,
  val stops: Set<Int>,
  private val ferryPositions: List<Int>,
  val assumedMetersPerSecond: Double,
  val headedFor: List<GeoPoint>,
  /** The borders crossed, each with its place on the route, in riding order. */
  private val crossings: List<Pair<Double, Crossing>> = listOf(),
) {

  val length: Double
    get() = offsets.last()

  /** The length of the leg from the knot at [position] to the next one. */
  fun legLength(position: Int): Double = offsets[position + 1] - offsets[position]

  /**
   * Where [fix] is along the route, before the knot at [nextIndex]: on the leg's course where it is
   * installed, otherwise from the straight distance to the next knot.
   */
  fun placeOf(fix: Fix, nextIndex: Int): Double {
    if (nextIndex == 0) return 0.0
    val leg = nextIndex - 1
    val course = courses?.getOrNull(leg)
    if (course != null && course.size >= 2) {
      val fraction = Polyline(course).nearest(GeoPoint(fix.latitude, fix.longitude)).fraction
      return offsets[leg] + fraction * legLength(leg)
    }
    return offsets[nextIndex] - min(straightTo(fix, nextIndex), legLength(leg))
  }

  /**
   * A point where the rider is led back to the leg's course, [along] meters along it; [ahead] when
   * it is not the nearest point but one that saves way.
   */
  data class Rejoin(
    val point: GeoPoint,
    val leg: Int,
    val along: Double,
    val ahead: Boolean = false,
  )

  /**
   * Where to lead the rider at [fix] back to the course of the leg to the knot at [nextIndex],
   * after [place]: the point where the way back plus the course left to the knot is shortest, see
   * `knot-navigation` "Way to the route on the map". The nearest point is the target unless another
   * saves [REJOIN_MARGIN_METERS]; once [kept] leads ahead, it keeps doing so until that saves less
   * than [REJOIN_KEEP_METERS], so the line doesn't flip between the two. `null` without a course or
   * before the first knot.
   */
  fun rejoinAhead(fix: Fix, nextIndex: Int, place: Double, kept: Rejoin?): Rejoin? {
    if (nextIndex == 0) return null
    val leg = nextIndex - 1
    val course = courses?.getOrNull(leg)?.takeIf { it.size >= 2 } ?: return null
    val line = Polyline(course)
    val total = line.length
    val fromFraction =
      if (legLength(leg) > 0) ((place - offsets[leg]) / legLength(leg)).coerceIn(0.0, 1.0) else 0.0
    val fromAlong = fromFraction * total
    val flat = FlatProjection(GeoPoint(fix.latitude, fix.longitude))
    fun distance(point: GeoPoint) = hypot(flat.x(point), flat.y(point))
    fun cost(along: Double, point: GeoPoint) =
      REJOIN_DETOUR_FACTOR * distance(point) + (total - along)
    // Candidates every few meters along the course after the last place on the route.
    val candidates =
      generateSequence(fromAlong) { it + REJOIN_STEP_METERS }
        .takeWhile { it < total }
        .plus(total)
        .map { Rejoin(line.pointAt(it), leg, it) }
        .toList()
    val nearest = candidates.minBy { distance(it.point) }
    val cheapest = candidates.minBy { cost(it.along, it.point) }
    val saving = cost(nearest.along, nearest.point) - cost(cheapest.along, cheapest.point)
    val leadingAhead = kept != null && kept.ahead && kept.leg == leg
    val threshold = if (leadingAhead) REJOIN_KEEP_METERS else REJOIN_MARGIN_METERS
    return if (saving >= threshold) cheapest.copy(ahead = true) else nearest
  }

  /**
   * The course of the leg to the knot at [nextIndex] from [place] on, for a way back to end on, see
   * `knot-navigation` "Guided way back to the route": up to [STRETCH_BEYOND_METERS] beyond
   * [rejoin], headed for that. `null` without a course or before the first knot.
   */
  fun stretchAhead(nextIndex: Int, place: Double, rejoin: Rejoin): CourseStretch? {
    if (nextIndex == 0) return null
    val leg = nextIndex - 1
    if (rejoin.leg != leg) return null
    val course = courses?.getOrNull(leg)?.takeIf { it.size >= 2 } ?: return null
    val line = Polyline(course)
    val total = line.length
    val fromFraction =
      if (legLength(leg) > 0) ((place - offsets[leg]) / legLength(leg)).coerceIn(0.0, 1.0) else 0.0
    val fromAlong = fromFraction * total
    val toAlong = min(total, max(rejoin.along, fromAlong) + STRETCH_BEYOND_METERS)
    if (toAlong - fromAlong < 1.0) return null
    val points =
      generateSequence(fromAlong) { it + REJOIN_STEP_METERS }
        .takeWhile { it < toAlong }
        .plus(toAlong)
        .map { line.pointAt(it) }
        .toList()
    return CourseStretch(points, total - toAlong, rejoin.point)
  }

  /** The straight distance from [fix] to the signpost used at the knot at [index]. */
  fun straightTo(fix: Fix, index: Int): Double {
    val signpost = headedFor[index]
    return distanceMeters(fix.latitude, fix.longitude, signpost.latitude, signpost.longitude)
  }

  /**
   * The panel's progress with the rider at [place] along the route, before the knot at [nextIndex];
   * off route or before the first knot, the distances count from the next knot plus
   * [straightDistance].
   *
   * @param straightDistance the straight distance to the next knot, off route or before the first
   *   knot, else `null`
   * @param offRoute whether the rider is off route, see `knot-navigation` "Off route on the strip
   *   ahead"
   * @param now the instant of the position, in epoch milliseconds
   * @param localTime the networks' local time, for the arrivals; without it, there are none
   * @param ferryState whether the ferry after the knot at a route position runs at the arrival
   */
  fun view(
    place: Double,
    nextIndex: Int,
    straightDistance: Double?,
    offRoute: Boolean,
    metersPerSecond: Double,
    now: Long,
    localTime: ((Long) -> LocalMoment)?,
    ferryState: (Int) -> FerryArrivalState? = { null },
    language: Language = Language.EN,
  ): ProgressView {
    val texts = language.texts
    fun distanceTo(offset: Double) =
      max(
        0.0,
        if (straightDistance != null) offset - offsets[nextIndex] + straightDistance
        else offset - place,
      )
    val ahead = setOf(ProgressMarkKind.STOP, ProgressMarkKind.FERRY, ProgressMarkKind.END)
    val headerKnots = setOf(nextIndex, nextIndex + 1)
    val marks =
      marks()
        .map { it.copy(inHeader = it.knotIndex in headerKnots) }
        .map { mark ->
          val offset = mark.fraction * length
          // Half a meter of slack, as the offset comes back from the fraction.
          if (mark.kind !in ahead || offset <= aheadFrom(place, nextIndex, straightDistance) + 0.5)
            mark
          else {
            val meters = distanceTo(offset)
            mark.copy(
              distance = MapFeatures.formatDistance(meters.roundToInt(), language),
              arrival = localTime?.let { arrivalText(now, meters / metersPerSecond, it) },
              state = mark.position?.let(ferryState),
            )
          }
        }
    fun arrival(meters: Double) = localTime?.let { arrivalText(now, meters / metersPerSecond, it) }
    // The knots from the next one, and the ferries ahead between them, see `knot-navigation`
    // "Coming knots".
    val from = aheadFrom(place, nextIndex, straightDistance)
    val comingKnots =
      (nextIndex..knots.lastIndex).map { index ->
        val kind =
          when (index) {
            0 -> ProgressMarkKind.START
            knots.lastIndex -> ProgressMarkKind.END
            in stops -> ProgressMarkKind.STOP
            else -> ProgressMarkKind.KNOT
          }
        offsets[index] to
          coming(kind, knots[index], distanceTo(offsets[index]), ::arrival, language)
      }
    val comingFerries = ferryPositions.mapNotNull { position ->
      val offset = (offsets[position] + offsets[position + 1]) / 2
      if (offset <= from + 0.5) null
      else
        offset to
          comingFerry(position, distanceTo(offset), ::arrival, ferryState(position), language)
    }
    val comingBorders = crossings.mapNotNull { (offset, crossing) ->
      if (offset <= from + 0.5) null
      else {
        val meters = distanceTo(offset)
        val line = crossing.line(language)
        offset to
          ComingKnot(
            ProgressMarkKind.BORDER,
            null,
            "",
            MapFeatures.formatDistance(meters.roundToInt(), language),
            arrival(meters),
            description = language.texts.border(line),
            border = line,
          )
      }
    }
    val coming =
      (comingKnots + comingFerries + comingBorders).sortedBy { it.first }.map { it.second }
    val toNext = straightDistance ?: max(0.0, offsets[nextIndex] - place)
    val rider = if (length > 0) (place / length).coerceIn(0.0, 1.0) else 0.0
    return ProgressView(
      ProgressStrip(
        marks,
        rider,
        offRoute,
        texts.ridden(ridden(place, texts), Spot.at(knots, nextIndex)),
      ),
      MapFeatures.formatDistance(toNext.roundToInt(), language),
      coming,
      formatDuration(toNext / metersPerSecond),
    )
  }

  private fun coming(
    kind: ProgressMarkKind,
    knot: Knot,
    meters: Double,
    arrival: (Double) -> String?,
    language: Language,
  ): ComingKnot {
    val texts = language.texts
    val distance = MapFeatures.formatDistance(meters.roundToInt(), language)
    val at = arrival(meters)
    val role =
      when (kind) {
        ProgressMarkKind.START -> texts.start
        ProgressMarkKind.STOP -> texts.stop
        ProgressMarkKind.END -> texts.end
        else -> null
      }
    // A route point is named by its role alone, see `knot-navigation` "On the strip".
    val name = texts.knot(Spot(knot.ref, roleOf(kind).takeIf { knot.isRoutePoint }))
    val placeName = knot.place?.nameIn(language)
    return ComingKnot(
      kind,
      knot,
      knot.ref,
      distance,
      at,
      description =
        listOfNotNull(name, placeName, role.takeUnless { knot.isRoutePoint }, distance, at)
          .joinToString(", "),
      placeName = placeName,
    )
  }

  private fun comingFerry(
    position: Int,
    meters: Double,
    arrival: (Double) -> String?,
    state: FerryArrivalState?,
    language: Language,
  ): ComingKnot {
    val distance = MapFeatures.formatDistance(meters.roundToInt(), language)
    val at = arrival(meters)
    val texts = language.texts
    val legs =
      "${texts.name(Spot.at(knots, position))} → ${texts.name(Spot.at(knots, position + 1))}"
    return ComingKnot(
      ProgressMarkKind.FERRY,
      null,
      "⛴",
      distance,
      at,
      position,
      state,
      listOfNotNull(language.texts.ferryBetween(legs), distance, at).joinToString(", "),
    )
  }

  /**
   * Where the marks ahead begin: the rider's place, or with a [straightDistance] the knot before
   * the next one, so the next knot and what follows still count as ahead.
   */
  private fun aheadFrom(place: Double, nextIndex: Int, straightDistance: Double?): Double =
    if (straightDistance != null) offsets[maxOf(0, nextIndex - 1)] else place

  /**
   * The line outside the app, e.g. `0.8 km to 45 · end around 19:05`, with the rider at [place]
   * before the knot at [nextIndex], see `knot-navigation` "Navigation with the screen off".
   *
   * @param straightDistance the straight distance to the next knot before the first knot, else
   *   `null`
   */
  fun line(
    place: Double,
    nextIndex: Int,
    metersPerSecond: Double,
    now: Long,
    localTime: ((Long) -> LocalMoment)?,
    language: Language = Language.EN,
    straightDistance: Double? = null,
  ): String {
    val texts = language.texts
    val toNextMeters = straightDistance ?: max(0.0, offsets[nextIndex] - place)
    val toNext = MapFeatures.formatDistance(toNextMeters.roundToInt(), language)
    val toEnd = length - offsets[nextIndex] + toNextMeters
    val arrival = localTime?.let { arrivalText(now, max(0.0, toEnd) / metersPerSecond, it) }
    return if (nextIndex == knots.lastIndex) texts.toTheEnd(toNext, arrival)
    else texts.toKnot(toNext, Spot.at(knots, nextIndex), arrival)
  }

  private fun marks(): List<ProgressMark> {
    fun fraction(offset: Double) = if (length > 0) offset / length else 0.0
    val knotMarks =
      knots.indices.map { index ->
        val kind =
          when (index) {
            0 -> ProgressMarkKind.START
            knots.lastIndex -> ProgressMarkKind.END
            in stops -> ProgressMarkKind.STOP
            else -> ProgressMarkKind.KNOT
          }
        ProgressMark(
          kind,
          knots[index].ref,
          fraction(offsets[index]),
          routePoint = knots[index].isRoutePoint,
          place = knots[index].routePoint?.placeKind,
          plate = KnotPlate.of(knots[index].signRegion),
          knotIndex = index,
        )
      }
    val ferryMarks = ferryPositions.map { position ->
      ProgressMark(
        ProgressMarkKind.FERRY,
        "⛴",
        fraction((offsets[position] + offsets[position + 1]) / 2),
        position = position,
      )
    }
    return (knotMarks + ferryMarks).sortedBy { it.fraction }
  }

  /** e.g. `4.0 of 12.4 km` or `300 of 800 m`. */
  private fun ridden(place: Double, texts: Texts): String {
    if (length < 1000) return texts.of("${place.roundToInt()}", "${length.roundToInt()}", "m")
    return texts.of(tenths(place, texts), tenths(length, texts), "km")
  }

  private fun tenths(meters: Double, texts: Texts): String {
    val tenths = (meters / 100).roundToInt()
    return "${tenths / 10}${texts.decimalSeparator}${tenths % 10}"
  }

  companion object {

    /** The assumed pace until the rider covered 2 km: 16 km/h, 4.5 km/h. */
    /**
     * The way back counts this much more than its straight distance: so much that beside a straight
     * course the nearest point stays the target up to about 550 m off it, see "Back to the route,
     * not to the knot", while skipping a bend or a loop of the route still pays off.
     */
    const val REJOIN_DETOUR_FACTOR = 3.0

    /** How much a point must save to be the target, see "Way to the route on the map". */
    const val REJOIN_MARGIN_METERS = 100.0

    /** A target ahead stays until it saves less than this, see "Way to the route on the map". */
    const val REJOIN_KEEP_METERS = 50.0

    /** How far apart the candidate points along the course are. */
    private const val REJOIN_STEP_METERS = 10.0

    /** How far beyond the rejoining point a way back may meet the course. */
    const val STRETCH_BEYOND_METERS = 1000.0

    private val assumedKilometersPerHour =
      mapOf(NetworkType.CYCLING to 16.0, NetworkType.HIKING to 4.5)

    private const val SECONDS_PER_MINUTE = 60.0
    private const val MINUTES_PER_HOUR = 60

    /** The assumed pace on [network], in meters per second. */
    fun assumedMetersPerSecond(network: NetworkType?): Double =
      assumedKilometersPerHour.getValue(network ?: NetworkType.CYCLING) / 3.6

    /**
     * Measures the route through [knots] on [graph].
     *
     * @param courses the course of each leg, or `null` without courses
     * @param stops the positions of the stops in [knots]
     * @param headedFor per position in [knots], the signpost the route's line uses there
     */
    fun of(
      knots: List<Knot>,
      graph: NetworkGraph,
      courses: List<List<GeoPoint>>?,
      stops: Set<Int>,
      headedFor: List<GeoPoint>,
    ): RouteProgress {
      val legLengths = knots.zipWithNext { from, to -> lengthOf(graph, from, to) }
      val ferries =
        knots.zipWithNext().mapIndexedNotNull { position, (from, to) ->
          position.takeIf { graph.ferryBetween(from, to) != null }
        }
      val offsets = legLengths.runningFold(0.0) { sum, length -> sum + length }
      // Placed on the route in proportion to the leg, as its length may differ from the course's.
      val crossings =
        knots.zipWithNext().withIndex().flatMap { (leg, pair) ->
          val (from, to) = pair
          val legLength = legLengths[leg]
          val connectionLength =
            graph.connectionBetween(from.id, to.id)?.lengthMeters?.toDouble() ?: legLength
          graph.crossingsBetween(from, to).map {
            val share = if (connectionLength > 0) it.atMeters / connectionLength else 0.0
            offsets[leg] + share.coerceIn(0.0, 1.0) * legLength to it
          }
        }
      return RouteProgress(
        knots,
        offsets,
        courses,
        stops.filter { it in 1 until knots.lastIndex }.toSet(),
        ferries,
        assumedMetersPerSecond(graph.network),
        headedFor,
        crossings,
      )
    }

    /**
     * A duration as the app shows it, see `knot-navigation` "Rounded times": `20 min` under an
     * hour, at least `1 min`, `2 h 35 min` rounded to five minutes above.
     */
    fun formatDuration(seconds: Double): String {
      val minutes = (seconds / SECONDS_PER_MINUTE).roundToInt()
      if (minutes < MINUTES_PER_HOUR) return "${max(1, minutes)} min"
      val fiveMinutes = (seconds / (5 * SECONDS_PER_MINUTE)).roundToInt() * 5
      return "${fiveMinutes / MINUTES_PER_HOUR} h ${fiveMinutes % MINUTES_PER_HOUR} min"
    }

    /** The arrival [seconds] after [now], rounded to five minutes, e.g. `19:05`. */
    fun arrivalText(now: Long, seconds: Double, localTime: (Long) -> LocalMoment): String {
      // To the nearest minute first, as the local time only counts whole minutes.
      val arrival = localTime(now + (seconds * 1000).roundToLong() + 30_000)
      val minute = (arrival.minute + 2) / 5 * 5
      return RouteFerry.clock(
        if (minute >= MINUTES_PER_DAY) LocalMoment(arrival.day.plusDays(1), 0)
        else LocalMoment(arrival.day, minute)
      )
    }

    private fun lengthOf(graph: NetworkGraph, from: Knot, to: Knot): Double =
      graph.neighborsOf(from).filter { it.first.id == to.id }.minOfOrNull { it.second }?.toDouble()
        ?: distanceMeters(from.latitude, from.longitude, to.latitude, to.longitude)
  }
}

/** The waypoint role of a mark's [kind], for a route point's name. */
private fun roleOf(kind: ProgressMarkKind): WaypointRole =
  when (kind) {
    ProgressMarkKind.START -> WaypointRole.START
    ProgressMarkKind.END -> WaypointRole.END
    else -> WaypointRole.STOP
  }

/** What a mark on the lock screen's bar stands for, the most important first. */
enum class BarMarkKind {
  /** A ferry that won't be running when the rider gets there. */
  CLOSED_FERRY,
  STOP,
  FERRY,
}

/**
 * A stop or ferry ahead on the lock screen's bar, see `knot-navigation` "Navigation with the screen
 * off".
 *
 * @property mark the strip's mark, e.g. for a stop's plate
 */
class BarMark(val fraction: Double, val kind: BarMarkKind, val mark: ProgressMark)

/**
 * The stops and ferries ahead of the rider for the lock screen's bar, at most [limit], the most
 * important first and otherwise in riding order: closed ferries, then stops, then ferries.
 */
fun ProgressStrip.barMarks(limit: Int): List<BarMark> =
  marks
    .filter { it.fraction > rider }
    .mapNotNull { mark ->
      when {
        mark.kind == ProgressMarkKind.FERRY && mark.state == FerryArrivalState.WARNING ->
          BarMark(mark.fraction, BarMarkKind.CLOSED_FERRY, mark)
        mark.kind == ProgressMarkKind.STOP -> BarMark(mark.fraction, BarMarkKind.STOP, mark)
        mark.kind == ProgressMarkKind.FERRY -> BarMark(mark.fraction, BarMarkKind.FERRY, mark)
        else -> null
      }
    }
    .sortedBy { it.kind }
    .take(limit)
