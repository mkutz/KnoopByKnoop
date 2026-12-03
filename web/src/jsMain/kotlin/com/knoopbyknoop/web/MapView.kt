package com.knoopbyknoop.web

import com.knoopbyknoop.core.GeoBounds
import com.knoopbyknoop.core.GeoPoint
import com.knoopbyknoop.core.MapFeatures
import com.knoopbyknoop.core.MapPlace
import com.knoopbyknoop.core.NetworkType
import com.knoopbyknoop.core.PlaceKind
import com.knoopbyknoop.core.PlaceLayer
import com.knoopbyknoop.core.PlaceLook
import com.knoopbyknoop.core.PlanningSession
import kotlin.js.json
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import org.w3c.dom.HTMLElement

/** MapLibre GL JS, bundled from npm; its worker is served next to the bundle. */
private val maplibregl: dynamic by lazy { js("require('maplibre-gl/dist/maplibre-gl.mjs')") }

private const val GREEN = "#2E9E5B"
private const val ORANGE = "#F28C28"
private const val PROBLEM_ON_LIGHT = "#263238"
private const val PROBLEM_ON_DARK = "#ECEFF1"
const val KNOT_MIN_ZOOM = 10.0

/** The zoom a click zooms in to while the knots are not drawn yet. */
const val CLICK_ZOOM = 12.0

/**
 * Where a click at [zoom] zooms in to: while the knots are not drawn, a click can't plan, so it
 * zooms in on the spot, see `web-planner` "First view"; `null` once they are.
 */
fun zoomForClick(zoom: Double): Double? = if (zoom < KNOT_MIN_ZOOM) CLICK_ZOOM else null

private const val ROUTE_OFFSET = 4.0

/** The base map from OpenFreeMap, as in the apps; the dark style is the apps' own. */
private const val LIGHT_STYLE = "https://tiles.openfreemap.org/styles/liberty"

/** How far from a click a knot is still hit, in pixels. */
private const val CLICK_TOLERANCE_PIXELS = 14.0

private val OUR_SOURCES =
  listOf("connections", "route", "route-point-ways", "knots", "route-knots", "marker", "offer")

/**
 * The planner's map: the base map, the network, the route and the places, drawn as the apps draw
 * them, see `web-planner` "Networks on the map" and "Light and dark planner". Clicks go to
 * [onClick] with the place under them, if any.
 */
class MapView(
  container: HTMLElement,
  private val siteRoot: String,
  dark: Boolean,
  private val label: String,
  private val onClick:
    (
      latitude: Double,
      longitude: Double,
      radiusMeters: Double,
      place: MapPlace?,
      x: Double,
      y: Double,
    ) -> Unit,
) {

  var dark: Boolean = dark
    private set

  val map: dynamic = run {
    val library = maplibregl
    library.setWorkerUrl(
      org.w3c.dom.url
        .URL("${siteRoot}maplibre-gl-worker.js", kotlinx.browser.window.location.href)
        .href
    )
    val options: dynamic = js("({})")
    options.container = container
    options.style = styleUrl(dark)
    options.center = arrayOf(5.3, 51.6)
    options.zoom = 7
    options.attributionControl = json("compact" to true)
    options.dragRotate = false
    options.pitchWithRotate = false
    options.cooperativeGestures = false
    js("new library.Map(options)")
  }

  private var layers: Layers? = null
  private var placesFilters: Map<String, dynamic> = mapOf()

  /** What the map shows, kept to draw it again after a style change. */
  private class Layers(
    val knots: String,
    val connections: String,
    val route: String,
    val routePointWays: String,
    val routeKnots: String,
    /** The route's line for the places close to it, `null` without a route. */
    val closeLine: String?,
    val network: NetworkType,
  )

  private var marker: GeoPoint? = null
  private var offer: GeoPoint? = null

  /** The kind of the place [offer] is at, drawn filled instead of the flag. */
  private var offerKind: PlaceKind? = null

  init {
    container.setAttribute("aria-label", label)
    val library = maplibregl
    val navigation: dynamic = js("new library.NavigationControl({ showCompass: false })")
    map.addControl(navigation, "top-right")
    map.setMissingStyleImageResolver { id: String ->
      mapImage(id, this.dark)?.let { canvas ->
        val context: dynamic = canvas.getContext("2d")
        val image = context.getImageData(0, 0, canvas.width, canvas.height)
        if (!(map.hasImage(id) as Boolean))
          map.addImage(id, image, json("pixelRatio" to PIXEL_RATIO))
      }
    }
    map.on("style.load") { _: dynamic -> addLayers() }
    map.on("click") { event: dynamic -> click(event) }
    map.on("zoomend") { _: dynamic -> onZoom() }
    map.on("movestart") { event: dynamic ->
      if (event.originalEvent != undefined) movedByVisitor = true
    }
    map.on("mousemove") { event: dynamic ->
      val features: dynamic =
        map.queryRenderedFeatures(event.point, json("layers" to clickableLayers()))
      map.getCanvas().style.cursor = if ((features.length as Int) > 0) "pointer" else ""
    }
  }

  private fun styleUrl(dark: Boolean) =
    if (dark) "${siteRoot}map-styles/liberty-dark.json" else LIGHT_STYLE

  fun setDark(newDark: Boolean) {
    if (newDark == dark) return
    dark = newDark
    // Our images depend on the appearance: drawn again on demand. Images added to the map survive
    // a style switch, so ours go first, or the places and badges keep the old appearance.
    val images: Array<String> = map.listImages().unsafeCast<Array<String>>()
    images
      .filter { name -> OUR_IMAGE_PREFIXES.any { name.startsWith(it) } }
      .forEach { map.removeImage(it) }
    map.setStyle(styleUrl(newDark))
  }

  private fun clickableLayers(): Array<String> =
    arrayOf("knots", "route-knots").filter { map.getLayer(it) != undefined }.toTypedArray() +
      PlaceKind.layerIds.filter { map.getLayer(it) != undefined }

  /** Whether the knots are drawn at the map's zoom, see `web-planner` "First view". */
  val knotsShown: Boolean
    get() = (map.getZoom() as Double) >= KNOT_MIN_ZOOM

  /** Whether the visitor has moved or zoomed the map, set back by the page. */
  var movedByVisitor = false

  /** Called when the map has zoomed. */
  var onZoom: () -> Unit = {}

  /** "Zoom in" in the note over the map: on its centre until the knots show, see "First view". */
  fun zoomToKnots() {
    val target = zoomForClick(map.getZoom() as Double) ?: return
    movedByVisitor = true
    map.easeTo(json("zoom" to target))
    // The note goes away, and the keyboard focus would with it.
    map.getCanvas().focus(json("preventScroll" to true))
  }

  private fun click(event: dynamic) {
    val latitude = event.lngLat.lat as Double
    val longitude = event.lngLat.lng as Double
    val zoom = map.getZoom() as Double
    zoomForClick(zoom)?.let { target ->
      map.easeTo(json("center" to arrayOf(longitude, latitude), "zoom" to target))
      return
    }
    val metersPerPixel = 40_075_016.686 * cos(latitude * PI / 180) / (512 * 2.0.pow(zoom))
    val point = event.point
    val place = placeAt(point)
    onClick(
      latitude,
      longitude,
      CLICK_TOLERANCE_PIXELS * metersPerPixel,
      place,
      point.x as Double,
      point.y as Double,
    )
  }

  /**
   * The highlighted place nearest to a click at [point] within the click tolerance, however small
   * it is drawn, see `map-planning` "Tapping a place on the map".
   */
  private fun placeAt(point: dynamic): MapPlace? {
    val layers = PlaceKind.layerIds.filter { map.getLayer(it) != undefined }.toTypedArray()
    if (layers.isEmpty()) return null
    val x = point.x as Double
    val y = point.y as Double
    val box =
      arrayOf(
        arrayOf(x - CLICK_TOLERANCE_PIXELS, y - CLICK_TOLERANCE_PIXELS),
        arrayOf(x + CLICK_TOLERANCE_PIXELS, y + CLICK_TOLERANCE_PIXELS),
      )
    val features: dynamic = map.queryRenderedFeatures(box, json("layers" to layers))
    return (0 until (features.length as Int))
      .mapNotNull { index -> placeOf(features[index]) }
      .map { place ->
        val screen: dynamic =
          map.project(arrayOf(place.position.longitude, place.position.latitude))
        place to hypot(screen.x as Double - x, screen.y as Double - y)
      }
      .filter { (_, pixels) -> pixels <= CLICK_TOLERANCE_PIXELS }
      .minByOrNull { (_, pixels) -> pixels }
      ?.first
  }

  private fun placeOf(feature: dynamic): MapPlace? {
    val properties = feature.properties
    val className = properties["class"] as String?
    val subclass = properties.subclass as String?
    val kind = PlaceKind.of(className, subclass) ?: return null
    val coordinates = feature.geometry.coordinates
    val id = feature.id
    return MapPlace(
      GeoPoint(coordinates[1] as Double, coordinates[0] as Double),
      (properties.name as String?)?.takeIf { it.isNotBlank() },
      kind,
      subclass ?: "",
      if (id == undefined || id == null) null else (id as Number).toLong(),
    )
  }

  /** Draws [network]'s knots and connections, and [session]'s route. */
  fun show(network: LoadedNetwork?, session: PlanningSession?) {
    if (network == null || session == null) {
      layers = null
      OUR_SOURCES.forEach { setData(it, EMPTY) }
      return
    }
    val previous = layers
    layers =
      Layers(
        knots =
          if (previous != null && sameNetwork === network.graph) previous.knots
          else MapFeatures.knots(network.graph),
        connections =
          if (previous != null && sameGeometry === network.geometry) previous.connections
          else MapFeatures.connections(network.geometry),
        route = MapFeatures.route(session, network.geometry),
        routePointWays = MapFeatures.routePointWays(session),
        routeKnots = MapFeatures.routeKnotsLayer(session),
        closeLine = MapFeatures.closeLine(session, network.geometry),
        network = session.network,
      )
    sameNetwork = network.graph
    sameGeometry = network.geometry
    draw()
  }

  private var sameNetwork: Any? = null
  private var sameGeometry: Any? = null

  private fun draw() {
    val current = layers ?: return
    setData("knots", current.knots)
    setData("connections", current.connections)
    setData("route", current.route)
    setData("route-point-ways", current.routePointWays)
    setData("route-knots", current.routeKnots)
    setData("marker", pointsOf(marker))
    setData("offer", offerData())
    updatePlaceFilters()
  }

  /** The [offer] with its image: the flag at a spot, the filled place at a place. */
  private fun offerData(): String {
    val point = offer ?: return EMPTY
    val icon = offerKind?.iconName(PlaceLook.CHOSEN) ?: "offer-flag"
    return """{"type":"FeatureCollection","features":[{"type":"Feature","geometry":{"type":"Point","coordinates":[${point.longitude},${point.latitude}]},"properties":{"icon":"$icon"}}]}"""
  }

  /** Splits the places into those close to the route and the others, see [PlaceKind.filter]. */
  private fun updatePlaceFilters() {
    val current = layers
    for (layer in PlaceKind.layers) {
      if (map.getLayer(layer.id) == undefined) continue
      val filter =
        PlaceKind.filter(
          layer,
          current?.closeLine,
          current?.network ?: NetworkType.CYCLING,
        )
      map.setFilter(layer.id, JSON.parse<Any>(filter))
    }
  }

  private fun pointsOf(point: GeoPoint?) =
    if (point == null) EMPTY
    else
      """{"type":"FeatureCollection","features":[{"type":"Feature","geometry":{"type":"Point","coordinates":[${point.longitude},${point.latitude}]},"properties":{}}]}"""

  private fun setData(source: String, geoJson: String) {
    val mapSource = map.getSource(source) ?: return
    mapSource.setData(JSON.parse<Any>(geoJson))
  }

  /** Marks the chosen search hit, see "Place search in the planner". */
  fun mark(point: GeoPoint?) {
    marker = point
    setData("marker", pointsOf(point))
    point?.let { map.flyTo(json("center" to arrayOf(it.longitude, it.latitude), "zoom" to 14)) }
  }

  /**
   * Marks the clicked spot while its choices are open: with the flag, or filled as the place of
   * [kind] at it, see `map-planning` "Tapping a place on the map".
   */
  fun showOffer(point: GeoPoint?, kind: PlaceKind? = null) {
    offer = point
    offerKind = kind
    setData("offer", offerData())
  }

  private var notePopup: dynamic = null
  private var cardPopup: dynamic = null

  /**
   * Adds [element] as a control in the map's [corner] (`top-left`, `top-right`, ...), above the
   * controls already there, see `web-planner` "The panel holds the plan".
   */
  fun addControl(element: HTMLElement, corner: String) {
    val control: dynamic = js("({})")
    control.onAdd = { _: dynamic -> element }
    control.onRemove = { -> element.remove() }
    map.addControl(control, corner)
    element.parentElement?.let { it.insertBefore(element, it.firstChild) }
  }

  /**
   * Shows the card of a clicked place or spot in a popup at [at], or removes it when `null`, see
   * `web-planner` "Places in the planner". The note stays on top of it.
   */
  fun showCard(content: HTMLElement?, at: GeoPoint?) {
    if (content == null || at == null) {
      cardPopup?.remove()
      cardPopup = null
      return
    }
    val popup =
      cardPopup
        ?: run {
          val library = maplibregl
          val options =
            json(
              "closeButton" to false,
              "closeOnClick" to false,
              "closeOnMove" to false,
              "focusAfterOpen" to false,
              "offset" to 18,
              "maxWidth" to "min(320px, calc(100vw - 32px))",
              "className" to "card-popup",
            )
          js("new library.Popup(options)")
        }
    popup.setLngLat(arrayOf(at.longitude, at.latitude))
    popup.setDOMContent(content)
    if (cardPopup == null) popup.addTo(map)
    cardPopup = popup
  }

  /**
   * Shows [content] in a popup beside [at], or removes it when `null`, see `web-planner` "Changing
   * what a clicked knot became". The planner decides when it closes, and it doesn't take the focus.
   */
  fun showNote(content: HTMLElement?, at: GeoPoint?) {
    if (content == null || at == null) {
      notePopup?.remove()
      notePopup = null
      return
    }
    val popup =
      notePopup
        ?: run {
          val library = maplibregl
          val options =
            json(
              "closeButton" to false,
              "closeOnClick" to false,
              "closeOnMove" to false,
              "focusAfterOpen" to false,
              "offset" to 24,
              "maxWidth" to "min(340px, calc(100vw - 32px))",
              "className" to "tap-note-popup",
            )
          js("new library.Popup(options)")
        }
    popup.setLngLat(arrayOf(at.longitude, at.latitude))
    popup.setDOMContent(content)
    if (notePopup == null) popup.addTo(map)
    notePopup = popup
  }

  fun fit(bounds: GeoBounds, maxZoom: Double = 15.0) {
    map.fitBounds(
      arrayOf(
        arrayOf(bounds.minLongitude, bounds.minLatitude),
        arrayOf(bounds.maxLongitude, bounds.maxLatitude),
      ),
      json("padding" to 48, "maxZoom" to maxZoom, "duration" to 0),
    )
  }

  private fun addLayers() {
    val problem = if (dark) PROBLEM_ON_DARK else PROBLEM_ON_LIGHT
    val casing = if (dark) PROBLEM_ON_LIGHT else "#FFFFFF"
    OUR_SOURCES.forEach {
      map.addSource(it, json("type" to "geojson", "data" to JSON.parse<Any>(EMPTY)))
    }
    fun layer(vararg pairs: Pair<String, Any?>) = map.addLayer(json(*pairs))
    layer(
      "id" to "marker",
      "type" to "circle",
      "source" to "marker",
      "paint" to
        json(
          "circle-radius" to 12,
          "circle-color" to problem,
          "circle-stroke-color" to casing,
          "circle-stroke-width" to 3,
        ),
    )
    layer(
      "id" to "connections",
      "type" to "line",
      "source" to "connections",
      "paint" to json("line-color" to GREEN, "line-width" to 2, "line-opacity" to 0.7),
    )
    layer(
      "id" to "route",
      "type" to "line",
      "source" to "route",
      "filter" to arrayOf("==", arrayOf("get", "reachable"), true),
      "layout" to json("line-cap" to "round", "line-join" to "round"),
      "paint" to json("line-color" to ORANGE, "line-width" to 5, "line-offset" to ROUTE_OFFSET),
    )
    layer(
      "id" to "route-unreachable",
      "type" to "line",
      "source" to "route",
      "filter" to arrayOf("==", arrayOf("get", "reachable"), false),
      "paint" to
        json("line-color" to problem, "line-width" to 4, "line-dasharray" to arrayOf(2, 2)),
    )
    layer(
      "id" to "route-point-ways",
      "type" to "line",
      "source" to "route-point-ways",
      "filter" to arrayOf("==", arrayOf("get", "straight"), false),
      "layout" to json("line-cap" to "round"),
      "paint" to
        json("line-color" to "#FFFFFF", "line-width" to 2.5, "line-dasharray" to arrayOf(0.1, 2)),
    )
    layer(
      "id" to "route-point-straight",
      "type" to "line",
      "source" to "route-point-ways",
      "filter" to arrayOf("==", arrayOf("get", "straight"), true),
      "paint" to
        json("line-color" to "#FFFFFF", "line-width" to 2.5, "line-dasharray" to arrayOf(3, 3)),
    )
    layer(
      "id" to "knots",
      "type" to "symbol",
      "source" to "knots",
      "minzoom" to KNOT_MIN_ZOOM,
      "layout" to
        json(
          "icon-image" to arrayOf("concat", "knot-", arrayOf("get", "ref")),
          "icon-allow-overlap" to true,
          "icon-ignore-placement" to true,
        ),
    )
    layer(
      "id" to "route-knots",
      "type" to "symbol",
      "source" to "route-knots",
      "minzoom" to KNOT_MIN_ZOOM,
      "layout" to
        json(
          "icon-image" to
            arrayOf(
              "concat",
              "route-",
              arrayOf("get", "role"),
              "-",
              arrayOf("get", "plate"),
              "-",
              arrayOf("get", "ref"),
              "-",
              arrayOf("get", "place"),
            ),
          "icon-allow-overlap" to true,
          "icon-ignore-placement" to true,
        ),
    )
    layer(
      "id" to "offer",
      "type" to "symbol",
      "source" to "offer",
      "layout" to
        json(
          "icon-image" to arrayOf("get", "icon"),
          "icon-size" to
            arrayOf("case", arrayOf("==", arrayOf("get", "icon"), "offer-flag"), 1.3, 1.0),
          "icon-allow-overlap" to true,
          "icon-ignore-placement" to true,
        ),
    )
    placesFilters = mapOf()
    updatePlaces()
    draw()
  }

  /**
   * Places useful on a ride, as in the apps, see `map-planning` "Places useful on a ride": the base
   * map's place layers leave our kinds out, ours draws them from zoom 14 below our layers.
   */
  private fun updatePlaces() {
    if (map.getSource("openmaptiles") == undefined) return
    if (placesFilters.isEmpty()) {
      placesFilters =
        PlaceKind.BASE_MAP_LAYERS.filter { map.getLayer(it) != undefined }
          .associateWith { map.getFilter(it) }
    }
    val notPlaces = JSON.parse<Any>(PlaceKind.notPlacesFilter)
    for ((id, filter) in placesFilters) {
      map.setFilter(
        id,
        if (filter == null || filter == undefined) notPlaces else arrayOf("all", filter, notPlaces),
      )
    }
    if (map.getLayer(PlaceKind.LAYER_ID) != undefined) return
    fun places(layer: PlaceLayer): dynamic {
      val named = layer.named
      val layout =
        json(
          "icon-image" to JSON.parse<Any>(PlaceKind.placesIcon(layer)),
          "icon-size" to 1.0,
        )
      if (named) {
        layout["text-field"] = JSON.parse<Any>(PlaceKind.placesText)
        layout["text-font"] = arrayOf("Noto Sans Regular")
        layout["text-size"] = 12
        layout["text-anchor"] = "left"
        layout["text-offset"] = arrayOf(1.1, 0)
        layout["text-max-width"] = 9
        layout["text-optional"] = true
      }
      return json(
        "id" to layer.id,
        "type" to "symbol",
        "source" to "openmaptiles",
        "source-layer" to PlaceKind.SOURCE_LAYER,
        "filter" to JSON.parse<Any>(PlaceKind.filter(layer, null, NetworkType.CYCLING)),
        "minzoom" to layer.minZoom,
        "maxzoom" to layer.maxZoom,
        "layout" to layout,
        "paint" to
          if (named)
            json(
              "text-color" to if (dark) "#E0E0E0" else "#37474F",
              "text-halo-color" to if (dark) "#1E2320" else "#FFFFFF",
              "text-halo-width" to 1.2,
            )
          else json(),
      )
    }
    // Back to front, each before the marker, so the close places are above the grey ones.
    for (layer in PlaceKind.layers) map.addLayer(places(layer), "marker")
    updatePlaceFilters()
  }

  private companion object {
    /** The names of the images [mapImage] draws, see its documentation. */
    val OUR_IMAGE_PREFIXES = listOf("place-", "knot-", "route-", "offer-flag")

    const val EMPTY = """{"type":"FeatureCollection","features":[]}"""
  }
}
