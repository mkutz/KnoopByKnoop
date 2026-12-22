package com.knoopbyknoop.core

import kotlin.math.max
import kotlin.math.min

/**
 * The squares of the path data's grid (see [PathSquare]) from [south] to [north] and from [west] to
 * [east], their indexes included.
 */
data class SquareRange(val south: Int, val west: Int, val north: Int, val east: Int) {

  operator fun contains(square: PathSquare) =
    square.latitudeIndex in south..north && square.longitudeIndex in west..east

  operator fun contains(other: SquareRange) =
    other.south >= south && other.north <= north && other.west >= west && other.east <= east

  /** The squares in the range, row by row. */
  val squares: List<PathSquare>
    get() = (south..north).flatMap { latitude -> (west..east).map { PathSquare(latitude, it) } }

  companion object {

    /** The squares a box from [southWest] to [northEast] touches. */
    fun covering(southWest: GeoPoint, northEast: GeoPoint): SquareRange {
      val first = PathSquare.of(southWest.latitude, southWest.longitude)
      val last = PathSquare.of(northEast.latitude, northEast.longitude)
      return SquareRange(
        first.latitudeIndex,
        first.longitudeIndex,
        last.latitudeIndex,
        last.longitudeIndex,
      )
    }
  }
}

/**
 * The network's knots and connections by the squares of the path data's grid, so that the map is
 * handed only the part around the view, see `map-planning` "Memory use". A knot is in the square of
 * each place it is signposted; a connection is in every square its course touches, and always
 * handed over as a whole, so it never ends at the edge of a square.
 */
class MapSquares(private val geometry: NetworkGeometry) {

  private val knots: Map<PathSquare, List<Pair<Knot, GeoPoint>>> =
    geometry.graph.knots.values
      .flatMap { knot -> knot.positions.map { knot to it } }
      .groupBy { (_, position) -> PathSquare.of(position.latitude, position.longitude) }

  private val connections: Map<PathSquare, IntArray> = run {
    val bySquare = HashMap<PathSquare, MutableList<Int>>()
    geometry.courses.forEachIndexed { index, course ->
      squaresOf(course).forEach { bySquare.getOrPut(it) { mutableListOf() } += index }
    }
    bySquare.mapValues { (_, indexes) -> indexes.toIntArray() }
  }

  /** The knots signposted in [range], as [MapFeatures.knots] writes them, into [out]. */
  fun knots(range: SquareRange, out: Appendable) =
    MapFeatures.knotPositions(range.squares.flatMap { knots[it].orEmpty() }, out)

  /** The knots signposted in [range] as GeoJSON. */
  fun knots(range: SquareRange): String = buildString { knots(range, this) }

  /**
   * The connections touching [range], each whole and once, as [MapFeatures.connections] writes
   * them, into [out].
   */
  fun connections(range: SquareRange, out: Appendable) {
    val indexes = range.squares.flatMap { connections[it]?.asList().orEmpty() }.distinct().sorted()
    MapFeatures.connectionPieces(
      indexes.flatMap { MapFeatures.pieces(geometry.courses[it], geometry) },
      out,
    )
  }

  /** The connections touching [range] as GeoJSON. */
  fun connections(range: SquareRange): String = buildString { connections(range, this) }

  companion object {

    /**
     * From this zoom on the map shows the knots and connections of the squares around the view;
     * below it, the connections of [MapFeatures.overview] and no knots.
     */
    const val DETAIL_ZOOM = 10.0

    /**
     * The squares a view from [southWest] to [northEast] touches, and one more square on each side,
     * so that panning a little does not reach the edge of what the map was handed.
     */
    fun around(southWest: GeoPoint, northEast: GeoPoint): SquareRange {
      val view = SquareRange.covering(southWest, northEast)
      return SquareRange(view.south - 1, view.west - 1, view.north + 1, view.east + 1)
    }

    /** The squares [course] touches, by the box around each of its segments. */
    internal fun squaresOf(course: List<GeoPoint>): Set<PathSquare> {
      val squares = HashSet<PathSquare>()
      course.zipWithNext { from, to ->
        squares +=
          SquareRange.covering(
              GeoPoint(min(from.latitude, to.latitude), min(from.longitude, to.longitude)),
              GeoPoint(max(from.latitude, to.latitude), max(from.longitude, to.longitude)),
            )
            .squares
      }
      return squares
    }
  }
}
