package com.knoopbyknoop.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail

/**
 * The network map layers of real areas as recorded from the version before
 * `stream-map-layers-to-files`, in `src/jvmTest/resources/map-layers/<area>-<layer>.geojson`; a
 * missing file is recorded and the test fails. Built as a whole `String` and written into an
 * `Appendable`, as Android writes them into the cached files.
 */
class MapLayersTest {

  private val layers = File("src/jvmTest/resources/map-layers")

  @Test
  fun `Same layers as before`() {
    for (name in listOf("rhine-luelsdorf", "veluwe-43")) {
      val area = RealArea.load(name)
      assertLayer("$name-knots", MapFeatures.knots(area.graph))
      assertLayer(
        "$name-lines",
        MapFeatures.connections(NetworkGeometry.straightLines(area.graph)),
      )
      assertLayer("$name-courses", MapFeatures.connections(area.geometry))
      val straight = NetworkGeometry.straightLines(area.graph)
      assertLayer("$name-knots", buildString { MapFeatures.knots(area.graph, this) })
      assertLayer("$name-lines", buildString { MapFeatures.connections(straight, this) })
      assertLayer("$name-courses", buildString { MapFeatures.connections(area.geometry, this) })
    }
  }

  private fun assertLayer(name: String, built: String) {
    val file = layers.resolve("$name.geojson")
    if (!file.exists()) {
      file.parentFile.mkdirs()
      file.writeText(built, Charsets.UTF_8)
      fail("Recorded ${file.path}; review it and run the test again")
    }
    assertEquals(file.readText(Charsets.UTF_8), built, name)
  }
}
