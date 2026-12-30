package com.knoopbyknoop.web

import com.knoopbyknoop.core.GeoBounds
import com.knoopbyknoop.core.GeoPoint
import com.knoopbyknoop.core.Gpx
import com.knoopbyknoop.core.IndexedNetworkType
import com.knoopbyknoop.core.Knot
import com.knoopbyknoop.core.Language
import com.knoopbyknoop.core.MapFeatures
import com.knoopbyknoop.core.MapPlace
import com.knoopbyknoop.core.MapTap
import com.knoopbyknoop.core.PathDownloader
import com.knoopbyknoop.core.PathSquares
import com.knoopbyknoop.core.PathStore
import com.knoopbyknoop.core.PathStoreFiles
import com.knoopbyknoop.core.PlaceDetails
import com.knoopbyknoop.core.PlaceDownloader
import com.knoopbyknoop.core.PlaceSquares
import com.knoopbyknoop.core.PlaceStore
import com.knoopbyknoop.core.PlanningSession
import com.knoopbyknoop.core.RestoredRoute
import com.knoopbyknoop.core.RouteDescription
import com.knoopbyknoop.core.RouteFile
import com.knoopbyknoop.core.RouteHistory
import com.knoopbyknoop.core.RouteLink
import com.knoopbyknoop.core.RouteSnapshot
import com.knoopbyknoop.core.RouteSummary
import com.knoopbyknoop.core.TapChoice
import com.knoopbyknoop.core.TapOptions
import com.knoopbyknoop.core.WayFinder
import com.knoopbyknoop.core.hasStraightLines
import com.knoopbyknoop.core.reattached
import com.knoopbyknoop.core.routePointFor
import com.knoopbyknoop.core.tapAt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Where the planner gets its networks and squares from, see [PublishedData]. */
interface NetworkSource {

  /** [network] with straight connections, to plan on at once. */
  suspend fun graph(network: IndexedNetworkType): Loaded

  /** [loaded] with its courses. */
  suspend fun courses(loaded: Loaded): LoadedNetwork

  /** See [PublishedData.withSquares]; `null` when the squares can't be loaded. */
  suspend fun <T> withSquares(load: (com.knoopbyknoop.core.PathDataOrigin) -> T): T?

  /** A network with straight connections, and what [courses] needs to add them. */
  class Loaded(val network: LoadedNetwork, val graphSha256: String)
}

/** Text kept in the browser under a key, see `web-planner` "Route kept in the browser". */
interface Kept {
  fun read(key: String): String?

  fun write(key: String, value: String)
}

/** Files of a square store, in memory for as long as the page is open. */
private class MemoryFiles : PathStoreFiles {
  private val files = mutableMapOf<String, ByteArray>()

  override fun read(name: String) = files[name]

  override fun write(name: String, bytes: ByteArray) {
    files[name] = bytes
  }

  override fun delete(name: String) {
    files.remove(name)
  }
}

/** What a click on the map came to, for the page to show. */
sealed interface Clicked {
  /** The route changed, or nothing happened. */
  data object Done : Clicked

  /** A spot or place to offer as a route point, with its card for a place. */
  data class Offer(val offer: MapTap.Offer) : Clicked

  /** A place too far from the network: only its card. */
  data class PlaceOnly(val place: MapPlace) : Clicked
}

/**
 * The state of the web planner, see `web-planner`: the network, the route being planned with its
 * undo history, and the messages for the visitor. It plans with the core as the apps do, and keeps
 * the route in [kept]. The page draws it; the tests drive it without a browser.
 */
class Planner(
  private val source: NetworkSource,
  kept: Kept,
  val language: Language,
  private val texts: Map<String, String>,
  private val scope: CoroutineScope,
  private val nowMillis: () -> Long,
) {

  /** Called after every change, to redraw. */
  var onChange: () -> Unit = {}

  /**
   * Tells [onChange], which must never stop the planner: a page that fails to draw something still
   * loads the courses and keeps the route.
   */
  private fun changed() {
    try {
      onChange()
    } catch (exception: dynamic) {
      console.error("Knoop by Knoop: redrawing failed", exception)
    }
  }

  /** What is loading, to say so, see `web-planner` "Loading shown". */
  val loadingStage: Loading
    get() =
      when {
        dataProblem != null -> Loading.NOTHING
        loaded == null -> Loading.NETWORK
        loaded?.hasGeometry == false -> Loading.COURSES
        else -> Loading.NOTHING
      }

  enum class Loading {
    NOTHING,
    NETWORK,
    COURSES,
  }

  var network: IndexedNetworkType = IndexedNetworkType.CYCLING
    private set

  var loaded: LoadedNetwork? = null
    private set

  var session: PlanningSession? = null
    private set

  var history = RouteHistory()
    private set

  /**
   * The note after a clicked knot, spot or place was added to an existing route: what it became and
   * the start, the stop and the end to choose instead, see `web-planner` "Changing what a clicked
   * knot became"; gone with any other edit, Undo, and a click that adds nothing.
   */
  var note: TapOptions? = null
    private set

  /** A message for the visitor, e.g. that a file holds no route; cleared by the next edit. */
  var message: String? = null
    private set

  /** The network data could not be loaded. */
  var dataProblem: String? = null
    private set

  val description: RouteDescription
    get() = session?.let { MapFeatures.describe(it, language) } ?: RouteDescription.Empty

  val canUndo: Boolean
    get() = history.canUndo

  /**
   * The routes Undo took back, oldest first, for Redo to bring back, see `web-planner` "Undo in the
   * planner". Only in memory: dropped by any other edit, a switch of network, and a reload.
   */
  private var redoSnapshots: List<RouteSnapshot> = listOf()

  val canRedo: Boolean
    get() = redoSnapshots.isNotEmpty()

  /** Blocked storage only loses the route on reload, see "Browser storage unavailable". */
  private val kept =
    object : Kept {
      override fun read(key: String) = runCatching { kept.read(key) }.getOrNull()

      override fun write(key: String, value: String) {
        runCatching { kept.write(key, value) }
      }
    }

  private val paths = PathStore(MemoryFiles())
  private val places = PlaceStore(MemoryFiles())
  private val wayFinder = WayFinder(paths)
  private var loading: Job? = null
  private var squaresFor: List<GeoPoint>? = null

  /** Starts with the kept route's network and route, or an empty cycling route. */
  fun start() {
    migrateKeptRoute()
    val last =
      kept.read(NETWORK_KEY)?.let { name ->
        IndexedNetworkType.entries.firstOrNull { it.name == name }
      }
    val first = last ?: IndexedNetworkType.CYCLING
    history = keptHistory(first)
    load(first, keptSnapshot(first), pendingFile = null)
  }

  /** The kept route of one network before routes were kept per network, moved to its own keys. */
  private fun migrateKeptRoute() {
    val route = kept.read(LEGACY_ROUTE_KEY)?.takeIf { it.isNotEmpty() } ?: return
    val snapshot = runCatching { RouteSnapshot.parse(route) }.getOrNull()
    if (snapshot != null && kept.read(routeKey(snapshot.network)) == null) {
      kept.write(routeKey(snapshot.network), route)
      kept.read(LEGACY_HISTORY_KEY)?.let { kept.write(historyKey(snapshot.network), it) }
      kept.write(NETWORK_KEY, snapshot.network.name)
    }
    kept.write(LEGACY_ROUTE_KEY, "")
  }

  /** Switches to [other], starting a new route, see `web-planner` "Networks on the map". */
  /**
   * Switches to [other] with the route and undo history kept for it, while the route of this
   * network stays kept for switching back, see `web-planner` "Routes per network".
   */
  fun switchNetwork(other: IndexedNetworkType) {
    if (other == network && loaded != null) return
    history = keptHistory(other)
    load(other, keptSnapshot(other), pendingFile = null)
  }

  /**
   * The kept [key] was changed by the planner in another tab of this browser: takes over its route
   * and undo history where they are this network's, so the next edit here builds on them, see
   * `web-planner` "Route kept in the browser". A `null` key means the storage was cleared.
   */
  fun keptElsewhere(key: String?) {
    if (key != null && key != routeKey(network) && key != historyKey(network)) return
    history = keptHistory(network)
    redoSnapshots = listOf()
    val network = loaded ?: return
    val restored = keptSnapshot(this.network)?.restore(network.graph)
    val taken = restored?.session ?: PlanningSession.start(network.graph)
    session = if (network.hasGeometry) taken.reattached(network.geometry) else taken
    message = null
    note = null
    changed()
    afterChange()
  }

  private fun keptSnapshot(network: IndexedNetworkType): RouteSnapshot? =
    kept
      .read(routeKey(network))
      ?.let { runCatching { RouteSnapshot.parse(it) }.getOrNull() }
      ?.takeIf { it.network == network }

  private fun keptHistory(network: IndexedNetworkType): RouteHistory =
    kept.read(historyKey(network))?.let(RouteHistory::parse) ?: RouteHistory()

  private fun load(
    other: IndexedNetworkType,
    snapshot: RouteSnapshot?,
    pendingFile: RouteFile.Parsed?,
  ) {
    network = other
    kept.write(NETWORK_KEY, other.name)
    loaded = null
    session = null
    note = null
    redoSnapshots = listOf()
    loading?.cancel()
    changed()
    loading = scope.launch {
      val graph =
        try {
          source.graph(other)
        } catch (problem: DataProblem) {
          dataProblem = problem.message
          changed()
          return@launch
        }
      dataProblem = null
      loaded = graph.network
      val restored = snapshot?.takeIf { it.network == other }?.restore(graph.network.graph)
      session = restored?.session ?: PlanningSession.start(graph.network.graph)
      restored
        ?.removedWaypoints
        ?.takeIf { it.isNotEmpty() }
        ?.let {
          message = text("waypointRemoved", it.joinToString())
        }
      save()
      changed()
      // An edit of the other network's route, which Undo takes back there.
      pendingFile?.let { open(it, asEdit = true) }
      val withCourses =
        try {
          source.courses(graph)
        } catch (problem: DataProblem) {
          dataProblem = problem.message
          changed()
          return@launch
        }
      loaded = withCourses
      session?.let { current ->
        val reattached = current.reattached(withCourses.geometry)
        if (reattached !== current) update(reattached) else changed()
      }
      afterChange()
    }
  }

  /**
   * A waypoint clicked again changes nothing and opens its note, see "Note for a clicked waypoint".
   */
  private fun openWaypointNote(current: PlanningSession, waypoint: Knot) {
    val options = TapOptions.forWaypoint(current, waypoint)
    if (options == null) closeNote()
    else {
      message = null
      note = options
      changed()
    }
  }

  /**
   * A click at [latitude], [longitude] with [radiusMeters] of tolerance, on [place] if the base map
   * has one there, see `web-planner` "Plan by clicking knots" and "Route points in the planner".
   */
  fun click(latitude: Double, longitude: Double, radiusMeters: Double, place: MapPlace?): Clicked {
    val current = session ?: return Clicked.Done
    val network = loaded ?: return Clicked.Done
    val knot = network.locator.nearestAtAnyNode(latitude, longitude, radiusMeters)
    return when (
      val tapped =
        current.tapAt(GeoPoint(latitude, longitude), radiusMeters, knot, network.geometry, place)
    ) {
      is MapTap.OnKnot -> {
        val after = current.tap(tapped.knot)
        if (after === current) openWaypointNote(current, tapped.knot)
        else edit(after, TapOptions.of(current, after, tapped.knot))
        Clicked.Done
      }
      is MapTap.OnRoutePoint -> {
        openWaypointNote(current, tapped.point)
        Clicked.Done
      }
      is MapTap.Offer -> {
        closeNote()
        tapped.place?.let(::loadDetails)
        Clicked.Offer(tapped)
      }
      is MapTap.PlaceOnly -> {
        closeNote()
        loadDetails(tapped.place)
        Clicked.PlaceOnly(tapped.place)
      }
      is MapTap.TooFar -> {
        note = null
        message =
          text(
            if (current.network.name == "CYCLING") "noCyclingKnotsWithin"
            else "noHikingKnotsWithin",
            (tapped.limitMeters / 1000).toInt().toString(),
          )
        changed()
        Clicked.Done
      }
    }
  }

  /** Adds the offered spot or place where it fits, see "Route points in the planner". */
  fun add(offer: MapTap.Offer) {
    val current = session ?: return
    val geometry = loaded?.geometry ?: return
    val point = current.routePointFor(offer, geometry) ?: return
    val after = current.placed(point)
    edit(after, TapOptions.of(current, after, point))
  }

  /**
   * The route of [choice] from the [note], as one edit, with the note kept open and that choice
   * selected, see "Changing what a clicked knot became".
   */
  fun choose(choice: TapChoice) {
    val shown = note ?: return
    if (choice.current || choice !in shown.choices) return
    edit(choice.session, shown.chosen(choice))
  }

  /** "Remove from route" in the note for a clicked waypoint, as one edit that closes the note. */
  fun removeFromNote() {
    note?.remove?.let { edit(it) }
  }

  /** The note gone, by its time running out or a click on the map. */
  fun closeNote() {
    if (note == null) return
    note = null
    changed()
  }

  fun remove(position: Int) {
    session?.takeIf { it.canRemoveWaypoints }?.let { edit(it.removeWaypoint(position)) }
  }

  fun move(from: Int, to: Int) {
    if (from != to) session?.let { edit(it.moveWaypoint(from, to)) }
  }

  fun returnToStart() {
    session?.takeIf { it.canReturnToStart }?.let { edit(it.returnToStart()) }
  }

  /** Turns the route around, see `map-planning` "Reverse the route". */
  fun reverse() {
    session?.takeIf { it.canReverse }?.let { edit(it.reversed()) }
  }

  fun clear() {
    session?.takeIf { it.waypoints.isNotEmpty() }?.let { edit(it.clear()) }
  }

  /** See `web-planner` "Undo in the planner". */
  fun undo() {
    val current = session ?: return
    val network = loaded ?: return
    val (restored, earlier) = history.undo(current.graph) ?: return
    remember(earlier)
    redoSnapshots = redoSnapshots + RouteSnapshot.of(current)
    showRestored(restored, network)
  }

  /** Brings back the route the last Undo took back, see "Undo in the planner". */
  fun redo() {
    val current = session ?: return
    val network = loaded ?: return
    val last = redoSnapshots.lastOrNull() ?: return
    val restored = last.restore(current.graph)
    redoSnapshots = redoSnapshots.dropLast(1)
    remember(history.record(current, restored.session))
    showRestored(restored, network)
  }

  private fun showRestored(restored: RestoredRoute, network: LoadedNetwork) {
    note = null
    message =
      restored.removedWaypoints
        .takeIf { it.isNotEmpty() }
        ?.let { text("waypointRemoved", it.joinToString()) }
    update(
      if (network.hasGeometry) restored.session.reattached(network.geometry) else restored.session
    )
  }

  /**
   * Opens the route file [text], or a route link, in place of the route, switching to its network
   * where it differs, see `web-planner` "Open a route in the planner".
   */
  fun open(text: String) {
    val fileText = RouteLink.textOf(text) ?: text
    val parsed = RouteFile.parse(fileText)
    val otherNetwork = IndexedNetworkType.of(parsed.network)
    if (otherNetwork == network && loaded != null) {
      open(parsed, asEdit = true)
      return
    }
    // The other network is only switched to if it holds the route, so a file without one leaves
    // the route as it is.
    scope.launch {
      val graph =
        try {
          source.graph(otherNetwork)
        } catch (problem: DataProblem) {
          dataProblem = problem.message
          changed()
          return@launch
        }
      if (RouteFile.resolve(parsed, graph.network.graph) == null) {
        message = text("routeFileNone")
        changed()
        return@launch
      }
      history = keptHistory(otherNetwork)
      load(otherNetwork, keptSnapshot(otherNetwork), parsed)
    }
  }

  private fun open(parsed: RouteFile.Parsed, asEdit: Boolean) {
    val network = loaded ?: return
    val current = session ?: return
    val resolved = RouteFile.resolve(parsed, current.graph)
    if (resolved == null) {
      message = text("routeFileNone")
      changed()
      return
    }
    val restored = resolved.snapshot.restore(current.graph).session
    val opened = if (network.hasGeometry) restored.reattached(network.geometry) else restored
    if (asEdit) edit(opened) else update(opened)
    val route = opened.route
    message =
      when {
        resolved.leftOut.isNotEmpty() -> text("routeFileLeftOut", resolved.leftOut.joinToString())
        route != null && RouteFile.differsFrom(route, resolved.listed) -> text("routeFileDiffers")
        else -> message
      }
    openedRoutes++
    changed()
  }

  /** Goes up with every route opened, so the page shows the whole route. */
  var openedRoutes = 0
    private set

  /** The route file's name and text, for a complete route, see "Downloads from the planner". */
  fun routeFile(): Pair<String, String>? {
    val current = session ?: return null
    val route = current.route?.takeIf { RouteFile.canShare(it) } ?: return null
    return RouteFile.fileName(route) to
      RouteFile.write(route, RouteFile.titleOf(route), current.labels)
  }

  /** The GPX file's name and text, once the route's course is known. */
  fun gpx(): Pair<String, String>? {
    val current = session ?: return null
    val route = current.route ?: return null
    val network = loaded?.takeIf { it.hasGeometry } ?: return null
    val course = network.geometry.withRoutePoints(current.routeGraph).courseOf(route) ?: return null
    if (!Gpx.canExport(route, course)) return null
    return Gpx.fileName(route) to Gpx.write(route, course)
  }

  /** The route's link, see "Route link from the planner". */
  fun link(): String? = routeFile()?.let { RouteLink.of(it.second) }

  /** The details of [place] as far as they are loaded, see "Places in the planner". */
  fun detailsOf(place: MapPlace): PlaceDetails? = places.detailsOf(place)

  /** Called when the details of a clicked place arrive. */
  var onDetails: (MapPlace) -> Unit = {}

  private fun loadDetails(place: MapPlace) {
    if (places.detailsOf(place) != null) return
    val square = PlaceSquares.squareToLoad(place.position, navigating = false, places) ?: return
    scope.launch {
      source.withSquares { origin ->
        PlaceDownloader(places, origin).loadSquare(square, plannedCourse(), nowMillis())
      }
      runCatching { onDetails(place) }
    }
  }

  private fun text(key: String, vararg arguments: String): String {
    var result = texts[key] ?: key
    arguments.forEachIndexed { index, argument -> result = result.replace("{$index}", argument) }
    return result
  }

  /** An edit by the visitor, which Undo can take back, with the [note] it leaves open, if any. */
  private fun edit(after: PlanningSession, note: TapOptions? = null) {
    val before = session ?: return
    if (loaded == null) return
    message = null
    this.note = note
    redoSnapshots = listOf()
    remember(history.record(before, after))
    update(after)
  }

  /** A change of the route, by the visitor or by the planner, kept in the browser. */
  private fun update(after: PlanningSession) {
    session = after
    save()
    changed()
    afterChange()
  }

  private fun save() {
    session?.let { kept.write(routeKey(network), RouteSnapshot.of(it).toJson()) }
  }

  private fun remember(newHistory: RouteHistory) {
    history = newHistory
    kept.write(historyKey(network), newHistory.toJson())
  }

  /**
   * The area the route covers as drawn: along its courses once they are loaded, else through its
   * knots; `null` without a route of two waypoints.
   */
  fun routeBounds(): GeoBounds? {
    val current = session ?: return null
    if (current.waypoints.size < 2) return null
    val points =
      plannedCourse()
        ?: (current.route?.legs?.flatMap { it.path?.knots ?: listOf(it.from, it.to) }
            ?: current.waypoints)
          .map { GeoPoint(it.latitude, it.longitude) }
    return GeoBounds(
      points.minOf { it.latitude },
      points.minOf { it.longitude },
      points.maxOf { it.latitude },
      points.maxOf { it.longitude },
    )
  }

  /** Whether [routeBounds] follows the courses of the whole route. */
  val routeBoundsFollowCourses: Boolean
    get() = plannedCourse() != null

  private fun plannedCourse(): List<GeoPoint>? {
    val current = session ?: return null
    val route = current.route ?: return null
    val network = loaded?.takeIf { it.hasGeometry } ?: return null
    if (route.summary !is RouteSummary.Complete) return null
    return network.geometry.withRoutePoints(current.routeGraph).courseOf(route)
  }

  /**
   * Loads the path data and place details around a complete route, then finds the ways of route
   * points, as the apps do, see `network-sync` "Path data around the route".
   */
  private fun afterChange() {
    val current = session ?: return
    val course = plannedCourse()
    val pathCourse = PathSquares.courseToLoad(current.network, course, null)
    if (pathCourse == null || pathCourse == squaresFor) {
      findWays()
      return
    }
    squaresFor = pathCourse
    scope.launch {
      source.withSquares { origin -> PathDownloader(paths, origin).load(pathCourse, nowMillis()) }
      course?.let { placeCourse ->
        source.withSquares { origin ->
          PlaceDownloader(places, origin).loadAround(placeCourse, nowMillis())
        }
      }
      findWays()
    }
  }

  private fun findWays() {
    val current = session ?: return
    if (!current.hasStraightLines) return
    val geometry = loaded?.takeIf { it.hasGeometry }?.geometry ?: return
    val ways = wayFinder.routePointWays(geometry)
    val found =
      current.routePoints.filter { it.routePoint?.straight == true }.mapNotNull(ways::wayFor)
    if (found.isEmpty()) return
    val updated = found.fold(current) { next, point -> next.withRoutePoint(point) }
    if (updated !== current) update(updated)
  }

  companion object {
    /** The network shown last. */
    const val NETWORK_KEY = "knoopbyknoop.network"

    /** The route and undo history of each network, see "Routes per network". */
    fun routeKey(network: IndexedNetworkType) = "knoopbyknoop.route.${network.name.lowercase()}"

    fun historyKey(network: IndexedNetworkType) = "knoopbyknoop.history.${network.name.lowercase()}"

    /** Where the one kept route was before routes were kept per network. */
    const val LEGACY_ROUTE_KEY = "knoopbyknoop.route"
    const val LEGACY_HISTORY_KEY = "knoopbyknoop.history"
  }
}
