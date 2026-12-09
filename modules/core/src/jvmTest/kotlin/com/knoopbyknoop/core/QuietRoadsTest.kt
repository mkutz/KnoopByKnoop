package com.knoopbyknoop.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class QuietRoadsTest {

  private val layers: Map<String, JsonObject> =
    Json.parseToJsonElement(File("../../map-styles/liberty-dark.json").readText())
      .jsonObject
      .getValue("layers")
      .jsonArray
      .map { it.jsonObject }
      .associateBy { it.getValue("id").jsonPrimitive.content }

  @Test
  fun `every quiet road is a line of the dark map`() {
    for (layer in QuietRoads.layers) {
      val style = layers[layer.id]
      assertTrue(style != null, "${layer.id} is missing")
      assertEquals("line", style.getValue("type").jsonPrimitive.content, layer.id)
    }
  }

  // Scenario: Route along a motorway in the dark
  @Test
  fun `no orange or yellow line is left on the dark map once the roads are quiet`() {
    val warm = Regex("""hsla?\((\d+),\s*(\d+)%""")
    val left = layers.filter { (id, layer) ->
      layer.getValue("type").jsonPrimitive.content == "line" &&
        QuietRoads.colorOf(id, dark = true) == null &&
        warm.findAll(layer["paint"]?.jsonObject?.get("line-color").toString()).any {
          val (hue, saturation) = it.destructured
          hue.toInt() in 20..60 && saturation.toInt() >= 40
        }
    }
    assertEquals(setOf(), left.keys)
  }

  @Test
  fun `motorways stay a touch darker than the other big roads on the light map`() {
    assertEquals("#BEC3BC", QuietRoads.colorOf("road_motorway", dark = false))
    assertEquals("#FFFFFF", QuietRoads.colorOf("road_trunk_primary", dark = false))
    assertEquals(null, QuietRoads.colorOf("road_minor", dark = false))
  }
}
