package com.knoopbyknoop.web

import com.knoopbyknoop.core.GeoBounds
import com.knoopbyknoop.core.GeoPoint
import com.knoopbyknoop.core.IndexedNetworkType
import com.knoopbyknoop.core.Knot
import com.knoopbyknoop.core.KnotPlate
import com.knoopbyknoop.core.KnotRole
import com.knoopbyknoop.core.Language
import com.knoopbyknoop.core.MapFeatures
import com.knoopbyknoop.core.MapPlace
import com.knoopbyknoop.core.MapTap
import com.knoopbyknoop.core.RouteDescription
import com.knoopbyknoop.core.RouteLink
import com.knoopbyknoop.core.RouteListItem
import com.knoopbyknoop.core.TapChoice
import com.knoopbyknoop.core.TapOptions
import com.knoopbyknoop.core.WaypointRole
import com.knoopbyknoop.core.nameIn
import kotlin.js.Date
import kotlin.js.json
import kotlin.math.abs
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.browser.window
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.await
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.khronos.webgl.Int8Array
import org.w3c.dom.Element
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLButtonElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement
import org.w3c.dom.events.KeyboardEvent
import org.w3c.dom.url.URL
import org.w3c.fetch.RequestInit
import org.w3c.files.Blob
import org.w3c.files.BlobPropertyBag
import org.w3c.files.File
import org.w3c.files.get

/** The website's files, read with the browser's `fetch`. */
private class BrowserFetcher : Fetcher {

  override suspend fun bytes(path: String): ByteArray {
    val response = window.fetch(path).await()
    if (!response.ok) throw IllegalStateException("$path: HTTP ${response.status}")
    return Int8Array(response.arrayBuffer().await()).unsafeCast<ByteArray>()
  }

  override suspend fun range(path: String, offset: Long, size: Int): ByteArray {
    val init = RequestInit(headers = json("Range" to "bytes=$offset-${offset + size - 1}"))
    val response = window.fetch(path, init).await()
    if (response.status.toInt() != 206)
      throw IllegalStateException("$path: HTTP ${response.status}")
    val bytes = Int8Array(response.arrayBuffer().await()).unsafeCast<ByteArray>()
    if (bytes.size != size) throw IllegalStateException("$path: ${bytes.size} bytes, not $size")
    return bytes
  }
}

/** The browser's storage, see `web-planner` "Route kept in the browser". */
private class BrowserKept : Kept {
  override fun read(key: String): String? = localStorage.getItem(key)

  override fun write(key: String, value: String) = localStorage.setItem(key, value)
}

private class WebNetworkSource(private val data: PublishedData) : NetworkSource {
  override suspend fun graph(network: IndexedNetworkType): NetworkSource.Loaded {
    val (file, sha) = data.graph(network)
    return NetworkSource.Loaded(
      LoadedNetwork(
        network,
        file.graph,
        com.knoopbyknoop.core.NetworkGeometry.straightLines(file.graph),
        false,
      ),
      sha,
    )
  }

  override suspend fun courses(loaded: NetworkSource.Loaded): LoadedNetwork {
    val network = loaded.network
    val geometry = data.geometry(network.network, network.graph, loaded.graphSha256)
    return LoadedNetwork(network.network, network.graph, geometry, true)
  }

  override suspend fun <T> withSquares(load: (com.knoopbyknoop.core.PathDataOrigin) -> T): T? =
    try {
      data.withSquares(load)
    } catch (exception: dynamic) {
      null
    }
}

/** Shorthand for building the page. */
private fun element(
  tag: String,
  className: String? = null,
  text: String? = null,
  build: HTMLElement.() -> Unit = {},
): HTMLElement {
  val element = document.createElement(tag) as HTMLElement
  className?.let { element.className = it }
  text?.let { element.textContent = it }
  element.build()
  return element
}

/** A trash can, as in the apps' remove buttons. */
private const val TRASH_ICON =
  "<svg width=\"16\" height=\"16\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" " +
    "stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\" aria-hidden=\"true\">" +
    "<path d=\"M4 7h16\"/><path d=\"M10 11v6\"/><path d=\"M14 11v6\"/>" +
    "<path d=\"M6 7l1 13h10l1-13\"/><path d=\"M9 7V4h6v3\"/></svg>"

/** A magnifier, for the search button on the map. */
private const val SEARCH_ICON =
  "<svg width=\"22\" height=\"22\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" " +
    "stroke-width=\"2\" stroke-linecap=\"round\" aria-hidden=\"true\">" +
    "<circle cx=\"11\" cy=\"11\" r=\"7\"/><path d=\"M20 20l-4-4\"/></svg>"

/** The icons of the Save/Share items: link, route file, GPX track, QR code. */
private val SHARE_ICONS =
  listOf(
    "<path d=\"M10 14a4 4 0 0 0 6 0l3-3a4 4 0 0 0-6-6l-1 1\"/>" +
      "<path d=\"M14 10a4 4 0 0 0-6 0l-3 3a4 4 0 0 0 6 6l1-1\"/>",
    "<path d=\"M6 3h8l4 4v14H6z\"/><path d=\"M14 3v4h4\"/><path d=\"M12 11v6\"/>" +
      "<path d=\"M9 14l3 3 3-3\"/>",
    "<path d=\"M4 18c3-8 6 0 9-6s5-4 7-8\"/><circle cx=\"4\" cy=\"18\" r=\"1.5\"/>" +
      "<circle cx=\"20\" cy=\"4\" r=\"1.5\"/>",
    "<rect x=\"4\" y=\"4\" width=\"6\" height=\"6\"/><rect x=\"14\" y=\"4\" width=\"6\" " +
      "height=\"6\"/><rect x=\"4\" y=\"14\" width=\"6\" height=\"6\"/>" +
      "<path d=\"M14 14h2v2h-2z\"/><path d=\"M18 18h2v2h-2z\"/>",
  )

private fun icon(paths: String) =
  "<svg width=\"20\" height=\"20\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" " +
    "stroke-width=\"2\" stroke-linecap=\"round\" stroke-linejoin=\"round\" aria-hidden=\"true\">" +
    paths +
    "</svg>"

private fun button(
  text: String,
  className: String? = null,
  onClick: () -> Unit,
): HTMLButtonElement =
  (element("button", className, text) as HTMLButtonElement).apply {
    type = "button"
    addEventListener("click", { onClick() })
  }

/**
 * The planner page, see `web-planner`: the panel beside the map, built from the planner's state
 * whenever it changes.
 */
class PlannerPage(private val root: HTMLElement) {

  private val siteRoot = root.getAttribute("data-root") ?: "/"
  private val language =
    when (root.getAttribute("data-language")) {
      "de" -> Language.DE
      "nl" -> Language.NL
      "fr" -> Language.FR
      else -> Language.EN
    }
  private val texts: Map<String, String> =
    document.getElementById("planner-texts")?.textContent?.let { text ->
      val parsed: dynamic = JSON.parse(text)
      val keys: Array<String> = js("Object.keys(parsed)")
      keys.associateWith { parsed[it] as String }
    } ?: mapOf()

  private fun text(key: String, vararg arguments: String): String {
    var result = texts[key] ?: key
    arguments.forEachIndexed { index, argument -> result = result.replace("{$index}", argument) }
    return result
  }

  private val scope = MainScope()
  private val data = PublishedData(BrowserFetcher(), "${siteRoot}data/")
  private val planner =
    Planner(
      WebNetworkSource(data),
      BrowserKept(),
      language,
      texts,
      scope,
      nowMillis = { Date.now().toLong() },
    )
  private val searcher = PlaceSearcher { url ->
    val response = window.fetch(url).await()
    if (response.ok) response.text().await() else null
  }

  /** Whether the keys are shown as on Apple devices (⌘), see "Shortcut hints in the planner". */
  private val apple: Boolean = run {
    val navigator = window.navigator.asDynamic()
    val platform =
      (navigator.userAgentData?.platform as? String) ?: (navigator.platform as? String) ?: ""
    Regex("mac|iphone|ipad|ios", RegexOption.IGNORE_CASE).containsMatchIn(platform)
  }

  /** Touch-only devices show no key hints. */
  private val showKeyHints = !window.matchMedia("(hover: none) and (pointer: coarse)").matches

  private val panel = element("div", "planner-panel")
  private val searchResults = element("ul", "search-results")
  private val searchInput =
    (element("input") as HTMLInputElement).apply {
      type = "search"
      placeholder = text("search.placeholder")
      setAttribute("aria-label", text("search.placeholder"))
      setAttribute("aria-keyshortcuts", Shortcuts.ariaKeys(ShortcutAction.FOCUS_SEARCH, apple))
      addEventListener("input", { search(value) })
    }
  /** Built once, so redrawing keeps what is typed and the focus. */
  private val searchBox = element("div", "search") { append(searchInput, searchResults) }

  /**
   * The search over the map, opened by its button or Cmd/Ctrl+F, see `web-planner` "Place search in
   * the planner".
   */
  private val searchPopover =
    element("div", "search-popover") {
      hidden = true
      setAttribute("role", "search")
      append(
        searchBox,
        button("✕", "icon close") { closeSearch() }
          .apply { setAttribute("aria-label", text("search.close")) },
      )
    }
  private var searchOpen = false

  /** The network switch in the map's top left corner, drawn anew with the panel. */
  private val networkControl = element("div", "map-control network-switch")

  /** The search and shortcut list buttons in the map's top right corner. */
  private val mapButtons =
    element("div", "map-control map-buttons") {
      append(
        button("", "round") { openSearch() }
          .apply {
            innerHTML = SEARCH_ICON
            setAttribute("aria-label", text("search.placeholder"))
            setAttribute(
              "aria-keyshortcuts",
              Shortcuts.ariaKeys(ShortcutAction.FOCUS_SEARCH, apple),
            )
            title =
              if (showKeyHints)
                Shortcuts.withHint(text("search.placeholder"), ShortcutAction.FOCUS_SEARCH, apple)
              else text("search.placeholder")
          }
      )
      // Only where a keyboard is likely, as the list is about keys.
      if (showKeyHints)
        append(
          button("?", "round") { showShortcuts() }
            .apply {
              setAttribute("aria-label", text("shortcuts.title"))
              setAttribute(
                "aria-keyshortcuts",
                Shortcuts.ariaKeys(ShortcutAction.SHOW_SHORTCUTS, apple),
              )
              title =
                Shortcuts.withHint(text("shortcuts.title"), ShortcutAction.SHOW_SHORTCUTS, apple)
            }
        )
    }

  /** The choice of a route file, kept across redraws so a shortcut can open it. */
  private val fileInput =
    (element("input") as HTMLInputElement).apply {
      type = "file"
      accept = ".knoop,text/markdown,text/plain"
      hidden = true
      addEventListener(
        "change",
        {
          files?.get(0)?.let { openFile(it) }
          value = ""
        },
      )
    }

  /** The list of shortcuts, see "List of keyboard shortcuts"; built when first shown. */
  private var shortcutList: HTMLElement? = null
  private val mapElement = element("div", "planner-map")

  /** Over the map while the network or its courses load, see `web-planner` "Loading shown". */
  private val mapStatus =
    element("p", "map-status") {
      setAttribute("role", "status")
      setAttribute("aria-live", "polite")
    }
  private val darkQuery = window.matchMedia("(prefers-color-scheme: dark)")
  private val mapView =
    MapView(mapElement, siteRoot, darkQuery.matches, text("map.label")) {
      latitude,
      longitude,
      radius,
      place,
      x,
      y ->
      clicked(latitude, longitude, radius, place)
    }

  private var searchQuery = ""
  private var searchResult: SearchResult = SearchResult.None
  private var searchJob: Job? = null
  private var card: Card? = null
  private var copied = false

  /** Save/Share opened from its button, see "Save/Share in the planner". */
  private var shareMenuOpen = false

  /** Save/Share over the map, opened by Cmd/Ctrl+S, or from the menu for the QR code. */
  private val shareOverlay =
    element("div", "share-overlay") {
      hidden = true
      addEventListener("click", { event -> if (event.target === this) closeShare() })
    }

  /** Where the focus was before Save/Share opened over the map, to go back to. */
  private var focusBeforeShare: HTMLElement? = null

  /** The legs opened in the route list. */
  private val openLegs = OpenLegs()

  /** Each waypoint's distance from the start when the list was last drawn, by knot. */
  private var shownTotals: Map<Long, Int> = mapOf()
  private var fittedNetwork: Any? = null
  private var fittedOpened = 0
  private var refitWithCourses = false

  /** The note last shown, to tell a new one or a choice from a redraw. */
  private var shownNote: TapOptions? = null
  private var noteTimer: Int? = null

  /**
   * Where the note's line is announced, kept across redraws so screen readers hear it, see
   * `web-planner` "Changing what a clicked knot became".
   */
  private val noteAnnouncer =
    element("p", "visually-hidden") {
      setAttribute("role", "status")
      setAttribute("aria-live", "polite")
    }

  /** The clicked spot or place, with its choices, shown at [position]. */
  private class Card(val offer: MapTap.Offer?, val place: MapPlace?, val position: GeoPoint)

  init {
    root.textContent = ""
    root.append(panel, mapElement, noteAnnouncer)
    mapElement.append(mapStatus, searchPopover, shareOverlay)
    mapView.addControl(networkControl, "top-left")
    mapView.addControl(mapButtons, "top-right")
    // A click beside Save/Share's menu closes it.
    document.addEventListener(
      "pointerdown",
      { event ->
        val target = event.target as? Element
        if (shareMenuOpen && target?.closest(".share") == null) {
          shareMenuOpen = false
          render()
        }
      },
    )
    darkQuery.addEventListener("change", { mapView.setDark(darkQuery.matches) })
    // Only other tabs' changes come as storage events.
    window.addEventListener(
      "storage",
      { event -> planner.keptElsewhere(event.unsafeCast<org.w3c.dom.StorageEvent>().key) },
    )
    mapView.onZoom = { showMapStatus() }
    planner.onChange = { render() }
    planner.onDetails = { render() }
    enableDropping()
    document.addEventListener("keydown", { event -> keyPressed(event.unsafeCast<KeyboardEvent>()) })
    planner.start()
    openFromAddress()
    render()
  }

  /** A route link forwarded here, see `web-planner` "Open a route in the planner". */
  private fun openFromAddress() {
    val hash = window.location.hash.removePrefix("#")
    if (hash.isEmpty()) return
    window.history.replaceState(null, "", window.location.pathname)
    planner.open(RouteLink.PAGE + "#" + hash)
  }

  private fun clicked(latitude: Double, longitude: Double, radius: Double, place: MapPlace?) {
    if (card != null) {
      closeCard()
      return
    }
    when (val clicked = planner.click(latitude, longitude, radius, place)) {
      is Clicked.Done -> closeCard()
      is Clicked.Offer -> {
        card = Card(clicked.offer, clicked.offer.place, clicked.offer.position)
        mapView.showOffer(clicked.offer.position, clicked.offer.place?.kind)
        render()
      }
      is Clicked.PlaceOnly -> {
        card = Card(null, clicked.place, clicked.place.position)
        mapView.showOffer(clicked.place.position, clicked.place.kind)
        render()
      }
    }
  }

  private fun closeCard() {
    if (card == null) return
    card = null
    mapView.showOffer(null)
    render()
  }

  private fun enableDropping() {
    mapElement.addEventListener("dragover", { event -> event.preventDefault() })
    mapElement.addEventListener(
      "drop",
      { event ->
        event.preventDefault()
        // The browser's file list, read by index: it has no get() of its own.
        val file =
          event.unsafeCast<org.w3c.dom.DragEvent>().dataTransfer?.files?.get(0)
            ?: return@addEventListener
        openFile(file)
      },
    )
  }

  private fun openFile(file: File) {
    scope.launch {
      val text = file.asDynamic().text().unsafeCast<kotlin.js.Promise<String>>().await()
      planner.open(text)
    }
  }

  private fun openSearch() {
    searchOpen = true
    searchPopover.hidden = false
    searchInput.focus()
    searchInput.select()
    if (searchResult == SearchResult.None && searchInput.value.isNotBlank())
      search(searchInput.value)
  }

  /** Closes the search; the text stays for the next time, see "Escape closes the top layer". */
  private fun closeSearch() {
    if (!searchOpen) return
    searchOpen = false
    searchPopover.hidden = true
    searchJob?.cancel()
    searchResult = SearchResult.None
    renderSearch()
  }

  private fun search(query: String) {
    searchQuery = query
    searchJob?.cancel()
    val network = planner.loaded
    if (network == null || query.trim().length < 3) {
      searchResult = SearchResult.None
      renderSearch()
      return
    }
    searchJob = scope.launch {
      delay(300)
      searchResult = SearchResult.Searching
      renderSearch()
      val center = mapView.map.getCenter()
      searchResult =
        searcher.search(
          query,
          GeoPoint(center.lat as Double, center.lng as Double),
          network,
          language,
        )
      renderSearch()
    }
  }

  private fun renderSearch() {
    searchResults.textContent = ""
    when (val result = searchResult) {
      SearchResult.None -> {}
      SearchResult.Searching ->
        searchResults.append(element("li", "note", text("search.searching")))
      SearchResult.NoHits -> searchResults.append(element("li", "note", text("search.noHits")))
      SearchResult.Unavailable ->
        searchResults.append(element("li", "note", text("search.unavailable")))
      is SearchResult.Hits ->
        result.hits.forEach { hit ->
          searchResults.append(
            element("li") {
              append(
                button("", "hit") {
                    closeSearch()
                    mapView.mark(GeoPoint(hit.latitude, hit.longitude))
                  }
                  .apply {
                    append(
                      element("strong", text = hit.name),
                      element("span", text = hit.description),
                    )
                  }
              )
            }
          )
        }
    }
  }

  private fun render() {
    val network = planner.loaded
    val session = planner.session
    mapView.show(network, session)
    // Only on the first load: switching the network keeps the map where it is.
    if (network != null && fittedNetwork == null && session != null) {
      fittedNetwork = network.graph
      refitWithCourses = !planner.routeBoundsFollowCourses && planner.routeBounds() != null
      mapView.movedByVisitor = false
      val bounds = planner.routeBounds() ?: GeoBounds.of(network.graph)
      bounds?.let { mapView.fit(it) }
    }
    // The courses bend away from the knots: fit again once they are in, unless the map was moved.
    if (refitWithCourses && planner.routeBoundsFollowCourses) {
      refitWithCourses = false
      if (!mapView.movedByVisitor) planner.routeBounds()?.let { mapView.fit(it) }
    }
    if (planner.openedRoutes != fittedOpened) {
      fittedOpened = planner.openedRoutes
      planner.routeBounds()?.let { mapView.fit(it) }
    }
    showMapStatus()
    val kept = keepFocus()
    panel.textContent = ""
    networkControl.textContent = ""
    networkControl.append(networkSwitch())
    planner.dataProblem?.let { panel.append(element("p", "message problem", text("data.problem"))) }
    planner.message?.let {
      panel.append(element("p", "message", it) { setAttribute("role", "status") })
    }
    noteChanged()
    // Each part on its own, so one that fails to draw leaves the others.
    // Save/Share and Open above the route, so the menu opens over it, not off the screen.
    // Without waypoints planning comes first, see "Panel before a route in the planner".
    val parts: List<() -> Element?> =
      if (planner.session?.waypoints?.isEmpty() == true) listOf({ route() }, { handOff() })
      else listOf({ handOff() }, { route() })
    for (part in parts) {
      try {
        part()?.let { panel.append(it) }
      } catch (exception: dynamic) {
        console.error("Knoop by Knoop: drawing the panel failed", exception)
      }
    }
    try {
      card.let { mapView.showCard(it?.let { shown -> cardOf(shown) }, it?.position) }
    } catch (exception: dynamic) {
      console.error("Knoop by Knoop: drawing the place card failed", exception)
    }
    if (!shareOverlay.hidden && planner.link() == null) closeShare()
    kept()
  }

  /**
   * The notice over the map: what is loading, else a hint to zoom in while the knots aren't drawn,
   * with buttons for both, see `web-planner` "Loading shown" and "First view".
   */
  private fun showMapStatus() {
    val (status, busy) =
      when (planner.loadingStage) {
        Planner.Loading.NETWORK -> text("data.loading") to true
        Planner.Loading.COURSES -> text("data.loadingCourses") to true
        Planner.Loading.NOTHING ->
          (if (planner.loaded != null && !mapView.knotsShown) text("map.zoomIn") else null) to false
      }
    // Called on every step of a zoom: the buttons stay while the note does, so a click on them or
    // the keyboard focus isn't lost.
    if (status == shownMapStatus) return
    shownMapStatus = status
    mapStatus.textContent = status ?: ""
    mapStatus.hidden = status == null
    mapStatus.classList.toggle("busy", busy)
    if (status != null && !busy)
      mapStatus.append(
        element("span", "actions") {
          append(
            button(text("map.zoomInButton")) { mapView.zoomToKnots() },
            button(text("map.searchButton")) { openSearch() },
          )
        }
      )
  }

  private var shownMapStatus: String? = null

  /**
   * What redrawing the panel would lose: the control with the keyboard focus (with the place of the
   * cursor in a text field), the lists opened and how far the panel is scrolled. Returns what puts
   * them back after the redraw, see `web-planner` "Panel keeps the focus". Controls are known by
   * their kind and name, and the how-manyth of that name they are.
   */
  private fun keepFocus(): () -> Unit {
    fun keysOf(selector: String): List<Pair<String, Element>> {
      val counts = mutableMapOf<String, Int>()
      val elements = panel.querySelectorAll(selector)
      return (0 until elements.length).map { index ->
        val element = elements.item(index) as Element
        val name =
          element.getAttribute("aria-label")
            ?: (if (element.tagName == "DETAILS") element.querySelector("summary")?.textContent
            else null)
            ?: element.textContent
            ?: ""
        val base = element.tagName + "|" + name
        val count = counts[base] ?: 0
        counts[base] = count + 1
        "$base|$count" to element
      }
    }
    val active = document.activeElement
    val focused = keysOf(FOCUSABLE).firstOrNull { it.second === active }?.first
    val input = active as? HTMLInputElement
    val selection = input?.let { (it.selectionStart ?: 0) to (it.selectionEnd ?: 0) }
    val opened =
      keysOf("details").filter { it.second.hasAttribute("open") }.map { it.first }.toSet()
    val scroll = panel.scrollTop
    val windowScroll = window.scrollY
    return {
      keysOf("details").filter { it.first in opened }.forEach { it.second.setAttribute("open", "") }
      panel.scrollTop = scroll
      if (focused != null) {
        val again = keysOf(FOCUSABLE).firstOrNull { it.first == focused }?.second as? HTMLElement
        again?.asDynamic()?.focus(json("preventScroll" to true))
        if (again is HTMLInputElement && selection != null) {
          runCatching { again.setSelectionRange(selection.first, selection.second) }
        }
      }
      window.scrollTo(window.scrollX, windowScroll)
    }
  }

  private companion object {
    const val FOCUSABLE = "button, input, a[href], summary"

    /** How long the note stays after it appeared or the last choice. */
    const val NOTE_MILLIS = 6_000

    /** The note's badges beside the map's, so three fit side by side in a button. */
    const val PREVIEW_SCALE = 0.8
  }

  private fun networkSwitch() =
    element("div", "segments") {
      setAttribute("role", "group")
      setAttribute("aria-label", text("network.label"))
      for ((network, key) in
        listOf(
          IndexedNetworkType.CYCLING to "network.cycling",
          IndexedNetworkType.HIKING to "network.hiking",
        )) {
        append(
          button(text(key), if (planner.network == network) "selected" else null) {
              planner.switchNetwork(network)
            }
            .apply { setAttribute("aria-pressed", (planner.network == network).toString()) }
        )
      }
    }

  /**
   * A new note or a choice: its line announced and its time started, see "Changing what a clicked
   * knot became".
   */
  private fun noteChanged() {
    val note = planner.note
    if (note === shownNote) return
    shownNote = note
    noteTimer?.let { window.clearTimeout(it) }
    noteTimer = null
    if (note == null) {
      noteAnnouncer.textContent = ""
      mapView.showNote(null, null)
      return
    }
    // After a choice the note is drawn anew: the focus goes back to the chosen button.
    val focused =
      (document.activeElement as? HTMLElement)
        ?.takeIf { it.closest(".tap-note") != null }
        ?.getAttribute("aria-label")
    val content = noteOf(note)
    mapView.showNote(content, GeoPoint(note.knot.latitude, note.knot.longitude))
    focused?.let { label ->
      (content.querySelector("button[aria-label=\"$label\"]") as? HTMLElement)
        ?.asDynamic()
        ?.focus(json("preventScroll" to true))
    }
    noteAnnouncer.textContent = noteLine(note)
    startNoteTimer()
  }

  /**
   * Closes the note after [NOTE_MILLIS], unless the pointer is over it or the focus in it; then it
   * waits for them to leave, see [noteOf].
   */
  private fun startNoteTimer() {
    noteTimer?.let { window.clearTimeout(it) }
    noteTimer =
      window.setTimeout(
        {
          noteTimer = null
          val shown = document.querySelector(".tap-note")
          val used = shown != null && (shown.matches(":hover") || shown.matches(":focus-within"))
          if (!used) planner.closeNote()
        },
        NOTE_MILLIS,
      )
  }

  private fun noteLine(note: TapOptions): String {
    val role =
      if (note.roundTrip && note.role == WaypointRole.END) "roundTrip"
      else note.role.name.lowercase()
    return when {
      note.knot.isRoutePoint && note.fromWaypoint -> text("tapNote.spotIs.$role")
      note.knot.isRoutePoint -> text("tapNote.spot.$role")
      // A clicked waypoint: what it is, see "Note for a clicked waypoint".
      note.fromWaypoint -> text("tapNote.is.$role", note.knot.ref)
      else -> text("tapNote.knot.$role", note.knot.ref)
    }
  }

  private fun roleText(role: WaypointRole) =
    when (role) {
      WaypointRole.START -> text("role.start")
      WaypointRole.STOP -> text("role.stop")
      WaypointRole.END -> text("role.end")
    }

  /** The note after a click: what the knot became, and the three roles with their badges. */
  private fun noteOf(note: TapOptions) =
    element("section", "tap-note") {
      setAttribute(
        "aria-label",
        text(if (note.fromWaypoint) "tapNote.waypointLabel" else "tapNote.label"),
      )
      val head = element("div", "head")
      head.append(element("p", "line", noteLine(note)))
      if (note.remove != null) {
        // A trash can alone, named for screen readers and as a tooltip.
        head.append(
          button("", "remove") { planner.removeFromNote() }
            .apply {
              innerHTML = TRASH_ICON
              setAttribute("aria-label", text("tapNote.remove"))
              title = text("tapNote.remove")
            }
        )
      }
      append(head)
      val choices = element("div", "choices")
      for (choice in note.choices) choices.append(choiceButton(choice))
      append(choices)
      // Used when the time ran out: it starts again once the pointer or the focus leave.
      fun leaving() {
        if (noteTimer == null && planner.note != null) startNoteTimer()
      }
      addEventListener("mouseleave", { leaving() })
      addEventListener(
        "focusout",
        { event ->
          val to = event.asDynamic().relatedTarget as? org.w3c.dom.Node
          if (to == null || !this.contains(to)) leaving()
        },
      )
    }

  private fun choiceButton(choice: TapChoice): HTMLButtonElement {
    val label = if (choice.roundTrip) text("role.roundTrip") else roleText(choice.role)
    // The stop button is wider, for its three badges and longer names such as "Zwischenstopp".
    val classes =
      listOfNotNull(
        "stop".takeIf { choice.role == WaypointRole.STOP },
        "selected".takeIf { choice.current },
      )
    return button("", classes.joinToString(" ").ifEmpty { null }) {
        if (!choice.current) planner.choose(choice)
      }
      .apply {
        setAttribute("aria-label", label)
        setAttribute("aria-pressed", choice.current.toString())
        if (choice.current) setAttribute("aria-disabled", "true")
        val preview = element("span", "preview") { setAttribute("aria-hidden", "true") }
        if (choice.preview.moreBefore) preview.append(element("span", "more", "…"))
        choice.preview.knots.forEach { routeKnot ->
          val knot = routeKnot.knot
          val name =
            "route-${routeKnot.role.name.lowercase()}-${KnotPlate.of(knot.signRegion).key}-" +
              "${knot.ref}-${knot.routePoint?.placeKind ?: ""}"
          mapImage(name, darkQuery.matches)?.let { canvas ->
            // Drawn at twice the size for sharpness, shown smaller, so three fit in a button.
            canvas.style.width = "${canvas.width / PIXEL_RATIO * PREVIEW_SCALE}px"
            preview.append(canvas)
          }
        }
        if (choice.preview.moreAfter) preview.append(element("span", "more", "…"))
        append(preview, element("span", "label", label))
      }
  }

  private fun cardOf(card: Card) =
    element("section", "card") {
      setAttribute("aria-label", text("card.label"))
      card.place?.let { place ->
        val content =
          PlaceCard.of(place, planner.detailsOf(place), nowInCoveredArea(), language) { text(it) }
        append(element("h2", text = content.title))
        content.kind?.let { append(element("p", "kind", it)) }
        content.status?.let {
          append(element("p", if (it.open) "status open" else "status closed", it.text))
        }
        content.hours?.let { append(element("p", "hours", it)) }
        content.website?.let { uri ->
          append(
            element("p") {
              append(
                (element("a", text = content.websiteText ?: uri) as HTMLAnchorElement).apply {
                  href = uri
                  rel = "noopener"
                }
              )
            }
          )
        }
        content.dial?.let { uri ->
          append(
            element("p") {
              append(
                (element("a", text = content.phoneText ?: uri) as HTMLAnchorElement).apply {
                  href = uri
                }
              )
            }
          )
        }
      }
      val actions = element("div", "actions")
      card.offer?.let { offer ->
        actions.append(
          button(text("card.add"), "primary") {
            this@PlannerPage.card = null
            mapView.showOffer(null)
            planner.add(offer)
          }
        )
      }
      actions.append(button(text("card.close")) { closeCard() })
      append(actions)
    }

  private fun knotName(knot: Knot, position: Int): String {
    val session = planner.session ?: return ""
    session.labelOf(knot)?.let {
      return it
    }
    knot.routePoint?.placeName?.let {
      return it
    }
    if (knot.isRoutePoint) return text("routePoint")
    return knot.place?.nameIn(language) ?: ""
  }

  private fun route() =
    element("section", "route") {
      setAttribute("aria-label", text("route.label"))
      val session = planner.session ?: return@element
      val description = planner.description
      val head = element("div", "route-head")
      head.append(
        element("p", "distance") {
          if (description is RouteDescription.Complete)
            append(
              element("strong", text = description.distance),
              element("span", text = description.duration),
            )
        }
      )
      undoAndRedo().forEach { head.append(it) }
      if (session.waypoints.isEmpty()) {
        append(
          element("h2", text = text("route.planARide")),
          element("p", "hint", text("route.empty")),
          element("div", "actions") {
            append(button(text("route.searchButton"), "primary") { openSearch() })
            // A cleared route can be brought back.
            undoAndRedo().forEach { append(it) }
          },
        )
        return@element
      }
      append(head)
      when (description) {
        is RouteDescription.StartOnly -> append(element("p", "hint", text("route.startOnly")))
        is RouteDescription.Unreachable ->
          append(
            element(
              "p",
              "message problem",
              text("route.unreachable", description.legs.joinToString(", ")),
            )
          )
        else -> {}
      }
      append(routeList())
      val actions = element("div", "actions")
      if (session.canReturnToStart)
        actions.append(button(text("backToStart")) { planner.returnToStart() })
      if (session.canReverse) actions.append(button(text("reverse")) { planner.reverse() })
      actions.append(button(text("clear")) { planner.clear() })
      append(actions)
      if (description is RouteDescription.Complete) ferries(description)?.let { append(it) }
    }

  /**
   * The waypoints with their distances from the start, and the legs between them with the knots
   * they pass, see "Edit the waypoints" and "Route summary in the planner".
   */
  private fun routeList(): HTMLElement {
    val session = planner.session!!
    val items = MapFeatures.routeList(session)
    val totals =
      items
        .filterIsInstance<RouteListItem.Waypoint>()
        .mapNotNull { item ->
          item.metersFromStart?.let { item.knot.id to it }
        }
        .toMap()
    // Totals that changed with the last edit light up, see the mockups' "Dropped".
    val changed =
      if (shownTotals.isEmpty()) setOf()
      else totals.filter { (id, meters) -> shownTotals[id].let { it != null && it != meters } }.keys
    shownTotals = totals
    val positions = items.filterIsInstance<RouteListItem.Waypoint>().map { it.position }
    val list = element("ol", "waypoints")
    var row = 0
    for (item in items) {
      when (item) {
        is RouteListItem.Waypoint -> {
          list.append(waypointRow(item, row, positions, list, item.knot.id in changed))
          row++
        }
        is RouteListItem.Leg -> list.append(legRow(item))
      }
    }
    return list
  }

  private fun roleText(role: KnotRole) =
    when (role) {
      KnotRole.START -> text("role.start")
      KnotRole.END -> text("role.end")
      else -> text("role.stop")
    }

  /** The badge of [knot] in [role], drawn as on the map, [scale] times the map's size. */
  private fun badge(knot: Knot, role: KnotRole, scale: Double): HTMLElement =
    element("span", "badge") {
      setAttribute("aria-hidden", "true")
      val name =
        "route-${role.name.lowercase()}-${KnotPlate.of(knot.signRegion).key}-" +
          "${knot.ref}-${knot.routePoint?.placeKind ?: ""}"
      mapImage(name, darkQuery.matches)?.let { canvas ->
        canvas.style.width = "${canvas.width / PIXEL_RATIO * scale}px"
        append(canvas)
      }
    }

  private fun distanceText(meters: Int) =
    if (meters == 0) "0 km" else MapFeatures.formatDistance(meters, language)

  private fun waypointRow(
    item: RouteListItem.Waypoint,
    row: Int,
    positions: List<Int>,
    list: HTMLElement,
    changed: Boolean,
  ): HTMLElement {
    val session = planner.session!!
    val knot = item.knot
    val name = knotName(knot, item.position)
    val label = knot.ref.ifEmpty { name }
    return element("li", "waypoint") {
      val li = this
      if (positions.size > 1)
        append(
          button("⋮⋮", "handle") {}
            .apply {
              setAttribute("aria-label", text("move.handle", label))
              addEventListener(
                "keydown",
                { event ->
                  val key = event.unsafeCast<KeyboardEvent>().key
                  val to =
                    when (key) {
                      "ArrowUp" -> row - 1
                      "ArrowDown" -> row + 1
                      else -> return@addEventListener
                    }
                  event.preventDefault()
                  if (to in positions.indices) planner.move(positions[row], positions[to])
                },
              )
              addEventListener(
                "pointerdown",
                { event -> startDrag(event.asDynamic(), li, list, row, positions) },
              )
            }
        )
      append(
        badge(knot, item.role, 1.0),
        element("span", "name") {
          append(element("strong", text = roleText(item.role)), element("span", text = name))
        },
        element("span", if (changed) "total changed" else "total") {
          item.metersFromStart?.let { textContent = distanceText(it) }
        },
      )
      if (session.canRemoveWaypoints)
        append(
          button("✕", "icon") { planner.remove(item.position) }
            .apply { setAttribute("aria-label", text("remove", label)) }
        )
    }
  }

  private fun legRow(leg: RouteListItem.Leg): HTMLElement =
    element("li", "leg") {
      val length = MapFeatures.formatDistance(leg.meters, language)
      if (leg.passed.isEmpty()) {
        append(element("span", "leg-line", length))
        return@element
      }
      val open = openLegs.isOpen(leg)
      append(
        button("", "leg-line") {
            openLegs.toggle(leg)
            render()
          }
          .apply {
            setAttribute("aria-expanded", open.toString())
            append(
              element("span", "chevron", if (open) "▾" else "▸") {
                setAttribute("aria-hidden", "true")
              },
              element("span", text = length),
            )
            if (!open) {
              append(element("span", text = "· " + text("route.passes")))
              leg.passed.forEach { append(badge(it.knot, KnotRole.PASSED, 0.6)) }
              append(
                element(
                  "span",
                  "visually-hidden",
                  leg.passed.joinToString(", ") { it.knot.ref.ifEmpty { text("routePoint") } },
                )
              )
            }
          }
      )
      if (open)
        append(
          element("ul", "passed") {
            leg.passed.forEach { passed ->
              append(
                element("li") {
                  append(
                    badge(passed.knot, KnotRole.PASSED, 0.75),
                    element("span", "name", passed.knot.place?.nameIn(language) ?: ""),
                    element("span", "total", distanceText(passed.metersFromStart)),
                  )
                }
              )
            }
          }
        )
    }

  /**
   * Drags the waypoint of [row] by its handle: it lifts and follows the pointer while the others
   * slide aside, and is moved once let go, see "Edit the waypoints".
   */
  private fun startDrag(
    event: dynamic,
    row: HTMLElement,
    list: HTMLElement,
    from: Int,
    positions: List<Int>,
  ) {
    if (event.button != 0) return
    val handle = event.currentTarget as HTMLElement
    handle.asDynamic().setPointerCapture(event.pointerId)
    val rows =
      list.querySelectorAll("li.waypoint").let { all ->
        (0 until all.length).map { all.item(it) as HTMLElement }
      }
    val startY = event.clientY as Double
    var dragging = false
    var target = from
    var tops = listOf<Double>()
    fun move(moved: dynamic) {
      val y = moved.clientY as Double
      if (!dragging) {
        if (abs(y - startY) < 4) return
        dragging = true
        // The legs fade while dragging; the waypoints take each other's places.
        tops = rows.map { it.getBoundingClientRect().top }
        list.classList.add("reordering")
        row.classList.add("lifted")
      }
      val offset = y - startY
      val at = tops[from] + offset
      target = tops.indices.minBy { abs(tops[it] - at) }
      row.style.transform = "translateY(${offset}px)"
      rows.forEachIndexed { index, other ->
        if (index == from) return@forEachIndexed
        val shift =
          when {
            from < target && index in from + 1..target -> tops[index - 1] - tops[index]
            target < from && index in target until from -> tops[index + 1] - tops[index]
            else -> 0.0
          }
        other.style.transform = if (shift == 0.0) "" else "translateY(${shift}px)"
      }
    }
    lateinit var end: (dynamic) -> Unit
    val moveListener: (dynamic) -> Unit = { moved -> move(moved) }
    end = { _ ->
      handle.removeEventListener("pointermove", moveListener)
      handle.removeEventListener("pointerup", end)
      handle.removeEventListener("pointercancel", end)
      list.classList.remove("reordering")
      row.classList.remove("lifted")
      rows.forEach { it.style.transform = "" }
      if (dragging && target != from) planner.move(positions[from], positions[target])
    }
    handle.addEventListener("pointermove", moveListener)
    handle.addEventListener("pointerup", end)
    handle.addEventListener("pointercancel", end)
  }

  /** The ferries on the route, see "Ferries in the planner"; `null` without any. */
  private fun ferries(description: RouteDescription.Complete): HTMLElement? {
    if (description.ferries.isEmpty()) return null
    return element("div", "summary") {
      append(element("h3", text = text("ferries.title")))
      val now = nowInCoveredArea()
      val ferries = element("ul", "ferries")
      description.ferries.forEach { ferry ->
        ferries.append(
          element("li") {
            val status = ferry.statusAt(now)
            append(
              element("details") {
                append(
                  element("summary") {
                    append(
                      element("strong", text = ferry.place),
                      element("span", text = " " + ferry.title),
                    )
                    append(
                      element(
                        "span",
                        if (status?.open == true) "status open" else "status",
                        " · " +
                          (status?.text ?: if (ferry.timesKnown) "" else text("ferry.noTimes")),
                      )
                    )
                  },
                  element("p", text = ferry.times),
                )
                ferry.fee?.let { append(element("p", text = it)) }
                ferry.ferry.website?.let { site ->
                  append(
                    element("p") {
                      append(
                        (element("a", text = site) as HTMLAnchorElement).apply {
                          href = if ("://" in site) site else "https://$site"
                          rel = "noopener"
                        }
                      )
                    }
                  )
                }
                append(element("p", "note", text("ferry.osm")))
              }
            )
          }
        )
      }
      append(ferries)
    }
  }

  /** Save/Share and opening a route file, see "Save/Share in the planner". */
  private fun handOff() =
    element("section", "hand-off") {
      setAttribute("aria-label", text("share.label"))
      val actions = element("div", "actions")
      if (planner.link() != null && planner.routeFile() != null) {
        actions.append(
          element("div", "share") {
            append(
              shortcutButton(
                  if (copied) text("share.copied") else text("share.button"),
                  ShortcutAction.SAVE,
                  "primary",
                ) {
                  shareMenuOpen = !shareMenuOpen
                  render()
                  if (shareMenuOpen)
                    (panel.querySelector(".share-menu button") as? HTMLElement)?.focus()
                }
                .apply {
                  setAttribute("aria-haspopup", "menu")
                  setAttribute("aria-expanded", shareMenuOpen.toString())
                  append(element("span", "chevron", if (shareMenuOpen) "▴" else "▾"))
                }
            )
            if (shareMenuOpen) append(shareItems("share-menu"))
          }
        )
      }
      val quiet = if (planner.session?.waypoints?.isEmpty() == true) "quiet" else null
      actions.append(shortcutButton(text("open"), ShortcutAction.OPEN, quiet) { fileInput.click() })
      append(actions, fileInput, element("p", "note", text("open.drop")))
    }

  /**
   * Copy link, Route file, GPX and QR code, as a menu with the arrow keys, see "Save/Share in the
   * planner"; each closes Save/Share once chosen.
   */
  private fun shareItems(className: String): HTMLElement =
    element("div", className) {
      setAttribute("role", "menu")
      setAttribute("aria-label", text("share.button"))
      val link = planner.link()
      val gpx = planner.gpx()
      val items =
        listOfNotNull(
          Triple("share.copyLink", "share.link.sub", 0) to { copyLink() },
          Triple("share.knoop", "share.knoop.sub", 1) to { saveRouteFile() },
          gpx?.let {
            Triple("share.gpx", "share.gpx.sub", 2) to
              {
                download(it.first, it.second, "application/gpx+xml")
              }
          },
          link?.let { Triple("share.qrItem", "share.qr.sub", 3) to { showShare(qr = true) } },
        )
      items.forEach { (keys, act) ->
        val (title, sub, iconIndex) = keys
        append(
          button("", "item") {
              val qr = iconIndex == 3
              shareMenuOpen = false
              if (!qr) closeShare()
              act()
              if (!qr) render()
            }
            .apply {
              setAttribute("role", "menuitem")
              innerHTML = icon(SHARE_ICONS[iconIndex])
              append(
                element("span", "text") {
                  append(element("strong", text = text(title)), element("span", text = text(sub)))
                }
              )
            }
        )
      }
      // Up and down move between the items, see the mockups' key line.
      addEventListener(
        "keydown",
        { event ->
          val key = event.unsafeCast<KeyboardEvent>().key
          if (key != "ArrowDown" && key != "ArrowUp") return@addEventListener
          event.preventDefault()
          val buttons =
            querySelectorAll("button").let { all ->
              (0 until all.length).map { all.item(it) as HTMLElement }
            }
          val at = buttons.indexOf(document.activeElement)
          val next = (at + if (key == "ArrowDown") 1 else -1).mod(buttons.size)
          buttons[next].focus()
        },
      )
    }

  private fun copyLink() {
    val link = planner.link() ?: return
    scope.launch {
      runCatching {
        window.navigator
          .asDynamic()
          .clipboard
          .writeText(link)
          .unsafeCast<kotlin.js.Promise<Any?>>()
          .await()
      }
      copied = true
      render()
      delay(2_000)
      copied = false
      render()
    }
  }

  /**
   * Save/Share over the map, see "Save/Share in the planner": its items, or with [qr] the route's
   * QR code.
   */
  private fun showShare(qr: Boolean = false) {
    val link = planner.link() ?: return
    if (shareOverlay.hidden) focusBeforeShare = document.activeElement as? HTMLElement
    shareMenuOpen = false
    shareOverlay.textContent = ""
    val description = planner.description as? RouteDescription.Complete
    shareOverlay.append(
      element("section", "share-dialog") {
        setAttribute("role", "dialog")
        setAttribute("aria-modal", "true")
        setAttribute("aria-labelledby", "share-title")
        append(
          element("div", "head") {
            append(element("h2", text = text("share.button")) { id = "share-title" })
            description?.let { route ->
              val refs = route.knots.map { it.knot.ref.ifEmpty { "⚑" } }
              append(
                element("span", "route", "${route.distance} · ${refs.first()} → ${refs.last()}")
              )
            }
            append(
              button("✕", "icon") { closeShare() }
                .apply { setAttribute("aria-label", text("card.close")) }
            )
          }
        )
        if (qr) append(qrCode(link))
        else {
          append(shareItems("share-items"))
          if (showKeyHints) append(element("p", "note", text("share.keys")))
        }
      }
    )
    shareOverlay.hidden = false
    render()
    (shareOverlay.querySelector(if (qr) ".share-dialog button" else ".share-items button")
        as? HTMLElement)
      ?.focus()
  }

  private fun closeShare() {
    val wasOpen = !shareOverlay.hidden || shareMenuOpen
    shareMenuOpen = false
    if (!shareOverlay.hidden) {
      shareOverlay.hidden = true
      shareOverlay.textContent = ""
      focusBeforeShare?.takeIf { it.isConnected }?.focus()
      focusBeforeShare = null
    }
    if (wasOpen) render()
  }

  /** Undo and Redo, each shown while it has something to do, see "Undo in the planner". */
  private fun undoAndRedo(): List<HTMLButtonElement> = buildList {
    if (planner.canUndo) add(shortcutButton(text("undo"), ShortcutAction.UNDO) { planner.undo() })
    if (planner.canRedo) add(shortcutButton(text("redo"), ShortcutAction.REDO) { planner.redo() })
  }

  /**
   * A button for [action], naming its keys in its tooltip, to assistive technology and, where a
   * keyboard is likely, after its label, see "Shortcut hints in the planner".
   */
  private fun shortcutButton(
    label: String,
    action: ShortcutAction,
    className: String? = null,
    onClick: () -> Unit,
  ): HTMLButtonElement =
    button(label, className, onClick).apply {
      title = Shortcuts.withHint(label, action, apple)
      setAttribute("aria-keyshortcuts", Shortcuts.ariaKeys(action, apple))
      if (showKeyHints)
        append(
          element("kbd", "key-hint", Shortcuts.hint(action, apple)) {
            setAttribute("aria-hidden", "true")
          }
        )
    }

  private fun saveRouteFile() {
    planner.routeFile()?.let { download(it.first, it.second, "text/markdown") }
  }

  /** See "Keyboard shortcuts in the planner" and "Escape closes the top layer". */
  private fun keyPressed(event: KeyboardEvent) {
    if (event.defaultPrevented || event.asDynamic().isComposing == true) return
    val active = document.activeElement as? HTMLElement
    val context =
      ShortcutContext(
        inTextField = active != null && isTextField(active),
        inSearch = active == searchInput,
        hasRoute = planner.routeFile() != null,
        topLayer =
          Shortcuts.topLayer(
            noteOpen = planner.note != null,
            cardOpen = card != null,
            hitsOpen = searchOpen,
            shareOpen = shareMenuOpen || !shareOverlay.hidden,
          ),
        listOpen = shortcutList?.asDynamic()?.open == true,
      )
    val press = KeyPress(event.key, event.ctrlKey, event.metaKey, event.shiftKey, event.altKey)
    val action = Shortcuts.action(press, context) ?: return
    event.preventDefault()
    when (action) {
      ShortcutAction.FOCUS_SEARCH -> openSearch()
      ShortcutAction.UNDO -> planner.undo()
      ShortcutAction.REDO -> planner.redo()
      ShortcutAction.SAVE -> showShare()
      ShortcutAction.OPEN -> fileInput.click()
      ShortcutAction.CLOSE_TOP ->
        when (context.topLayer) {
          Layer.SHARE -> closeShare()
          Layer.NOTE -> planner.closeNote()
          Layer.CARD -> closeCard()
          Layer.HITS -> closeSearch()
          null -> {}
        }
      ShortcutAction.SHOW_SHORTCUTS -> showShortcuts()
    }
  }

  private fun isTextField(element: HTMLElement): Boolean =
    when (element.tagName) {
      "TEXTAREA" -> true
      "INPUT" ->
        (element as HTMLInputElement).type in
          setOf("text", "search", "email", "url", "tel", "number", "password")
      else -> element.isContentEditable
    }

  /** The list of shortcuts as a modal dialog, which closes with Escape by itself. */
  private fun showShortcuts() {
    val dialog =
      shortcutList
        ?: element("dialog", "shortcut-list") {
            setAttribute("aria-labelledby", "shortcut-list-title")
            append(
              element("h2", text = text("shortcuts.title")) { id = "shortcut-list-title" },
              element("dl") {
                Shortcuts.list(apple).forEach { row ->
                  append(
                    element("dt") { append(element("kbd", text = row.keys)) },
                    element("dd", text = text(row.labelKey)),
                  )
                }
              },
            )
            val dialog = this
            append(
              element("div", "actions") {
                append(button(text("shortcuts.done"), "primary") { dialog.asDynamic().close() })
              }
            )
          }
          .also {
            root.append(it)
            shortcutList = it
          }
    dialog.asDynamic().showModal()
  }

  private fun qrCode(link: String): Element =
    element("figure", "qr") {
      val svg = qrSvg(link)
      if (svg != null) {
        innerHTML = svg
        firstElementChild?.setAttribute("role", "img")
        firstElementChild?.setAttribute("aria-label", text("share.qrLabel"))
        append(element("figcaption", text = text("share.qr")))
      } else {
        append(element("figcaption", text = text("share.qrTooLong")))
      }
    }

  private fun download(name: String, content: String, type: String) {
    val blob = Blob(arrayOf(content), BlobPropertyBag(type = "$type;charset=utf-8"))
    val url = URL.createObjectURL(blob)
    val anchor = document.createElement("a") as HTMLAnchorElement
    anchor.href = url
    anchor.download = name
    document.body?.append(anchor)
    anchor.click()
    anchor.remove()
    window.setTimeout({ URL.revokeObjectURL(url) }, 1_000)
  }
}

/**
 * The planner page in the browser's language, for a route link opened without the app: the first of
 * [languages] the site has, else English, see `web-planner` "Open a route in the planner".
 */
fun plannerPathFor(languages: List<String>): String {
  val code =
    languages
      .map { it.lowercase().substringBefore('-') }
      .firstOrNull { it in setOf("en", "de", "nl", "fr") }
  return if (code == null || code == "en") "plan/" else "$code/plan/"
}
