package com.knoopbyknoop.core

import com.knoopbyknoop.core.TestNetwork.graph
import com.knoopbyknoop.core.TestNetwork.knot12
import com.knoopbyknoop.core.TestNetwork.knot30
import com.knoopbyknoop.core.TestNetwork.knot45
import com.knoopbyknoop.core.TestNetwork.knot7
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Covers the route's line the map measures places against, see `map-planning` "Places useful on a
 * ride".
 */
class CloseLineTest {

  private val geometry =
    NetworkGeometry(
      graph,
      graph.connections.map { connection ->
        val from = graph.knots.getValue(connection.fromId)
        val to = graph.knots.getValue(connection.toId)
        listOf(GeoPoint(from.latitude, from.longitude), GeoPoint(to.latitude, to.longitude))
      },
    )

  @Test
  fun `no line without a route`() {
    assertNull(MapFeatures.closeLine(PlanningSession.start(graph, listOf(knot12)), geometry))
  }

  @Test
  fun `one line per leg`() {
    val line =
      MapFeatures.closeLine(PlanningSession.start(graph, listOf(knot12, knot45)), geometry)!!
    val json = Json.parseToJsonElement(line).jsonObject

    assertEquals("MultiLineString", json.getValue("type").jsonPrimitive.content)
    assertEquals(1, json.getValue("coordinates").jsonArray.size)
  }

  // Requirement: No waypoint twice in a row
  @Test
  fun `a leg from a knot to itself gets no line`() {
    val route = Route.plan(listOf(knot12, knot12, knot45), ShortestPathRouter(graph))
    val line = MapFeatures.closeLine(route.legs, graph, geometry)!!
    val lines = Json.parseToJsonElement(line).jsonObject.getValue("coordinates").jsonArray

    assertEquals(1, lines.size)
    assertTrue(lines.all { it.jsonArray.size >= 2 })
  }

  @Test
  fun `only legs without length give no line at all`() {
    val route = Route.plan(listOf(knot12, knot12), ShortestPathRouter(graph))

    assertNull(MapFeatures.closeLine(route.legs, graph, geometry))
  }

  // Scenario: Colours follow the route
  @Test
  fun `Colours follow the route - another route gives another line`() {
    val before =
      MapFeatures.closeLine(PlanningSession.start(graph, listOf(knot12, knot30)), geometry)
    val after = MapFeatures.closeLine(PlanningSession.start(graph, listOf(knot12, knot7)), geometry)

    assertNotEquals(before, after)
  }

  /** A course of 150 km winding east, a point every 30 m. */
  private val winding =
    (0..5000).map { step ->
      val east = step * 30.0
      GeoPoint(50.8 + 200 * sin(step / 15.0) / 111_320, 7.0 + east / 70_400)
    }

  @Test
  fun `the simplified line stays within 20 m of the course`() {
    val simplified = MapFeatures.simplified(winding)

    assertTrue(simplified.size < 3000, "${simplified.size} points")
    for (point in winding) {
      val meters =
        simplified.zipWithNext().minOf { (from, to) ->
          distanceToLine(point.latitude, point.longitude, from, to)
        }
      assertTrue(
        meters <= MapFeatures.CLOSE_LINE_TOLERANCE_METERS + 0.01,
        "$point is $meters m off",
      )
    }
  }
}
