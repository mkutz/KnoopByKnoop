package com.knoopbyknoop.core

/**
 * A kind of place useful on a ride, drawn from the base map's `poi` layer with its own icon, see
 * `map-planning` "Places useful on a ride".
 *
 * @property key the kind's name in the map image name, see [iconName]
 * @property colour the kind's colour as ARGB: of its filled disc on both maps, and of its dot, ring
 *   and icon close to the route on the light map
 * @property darkColour a lighter tint of [colour] for its dot, ring and icon close to the route on
 *   the dark map
 * @property matches the OpenMapTiles `class` and the `subclass` values it covers per class
 */
enum class PlaceKind(
  val key: String,
  val colour: Long,
  val darkColour: Long,
  val matches: Map<String, Set<String>>,
) {
  FOOD(
    "food",
    0xFFB0268C,
    0xFFE37BCB,
    mapOf(
      "restaurant" to setOf("restaurant"),
      "cafe" to setOf("cafe"),
      "fast_food" to setOf("fast_food"),
      "bar" to setOf("bar"),
      "beer" to setOf("pub", "biergarten"),
      "ice_cream" to setOf("ice_cream"),
    ),
  ),
  SUPERMARKET("supermarket", 0xFF7A3E9D, 0xFFB994DB, mapOf("grocery" to setOf("supermarket"))),
  BICYCLE("bicycle", 0xFF8A5A2B, 0xFFCF9C6B, mapOf("bicycle" to setOf("bicycle"))),
  RAILWAY("railway", 0xFFA58A00, 0xFFE0C34A, mapOf("railway" to setOf("station", "halt"))),
  WATER(
    "water",
    0xFF00897B,
    0xFF4CC7B8,
    mapOf("drinking_water" to setOf("drinking_water"), "toilets" to setOf("toilets")),
  ),
  /** Campsites, not those for motorhomes only (`caravan_site`). */
  CAMPSITE("campsite", 0xFF5E6E1A, 0xFFB5C46A, mapOf("campsite" to setOf("camp_site"))),
  /** Hotels and guest houses, not holiday homes (`chalet`). */
  LODGING(
    "lodging",
    0xFF4B3FB5,
    0xFFA79DF2,
    mapOf("lodging" to setOf("hotel", "motel", "hostel", "guest_house")),
  );

  /** All subclasses of this kind, whatever their class. */
  private val subclasses: Set<String> by lazy { matches.values.flatten().toSet() }

  /** The name of this kind's outlined icon close to the route in the map style. */
  val iconName: String
    get() = iconName(PlaceLook.CLOSE)

  /** The name of this kind's image in [look] in the map style. */
  fun iconName(look: PlaceLook): String = look.prefix + key

  companion object {
    /** The first zoom with places, as dots, where the tiles have all of them. */
    const val MIN_ZOOM = 14.0

    /** The first zoom with the places' outlined icons instead of dots. */
    const val OUTLINE_ZOOM = 15.0

    /** The first zoom with the places' names. */
    const val NAME_ZOOM = 16.0

    /** The id of the map layer with the places' dots, from [MIN_ZOOM] to [OUTLINE_ZOOM]. */
    const val DOTS_LAYER_ID = "places-dots"

    /** The id of the map layer with the places' icons, from [OUTLINE_ZOOM] to [NAME_ZOOM]. */
    const val LAYER_ID = "places"

    /**
     * The id of the map layer with the places' icons and names, from [NAME_ZOOM]. A layer of its
     * own, as the map's zoom decides a layer's zoom range, while a zoom step in the text is
     * evaluated at the tile's zoom, a level late with the base map's 512-pixel tiles.
     */
    const val NAMED_LAYER_ID = "places-named"

    /**
     * How many zooms later the places away from the route, and all places without a route, take
     * each step than those close to it, so they do not bury the network in town centres, see
     * `map-planning` "Places useful on a ride".
     */
    const val AWAY_ZOOM_SHIFT = 1.0

    /**
     * The place layers, back to front: per zoom range one for the places away from the route, in
     * grey, and above them one for those close to it, in colour, so close places are placed first
     * where places collide. The away layers start [AWAY_ZOOM_SHIFT] later.
     */
    val layers: List<PlaceLayer> =
      listOf(false, true).flatMap { close ->
        val shift = if (close) 0.0 else AWAY_ZOOM_SHIFT
        listOf(
          PlaceLayer(
            DOTS_LAYER_ID,
            MIN_ZOOM + shift,
            OUTLINE_ZOOM + shift,
            named = false,
            dot = true,
            close,
          ),
          PlaceLayer(
            LAYER_ID,
            OUTLINE_ZOOM + shift,
            NAME_ZOOM + shift,
            named = false,
            dot = false,
            close,
          ),
          PlaceLayer(NAMED_LAYER_ID, NAME_ZOOM + shift, 24.0, named = true, dot = false, close),
        )
      }

    /** The ids of all [layers], for a tap on a place. */
    val layerIds: List<String>
      get() = layers.map { it.id }

    /** How long a detour there and back to a place close to the route takes at most. */
    private const val DETOUR_MINUTES = 5.0

    /** The speeds assumed for the detour, as for ferries, see `knot-navigation`. */
    private const val CYCLING_KILOMETERS_PER_HOUR = 16.0
    private const val HIKING_KILOMETERS_PER_HOUR = 4.5

    /** How much longer the way to a place is than the straight line. */
    private const val DETOUR_FACTOR = 1.3

    /**
     * How far from the route's course a place is close to it, see `map-planning` "Places useful on
     * a ride": the straight-line distance of a detour there and back of [DETOUR_MINUTES].
     */
    fun closeMeters(network: NetworkType): Double {
      val kilometersPerHour =
        when (network) {
          NetworkType.CYCLING -> CYCLING_KILOMETERS_PER_HOUR
          NetworkType.HIKING -> HIKING_KILOMETERS_PER_HOUR
        }
      return kilometersPerHour * 1000 / 60 * DETOUR_MINUTES / 2 / DETOUR_FACTOR
    }

    /**
     * The filter of [layer] for the route's [closeLine] (a GeoJSON geometry, see
     * [MapFeatures.closeLine]), or `null` without a route: the places of any kind, and of them
     * those within [closeMeters] of the line for a close layer and the others for a grey one.
     */
    fun filter(layer: PlaceLayer, closeLine: String?, network: NetworkType): String {
      if (closeLine == null) return if (layer.close) NOTHING else placesFilter
      val operator = if (layer.close) "<" else ">="
      return """["all", $placesFilter, ["$operator", ["distance", $closeLine], ${closeMeters(network)}]]"""
    }

    /** The source layer of the base map's places. */
    const val SOURCE_LAYER = "poi"

    /** The base map's layers that draw places in its own style. */
    val BASE_MAP_LAYERS = listOf("poi_r1", "poi_r7", "poi_r20", "poi_transit")

    /** The kind of a [MapPlace.kindKey], `null` for none. */
    fun ofKey(kindKey: String?): PlaceKind? =
      entries.firstOrNull { it.key == kindKey }
        ?: WATER.takeIf { kindKey == "drinking_water" || kindKey == "toilets" }

    /**
     * The OpenStreetMap keys the tiles' subclasses come from: a subclass is the value of one of
     * them, e.g. `amenity=restaurant` or `tourism=camp_site`.
     */
    private val OSM_KEYS = listOf("amenity", "shop", "railway", "tourism")

    /**
     * The kind of an OpenStreetMap object with [tags], `null` for other places: the same places the
     * map highlights, for the place details the pipeline publishes, see `network-data` "Published
     * place details".
     */
    fun ofTags(tags: Map<String, String>): PlaceKind? = OSM_KEYS.firstNotNullOfOrNull { key ->
      tags[key]?.let { value -> entries.firstOrNull { kind -> kind.subclasses.contains(value) } }
    }

    /** The kind of a place with the tiles' [className] and [subclass], `null` for other places. */
    fun of(className: String?, subclass: String?): PlaceKind? = entries.firstOrNull {
      subclass in it.matches[className].orEmpty()
    }

    private fun quoted(value: String) = "\"$value\""

    private fun list(values: Iterable<String>) = values.joinToString(", ", "[", "]") { quoted(it) }

    /** True for a place of any kind. */
    private val anyKind: String
      get() {
        val conditions =
          entries
            .flatMap { it.matches.entries }
            .groupBy({ it.key }, { it.value })
            .map { (className, subclasses) ->
              """["all", ["==", ["get", "class"], ${quoted(className)}], """ +
                """["match", ["get", "subclass"], ${list(subclasses.flatten().sorted())}, true, false]]"""
            }
        return """["any", ${conditions.joinToString(", ")}]"""
      }

    /** The filter of the places layer: points of any kind. */
    val placesFilter: String
      get() =
        """["all", ["match", ["geometry-type"], ["MultiPoint", "Point"], true, false], $anyKind]"""

    /**
     * The filter to combine with each of the [BASE_MAP_LAYERS]' own filters, so they leave our
     * kinds out.
     */
    val notPlacesFilter: String
      get() = """["!", $anyKind]"""

    /**
     * A filter that matches no feature, in a form every MapLibre accepts: MapLibre iOS takes
     * neither a bare `false` nor a comparison of two literals.
     */
    private const val NOTHING = """["has", "knoop-none"]"""

    /** The icon image per place, by class, in [look]. */
    fun placesIcon(look: PlaceLook): String {
      val cases = entries.flatMap { kind ->
        kind.matches.keys.map { "${quoted(it)}, ${quoted(kind.iconName(look))}" }
      }
      return """["match", ["get", "class"], ${cases.joinToString(", ")}, ""]"""
    }

    /** The icon image per place, by class, in the look of [layer]. */
    fun placesIcon(layer: PlaceLayer): String = placesIcon(layer.look)

    /** The text per place in the [NAMED_LAYER_ID]: its local name. */
    val placesText: String
      get() = """["coalesce", ["get", "name"], ""]"""
  }
}

/**
 * How a place is drawn, see `map-planning` "Places useful on a ride", with the prefix of its
 * images' names in the map style.
 */
enum class PlaceLook(val prefix: String) {
  /** A grey dot, away from the route at zoom 14. */
  GREY_DOT("place-dot-grey-"),
  /** A dot in the kind's colour, close to the route at zoom 14. */
  DOT("place-dot-"),
  /** A disc with a grey ring and icon, away from the route. */
  GREY("place-grey-"),
  /** A disc with ring and icon in the kind's colour, close to the route. */
  CLOSE("place-"),
  /** Filled in the kind's colour, while its card shows. */
  CHOSEN("place-chosen-"),
}

/**
 * One of [PlaceKind.layers]: its [id] (with `-close` for [close] places), its zoom range, and
 * whether it shows names and draws dots.
 */
data class PlaceLayer(
  private val baseId: String,
  val minZoom: Double,
  val maxZoom: Double,
  val named: Boolean,
  val dot: Boolean,
  val close: Boolean,
) {
  val id: String
    get() = if (close) "$baseId-close" else baseId

  val look: PlaceLook
    get() =
      when {
        dot && close -> PlaceLook.DOT
        dot -> PlaceLook.GREY_DOT
        close -> PlaceLook.CLOSE
        else -> PlaceLook.GREY
      }
}

/**
 * A highlighted place under a tap, as the map's tiles have it, see `map-planning` "Tapping a place
 * on the map".
 *
 * @property name the place's local name, `null` without one
 * @property subclass the tiles' subclass, which tells drinking water from toilets
 * @property featureId the tiles' id of its feature, which names its OpenStreetMap object, see
 *   [PlaceFile.nodeFeatureId]; `null` if the tile has none
 */
data class MapPlace(
  val position: GeoPoint,
  val name: String?,
  val kind: PlaceKind,
  val subclass: String,
  val featureId: Long? = null,
) {

  /**
   * What the place is, for its name in the app's language when it has none: `food`, `supermarket`,
   * `bicycle`, `railway`, `drinking_water`, `toilets`, `campsite` or `lodging`.
   */
  val kindKey: String
    get() = if (kind == PlaceKind.WATER) subclass else kind.key

  companion object {
    /** The place of a tapped map feature, `null` if it is none of the highlighted kinds. */
    fun of(
      latitude: Double,
      longitude: Double,
      name: String?,
      className: String?,
      subclass: String?,
      featureId: Long? = null,
    ): MapPlace? {
      val kind = PlaceKind.of(className, subclass) ?: return null
      return MapPlace(
        GeoPoint(latitude, longitude),
        name?.ifBlank { null },
        kind,
        subclass!!,
        featureId,
      )
    }
  }
}
