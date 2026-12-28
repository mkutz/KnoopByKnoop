package com.knoopbyknoop.core

import com.knoopbyknoop.core.TestNetwork.graph
import com.knoopbyknoop.core.TestNetwork.knot12
import com.knoopbyknoop.core.TestNetwork.knot30
import com.knoopbyknoop.core.TestNetwork.knot45
import com.knoopbyknoop.core.TestNetwork.pointOn
import kotlin.math.PI
import kotlin.math.cos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Route points joined to the network: their connections, IDs and the courses between them. */
class RoutePointTest {

  @Test
  fun `two route points on one connection are joined directly with both their ways`() {
    val first = pointOn(knot12, knot30, 0.25, wayMeters = 100)
    val second = pointOn(knot12, knot30, 0.75, wayMeters = 50)

    val connections = routePointConnections(graph, listOf(first, second))

    val direct = connections.single { it.fromId == first.id && it.toId == second.id }
    // Half of the 2000 m connection apart, plus the way to each point.
    assertEquals(
      1000 + first.routePoint!!.wayMeters + second.routePoint!!.wayMeters,
      direct.lengthMeters,
    )
    assertEquals(5, connections.size, "two to the knots each, and the direct one")
  }

  @Test
  fun `route points on different connections are not joined directly`() {
    val first = pointOn(knot12, knot30, 0.5)
    val second = pointOn(knot30, knot45, 0.5)

    val connections = routePointConnections(graph, listOf(first, second))

    assertEquals(4, connections.size)
    assertTrue(connections.none { it.fromId == first.id && it.toId == second.id })
  }

  @Test
  fun `a connection given the other way round is the same connection`() {
    val place = GeoPoint(52.0, 5.0)

    assertTrue(RoutePoint(12, 30, 0.2, place).sharesConnectionWith(RoutePoint(30, 12, 0.7, place)))
    assertFalse(RoutePoint(12, 30, 0.2, place).sharesConnectionWith(RoutePoint(12, 45, 0.2, place)))
    assertFalse(RoutePoint(12, 30, 0.2, place).sharesConnectionWith(RoutePoint(45, 30, 0.2, place)))
  }

  @Test
  fun `a route point's ID stays the same for its position`() {
    // Saved routes keep it, so it must not change between versions.
    assertEquals(
      -(142_000_000L * 400_000_000L + 185_000_000L + 1),
      routePointIdOf(GeoPoint(52.0, 5.0)),
    )
    assertEquals(
      -(142_000_001L * 400_000_000L + 185_000_002L + 1),
      routePointIdOf(GeoPoint(52.000001, 5.000002)),
    )
  }

  @Test
  fun `rough meters north and east`() {
    val from = GeoPoint(52.0, 5.0)
    val north = GeoPoint(52.0 + 1000 / METERS_PER_DEGREE, 5.0)
    val east = GeoPoint(52.0, 5.0 + 1000 / (METERS_PER_DEGREE * cos(52.0 * PI / 180)))

    assertEquals(1000.0, roughMeters(from, north), 0.01)
    assertEquals(1000.0, roughMeters(from, east), 0.01)
  }

  @Test
  fun `the course between two places on it in either direction`() {
    val course = listOf(at(0.0), at(1000.0), at(2000.0))

    assertNear(listOf(500.0, 1000.0, 1500.0), between(course, 0.25, 0.75))
    assertNear(listOf(1500.0, 1000.0, 500.0), between(course, 0.75, 0.25))
    assertNear(listOf(0.0, 0.0), between(course, 0.0, 0.0))
  }

  @Test
  fun `a cut at a point of the course repeats no point`() {
    val course = listOf(at(0.0), at(1000.0), at(2000.0))

    // The place is the middle point, its fraction rounded to just before or just after it.
    for (fraction in listOf(0.4999, 0.5001)) {
      val (before, after) = cutAt(course, fraction, at = course[1])
      assertEquals(listOf(course[0], course[1]), before, "before at $fraction")
      assertEquals(listOf(course[1], course[2]), after, "after at $fraction")
    }
  }

  @Test
  fun `a cut at an end keeps two points on the empty side`() {
    val course = listOf(at(0.0), at(1000.0), at(2000.0))

    assertEquals(listOf(course[0], course[0]) to course, cutAt(course, 0.0, at = course[0]))
    assertEquals(course to listOf(course[2], course[2]), cutAt(course, 1.0, at = course[2]))
  }

  @Test
  fun `a point away from the course is reattached by a straight line keeping its place`() {
    val point = cafeOn12To30(fraction = 0.25, wayMeters = 320)

    val routePoint = reattachedWithout12To30(point)

    assertTrue(routePoint.straight)
    assertEquals(
      listOf(GeoPoint(point.latitude, point.longitude), routePoint.place),
      routePoint.way,
    )
    assertEquals("cafe", routePoint.placeKind)
    assertEquals("Eiscafé", routePoint.placeName)
  }

  @Test
  fun `a point on another course is reattached without a way`() {
    // At 12, where 12-45 starts too.
    val routePoint = reattachedWithout12To30(cafeOn12To30(fraction = 0.0, wayMeters = 0))

    assertFalse(routePoint.straight)
    assertEquals(listOf(), routePoint.way)
  }

  /** A café on 12-30, [fraction] along it, reached by a way of [wayMeters] from the north. */
  private fun cafeOn12To30(fraction: Double, wayMeters: Int): Knot {
    val point = assertNotNull(pointOn(knot12, knot30, fraction, wayMeters).routePoint)
    val connection = assertNotNull(graph.connectionBetween(12, 30))
    val position = GeoPoint(point.place.latitude + wayMeters / 111_195.0, point.place.longitude)
    return routePointKnot(
      position,
      NetworkType.CYCLING,
      CoursePlace(connection, point.fraction, point.place, wayMeters.toDouble()),
      way = point.way,
      placeKind = "cafe",
      placeName = "Eiscafé",
    )
  }

  /** [point]'s route point after an update removed 12-30 and the route was reattached. */
  private fun reattachedWithout12To30(point: Knot): RoutePoint {
    val snapshot = RouteSnapshot.of(PlanningSession.start(graph).startAt(point).tap(knot45))
    val updated =
      NetworkGraph(
        graph.knots.values,
        graph.connections.filterNot { it.fromId == 12L && it.toId == 30L },
      )
    val reattached =
      snapshot.restore(updated).session.reattached(NetworkGeometry.straightLines(updated))
    return assertNotNull(reattached.routePoints.single().routePoint)
  }

  private fun at(east: Double) =
    GeoPoint(52.0, 5.0 + east / (METERS_PER_DEGREE * cos(52.0 * PI / 180)))

  private fun assertNear(expectedEast: List<Double>, actual: List<GeoPoint>) {
    assertEquals(expectedEast.size, actual.size, actual.toString())
    for ((east, point) in expectedEast.zip(actual)) {
      assertEquals(at(east).longitude, point.longitude, 0.1 / METERS_PER_DEGREE)
      assertEquals(52.0, point.latitude, 0.1 / METERS_PER_DEGREE)
    }
  }
}
