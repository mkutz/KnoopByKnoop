package com.knoopbyknoop.android

import com.knoopbyknoop.core.GraphFile
import com.knoopbyknoop.core.GraphFormatException
import com.knoopbyknoop.core.IndexedFileKind
import com.knoopbyknoop.core.IndexedNetworkType
import com.knoopbyknoop.core.NetworkGeometry
import com.knoopbyknoop.core.NetworkIndex
import com.knoopbyknoop.core.NetworkIndexEntry
import com.knoopbyknoop.core.RouteHistory
import com.knoopbyknoop.core.RouteSnapshot
import java.io.File
import java.io.InputStream
import org.json.JSONObject

/**
 * The installed networks and the current route in app-private storage: `networks/<file>`,
 * `networks/installed.json` (the installed index entries), `route.json` and, beside it,
 * `route-history.json`, the edits to take back. Files are written to a temporary file and renamed,
 * so they are never half-written.
 */
class NetworkStorage(private val directory: File) {

  private val networksDirectory = File(directory, "networks")
  private val installedFile = File(networksDirectory, "installed.json")
  private val routeFile = File(directory, "route.json")
  private val routeHistoryFile = File(directory, "route-history.json")
  private val cameraFile = File(directory, "camera.json")

  fun installed(): List<NetworkIndexEntry> =
    if (installedFile.exists()) NetworkIndex.parse(installedFile.readText()).files else listOf()

  fun graphEntry(network: IndexedNetworkType): NetworkIndexEntry? =
    entry(network, IndexedFileKind.GRAPH)

  fun graph(network: IndexedNetworkType): GraphFile? =
    graphEntry(network)?.let { GraphFile.read(fileOf(it).readBytes()) }

  /** The format version of the installed graph, or `null` if none is installed. */
  fun graphFormatVersion(network: IndexedNetworkType): Int? =
    graphEntry(network)?.let { entry ->
      val file = fileOf(entry)
      if (file.exists()) GraphFile.formatVersion(readHeader(file.inputStream())) else null
    }

  /** The installed geometry, or `null` if none belongs to the installed graph. */
  fun geometry(network: IndexedNetworkType, graphFile: GraphFile): NetworkGeometry? {
    val graphEntry = graphEntry(network) ?: return null
    val geometryEntry = entry(network, IndexedFileKind.GEOMETRY) ?: return null
    return try {
      NetworkGeometry.read(fileOf(geometryEntry).readBytes(), graphFile.graph, graphEntry.sha256)
    } catch (exception: GraphFormatException) {
      null
    }
  }

  /**
   * A map layer of an installed network as a GeoJSON file, built by [build] only once per installed
   * data: building it for hundreds of thousands of points takes seconds on a phone.
   *
   * @param withGeometry whether the layer depends on the installed geometry as well as on the graph
   */
  fun mapLayer(
    network: IndexedNetworkType,
    name: String,
    withGeometry: Boolean,
    build: (Appendable) -> Unit,
  ): File {
    val kinds =
      if (withGeometry) listOf(IndexedFileKind.GRAPH, IndexedFileKind.GEOMETRY)
      else listOf(IndexedFileKind.GRAPH)
    val dataKey = kinds.joinToString("-") { entry(network, it)?.sha256?.take(12) ?: "none" }
    val prefix = "${network.name.lowercase()}-$name-"
    val file = File(networksDirectory, "$prefix$dataKey.geojson")
    if (file.exists()) return file
    networksDirectory
      .listFiles { candidate -> candidate.name.startsWith(prefix) }
      ?.forEach { it.delete() }
    writeLayer(file, build)
    return file
  }

  /**
   * Builds a layer straight into a temporary file and moves it into place when done, so that the
   * layer never has to fit into memory as a whole, see `map-planning` "Map layers built within
   * little memory". A build that fails leaves no file behind and is passed on. Each build has a
   * temporary file of its own, named apart from the layers, so two builds of a layer at once do not
   * get into each other's way.
   */
  private fun writeLayer(file: File, build: (Appendable) -> Unit) {
    file.parentFile?.mkdirs()
    val temporary = File.createTempFile(LAYER_BUILD_PREFIX, ".tmp", file.parentFile)
    try {
      temporary.bufferedWriter(Charsets.UTF_8).use(build)
      check(temporary.renameTo(file)) { "Could not install ${file.name}" }
    } catch (failure: Throwable) {
      temporary.delete()
      throw failure
    }
  }

  /** Installs a verified file, replacing the installed file of the same network and kind. */
  fun install(entry: NetworkIndexEntry, bytes: ByteArray) {
    writeAtomically(fileOf(entry), bytes)
    saveInstalled(
      installed().filter { it.network != entry.network || it.kind != entry.kind } + entry
    )
  }

  /**
   * Deletes data that is no longer installed: the networks installed per region by earlier app
   * versions, see `network-sync`, and files replaced by files of another name. The saved route
   * stays and is restored on the new networks.
   */
  fun removeStaleData() {
    File(directory, "regions").deleteRecursively()
    val installedFiles = installed().map { it.file }.toSet()
    networksDirectory
      .listFiles { file ->
        ((file.name.endsWith(".graph") || file.name.endsWith(".geometry")) &&
          file.name !in installedFiles) ||
          // Map layer caches from before lines and courses were cached separately, and from before
          // a knot had a badge at each of its signposts.
          file.name.contains("-connections-") ||
          file.name.contains("-knots-") ||
          // The whole network's knots and connections, which the map got before it was handed
          // the squares around the view, see `map-planning` "Memory use".
          IndexedNetworkType.entries.any { network ->
            listOf("knot-badges", "lines", "courses").any {
              file.name.startsWith("${network.name.lowercase()}-$it-")
            }
          } ||
          // Left by a layer build that did not finish, as the app was stopped; a build takes
          // seconds, so one this old is not running any more.
          (file.name.endsWith(".tmp") &&
            file.lastModified() < System.currentTimeMillis() - STALE_BUILD_MILLIS)
      }
      ?.forEach { it.delete() }
  }

  /** The place the map showed when the app was left last, see `faster-startup`. */
  fun camera(): CameraPlace? =
    if (cameraFile.exists()) {
      runCatching {
        val json = JSONObject(cameraFile.readText())
        CameraPlace(json.getDouble("latitude"), json.getDouble("longitude"), json.getDouble("zoom"))
      }
        .getOrNull()
    } else {
      null
    }

  fun saveCamera(place: CameraPlace) {
    val json =
      JSONObject()
        .put("latitude", place.latitude)
        .put("longitude", place.longitude)
        .put("zoom", place.zoom)
    writeAtomically(cameraFile, json.toString().encodeToByteArray())
  }

  fun route(): RouteSnapshot? =
    if (routeFile.exists()) runCatching { RouteSnapshot.parse(routeFile.readText()) }.getOrNull()
    else null

  fun saveRoute(snapshot: RouteSnapshot?) {
    if (snapshot == null) routeFile.delete()
    else writeAtomically(routeFile, snapshot.toJson().encodeToByteArray())
  }

  /** The edits to take back, see `map-planning` "Undo route edits"; none if unreadable. */
  fun routeHistory(): RouteHistory =
    if (routeHistoryFile.exists()) RouteHistory.parse(routeHistoryFile.readText())
    else RouteHistory()

  /** Keeps [history], or deletes it if it is empty. */
  fun saveRouteHistory(history: RouteHistory) {
    if (!history.canUndo) routeHistoryFile.delete()
    else writeAtomically(routeHistoryFile, history.toJson().encodeToByteArray())
  }

  private fun entry(network: IndexedNetworkType, kind: IndexedFileKind) =
    installed().firstOrNull { it.network == network && it.kind == kind }

  private fun fileOf(entry: NetworkIndexEntry) = File(networksDirectory, entry.file)

  companion object {
    private const val LAYER_BUILD_PREFIX = ".layer-build-"
    private const val STALE_BUILD_MILLIS = 60 * 60 * 1000L

    /** The first bytes of a graph file, enough for [GraphFile.formatVersion]. */
    fun readHeader(input: InputStream): ByteArray = input.use { stream ->
      val header = ByteArray(GraphFile.HEADER_SIZE)
      var read = 0
      while (read < header.size) {
        val count = stream.read(header, read, header.size - read)
        if (count < 0) break
        read += count
      }
      header.copyOf(read)
    }
  }

  private fun saveInstalled(entries: List<NetworkIndexEntry>) {
    val index =
      NetworkIndex(formatVersion = GraphFile.FORMAT_VERSION, generatedAt = "", files = entries)
    writeAtomically(installedFile, index.toJson().encodeToByteArray())
  }

  private fun writeAtomically(file: File, bytes: ByteArray) {
    file.parentFile?.mkdirs()
    val temporary = File(file.parentFile, "${file.name}.tmp")
    temporary.writeBytes(bytes)
    check(temporary.renameTo(file)) { "Could not install ${file.name}" }
  }
}
