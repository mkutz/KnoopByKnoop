package com.knoopbyknoop.core

/**
 * The base map's big roads in neutral colours instead of orange and yellow, so the orange route is
 * the only orange line on the map, see `map-planning` "Quiet roads on the base map". Only the line
 * colours change; widths, names and number shields stay.
 */
object QuietRoads {

  /** A road layer of the base map, with its colour on the light and the dark map. */
  data class Layer(val id: String, val light: String, val dark: String)

  // On the light map, white roads with a clear grey edge and mid-grey motorways, so they show on
  // the pale land; on the dark map lighter than the 55 % grey side streets, motorways lightest.
  private const val MOTORWAY_LIGHT = "#BEC3BC"
  private const val MOTORWAY_DARK = "#C9CDCA"
  private const val ROAD_LIGHT = "#FFFFFF"
  private const val ROAD_DARK = "#AEB3AF"
  private const val MOTORWAY_CASING_LIGHT = "#737970"
  private const val ROAD_CASING_LIGHT = "#868C84"
  private const val CASING_DARK = "#121413"

  /**
   * The layers of OpenFreeMap's liberty and our dark variant of it: roads, bridges and tunnels of
   * motorways and their links, trunk and primary, secondary and tertiary roads and their links,
   * each with its casing.
   */
  val layers: List<Layer> =
    listOf("road_", "bridge_", "tunnel_").flatMap { kind ->
      listOf("motorway", "motorway_link").flatMap { road ->
        listOf(
          Layer("$kind$road", MOTORWAY_LIGHT, MOTORWAY_DARK),
          Layer("$kind${road}_casing", MOTORWAY_CASING_LIGHT, CASING_DARK),
        )
      } +
        listOf("trunk_primary", "secondary_tertiary", "link").flatMap { road ->
          listOf(
            Layer("$kind$road", ROAD_LIGHT, ROAD_DARK),
            Layer("$kind${road}_casing", ROAD_CASING_LIGHT, CASING_DARK),
          )
        }
    }

  /** The colour of the layer [id] on the light or [dark] map, `null` for other layers. */
  fun colorOf(id: String, dark: Boolean): String? =
    layers.firstOrNull { it.id == id }?.let { if (dark) it.dark else it.light }
}
