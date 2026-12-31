package com.knoopbyknoop.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * A suggested round trip, see `route-planning` "Suggested round trips".
 *
 * @property session the plan once the suggestion is taken, see "Suggestion as a route"
 * @property knots every knot to ride along in order, from the start back to the start
 * @property fits whether the length is within 10% of the wanted one; `false` for those that fill up
 *   where fewer than three are, and for the closest one, see "Closest round trip"
 */
class RoundTrip
internal constructor(
  val session: PlanningSession,
  val knots: List<Knot>,
  val lengthMeters: Int,
  val fits: Boolean,
)

/**
 * The lengths offered for round trips, in meters, see `map-planning` "Round trip from a length".
 */
fun roundTripLengths(network: NetworkType): List<Int> =
  when (network) {
    NetworkType.CYCLING -> listOf(20_000, 30_000, 40_000, 60_000)
    NetworkType.HIKING -> listOf(5_000, 10_000, 15_000, 20_000)
  }

/**
 * Up to three round trips of about [wantedMeters] from the start, the best first, filled up with
 * those within 30% where fewer than three fit, or only the closest one if none is within that, see
 * `route-planning` "Suggested round trips". Empty if there is none, or unless the start is the only
 * waypoint. Takes a while, so not for the main thread.
 */
fun PlanningSession.suggestRoundTrips(wantedMeters: Int): List<RoundTrip> {
  require(wantedMeters > 0) { "A round trip needs a length, was $wantedMeters" }
  if (waypoints.size != 1 || endFirst) return listOf()
  return RoundTripSearch(this, wantedMeters).suggestions()
}

/**
 * Looks for loops on circles through the start, one for each of [HEADINGS] directions: the knots
 * nearest to three points of the circle are joined by paths that avoid what the loop already rides.
 */
private class RoundTripSearch(
  private val session: PlanningSession,
  private val wantedMeters: Int,
) {

  /** A stretch of one connection, by the IDs of its ends, the smaller first. */
  private class Stretch(val ends: Pair<Long, Long>, val lengthMeters: Int)

  private class Step(val to: Knot, val lengthMeters: Int, val stretches: List<Stretch>)

  private inner class Loop(val knots: List<Knot>) {
    val lengthMeters: Int
    /** The share of the length on stretches ridden before. */
    val repeated: Double
    /** The stretches ridden, each once, with their lengths. */
    val stretches: Map<Pair<Long, Long>, Int>
    val passesKnotTwice = knots.drop(1).distinct().size < knots.size - 1

    init {
      var length = 0
      var again = 0
      val ridden = mutableMapOf<Pair<Long, Long>, Int>()
      knots.zipWithNext { from, to ->
        val step = stepsFrom(from).first { it.to.id == to.id }
        length += step.lengthMeters
        step.stretches.forEach {
          if (ridden.put(it.ends, it.lengthMeters) != null) again += it.lengthMeters
        }
      }
      lengthMeters = length
      repeated = if (length == 0) 1.0 else again.toDouble() / length
      stretches = ridden
    }

    val lengthError = abs(lengthMeters - wantedMeters).toDouble() / wantedMeters
    val cost = lengthError + repeated

    fun sharesTooMuchWith(other: Loop): Boolean {
      val shared =
        stretches.entries.sumOf { (ends, meters) ->
          if (ends in other.stretches) meters else 0
        }
      return shared >= MAX_SHARED * min(lengthMeters, other.lengthMeters)
    }
  }

  private val graph = session.routeGraph
  private val start = session.waypoints.single()
  private val startPoint = start.routePoint
  private val ferries = graph.ferries.keys.mapTo(HashSet()) { pairOf(it.fromId, it.toId) }
  private val knownSteps = HashMap<Long, List<Step>>()

  fun suggestions(): List<RoundTrip> {
    val candidates = loops().filter { it.repeated <= MAX_REPEATED }
    val chosen = mutableListOf<Loop>()
    val suggested = mutableListOf<RoundTrip>()
    val fitting =
      candidates
        .filter { it.lengthError <= MAX_LENGTH_ERROR }
        .sortedWith(compareBy({ it.passesKnotTwice }, { it.cost }))
    val others =
      candidates
        .filter { it.lengthError > MAX_LENGTH_ERROR && it.lengthError <= MAX_FILL_LENGTH_ERROR }
        .sortedWith(compareBy({ it.passesKnotTwice }, { it.lengthError }))
    for (loop in fitting + others) {
      if (suggested.size == MAX_SUGGESTIONS) break
      if (chosen.any { loop.sharesTooMuchWith(it) }) continue
      val roundTrip = roundTripOf(loop, fits = loop.lengthError <= MAX_LENGTH_ERROR) ?: continue
      chosen += loop
      suggested += roundTrip
    }
    if (suggested.isNotEmpty()) return suggested
    return listOfNotNull(
      candidates
        .filter { it.lengthError > MAX_FILL_LENGTH_ERROR }
        .sortedBy { it.lengthError }
        .firstNotNullOfOrNull { roundTripOf(it, fits = false) }
    )
  }

  /** Every different loop found on the way to the wanted length, in each direction. */
  private fun loops(): List<Loop> {
    val turningKnots = reachable()
    if (turningKnots.size < 2) return listOf()
    val flat = FlatProjection(GeoPoint(start.latitude, start.longitude))
    val xs = DoubleArray(turningKnots.size)
    val ys = DoubleArray(turningKnots.size)
    turningKnots.forEachIndexed { index, knot ->
      val position = GeoPoint(knot.latitude, knot.longitude)
      xs[index] = flat.x(position)
      ys[index] = flat.y(position)
    }
    fun nearestTo(x: Double, y: Double): Knot =
      turningKnots[turningKnots.indices.minBy { hypot(xs[it] - x, ys[it] - y) }]

    val found = LinkedHashMap<List<Long>, Loop>()
    repeat(HEADINGS) { index ->
      val heading = index * 2 * PI / HEADINGS
      // Roads are longer than the circle, so it starts smaller than the wanted length.
      var radius = wantedMeters / (2 * PI) / ROAD_FACTOR
      for (attempt in 1..ATTEMPTS) {
        val turns =
          listOf(-PI / 2, 0.0, PI / 2).map { angle ->
            nearestTo(
              radius * (sin(heading) + sin(heading + angle)),
              radius * (cos(heading) + cos(heading + angle)),
            )
          }
        val loop = loopThrough(turns)
        if (loop == null) {
          radius *= 1.25
          continue
        }
        found.getOrPut(loop.knots.map { it.id }) { loop }
        if (loop.lengthError < CLOSE_ENOUGH) break
        radius *= (wantedMeters.toDouble() / loop.lengthMeters).coerceIn(0.6, 1.6)
      }
    }
    return found.values.toList()
  }

  private fun loopThrough(turns: List<Knot>): Loop? {
    val ridden = HashSet<Pair<Long, Long>>()
    val knots = mutableListOf(start)
    for (next in turns + start) {
      if (next.id == knots.last().id) continue
      val path = pathBetween(knots.last(), next, ridden) ?: return null
      path.zipWithNext { from, to ->
        stepsFrom(from).first { it.to.id == to.id }.stretches.forEach { ridden += it.ends }
      }
      knots += path.drop(1)
    }
    val trimmed = withoutSpurs(knots)
    return if (trimmed.size < 4) null else Loop(trimmed)
  }

  /** [knots] without riding to a knot only to turn around there. */
  private fun withoutSpurs(knots: List<Knot>): List<Knot> {
    val kept = mutableListOf<Knot>()
    for (knot in knots) {
      if (kept.size >= 2 && kept[kept.size - 2].id == knot.id) kept.removeAt(kept.lastIndex)
      else kept += knot
    }
    return kept
  }

  /** The knots in reach of the start without a ferry, the nearest first. */
  private fun reachable(): List<Knot> {
    val reached = mutableListOf<Knot>()
    search(start, setOf()) { knot, distance, _ ->
      if (distance > wantedMeters * MAX_REACH) return@search false
      if (knot.id != start.id) reached += knot
      true
    }
    return reached
  }

  private fun pathBetween(from: Knot, to: Knot, ridden: Set<Pair<Long, Long>>): List<Knot>? {
    var path: List<Knot>? = null
    search(from, ridden) { knot, _, predecessors ->
      if (knot.id == to.id) {
        path = generateSequence(knot) { predecessors[it.id] }.toList().asReversed()
      }
      path == null
    }
    return path
  }

  /**
   * Dijkstra from [from], with the stretches in [ridden] as if [RIDDEN_FACTOR] times as long. Gives
   * [onSettled] each knot with its distance and the predecessors, until it returns `false`.
   */
  private fun search(
    from: Knot,
    ridden: Set<Pair<Long, Long>>,
    onSettled: (Knot, Double, Map<Long, Knot>) -> Boolean,
  ) {
    val distances = hashMapOf(from.id to 0.0)
    val predecessors = HashMap<Long, Knot>()
    val settled = HashSet<Long>()
    val queue = MinHeap<Knot>().apply { add(0.0, from) }
    while (true) {
      val entry = queue.poll() ?: return
      val knot = entry.value
      if (!settled.add(knot.id)) continue
      if (!onSettled(knot, entry.priority, predecessors)) return
      // As ShortestPathRouter, not through a route point.
      if (knot.isRoutePoint && knot.id != from.id) continue
      for (step in stepsFrom(knot)) {
        val factor = if (step.stretches.any { it.ends in ridden }) RIDDEN_FACTOR else 1.0
        val distance = entry.priority + step.lengthMeters * factor
        if (distance < (distances[step.to.id] ?: Double.MAX_VALUE)) {
          distances[step.to.id] = distance
          predecessors[step.to.id] = knot
          queue.add(distance, step.to)
        }
      }
    }
  }

  /** The connections from [knot] without ferries, only the shortest to each neighbor. */
  private fun stepsFrom(knot: Knot): List<Step> =
    knownSteps.getOrPut(knot.id) {
      graph
        .neighborsOf(knot)
        .filter { (neighbor, _) -> neighbor.id != knot.id && !isFerry(knot, neighbor) }
        .sortedBy { (_, lengthMeters) -> lengthMeters }
        .distinctBy { (neighbor, _) -> neighbor.id }
        .map { (neighbor, lengthMeters) ->
          Step(neighbor, lengthMeters, stretchesOf(knot, neighbor, lengthMeters))
        }
    }

  private fun isFerry(from: Knot, to: Knot): Boolean {
    val point = from.routePoint ?: to.routePoint
    return if (point != null) pairOf(point.fromId, point.toId) in ferries
    else pairOf(from.id, to.id) in ferries
  }

  /**
   * What riding from [from] to [to] covers: the connection that a route point as start lies on is
   * two stretches, so riding it and riding to the point share one. The point's way is no stretch,
   * as it does not count as ridden more than once.
   */
  private fun stretchesOf(from: Knot, to: Knot, lengthMeters: Int): List<Stretch> {
    val ends = pairOf(from.id, to.id)
    if (startPoint == null) return listOf(Stretch(ends, lengthMeters))
    if (from.isRoutePoint || to.isRoutePoint) {
      return listOf(Stretch(ends, (lengthMeters - startPoint.wayMeters).coerceAtLeast(0)))
    }
    if (ends != pairOf(startPoint.fromId, startPoint.toId)) {
      return listOf(Stretch(ends, lengthMeters))
    }
    val first = (startPoint.fraction * lengthMeters).toInt()
    return listOf(
      Stretch(pairOf(start.id, startPoint.fromId), first),
      Stretch(pairOf(start.id, startPoint.toId), lengthMeters - first),
    )
  }

  /**
   * [loop] with as few stops as hold it, or `null` if the shortest paths cannot give it again, see
   * `route-planning` "Suggestion as a route".
   */
  private fun roundTripOf(loop: Loop, fits: Boolean): RoundTrip? {
    val stops = mutableListOf<Knot>()
    val router = ShortestPathRouter(graph)
    var from = 0
    while (from < loop.knots.lastIndex) {
      var to = from + 1
      while (to < loop.knots.lastIndex && isShortest(router, loop.knots.subList(from, to + 2))) to++
      if (to < loop.knots.lastIndex) stops += loop.knots[to]
      from = to
    }
    val planned = session.roundTripThrough(stops)
    val summary = planned.route?.summary as? RouteSummary.Complete ?: return null
    if (summary.knots != loop.knots || summary.lengthMeters != loop.lengthMeters) return null
    return RoundTrip(planned, summary.knots, summary.lengthMeters, fits)
  }

  private fun isShortest(router: Router, knots: List<Knot>): Boolean =
    knots.first() != knots.last() &&
      router.shortestPath(knots.first(), knots.last())?.knots == knots

  private companion object {
    const val MAX_SUGGESTIONS = 3
    const val MAX_LENGTH_ERROR = 0.1
    /** How far off the wanted length a loop may be where fewer than three fit. */
    const val MAX_FILL_LENGTH_ERROR = 0.3
    const val MAX_REPEATED = 0.1
    /** The share of the shorter loop that two suggestions stay below. */
    const val MAX_SHARED = 0.5
    const val HEADINGS = 8
    const val ATTEMPTS = 6
    /** A loop this close to the wanted length is not scaled again. */
    const val CLOSE_ENOUGH = 0.03
    const val ROAD_FACTOR = 1.3
    const val RIDDEN_FACTOR = 4.0
    /** How far from the start turning knots may be, as a share of the wanted length. */
    const val MAX_REACH = 0.75
  }
}
