package com.knoopbyknoop.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** The parts of the network the map is handed around the view, see [MapSquares]. */
class MapSquaresTest {

  // Squares are 1/16° high and wide: west is in the square of longitude index 80, east in 83.
  private val west = Knot(1, "01", NetworkType.CYCLING, 52.01, 5.01)
  private val east = Knot(2, "02", NetworkType.CYCLING, 52.01, 5.20)
  private val north = Knot(3, "03", NetworkType.CYCLING, 52.30, 5.01)

  private val graph =
    NetworkGraph(
      listOf(west, east, north),
      listOf(Connection(1, 2, 13_000), Connection(1, 3, 32_000)),
    )

  private val geometry =
    NetworkGeometry(
      graph,
      listOf(
        listOf(GeoPoint(52.01, 5.01), GeoPoint(52.01, 5.20)),
        listOf(
          GeoPoint(52.01, 5.01),
          // 30 m off the straight line, within the overview's tolerance.
          GeoPoint(52.10, 5.01044),
          GeoPoint(52.20, 5.01),
          GeoPoint(52.30, 5.01),
        ),
      ),
    )

  private val squares = MapSquares(geometry)

  private fun features(geoJson: String): List<JsonObject> =
    Json.parseToJsonElement(geoJson).jsonObject.getValue("features").jsonArray.map {
      it.jsonObject
    }

  private fun JsonObject.coordinates() =
    getValue("geometry").jsonObject.getValue("coordinates").jsonArray

  private fun JsonObject.property(name: String): String =
    getValue("properties").jsonObject.getValue(name).jsonPrimitive.content

  /** The square at [latitude] and [longitude] alone. */
  private fun only(latitude: Double, longitude: Double): SquareRange {
    val square = PathSquare.of(latitude, longitude)
    return SquareRange(
      square.latitudeIndex,
      square.longitudeIndex,
      square.latitudeIndex,
      square.longitudeIndex,
    )
  }

  @Test
  fun `a connection crossing squares is in each of them as a whole`() {
    val crossed =
      (80..83).map { longitudeIndex -> SquareRange(832, longitudeIndex, 832, longitudeIndex) }

    crossed.forEach { range ->
      // The western square also has the connection to the north, of four points.
      val lines = features(squares.connections(range)).filter { it.coordinates().size == 2 }
      assertEquals(1, lines.size, "the whole connection from west to east in $range")
    }
  }

  @Test
  fun `a connection is handed over once however many squares of the view it touches`() {
    val lines = features(squares.connections(SquareRange(832, 80, 836, 83)))

    assertEquals(listOf(2, 4), lines.map { it.coordinates().size })
  }

  @Test
  fun `a view away from the network gets nothing`() {
    val empty = SquareRange(800, 10, 801, 11)

    assertEquals(0, features(squares.connections(empty)).size)
    assertEquals(0, features(squares.knots(empty)).size)
  }

  @Test
  fun `knots are in the square they are signposted in`() {
    val knots = features(squares.knots(only(52.01, 5.20)))

    assertEquals(listOf("02"), knots.map { it.property("ref") })
    assertEquals(listOf("2"), knots.map { it.property("id") })
  }

  @Test
  fun `the squares around a view reach one square beyond it on each side`() {
    val around = MapSquares.around(GeoPoint(52.01, 5.01), GeoPoint(52.30, 5.20))

    assertEquals(SquareRange(831, 79, 837, 84), around)
    assertEquals(true, SquareRange(832, 80, 836, 83) in around)
    assertEquals(false, SquareRange(832, 80, 838, 83) in around)
  }

  @Test
  fun `the overview has every connection merged into a quarter degree and simplified`() {
    val overview = features(buildString { MapFeatures.overview(geometry, this) })

    // Both connections start at the western knot, so they share a quarter degree.
    val lines = overview.single().coordinates()
    assertEquals(2, lines.size)
    assertEquals(
      listOf(2, 2),
      lines.map { it.jsonArray.size },
      "courses within 50 m of a straight line as two points",
    )
  }
}
