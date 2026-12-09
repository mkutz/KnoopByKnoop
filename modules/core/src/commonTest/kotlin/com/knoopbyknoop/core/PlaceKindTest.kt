package com.knoopbyknoop.core

import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonPrimitive

class PlaceKindTest {

  /** A place in the base map's tiles. */
  private data class Place(
    val className: String,
    val subclass: String,
    val geometry: String = "Point",
    val name: String? = null,
    /** Its distance from the route's line, what the `distance` operator gives. */
    val metersFromRoute: Double = 0.0,
  )

  /** Evaluates the few MapLibre expressions the place filters use, for [place] at [zoom]. */
  private fun evaluate(expression: JsonElement, place: Place, zoom: Double = 15.0): Any? {
    if (expression is JsonPrimitive) {
      return expression.booleanOrNull ?: expression.content.toDoubleOrNull() ?: expression.content
    }
    val array = expression as JsonArray
    val operator = array[0].jsonPrimitive.content
    fun argument(index: Int) = evaluate(array[index], place, zoom)
    return when (operator) {
      "all" -> array.drop(1).all { evaluate(it, place, zoom) == true }
      "any" -> array.drop(1).any { evaluate(it, place, zoom) == true }
      "!" -> argument(1) != true
      "==" -> argument(1) == argument(2)
      "<" -> (argument(1) as Double) < (argument(2) as Double)
      ">=" -> (argument(1) as Double) >= (argument(2) as Double)
      "distance" -> place.metersFromRoute
      "get" ->
        when (array[1].jsonPrimitive.content) {
          "class" -> place.className
          "subclass" -> place.subclass
          "name" -> place.name
          else -> null
        }
      "has" -> false
      "geometry-type" -> place.geometry
      "zoom" -> zoom
      "coalesce" -> array.drop(1).firstNotNullOfOrNull { evaluate(it, place, zoom) }
      "step" -> {
        val input = argument(1) as Double
        var result = argument(2)
        for (index in 3 until array.size step 2) {
          if (input >= (argument(index) as Double)) result = argument(index + 1)
        }
        result
      }
      "match" -> {
        val input = argument(1)
        for (index in 2 until array.size - 1 step 2) {
          val label = array[index]
          val labels =
            if (label is JsonArray) label.map { it.jsonPrimitive.content }
            else listOf(label.jsonPrimitive.content)
          if (input in labels) return argument(index + 1)
        }
        argument(array.size - 1)
      }
      else -> error("Unsupported operator $operator")
    }
  }

  private fun shown(place: Place) =
    evaluate(Json.parseToJsonElement(PlaceKind.placesFilter), place) == true

  private fun icon(place: Place, look: PlaceLook = PlaceLook.CLOSE) =
    evaluate(Json.parseToJsonElement(PlaceKind.placesIcon(look)), place)

  /** A route's line, as the map gets it; the test's `distance` takes the place's own distance. */
  private val line = """{"type":"LineString","coordinates":[[7.13,50.8],[7.17,50.83]]}"""

  /** The ids of the place layers that show [place] for a route with [line] on [network]. */
  private fun layersShowing(place: Place, line: String?, network: NetworkType) =
    PlaceKind.layers
      .filter {
        val filter = Json.parseToJsonElement(PlaceKind.filter(it, line, network))
        evaluate(filter, place) == true
      }
      .map { it.id }

  /** The ids of the layers that draw [place] at [zoom]. */
  private fun shownAt(place: Place, line: String?, zoom: Double): List<String> {
    val zoomed = PlaceKind.layers.filter { zoom >= it.minZoom && zoom < it.maxZoom }.map { it.id }
    return layersShowing(place, line, NetworkType.CYCLING).filter { it in zoomed }
  }

  private val town =
    mapOf(
      Place("restaurant", "restaurant") to PlaceKind.FOOD,
      Place("cafe", "cafe") to PlaceKind.FOOD,
      Place("fast_food", "fast_food") to PlaceKind.FOOD,
      Place("bar", "bar") to PlaceKind.FOOD,
      Place("beer", "pub") to PlaceKind.FOOD,
      Place("beer", "biergarten") to PlaceKind.FOOD,
      Place("ice_cream", "ice_cream") to PlaceKind.FOOD,
      Place("grocery", "supermarket") to PlaceKind.SUPERMARKET,
      Place("bicycle", "bicycle") to PlaceKind.BICYCLE,
      Place("railway", "station") to PlaceKind.RAILWAY,
      Place("drinking_water", "drinking_water") to PlaceKind.WATER,
      Place("toilets", "toilets") to PlaceKind.WATER,
    )

  private val others =
    listOf(
      Place("pharmacy", "pharmacy"),
      Place("bank", "bank"),
      Place("bicycle_rental", "bicycle_rental"),
      Place("bicycle_parking", "bicycle_parking"),
      Place("bus", "bus_station"),
      Place("railway", "tram_stop"),
      Place("grocery", "deli"),
      Place("bar", "nightclub"),
    )

  @Test
  fun `places in a town are shown with their kind's icon`() {
    for ((place, kind) in town) {
      assertEquals(kind, PlaceKind.of(place.className, place.subclass), "$place")
      assertTrue(shown(place), "$place")
      assertEquals(kind.iconName, icon(place), "$place")
    }
  }

  @Test
  fun `other places are left to the base map`() {
    for (place in others) {
      assertNull(PlaceKind.of(place.className, place.subclass), "$place")
      assertFalse(shown(place), "$place")
    }
  }

  @Test
  fun `Campsites near Renesse show the campsite icon and hotels and guest houses the hotel icon`() {
    val dunes =
      mapOf(
        Place("campsite", "camp_site") to PlaceKind.CAMPSITE,
        Place("lodging", "hotel") to PlaceKind.LODGING,
        Place("lodging", "motel") to PlaceKind.LODGING,
        Place("lodging", "hostel") to PlaceKind.LODGING,
        Place("lodging", "guest_house") to PlaceKind.LODGING,
      )
    for ((place, kind) in dunes) {
      assertEquals(kind, PlaceKind.of(place.className, place.subclass), "$place")
      assertTrue(shown(place), "$place")
      assertEquals(kind.iconName, icon(place), "$place")
    }
    assertTrue(PlaceKind.CAMPSITE.colour != PlaceKind.LODGING.colour)
  }

  @Test
  fun `Motorhome sites and holiday homes are left to the base map`() {
    for (place in listOf(Place("campsite", "caravan_site"), Place("lodging", "chalet"))) {
      assertNull(PlaceKind.of(place.className, place.subclass), "$place")
      assertFalse(shown(place), "$place")
      assertEquals(true, evaluate(Json.parseToJsonElement(PlaceKind.notPlacesFilter), place))
    }
  }

  @Test
  fun `every highlighted subclass has its OpenStreetMap tag`() {
    val tags =
      mapOf(
        "restaurant" to "amenity",
        "cafe" to "amenity",
        "fast_food" to "amenity",
        "bar" to "amenity",
        "pub" to "amenity",
        "biergarten" to "amenity",
        "ice_cream" to "amenity",
        "supermarket" to "shop",
        "bicycle" to "shop",
        "station" to "railway",
        "halt" to "railway",
        "drinking_water" to "amenity",
        "toilets" to "amenity",
        "camp_site" to "tourism",
        "hotel" to "tourism",
        "motel" to "tourism",
        "hostel" to "tourism",
        "guest_house" to "tourism",
      )
    for (kind in PlaceKind.entries) {
      for ((className, subclasses) in kind.matches) {
        for (subclass in subclasses) {
          val key = tags[subclass] ?: error("No tag for $subclass")
          assertEquals(kind, PlaceKind.ofTags(mapOf(key to subclass)), "$className/$subclass")
        }
      }
    }
    assertEquals(
      PlaceKind.CAMPSITE,
      PlaceKind.ofTags(mapOf("tourism" to "camp_site", "name" to "Duinhoeve")),
    )
  }

  // Scenario: Places that are not highlighted
  @Test
  fun `a pharmacy or a holiday home is no highlighted place`() {
    assertNull(PlaceKind.ofTags(mapOf("amenity" to "pharmacy", "website" to "https://a.nl")))
    assertNull(PlaceKind.ofTags(mapOf("tourism" to "chalet", "website" to "https://b.nl")))
    assertNull(PlaceKind.ofTags(mapOf("tourism" to "caravan_site")))
    assertNull(PlaceKind.ofTags(mapOf("building" to "yes")))
  }

  @Test
  fun `places drawn as areas are not shown twice`() {
    assertFalse(shown(Place("grocery", "supermarket", geometry = "Polygon")))
  }

  // Scenario: Other places unchanged
  // Scenario: Shown once
  @Test
  fun `the base map leaves our kinds out and keeps the others`() {
    val notPlaces = Json.parseToJsonElement(PlaceKind.notPlacesFilter)
    for (place in town.keys) assertEquals(false, evaluate(notPlaces, place), "$place")
    for (place in others) assertEquals(true, evaluate(notPlaces, place), "$place")
  }

  // Scenario: Names close up
  // Scenario: Places useful on a ride / Zoomed out
  @Test
  fun `names only close up`() {
    val text = Json.parseToJsonElement(PlaceKind.placesText)
    val cafe = Place("cafe", "cafe", name = "Café am Markt")
    assertEquals("Café am Markt", evaluate(text, cafe))
    assertEquals("", evaluate(text, cafe.copy(name = null)))
    assertEquals(14.0, PlaceKind.MIN_ZOOM)
    assertEquals(15.0, PlaceKind.OUTLINE_ZOOM)
    assertEquals(16.0, PlaceKind.NAME_ZOOM)
    val near = Place("cafe", "cafe", metersFromRoute = 300.0)
    val far = Place("cafe", "cafe", metersFromRoute = 1000.0)
    assertEquals(listOf("places-named-close"), shownAt(near, line, 16.0))
    assertEquals(listOf("places"), shownAt(far, line, 16.0))
    assertEquals(listOf("places-named"), shownAt(far, line, 17.0))
  }

  // Scenario: Places close to a cycling route
  @Test
  fun `Places close to a cycling route - a cafe 300 m away in colour and a supermarket 1 km away grey`() {
    assertEquals(513.0, PlaceKind.closeMeters(NetworkType.CYCLING), 1.0)
    val cafe = Place("cafe", "cafe", metersFromRoute = 300.0)
    val supermarket = Place("grocery", "supermarket", metersFromRoute = 1000.0)

    assertEquals(
      listOf("places-dots-close", "places-close", "places-named-close"),
      layersShowing(cafe, line, NetworkType.CYCLING),
    )
    assertEquals(
      listOf("places-dots", "places", "places-named"),
      layersShowing(supermarket, line, NetworkType.CYCLING),
    )
  }

  // Scenario: Places close to a hiking route
  @Test
  fun `Places close to a hiking route - a cafe 100 m away in colour and a bakery 300 m away grey`() {
    assertEquals(144.0, PlaceKind.closeMeters(NetworkType.HIKING), 1.0)
    val near = Place("cafe", "cafe", metersFromRoute = 100.0)
    val far = Place("cafe", "cafe", metersFromRoute = 300.0)

    assertTrue(layersShowing(near, line, NetworkType.HIKING).all { it.endsWith("-close") })
    assertTrue(layersShowing(far, line, NetworkType.HIKING).none { it.endsWith("-close") })
  }

  // Scenario: Places in a town
  @Test
  fun `Places in a town - without a route every place is grey with its icon at zoom 16`() {
    val cafe = Place("cafe", "cafe")
    assertEquals(listOf("places"), shownAt(cafe, null, 16.0))

    assertEquals(
      listOf("places-dots", "places", "places-named"),
      layersShowing(cafe, null, NetworkType.CYCLING),
    )
    val outlined = PlaceKind.layers.single { it.id == PlaceKind.LAYER_ID }
    assertEquals(
      "place-grey-food",
      evaluate(Json.parseToJsonElement(PlaceKind.placesIcon(outlined)), cafe),
    )
  }

  // Scenario: Dots at zoom 14
  @Test
  fun `Dots at zoom 14 - dots in colour close to the route and none away from it`() {
    val cafe = Place("cafe", "cafe")
    val looks =
      PlaceKind.layers.associate {
        it.id to evaluate(Json.parseToJsonElement(PlaceKind.placesIcon(it)), cafe)
      }

    assertEquals("place-dot-food", looks["places-dots-close"])
    assertEquals("place-dot-grey-food", looks["places-dots"])
    assertEquals("place-food", looks["places-close"])
    val near = Place("cafe", "cafe", metersFromRoute = 300.0)
    val far = Place("cafe", "cafe", metersFromRoute = 1000.0)
    assertEquals(listOf("places-dots-close"), shownAt(near, line, 14.0))
    assertEquals(listOf(), shownAt(far, line, 14.0))
    assertTrue(PlaceKind.layers.filter { !it.dot }.all { it.minZoom >= 15.0 })
  }

  // Scenario: Town centre without a route
  @Test
  fun `Town centre without a route - grey dots at zoom 15 and no places at zoom 14`() {
    for (place in town.keys) {
      assertEquals(listOf(), shownAt(place, null, 14.0), "$place")
      assertEquals(listOf("places-dots"), shownAt(place, null, 15.0), "$place")
    }
  }

  // Scenario: Town centre with a route
  @Test
  fun `Town centre with a route - icons in colour close to it and grey dots further away at zoom 15`() {
    val near = Place("restaurant", "restaurant", metersFromRoute = 400.0)
    val far = Place("restaurant", "restaurant", metersFromRoute = 900.0)

    assertEquals(listOf("places-close"), shownAt(near, line, 15.0))
    assertEquals(listOf("places-dots"), shownAt(far, line, 15.0))
  }

  @Test
  fun `every place filter is an expression array also without a route`() {
    for (line in listOf(null, line)) {
      for (layer in PlaceKind.layers) {
        val filter = Json.parseToJsonElement(PlaceKind.filter(layer, line, NetworkType.CYCLING))
        assertTrue(filter is JsonArray, "${layer.id} with line $line: $filter")
      }
    }
  }

  @Test
  fun `close layers are above the grey ones`() {
    val ids = PlaceKind.layers.map { it.id }
    assertTrue(
      ids.indexOfFirst { it.endsWith("-close") } > ids.indexOfLast { !it.endsWith("-close") }
    )
  }

  private fun channels(colour: Long) =
    listOf(16, 8, 0).map { ((colour shr it) and 0xFF).toDouble() / 255 }

  private fun luminance(colour: Long) =
    channels(colour)
      .map { if (it <= 0.03928) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }
      .let { 0.2126 * it[0] + 0.7152 * it[1] + 0.0722 * it[2] }

  private fun distance(first: Long, second: Long) =
    sqrt(channels(first).zip(channels(second)).sumOf { (a, b) -> (a - b).pow(2) })

  /** The colour's hue in degrees. */
  private fun hue(colour: Long): Double {
    val (red, green, blue) = channels(colour)
    val max = maxOf(red, green, blue)
    val range = max - minOf(red, green, blue)
    if (range == 0.0) return 0.0
    val sector =
      when (max) {
        red -> ((green - blue) / range).mod(6.0)
        green -> (blue - red) / range + 2
        else -> (red - green) / range + 4
      }
    return sector * 60
  }

  private fun hueDifference(first: Long, second: Long): Double {
    val difference = kotlin.math.abs(hue(first) - hue(second))
    return minOf(difference, 360 - difference)
  }

  /** Whether two colours can be told apart: far apart as colours, or of clearly different hues. */
  private fun distinct(first: Long, second: Long) =
    distance(first, second) > 0.25 || hueDifference(first, second) > 25

  // Scenario: Distinct from knots
  @Test
  fun `place discs stay clear of the knots' sign colours and the route`() {
    // The route line's orange, as in the apps' map code.
    val route = 0xFFF28C28
    val knotColours =
      SignRegion.entries.map { KnotPlate.of(it).colour } + KnotPlate.NONE.colour + route
    for (kind in PlaceKind.entries) {
      for (knot in knotColours) {
        assertTrue(distinct(kind.colour, knot), "$kind is close to ${knot.toString(16)}")
        assertTrue(distinct(kind.darkColour, knot), "$kind's tint is close to ${knot.toString(16)}")
      }
      val contrast = 1.05 / (luminance(kind.colour) + 0.05)
      assertTrue(contrast >= 3.0, "$kind: white glyph contrast $contrast")
    }
  }

  private fun contrast(first: Long, second: Long): Double {
    val (lighter, darker) = listOf(luminance(first), luminance(second)).sortedDescending()
    return (lighter + 0.05) / (darker + 0.05)
  }

  // Scenario: Places on the dark map
  @Test
  fun `Places on the dark map - rings and icons stand out as on the light map`() {
    // The discs off the route: white on the light map, as the knots' on the dark map.
    val darkDisc = 0xFF2A2C2A
    for (kind in PlaceKind.entries) {
      assertTrue(contrast(kind.colour, 0xFFFFFFFF) >= 3.0, "$kind on white")
      assertTrue(contrast(kind.darkColour, darkDisc) >= 3.0, "$kind's tint on the dark disc")
    }
  }

  @Test
  fun `each kind has its own colour and icon`() {
    for (first in PlaceKind.entries) {
      for (second in PlaceKind.entries - first) {
        assertTrue(distinct(first.colour, second.colour), "$first is close to $second")
      }
    }
    for (look in PlaceLook.entries) {
      assertEquals(PlaceKind.entries.size, PlaceKind.entries.map { it.iconName(look) }.toSet().size)
    }
    assertEquals(
      PlaceKind.entries.size * PlaceLook.entries.size,
      PlaceKind.entries
        .flatMap { kind -> PlaceLook.entries.map { kind.iconName(it) } }
        .toSet()
        .size,
    )
  }
}
