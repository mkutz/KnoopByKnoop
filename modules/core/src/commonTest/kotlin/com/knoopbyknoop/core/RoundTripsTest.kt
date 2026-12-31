package com.knoopbyknoop.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Covers `route-planning` on suggested round trips and `map-planning` on taking one. */
class RoundTripsTest {

  /** A cycling knot [east] and [north] kilometers from the start's corner. */
  private fun knot(id: Long, east: Double, north: Double) =
    Knot(id, "$id", NetworkType.CYCLING, 52.0 + north / 111.195, 5.0 + east / 68.458)

  private fun start(graph: NetworkGraph, id: Long) =
    PlanningSession.start(graph, listOf(graph.knots.getValue(id)))

  /** Connections along [ids], each [lengthMeters] long. */
  private fun along(lengthMeters: Int, vararg ids: Long) =
    ids.toList().zipWithNext { from, to -> Connection(from, to, lengthMeters) }

  /** 11 by 11 knots, about 2 km apart, with lengths that make every shortest path the only one. */
  private val grid = run {
    fun id(column: Int, row: Int) = (row * 11 + column + 1).toLong()
    val knots =
      (0..10).flatMap { row ->
        (0..10).map { column -> knot(id(column, row), column * 2.0, row * 2.0) }
      }
    val connections =
      (0..10).flatMap { row ->
        (0..10).flatMap { column ->
          val extra = (column * 37 + row * 53) % 101
          listOfNotNull(
            if (column < 10) Connection(id(column, row), id(column + 1, row), 2000 + extra)
            else null,
            if (row < 10) Connection(id(column, row), id(column, row + 1), 2003 + extra * 2)
            else null,
          )
        }
      }
    NetworkGraph(knots, connections)
  }
  private val middle = 61L

  private fun repeatedMeters(graph: NetworkGraph, roundTrip: RoundTrip): Int {
    val ridden =
      roundTrip.knots.zipWithNext { from, to ->
        val connection = graph.connectionBetween(from.id, to.id)!!
        pairOf(from.id, to.id) to connection.lengthMeters
      }
    return ridden.groupBy { it.first }.values.sumOf { same -> same.drop(1).sumOf { it.second } }
  }

  /** A ring of 8 knots around (0, [centerNorth]), starting with [ids]' first at its south. */
  private fun ring(centerNorth: Double, radius: Double, vararg ids: Long): List<Knot> =
    ids.toList().mapIndexed { index, id ->
      val angle = index * 2 * kotlin.math.PI / ids.size
      knot(
        id,
        radius * kotlin.math.sin(angle),
        centerNorth - radius * kotlin.math.cos(angle),
      )
    }

  @Test
  fun `round trips on a dense network fit and differ`() {
    val roundTrips = start(grid, middle).suggestRoundTrips(20_000)

    assertEquals(3, roundTrips.size)
    roundTrips.forEach {
      assertTrue(it.fits)
      assertEquals(middle, it.knots.first().id)
      assertEquals(middle, it.knots.last().id)
      assertTrue(it.lengthMeters in 18_000..22_000, "${it.lengthMeters}")
      assertTrue(repeatedMeters(grid, it) <= it.lengthMeters / 10)
    }
  }

  @Test
  fun `Round trip from a route point`() {
    val from = grid.knots.getValue(middle)
    val connection = grid.connectionBetween(middle, middle + 1)!!
    val place = GeoPoint(from.latitude, from.longitude + 1.0 / 68.458)
    val position = GeoPoint(place.latitude + 300 / 111_195.0, place.longitude)
    val point =
      routePointKnot(
        position,
        NetworkType.CYCLING,
        CoursePlace(connection, 0.5, place, 300.0),
        way = listOf(position, place),
      )

    val roundTrips = PlanningSession.start(grid).tap(point).suggestRoundTrips(20_000)

    assertTrue(roundTrips.isNotEmpty())
    roundTrips.forEach { roundTrip ->
      assertTrue(roundTrip.fits)
      assertEquals(listOf(point, point), listOf(roundTrip.knots.first(), roundTrip.knots.last()))
      assertEquals(1, roundTrip.knots.drop(1).count { it == point })
      val between = roundTrip.knots.drop(1).dropLast(1)
      val onNetwork =
        between.zipWithNext { a, b -> grid.connectionBetween(a.id, b.id)!!.lengthMeters }.sum() +
          connection.lengthMeters
      // One end of the connection each way: the whole connection and the 300 m twice.
      if (between.first() != between.last()) {
        assertTrue(abs(onNetwork + 600 - roundTrip.lengthMeters) <= 2, "${roundTrip.lengthMeters}")
      }
    }
    assertTrue(roundTrips.any { it.knots[1] != it.knots[it.knots.size - 2] })
  }

  @Test
  fun `round trips from a route point repeat little and differ`() {
    val from = grid.knots.getValue(middle)
    val connection = grid.connectionBetween(middle, middle + 1)!!
    val place = GeoPoint(from.latitude, from.longitude + 1.0 / 68.458)
    val point =
      routePointKnot(
        position = place,
        NetworkType.CYCLING,
        CoursePlace(connection, 0.5, place, 0.0),
      )

    val roundTrips = PlanningSession.start(grid).tap(point).suggestRoundTrips(20_000)

    // The point's connection counts as ridden once, by the legs to and from the point.
    fun ridden(roundTrip: RoundTrip) =
      roundTrip.knots.drop(1).dropLast(1).zipWithNext { a, b -> pairOf(a.id, b.id) } +
        pairOf(middle, middle + 1)
    fun meters(stretch: Pair<Long, Long>) =
      grid.connectionBetween(stretch.first, stretch.second)!!.lengthMeters
    assertTrue(roundTrips.size >= 2, "${roundTrips.size}")
    for (roundTrip in roundTrips) {
      val repeated =
        ridden(roundTrip).groupBy { it }.values.sumOf { same -> same.drop(1).sumOf(::meters) }
      assertTrue(repeated <= roundTrip.lengthMeters / 10, "$repeated of ${roundTrip.lengthMeters}")
    }
    for (first in roundTrips) for (second in roundTrips) {
      if (first === second) continue
      val common = (ridden(first).toSet() intersect ridden(second).toSet()).sumOf(::meters)
      assertTrue(common < minOf(first.lengthMeters, second.lengthMeters) * 0.5)
    }
  }

  @Test
  fun `the lengths offered for cycling and hiking`() {
    assertEquals(listOf(20_000, 30_000, 40_000, 60_000), roundTripLengths(NetworkType.CYCLING))
    assertEquals(listOf(5_000, 10_000, 15_000, 20_000), roundTripLengths(NetworkType.HIKING))
  }

  @Test
  fun `Reverse a taken suggestion - the same loop the other way and as long`() {
    // Every leg of the grid has the same course both ways.
    val taken = start(grid, middle).suggestRoundTrips(20_000).first().session

    val reversed = taken.reversed()

    assertEquals(taken.waypoints.reversed(), reversed.waypoints)
    assertEquals(middle, reversed.waypoints.first().id)
    assertEquals(middle, reversed.waypoints.last().id)
    val original = taken.route!!.summary as RouteSummary.Complete
    val back = reversed.route!!.summary as RouteSummary.Complete
    assertEquals(original.lengthMeters, back.lengthMeters)
  }

  @Test
  fun `Same suggestions again`() {
    fun suggested() = start(grid, middle).suggestRoundTrips(30_000).map { it.knots }

    assertTrue(suggested().isNotEmpty())
    assertEquals(suggested(), suggested())
  }

  @Test
  fun `Clearly different loops`() {
    // A ring of 20 km, of which 8 km between 5 and 1 can be ridden over 6, 7, 8 or over 16, 17, 18.
    val knots =
      ring(3.2, 3.2, 1, 2, 3, 4, 5, 6, 7, 8) +
        listOf(knot(16, -3.0, 5.6), knot(17, -4.0, 3.2), knot(18, -3.0, 0.8))
    val shared = along(3000, 1, 2, 3, 4, 5)
    val inner = along(2000, 5, 6, 7, 8, 1)
    val outer = along(2300, 5, 16, 17, 18, 1)

    val onlyOuter = start(NetworkGraph(knots, shared + outer), 1).suggestRoundTrips(20_000)
    assertEquals(listOf(21_200), onlyOuter.map { it.lengthMeters })
    val both = start(NetworkGraph(knots, shared + inner + outer), 1).suggestRoundTrips(20_000)

    // The two ways from 5 to 1 are a loop of their own, 17.2 km, that shares less than half.
    assertEquals(listOf(20_000, 17_200), both.map { it.lengthMeters })
  }

  @Test
  fun `suggestions share less than half of the shorter one`() {
    for (wantedMeters in listOf(12_000, 20_000, 30_000)) {
      val roundTrips = start(grid, middle).suggestRoundTrips(wantedMeters)
      fun stretches(roundTrip: RoundTrip) =
        roundTrip.knots.zipWithNext { from, to -> pairOf(from.id, to.id) }.toSet()
      for (first in roundTrips) for (second in roundTrips) {
        if (first === second) continue
        val common =
          (stretches(first) intersect stretches(second)).sumOf { (from, to) ->
            grid.connectionBetween(from, to)!!.lengthMeters
          }
        assertTrue(common < minOf(first.lengthMeters, second.lengthMeters) * 0.5)
      }
    }
  }

  @Test
  fun `Figure of eight comes last`() {
    // North of the start two rings that meet at 39, 20 km; south of it one ring of 21.6 km.
    val lower = ring(1.6, 1.6, 1, 2, 39, 4)
    val upper = ring(4.8, 1.6, 39, 5, 6, 7).drop(1)
    val south = listOf(knot(11, 2.6, -2.6), knot(12, 0.0, -5.2), knot(13, -2.6, -2.6))
    val graph =
      NetworkGraph(
        lower + upper + south,
        along(2500, 1, 2, 39, 4, 1) + along(2500, 39, 5, 6, 7, 39) + along(5400, 1, 11, 12, 13, 1),
      )

    val roundTrips = start(graph, 1).suggestRoundTrips(20_000)

    assertEquals(listOf(21_600, 20_000), roundTrips.map { it.lengthMeters })
    assertEquals(2, roundTrips.last().knots.count { it.id == 39L })
  }

  /** Rings that share only the start, knot 1, each of 8 connections and [lengths] meters long. */
  private fun ringsAround(vararg lengths: Int): NetworkGraph {
    val knots = mutableListOf(knot(1, 0.0, 0.0))
    val connections = mutableListOf<Connection>()
    lengths.forEachIndexed { index, meters ->
      val heading = index * 2 * kotlin.math.PI / lengths.size
      val radius = meters / 1000.0 / 2 / kotlin.math.PI
      val ids = (1..7).map { index * 10L + 10 + it }
      ids.forEachIndexed { position, id ->
        val angle = heading + kotlin.math.PI + (position + 1) * kotlin.math.PI / 4
        knots +=
          knot(
            id,
            radius * (kotlin.math.sin(heading) + kotlin.math.sin(angle)),
            radius * (kotlin.math.cos(heading) + kotlin.math.cos(angle)),
          )
      }
      connections += along(meters / 8, 1, *ids.toLongArray(), 1)
    }
    return NetworkGraph(knots, connections)
  }

  @Test
  fun `Filled up with other lengths`() {
    val roundTrips = start(ringsAround(24_000, 20_000, 25_000), 1).suggestRoundTrips(20_000)

    assertEquals(
      listOf(20_000 to true, 24_000 to false, 25_000 to false),
      roundTrips.map { it.lengthMeters to it.fits },
    )
  }

  @Test
  fun `Enough that fit`() {
    val rings = ringsAround(20_000, 23_000, 20_400, 20_800)

    val roundTrips = start(rings, 1).suggestRoundTrips(20_000)

    assertEquals(listOf(20_000, 20_400, 20_800), roundTrips.map { it.lengthMeters })
    assertTrue(roundTrips.all { it.fits })
  }

  @Test
  fun `Too far off to fill up`() {
    val rings = ringsAround(20_000, 27_000)
    // The longer one is there to be found.
    assertEquals(27_000, start(rings, 1).suggestRoundTrips(27_000).first().lengthMeters)

    assertEquals(
      listOf(20_000),
      start(rings, 1).suggestRoundTrips(20_000).map { it.lengthMeters },
    )
  }

  @Test
  fun `Fitting figure of eight before another length`() {
    // North of the start two rings that meet at 39, 20 km; south of it one ring of 24 km.
    val lower = ring(1.6, 1.6, 1, 2, 39, 4)
    val upper = ring(4.8, 1.6, 39, 5, 6, 7).drop(1)
    val south = listOf(knot(11, 2.6, -2.6), knot(12, 0.0, -5.2), knot(13, -2.6, -2.6))
    val graph =
      NetworkGraph(
        lower + upper + south,
        along(2500, 1, 2, 39, 4, 1) + along(2500, 39, 5, 6, 7, 39) + along(6000, 1, 11, 12, 13, 1),
      )

    val roundTrips = start(graph, 1).suggestRoundTrips(20_000)

    assertEquals(
      listOf(20_000 to true, 24_000 to false),
      roundTrips.map { it.lengthMeters to it.fits },
    )
  }

  @Test
  fun `Start at a river`() {
    // Over the ferry 1-2 a ring of 20 km; on the start's bank a ring of 21 km.
    val knots =
      listOf(knot(1, 0.0, 0.0), knot(2, 0.0, 0.5), knot(3, 3.0, 3.0), knot(4, 4.0, 0.0)) +
        listOf(knot(5, 2.5, -2.5), knot(6, 0.0, -4.0), knot(7, -2.5, -2.5))
    val ferry = Connection(1, 2, 500)
    val graph =
      NetworkGraph(
        knots,
        listOf(ferry) + along(6500, 2, 3, 4, 1) + along(5250, 1, 5, 6, 7, 1),
        ferries = mapOf(ferry to Ferry()),
      )

    val roundTrips = start(graph, 1).suggestRoundTrips(20_000)

    assertEquals(listOf(21_000), roundTrips.map { it.lengthMeters })
    assertTrue(
      roundTrips.all { roundTrip ->
        roundTrip.knots.zipWithNext { from, to -> graph.ferryBetween(from, to) }.all { it == null }
      }
    )
  }

  @Test
  fun `Network too coarse`() {
    val graph = NetworkGraph(ring(3.5, 3.5, 1, 2, 3, 4, 5), along(5400, 1, 2, 3, 4, 5, 1))

    val roundTrip = start(graph, 1).suggestRoundTrips(20_000).single()

    assertEquals(27_000, roundTrip.lengthMeters)
    assertFalse(roundTrip.fits)
  }

  @Test
  fun `Knot without a loop`() {
    val knots = listOf(knot(1, 0.0, 0.0), knot(2, 2.0, 0.0), knot(3, 4.0, 0.0), knot(4, 9.0, 9.0))
    val graph = NetworkGraph(knots, along(2000, 1, 2, 3))

    assertEquals(listOf(), start(graph, 1).suggestRoundTrips(5_000))
    assertEquals(listOf(), start(graph, 4).suggestRoundTrips(5_000))
  }

  @Test
  fun `only a start alone gets round trips`() {
    val session = start(grid, middle)
    val end = grid.knots.getValue(1)

    assertEquals(listOf(), PlanningSession.start(grid).suggestRoundTrips(20_000))
    assertEquals(listOf(), PlanningSession.start(grid).endAt(end).suggestRoundTrips(20_000))
    assertEquals(listOf(), session.tap(end).suggestRoundTrips(20_000))
  }

  @Test
  fun `Stops hold the loop`() {
    for (wantedMeters in listOf(12_000, 20_000, 30_000)) {
      for (roundTrip in start(grid, middle).suggestRoundTrips(wantedMeters)) {
        val waypoints = roundTrip.session.waypoints
        assertEquals(listOf(middle, middle), listOf(waypoints.first().id, waypoints.last().id))
        fun summaryOf(through: List<Knot>) =
          PlanningSession.start(grid, through).route?.summary as? RouteSummary.Complete

        val planned = assertNotNull(summaryOf(waypoints))
        assertEquals(roundTrip.knots, planned.knots)
        assertEquals(roundTrip.lengthMeters, planned.lengthMeters)
        // No stop can be left out.
        for (position in 1 until waypoints.lastIndex) {
          val without = waypoints.filterIndexed { index, _ -> index != position }
          assertFalse(summaryOf(without)?.knots == roundTrip.knots, "stop $position is needed")
        }
      }
    }
  }

  @Test
  fun `Taken round trip`() {
    val suggested = start(grid, middle).suggestRoundTrips(20_000).first()

    val taken = suggested.session

    assertFalse(taken.canReturnToStart, "it is a round trip already")
    assertEquals(
      suggested.lengthMeters,
      assertNotNull(taken.route?.summary as? RouteSummary.Complete).lengthMeters,
    )
    assertTrue(taken.waypoints.size > 3)
    val removed = taken.removeWaypoint(1)
    assertEquals(taken.waypoints.size - 1, removed.waypoints.size)
    assertEquals(taken.waypoints[1], taken.moveWaypoint(1, 2).waypoints[2])
  }

  @Test
  fun `Undo a taken round trip`() {
    val before = start(grid, middle)
    val taken = before.suggestRoundTrips(20_000).first().session

    val (restored, earlier) = assertNotNull(RouteHistory().record(before, taken).undo(grid))

    assertEquals(listOf(middle), restored.session.waypoints.map { it.id })
    assertFalse(earlier.canUndo)
  }
}
