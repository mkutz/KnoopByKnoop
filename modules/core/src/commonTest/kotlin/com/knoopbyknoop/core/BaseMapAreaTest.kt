package com.knoopbyknoop.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Covers `network-sync` "Base map around the route" and "Base map requests" in the core. */
class BaseMapAreaTest {

  private val metersPerDegree = 6_371_008.8 * PI / 180

  /** A straight course east from 52° N 5° E, [kilometers] long. */
  private fun east(kilometers: Double, north: Double = 0.0): List<GeoPoint> {
    val latitude = 52.0 + north / metersPerDegree
    val degrees = kilometers * 1000 / (metersPerDegree * cos(latitude * PI / 180))
    return (0..100).map { GeoPoint(latitude, 5.0 + degrees * it / 100) }
  }

  @Test
  fun `Route planned at home`() {
    val area = assertNotNull(BaseMapArea.of(east(50.0)))

    assertEquals(14, area.detail.maxZoom)
    assertEquals(10, area.detail.minZoom)
    assertEquals(5, area.overview.minZoom)
    assertEquals(9, area.overview.maxZoom)
    assertTrue(area.tiles in 60..400, "${area.tiles} tiles")
    // A tile at zoom 14 is about 1.5 km wide here: the 1 km corridor takes one or two rows.
    assertTrue(area.detail.rings.size in 34..70, "${area.detail.rings.size} tiles at zoom 14")
  }

  @Test
  fun `A long route`() {
    val area = assertNotNull(BaseMapArea.of(east(3_000.0)))

    assertTrue(area.detail.maxZoom < 14, "zoom 14 left out")
    assertTrue(area.tiles <= BaseMapArea.MAX_TILES, "${area.tiles} tiles")
  }

  @Test
  fun `Starting away from the route`() {
    // The area depends only on the course: nothing else goes in.
    val first = assertNotNull(BaseMapArea.of(east(20.0)))
    val again = assertNotNull(BaseMapArea.of(east(20.0)))

    assertEquals(first, again)
    assertNotEquals(first.key, assertNotNull(BaseMapArea.of(east(20.0, north = 3000.0))).key)
  }

  @Test
  fun `the overview counts towards the tile limit`() {
    // At zoom 14 the corridor alone would fit 1,200 km, but not together with the overview.
    assertEquals(14, assertNotNull(BaseMapArea.of(east(1_195.0))).detail.maxZoom)
    val area = assertNotNull(BaseMapArea.of(east(1_200.0)))

    assertEquals(13, area.detail.maxZoom)
    assertTrue(area.tiles <= BaseMapArea.MAX_TILES, "${area.tiles} tiles")
    // The shape is made of zoom 13 tiles, twice as wide as those at zoom 14.
    val width = 360.0 / (1 shl 13)
    for (ring in area.detail.rings) {
      assertEquals(width * 0.96, ring[1].longitude - ring[0].longitude, 1e-9, "width of $ring")
      // Along the course at 52° N, the corridor reaching a few hundred metres north and south.
      assertTrue(ring[0].latitude < 52.01 && ring[2].latitude > 51.99, "latitudes of $ring")
    }
  }

  @Test
  fun `tiles of known places`() {
    assertEquals(8419, BaseMapArea.tileX(5.0, 14))
    assertEquals(5411, BaseMapArea.tileY(52.0, 14))
    assertEquals(0, BaseMapArea.tileX(-180.0, 3))
    assertEquals(7, BaseMapArea.tileX(179.9, 3))
    assertEquals(1, BaseMapArea.tileX(0.0, 1))
    assertEquals(1, BaseMapArea.tileY(0.0, 1))
    assertEquals(0, BaseMapArea.tileY(80.0, 2))
    assertEquals(3, BaseMapArea.tileY(-80.0, 2))
  }

  @Test
  fun `a point in the middle of a tile stores that tile at every detailed zoom`() {
    // The middle of tile 8419/5411 at zoom 14, about 1.5 km square: the 500 m corridor stays in it.
    val area = assertNotNull(BaseMapArea.of(listOf(GeoPoint(52.005174, 4.998779))))

    assertEquals(5, area.detail.tiles, "one tile at each of zooms 10 to 14")
    val ring = area.detail.rings.single()
    // The tile's square, 2% in from each side.
    val west = 4.988232
    val east = 5.009326
    val north = 52.011666
    val south = 51.998681
    val expected =
      listOf(
        GeoPoint(south, west),
        GeoPoint(south, east),
        GeoPoint(north, east),
        GeoPoint(north, west),
        GeoPoint(south, west),
      )
    assertEquals(expected.size, ring.size)
    expected.zip(ring).forEach { (want, got) ->
      assertEquals(want.latitude, got.latitude, 1e-6, "latitude of $got")
      assertEquals(want.longitude, got.longitude, 1e-6, "longitude of $got")
    }
    assertEquals(5, area.overview.tiles, "one tile at each of zooms 5 to 9")
    assertEquals(10, area.tiles)
  }

  @Test
  fun `the overview reaches 5 km around the course`() {
    val area = assertNotNull(BaseMapArea.of(listOf(GeoPoint(52.0, 5.0), GeoPoint(52.1, 5.2))))

    // 5 km in degrees, east and west at the course's middle latitude, 52.05° N.
    val ring = area.overview.rings.single()
    assertEquals(5, ring.size)
    assertEquals(ring.first(), ring.last())
    assertEquals(51.955034, ring.minOf { it.latitude }, 1e-6)
    assertEquals(52.144966, ring.maxOf { it.latitude }, 1e-6)
    assertEquals(4.926881, ring.minOf { it.longitude }, 1e-6)
    assertEquals(5.273119, ring.maxOf { it.longitude }, 1e-6)
    assertEquals(GeoPoint(ring[0].latitude, ring[2].longitude), ring[1])
    assertEquals(GeoPoint(ring[2].latitude, ring[0].longitude), ring[3])
    // One tile at each of zooms 5 to 8, at zoom 9 the box crosses from row 168 into 169.
    assertEquals(6, area.overview.tiles)
  }

  @Test
  fun `the corridor reaches 500 m to every side of the course`() {
    val course = east(30.0)
    val area = assertNotNull(BaseMapArea.of(course))
    val stored = area.detail.rings.map { tileOf(it, 14) }.toSet()

    for (point in course) {
      for ((north, east) in listOf(0 to 0, 480 to 0, -480 to 0, 0 to 480, 0 to -480)) {
        val latitude = point.latitude + north / metersPerDegree
        val longitude = point.longitude + east / (metersPerDegree * cos(point.latitude * PI / 180))
        val tile = BaseMapArea.tileX(longitude, 14) to BaseMapArea.tileY(latitude, 14)
        assertTrue(tile in stored, "$tile, $north m north and $east m east of $point")
      }
    }
    // Nothing beyond: every stored tile touches the corridor.
    val rows = stored.map { it.second }.toSet()
    assertTrue(rows.size <= 2, "rows $rows")
  }

  @Test
  fun `the counted detailed tiles are the corridor's tiles and the ones above them`() {
    val area = assertNotNull(BaseMapArea.of(east(50.0)))
    val atMax = area.detail.rings.map { tileOf(it, area.detail.maxZoom) }.toSet()

    val counted =
      (area.detail.minZoom..area.detail.maxZoom).sumOf { zoom ->
        val up = area.detail.maxZoom - zoom
        atMax.map { (x, y) -> x / (1 shl up) to y / (1 shl up) }.toSet().size
      }
    assertEquals(counted, area.detail.tiles)
    assertEquals(atMax.size, area.detail.rings.size, "each ring its own tile")
  }

  @Test
  fun `the key tells courses apart to the metre`() {
    fun keyOf(course: List<GeoPoint>) = assertNotNull(BaseMapArea.of(course)).key
    // Halfway between two stored values, safe from rounding.
    val course = listOf(GeoPoint(52.000005, 5.000005), GeoPoint(52.100005, 5.100005))

    // Less than a metre apart: the same.
    assertEquals(
      keyOf(course),
      keyOf(listOf(GeoPoint(52.000008, 5.000005), GeoPoint(52.100005, 5.100005))),
    )
    // A metre, the lowest byte of the stored value, and 256 units, only a higher byte.
    assertNotEquals(
      keyOf(course),
      keyOf(listOf(GeoPoint(52.000015, 5.000005), GeoPoint(52.100005, 5.100005))),
    )
    assertNotEquals(
      keyOf(course),
      keyOf(listOf(GeoPoint(52.000005, 5.000005), GeoPoint(52.100005, 5.102565))),
    )
    assertNotEquals(keyOf(course), keyOf(course.asReversed()))
  }

  /** The tile at [zoom] whose square [ring] is. */
  private fun tileOf(ring: List<GeoPoint>, zoom: Int): Pair<Int, Int> {
    val latitude = ring.map { it.latitude }.average()
    val longitude = ring.map { it.longitude }.average()
    return BaseMapArea.tileX(longitude, zoom) to BaseMapArea.tileY(latitude, zoom)
  }

  @Test
  fun `the shape as GeoJSON`() {
    val area = assertNotNull(BaseMapArea.of(east(5.0)))

    val json = area.overview.geoJson
    assertTrue(json.startsWith("""{"type":"MultiPolygon","coordinates":[[[["""), json)
    assertTrue(json.endsWith("]]]]}"), json)
  }

  @Test
  fun `no area without a course`() {
    assertNull(BaseMapArea.of(listOf()))
  }

  @Test
  fun `A hiking route`() {
    // Unlike path data, any course is loaded, whatever the network.
    val course = east(10.0)

    assertEquals(course, BaseMapSquares.courseToLoad(course))
  }

  @Test
  fun `Deleting the base map with a route planned`() {
    val course = east(10.0)

    assertNull(BaseMapSquares.courseToLoad(course, deletedFor = course))
    assertEquals(east(12.0), BaseMapSquares.courseToLoad(east(12.0), deletedFor = course))
  }
}
