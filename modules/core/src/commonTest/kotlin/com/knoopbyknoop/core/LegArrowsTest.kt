package com.knoopbyknoop.core

import kotlin.test.Test
import kotlin.test.assertEquals

class LegArrowsTest {

  private val start = GeoPoint(51.0, 7.0)

  /** A line due east of [start], [meters] long. */
  private fun eastward(meters: Double) =
    Polyline(listOf(start, GeoPoint(51.0, 7.0 + meters / (111_320.0 * 0.62932))))

  @Test
  fun `an arrow every 20 m beyond the cut and none at the end`() {
    val line = eastward(100.0)

    val arrows = LegArrows.along(line, 30.0)

    assertEquals(listOf(40.0, 60.0, 80.0), arrows.map { distanceMeters(start, it.point).round() })
  }

  @Test
  fun `each zoom step out shows every other arrow`() {
    assertEquals(
      listOf(7, 0, 1, 0, 2, 0, 1, 0, 3, 0, 1),
      (0..10).map { LegArrows.levelOf(it) },
    )
    assertEquals(7, LegArrows.levelOf(1024))
  }

  @Test
  fun `the arrows show from zoom 17 less their level`() {
    assertEquals(
      """["step", ["zoom"], ["case", [">=", ["get", "level"], 7], 1, 0], """ +
        """11, ["case", [">=", ["get", "level"], 6], 1, 0], """ +
        """12, ["case", [">=", ["get", "level"], 5], 1, 0], """ +
        """13, ["case", [">=", ["get", "level"], 4], 1, 0], """ +
        """14, ["case", [">=", ["get", "level"], 3], 1, 0], """ +
        """15, ["case", [">=", ["get", "level"], 2], 1, 0], """ +
        """16, ["case", [">=", ["get", "level"], 1], 1, 0], 17, 1]""",
      LegArrows.OPACITY,
    )
  }

  @Test
  fun `the arrows point along the course and a line without length has none`() {
    val arrows = LegArrows.along(eastward(50.0), 0.0)

    assertEquals(listOf(90.0, 90.0), arrows.map { it.bearing.round() })
    assertEquals(listOf(), LegArrows.along(Polyline(listOf(start, start)), 0.0))
  }

  private fun Double.round() = kotlin.math.round(this)
}
