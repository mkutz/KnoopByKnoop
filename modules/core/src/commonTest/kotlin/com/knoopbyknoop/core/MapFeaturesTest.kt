package com.knoopbyknoop.core

import com.knoopbyknoop.core.TestNetwork.graph
import com.knoopbyknoop.core.TestNetwork.knot12
import com.knoopbyknoop.core.TestNetwork.knot30
import com.knoopbyknoop.core.TestNetwork.knot45
import com.knoopbyknoop.core.TestNetwork.knot7
import kotlin.math.roundToLong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** The GeoJSON layers and lists the apps draw the planner from, see [MapFeatures]. */
class MapFeaturesTest {

  private val session = PlanningSession.start(graph)

  private fun features(geoJson: String): List<JsonObject> =
    Json.parseToJsonElement(geoJson).jsonObject.getValue("features").jsonArray.map {
      it.jsonObject
    }

  private fun JsonObject.property(name: String): String =
    getValue("properties").jsonObject.getValue(name).jsonPrimitive.content

  private fun JsonObject.type(): String =
    getValue("geometry").jsonObject.getValue("type").jsonPrimitive.content

  /** The geometry's coordinates, longitude first, in microdegrees. */
  private fun JsonObject.coordinates(): List<List<Long>> {
    val coordinates = getValue("geometry").jsonObject.getValue("coordinates").jsonArray
    val points = if (type() == "Point") listOf(coordinates) else coordinates.map { it.jsonArray }
    return points.map { point -> point.map { (it.jsonPrimitive.double * 1e6).roundToLong() } }
  }

  /** [point] as in [coordinates]. */
  private fun position(point: GeoPoint) =
    listOf(point.longitude, point.latitude).map { (it * 1e6).roundToLong() }

  private fun position(knot: Knot) = position(GeoPoint(knot.latitude, knot.longitude))

  @Test
  fun `waypoint markers stand at their knots with their position and whether they are route points`() {
    val point = TestNetwork.pointOn(knot30, knot45, 0.5)
    val markers = features(MapFeatures.waypoints(session.tap(knot12).tap(knot30).placed(point)))

    assertEquals(listOf("Point", "Point", "Point"), markers.map { it.type() })
    assertEquals(
      listOf(position(knot12), position(knot30), position(point)),
      markers.map { it.coordinates().single() },
    )
    assertEquals(listOf("0", "1", "2"), markers.map { it.property("position") })
    assertEquals(listOf("false", "false", "true"), markers.map { it.property("point") })
  }

  @Test
  fun `route knot markers stand at their knots with their number and whether they are route points`() {
    val point = TestNetwork.pointOn(knot12, knot30, 0.5)
    val markers = features(MapFeatures.routeKnotsLayer(session.startAt(point).tap(knot30)))

    assertEquals(
      listOf(position(point), position(knot30)),
      markers.map { it.coordinates().single() },
    )
    assertEquals(listOf("", "30"), markers.map { it.property("ref") })
    assertEquals(listOf("true", "false"), markers.map { it.property("point") })
  }

  @Test
  fun `knot numbers are written as JSON strings whatever they hold`() {
    val odd = Knot(1, "a\"b\\c\u0001d", NetworkType.CYCLING, 52.0, 5.0)

    val knots = features(MapFeatures.knots(NetworkGraph(listOf(odd), listOf())))

    assertEquals("a\"b\\c\u0001d", knots.single().property("ref"))
    // Strict JSON readers, as on the phones, refuse a control character as it is.
    assertTrue("\"a\\\"b\\\\c\\u0001d\"" in MapFeatures.knots(NetworkGraph(listOf(odd), listOf())))
    assertEquals("1", knots.single().property("id"))
  }

  @Test
  fun `coordinates are longitude first with six decimals also west and south`() {
    val line = listOf(GeoPoint(-33.5, -70.123456), GeoPoint(-0.5, -0.000001), GeoPoint(52.09, 5.12))

    val json = MapFeatures.legAhead(line)

    assertTrue(
      "[[-70.123456,-33.500000],[-0.000001,-0.500000],[5.120000,52.090000]]" in json,
      json,
    )
  }

  @Test
  fun `the leg ahead is a line along its course and off bridges without geometry`() {
    val course = listOf(GeoPoint(52.09, 5.12), GeoPoint(52.08, 5.16), GeoPoint(52.11, 5.19))

    val ahead = features(MapFeatures.legAhead(course)).single()

    assertEquals("LineString", ahead.type())
    assertEquals(course.map(::position), ahead.coordinates())
    assertEquals("false", ahead.property("bridge"))
    assertEquals(listOf(), features(MapFeatures.legAhead(null)))
  }

  @Test
  fun `the arrows ahead are points turned from east to their bearing with their level`() {
    val arrows =
      listOf(
        LegArrow(GeoPoint(52.09, 5.12), bearing = 0.0, level = 1),
        LegArrow(GeoPoint(52.08, 5.16), bearing = 45.0, level = 0),
      )

    val features = features(MapFeatures.legArrows(arrows))

    assertEquals(listOf("Point", "Point"), features.map { it.type() })
    assertEquals(listOf(270.0, 315.0), features.map { it.property("rotate").toDouble() })
    assertEquals(listOf("1", "0"), features.map { it.property("level") })
    assertEquals(listOf(), features(MapFeatures.legArrows(listOf())))
  }

  @Test
  fun `the ridden route is a line per ridden course without single points`() {
    val first = listOf(GeoPoint(52.09, 5.12), GeoPoint(52.08, 5.16))
    val second = listOf(GeoPoint(52.08, 5.16), GeoPoint(52.11, 5.19), GeoPoint(52.10, 5.15))

    val ridden =
      features(MapFeatures.riddenRoute(listOf(first, listOf(GeoPoint(52.0, 5.0)), second)))

    assertEquals(listOf(first, second).map { it.map(::position) }, ridden.map { it.coordinates() })
    assertEquals(listOf("false", "false"), ridden.map { it.property("bridge") })
    assertEquals(listOf(), features(MapFeatures.riddenRoute(listOf())))
  }

  @Test
  fun `route point ways run from the point to the course and tell straight lines apart`() {
    val straight = TestNetwork.pointOn(knot12, knot30, 0.25, wayMeters = 320)
    val alongPaths =
      TestNetwork.pointOn(knot30, knot45, 0.5, wayMeters = 200).let {
        it.copy(routePoint = it.routePoint!!.copy(straight = true))
      }
    val onTheCourse = TestNetwork.pointOn(knot7, knot45, 0.5)
    val planned = session.startAt(straight).tap(knot30).placed(alongPaths).placed(onTheCourse)
    assertEquals(3, planned.waypoints.count { it.isRoutePoint }, "${planned.waypoints}")

    val ways = features(MapFeatures.routePointWays(planned))

    assertEquals(
      listOf(straight, alongPaths).map { point -> point.routePoint!!.way.map(::position) },
      ways.map { it.coordinates() },
      "none for the point on the course",
    )
    assertEquals(listOf("false", "true"), ways.map { it.property("straight") })
  }

  @Test
  fun `the start of a round trip passed on the way shows as the round trip`() {
    // 7 → 30 → 45 → 12 → 7, where 45 → 12 passes 7.
    val roundTrip = PlanningSession.start(graph, listOf(knot7, knot30, knot45, knot12, knot7))

    val sevens = MapFeatures.routeKnots(roundTrip).filter { it.knot == knot7 }

    assertEquals(
      listOf(KnotRole.START, KnotRole.ROUND_TRIP, KnotRole.END),
      sevens.map { it.role },
    )
  }

  @Test
  fun `a single waypoint is the route's only knot`() {
    val started = session.tap(knot12)

    assertEquals(listOf(RouteKnot(knot12, KnotRole.START)), MapFeatures.routeKnots(started))
    assertEquals(listOf(RouteKnot(knot12, KnotRole.START)), MapFeatures.routeKnotMarkers(started))
  }

  @Test
  fun `each leg in the route list has its own length and passed knots`() {
    // 12 → 45 rides 12 – 7 – 45 (1500 m + 2000 m), 45 → 30 is direct (3000 m).
    val items = MapFeatures.routeList(PlanningSession.start(graph, listOf(knot12, knot45, knot30)))

    assertEquals(
      listOf(
        RouteListItem.Leg(knot12, knot45, 3500, listOf(RouteListItem.Passed(knot7, 1500))),
        RouteListItem.Leg(knot45, knot30, 3000, listOf()),
      ),
      items.filterIsInstance<RouteListItem.Leg>(),
    )
  }

  @Test
  fun `the close line follows the course and not the straight line between the knots`() {
    val bent =
      NetworkGeometry(
        graph,
        graph.connections.map { connection ->
          val from = graph.knots.getValue(connection.fromId)
          val to = graph.knots.getValue(connection.toId)
          listOf(
            GeoPoint(from.latitude, from.longitude),
            // About 110 m off the straight line, well beyond the simplification's 20 m.
            GeoPoint(
              (from.latitude + to.latitude) / 2 + 0.001,
              (from.longitude + to.longitude) / 2,
            ),
            GeoPoint(to.latitude, to.longitude),
          )
        },
      )

    val line = MapFeatures.closeLine(PlanningSession.start(graph, listOf(knot12, knot30)), bent)!!
    val points = Json.parseToJsonElement(line).jsonObject.getValue("coordinates").jsonArray

    assertEquals(3, points.single().jsonArray.size, "12, bend, 30")
  }
}
