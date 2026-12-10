package com.knoopbyknoop.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Covers `knot-navigation` "Zoom while following", "Tricky spots on the route", "Zoom at a tricky
 * spot" and "Off-route view at most 1.5 km" as far as the core decides them.
 *
 * The knots lie on a straight road from west to east, 1000 m apart; 46 is 150 m after 45. From 45,
 * a road goes north to 50, and one 40° to the left of straight on to 48. A zigzag can be put on the
 * course of 45-12 at [zigzagAt] m: 80° to the right, 40 m on 80° to the left.
 *
 * ```
 *              50         48
 *              |        /
 *   24 ------ 45 -46- ~~zigzag~~ ------ 12 ------ 31
 *   0 m      1000 m                     2000 m    3000 m
 * ```
 */
class MapFocusTest {

  private val knot24 = knot(24, "24", east = 0.0)
  private val knot45 = knot(45, "45", east = 1000.0)
  private val knot46 = knot(46, "46", east = 1150.0)
  private val knot12 = knot(12, "12", east = 2000.0)
  private val knot31 = knot(31, "31", east = 3000.0)
  private val knot50 = knot(50, "50", east = 1000.0, north = 1000.0)
  private val knot48 = knot(48, "48", east = 1000.0 + 1000.0 * cos(0.7), north = 1000.0 * sin(0.7))

  private val graph =
    NetworkGraph(
      knots = listOf(knot24, knot45, knot46, knot12, knot31, knot50, knot48),
      connections =
        listOf(
          Connection(24, 45, 1000),
          Connection(45, 12, 1000),
          Connection(12, 31, 1000),
          Connection(45, 46, 150),
          Connection(46, 12, 850),
          Connection(45, 50, 1000),
          Connection(45, 48, 1000),
        ),
    )

  private val straight = NetworkGeometry.straightLines(graph)

  /** The network with a zigzag on the course of 45-12 starting [zigzagAt] m east. */
  private fun zigzag(zigzagAt: Double): NetworkGeometry {
    val courses = straight.courses.toMutableList()
    courses[1] =
      listOf(
        at(1000.0),
        at(zigzagAt),
        at(zigzagAt + 7.0, -40.0),
        at(zigzagAt + 47.0, -40.0),
        at(zigzagAt + 54.0),
        at(2000.0),
      )
    return NetworkGeometry(graph, courses, mapOf())
  }

  /** The network with a zigzag on the course of 45-50 starting [zigzagAt] m north of 45. */
  private fun zigzagNorth(zigzagAt: Double): NetworkGeometry {
    val courses = straight.courses.toMutableList()
    courses[5] =
      listOf(
        at(1000.0),
        at(1000.0, zigzagAt),
        at(1040.0, zigzagAt + 7.0),
        at(1040.0, zigzagAt + 47.0),
        at(1000.0, zigzagAt + 54.0),
        at(1000.0, 1000.0),
      )
    return NetworkGeometry(graph, courses, mapOf())
  }

  /** The network with a zigzag on the course of 24-45 starting [zigzagAt] m east. */
  private fun zigzagBefore(zigzagAt: Double): NetworkGeometry {
    val courses = straight.courses.toMutableList()
    courses[0] =
      listOf(
        at(0.0),
        at(zigzagAt),
        at(zigzagAt + 7.0, -40.0),
        at(zigzagAt + 47.0, -40.0),
        at(zigzagAt + 54.0),
        at(1000.0),
      )
    return NetworkGeometry(graph, courses, mapOf())
  }

  private val turningLeft = listOf(knot24, knot45, knot50)

  private var time = 0L

  private fun fix(east: Double, north: Double = 0.0): Fix {
    time += 5_000
    return Fix(latitude(north), longitude(east), 5.0, time)
  }

  private fun at(east: Double, north: Double = 0.0) = GeoPoint(latitude(north), longitude(east))

  private fun start(
    knots: List<Knot> = listOf(knot24, knot45, knot12, knot31),
    geometry: NetworkGeometry? = straight,
  ) = assertNotNull(Navigation.start(knots, graph, geometry, fix(0.0))).navigation

  /** Rides through [places] (east, north), returning the navigation and the focus at each. */
  private fun Navigation.rideThrough(
    vararg places: Pair<Double, Double>
  ): Pair<Navigation, List<MapFocus>> {
    var navigation = this
    val foci = mutableListOf<MapFocus>()
    for ((east, north) in places) {
      val fix = fix(east, north)
      navigation = navigation.update(fix).navigation
      foci += navigation.mapFocus(fix)
    }
    return navigation to foci
  }

  /** Rides east along the road through [easts], returning the navigation and its last focus. */
  private fun Navigation.ride(vararg easts: Double): Pair<Navigation, MapFocus> {
    var navigation = this
    var last = MapFocus.BASE
    for (east in easts) {
      val fix = fix(east)
      navigation = navigation.update(fix).navigation
      last = navigation.mapFocus(fix)
    }
    return navigation to last
  }

  private fun near(expected: GeoPoint, actual: GeoPoint) {
    assertEquals(expected.latitude, actual.latitude, 1e-6)
    assertEquals(expected.longitude, actual.longitude, 1e-6)
  }

  // Requirement: Zoom while following

  @Test
  fun `riding between knots`() {
    val (_, focus) = start().ride(200.0, 300.0, 400.0)

    assertEquals(MapFocus.BASE, focus)
  }

  @Test
  fun `straight on at a knot`() {
    val (_, foci) =
      start().rideThrough(500.0 to 0.0, 820.0 to 0.0, 950.0 to 0.0, 1010.0 to 0.0, 1100.0 to 0.0)

    assertEquals(List(5) { MapFocus.BASE }, foci)
  }

  @Test
  fun `passing a knot`() {
    val (_, foci) = start().rideThrough(500.0 to 0.0, 820.0 to 0.0, 1010.0 to 0.0, 1050.0 to 0.0)

    // No zoom-out to show 12, 1 km ahead.
    assertEquals(List(4) { MapFocus.BASE }, foci)
  }

  @Test
  fun `tricky spot at a knot`() {
    // 45 turns left to 50, and a zigzag begins 50 m north of 45: one zoom from before 45 to past
    // it.
    val (_, foci) =
      start(knots = turningLeft, geometry = zigzagNorth(50.0))
        .rideThrough(500.0 to 0.0, 870.0 to 0.0, 1000.0 to 10.0, 1000.0 to 60.0, 1000.0 to 200.0)

    assertEquals(MapFocus.BASE, foci[0])
    assertEquals(MapFocusKind.TRICKY_SPOT, foci[1].kind)
    assertEquals(foci[1], foci[2])
    assertEquals(foci[1], foci[3])
    assertEquals(MapFocus.BASE, foci[4])
  }

  @Test
  fun `off route`() {
    val (_, focus) =
      start().ride(300.0, 400.0).first.ride(450.0).first.let { navigation ->
        val away = fix(500.0, 300.0)
        val off = navigation.update(away).navigation
        off to off.mapFocus(away)
      }

    assertEquals(MapFocusKind.OFF_ROUTE, focus.kind)
    assertEquals(1, focus.points.size)
    assertEquals(MapFocus.OFF_ROUTE_FARTHEST_METERS, focus.farthestMeters)
  }

  // Requirement: Tricky spots on the route

  @Test
  fun `turning at a knot`() {
    val (_, focus) = start(knots = turningLeft).ride(500.0, 870.0)

    assertEquals(MapFocusKind.TRICKY_SPOT, focus.kind)
    // 45 and 30 m of the way north after it.
    near(at(1000.0), focus.points.first())
    near(at(1000.0, 30.0), focus.points.last())
  }

  @Test
  fun `slight bend at a knot`() {
    val (_, focus) = start(knots = listOf(knot24, knot45, knot48)).ride(500.0, 870.0, 950.0)

    assertEquals(MapFocus.BASE, focus)
  }

  @Test
  fun `without courses the map stays at the navigation zoom`() {
    val (_, focus) = start(knots = turningLeft, geometry = null).ride(500.0, 870.0, 950.0)

    assertEquals(MapFocus.BASE, focus)
  }

  // Requirement: Zoom at a tricky spot

  @Test
  fun `approaching a zigzag`() {
    val (_, focus) = start(geometry = zigzag(1500.0)).ride(500.0, 1000.0, 1200.0, 1360.0)

    assertEquals(MapFocusKind.TRICKY_SPOT, focus.kind)
    assertEquals(MapFocus.TRICKY_CLOSEST_METERS, focus.closestMeters)
    // Both turns and 30 m after the second.
    near(at(1500.0), focus.points.first())
    assertEquals(true, focus.points.any { it == at(1507.0, -40.0) })
    assertEquals(true, focus.points.any { it == at(1547.0, -40.0) })
  }

  @Test
  fun `coming closer`() {
    val navigation = start(geometry = zigzag(1500.0)).ride(500.0, 1000.0, 1200.0).first
    val far = fix(1360.0)
    val atFar = navigation.update(far).navigation
    val close = fix(1490.0)
    val atClose = atFar.update(close).navigation

    val first = assertNotNull(atFar.mapFocus(far).acrossMeters(far))
    val closer = assertNotNull(atClose.mapFocus(close).acrossMeters(close))

    // The same focus, so the apps zoom in step by step as the view shrinks, to 150 m at most.
    assertEquals(atFar.mapFocus(far), atClose.mapFocus(close))
    assertEquals(true, closer < first / 2)
    assertEquals(true, closer >= MapFocus.TRICKY_CLOSEST_METERS)
  }

  @Test
  fun `past the spot`() {
    val zigzagged = start(geometry = zigzag(1500.0)).ride(500.0, 1000.0, 1200.0, 1360.0).first

    val fix = fix(1640.0)
    val past = zigzagged.update(fix).navigation

    assertEquals(MapFocus.BASE, past.mapFocus(fix))
  }

  @Test
  fun `two spots close together`() {
    // A zigzag ending 46 m before 45, where the route turns left: one zoom over both.
    val (_, foci) =
      start(knots = turningLeft, geometry = zigzagBefore(900.0))
        .rideThrough(500.0 to 0.0, 800.0 to 0.0, 980.0 to 0.0, 1000.0 to 10.0, 1000.0 to 100.0)

    assertEquals(MapFocus.BASE, foci[0])
    assertEquals(MapFocusKind.TRICKY_SPOT, foci[1].kind)
    assertEquals(foci[1], foci[2])
    assertEquals(foci[1], foci[3])
    assertEquals(MapFocus.BASE, foci[4])
  }

  @Test
  fun `the view spans twice the farthest point within the limits`() {
    val rider = Fix(latitude(0.0), longitude(0.0), 5.0, 0)
    val spot = MapFocus(MapFocusKind.TRICKY_SPOT, 1, listOf(at(100.0), at(250.0)), 150.0, null)
    val near = MapFocus(MapFocusKind.TRICKY_SPOT, 1, listOf(at(50.0)), 150.0, null)
    val far = MapFocus(MapFocusKind.OFF_ROUTE, 1, listOf(at(6000.0)), null, 1500.0)

    assertEquals(500.0, assertNotNull(spot.acrossMeters(rider)), 1.0)
    assertEquals(150.0, near.acrossMeters(rider))
    assertEquals(1500.0, far.acrossMeters(rider))
    assertEquals(null, MapFocus.BASE.acrossMeters(rider))
    val view = assertNotNull(spot.viewAround(rider))
    assertEquals(500.0, (view.maxLatitude - view.minLatitude) * METERS_PER_DEGREE, 1.0)
  }

  @Test
  fun `a view at its closest says so`() {
    val rider = Fix(latitude(0.0), longitude(0.0), 5.0, 0)
    val spot = MapFocus(MapFocusKind.TRICKY_SPOT, 1, listOf(at(100.0)), 150.0, null)
    val near = MapFocus(MapFocusKind.TRICKY_SPOT, 1, listOf(at(50.0)), 150.0, null)
    val far = MapFocus(MapFocusKind.OFF_ROUTE, 1, listOf(at(50.0)), null, 1500.0)

    assertEquals(false, spot.isClosest(rider))
    assertEquals(true, near.isClosest(rider))
    assertEquals(false, far.isClosest(rider))
    assertEquals(false, MapFocus.BASE.isClosest(rider))
  }

  // Doubtful junctions on the guided way

  /** Off route [away] m north of the road at 500 m, after riding it to 450 m. */
  private fun offRouteNorth(away: Double = 300.0): Pair<Navigation, Fix> {
    val (onRoad, _) = start().ride(200.0, 300.0, 400.0, 450.0)
    var navigation = onRoad
    var last = fix(500.0, 150.0)
    for (north in (1..(away / 150.0).toInt()).map { it * 150.0 } + away) {
      last = fix(500.0, north)
      navigation = navigation.update(last).navigation
    }
    return navigation to last
  }

  /**
   * A guided way from the rider at 500 m, 300 m north, east to 1500 m and then down to the road,
   * 1.3 km long, with a doubtful junction at [junctionAt] m along it.
   */
  private fun guidedWay(junctionAt: Double): GuidedWay {
    val points = listOf(at(500.0, 300.0), at(1500.0, 300.0), at(1500.0, 0.0))
    val meters = listOf(0.0, 1000.0, 1300.0)
    val junction = DoubtfulJunction(junctionAt, junctionAt, setOf(JunctionDoubt.SIMILAR_EXIT))
    return GuidedWay.of(PathWay(points, meters, listOf(), doubtful = listOf(junction)))
  }

  @Test
  fun `doubtful junction off route`() {
    val (navigation, fix) = offRouteNorth()
    assertEquals(true, navigation.offRoute)

    val focus = navigation.mapFocus(fix, guidedWay(junctionAt = 120.0))

    assertEquals(MapFocusKind.TRICKY_SPOT, focus.kind)
    assertEquals(MapFocus.TRICKY_CLOSEST_METERS, focus.closestMeters)
    near(at(620.0, 300.0), focus.points.first())
  }

  @Test
  fun `doubtful junction on the way back`() {
    val (navigation, fix) = offRouteNorth()

    val far = navigation.mapFocus(fix, guidedWay(junctionAt = 400.0))
    val close = navigation.mapFocus(fix, guidedWay(junctionAt = 140.0))

    // 400 m ahead it is not yet in view: the rider and the end of the way are.
    assertEquals(MapFocusKind.OFF_ROUTE, far.kind)
    // Within 150 m, the junction wins, and the end of the way at 1500 m may leave the view.
    assertEquals(MapFocusKind.TRICKY_SPOT, close.kind)
    assertEquals(true, close.points.none { it.longitude > longitude(1000.0) })
  }

  // Requirement: Off-route view at most 1.5 km

  @Test
  fun `far from the route`() {
    val (navigation, fix) = offRouteNorth(away = 1500.0)
    // A way east 1.5 km north of the road that turns right 210 m ahead, then down to the route.
    val points = listOf(at(500.0, 1500.0), at(710.0, 1500.0), at(710.0, 0.0))
    val turn = PathTurn(210.0, TurnDirection.RIGHT, null)
    val way = GuidedWay.of(PathWay(points, listOf(0.0, 210.0, 1710.0), listOf(turn)))

    val focus = navigation.mapFocus(fix, way)

    // The route is 1.5 km away: the view is capped, with the turn 210 m ahead well inside it.
    assertEquals(MapFocusKind.OFF_ROUTE, focus.kind)
    assertEquals(true, focus.points.any { it == at(710.0, 1500.0) })
    assertEquals(MapFocus.OFF_ROUTE_FARTHEST_METERS, focus.acrossMeters(fix))
  }

  @Test
  fun `coming closer to the route`() {
    val (navigation, fix) = offRouteNorth()

    val focus = navigation.mapFocus(fix)

    // The rider and the end of the way, 300 m away, together, well within 1.5 km.
    val across = assertNotNull(focus.acrossMeters(fix))
    assertEquals(true, across < MapFocus.OFF_ROUTE_FARTHEST_METERS)
    assertEquals(true, across >= 2 * 290.0)
  }

  private companion object {
    const val METERS_PER_DEGREE = 6_371_008.8 * PI / 180

    fun latitude(north: Double) = 52.0 + north / METERS_PER_DEGREE

    fun longitude(east: Double) = 5.0 + east / (METERS_PER_DEGREE * cos(52.0 * PI / 180))

    fun knot(id: Long, ref: String, east: Double, north: Double = 0.0) =
      Knot(id, ref, NetworkType.CYCLING, latitude(north), longitude(east))
  }
}
