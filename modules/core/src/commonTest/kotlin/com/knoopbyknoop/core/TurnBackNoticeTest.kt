package com.knoopbyknoop.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Covers `knot-navigation` "Turn-back notice on the route".
 *
 * The knots lie on a road from west to east, 1000 m apart. The course from 24 to 45 runs 15 m north
 * of the road, past 45 to 1150 m, where it turns back down to the road and west to 45, as at 83
 * under the L 269 bridge.
 *
 * ```
 *    ________________________________
 *   /                                 \  1150 m
 *   24        45 ←---------------------
 *   0 m      1000 m          12 2000 m          31 3000 m
 * ```
 */
class TurnBackNoticeTest {

  private val knot24 = knot(24, "24", east = 0.0)
  private val knot45 = knot(45, "45", east = 1000.0)
  private val knot12 = knot(12, "12", east = 2000.0)
  private val knot31 = knot(31, "31", east = 3000.0)

  private val graph =
    NetworkGraph(
      knots = listOf(knot24, knot45, knot12, knot31),
      connections =
        listOf(Connection(24, 45, 1150), Connection(45, 12, 1000), Connection(12, 31, 1000)),
    )

  private val route = listOf(knot24, knot45, knot12, knot31)

  private val hairpin =
    listOf(at(0.0, 0.0), at(50.0, 15.0), at(1150.0, 15.0), at(1100.0, 0.0), at(1000.0, 0.0))

  /** The courses, 24-45 as [course24To45] and 45-12 as [course45To12], with [bridges]. */
  private fun geometry(
    course24To45: List<GeoPoint> = hairpin,
    course45To12: List<GeoPoint> = listOf(at(1000.0, 0.0), at(2000.0, 0.0)),
    bridges: Map<Int, List<Stretch>> = mapOf(),
  ) =
    NetworkGeometry(
      graph,
      listOf(course24To45, course45To12, listOf(at(2000.0, 0.0), at(3000.0, 0.0))),
      bridges = bridges,
    )

  private var time = 0L

  private fun fix(east: Double, north: Double = 0.0): Fix {
    time += 5_000
    return Fix(latitude(north), longitude(east), 5.0, time)
  }

  private fun start(geometry: NetworkGeometry, language: Language = Language.EN) =
    assertNotNull(Navigation.start(route, graph, geometry, fix(0.0), language = language))
      .navigation

  /** Rides along the fixes, collecting every notice. */
  private fun Navigation.ride(fixes: List<Fix>): Pair<Navigation, List<Notice>> =
    fixes.fold(this to listOf()) { (navigation, notices), fix ->
      val update = navigation.update(fix)
      update.navigation to notices + update.notices
    }

  /** On the bridge from 40 m to [to], 40 m at a time. */
  private fun onTheBridge(to: Double) = (1..(to / 40).toInt()).map { fix(it * 40.0, north = 15.0) }

  /** From about 100 m before the turn-back, around it and down to 45. */
  private fun aroundTheTurn() =
    listOf(
      fix(1052.0, north = 15.0),
      fix(1100.0, north = 15.0),
      fix(1150.0, north = 15.0),
      fix(1125.0, north = 7.5),
      fix(1100.0),
      fix(1060.0),
      fix(1020.0),
      fix(1000.0),
    )

  private fun turns(notices: List<Notice>) = notices.filter { it.kind == NoticeKind.TURN }

  @Test
  fun `Turn-back after a bridge`() {
    // The course from 50 m to 1150 m is a bridge.
    val bridge = geometry(bridges = mapOf(0 to listOf(Stretch(1, 2))))

    val (navigation, notices) = start(bridge).ride(onTheBridge(to = 1040.0) + aroundTheTurn())

    assertEquals(knot12, navigation.nextKnot)
    assertEquals(listOf("After the bridge, turn back"), turns(notices).map { it.text })
  }

  @Test
  fun `Turn-back after a bridge in German`() {
    val bridge = geometry(bridges = mapOf(0 to listOf(Stretch(1, 2))))

    val (_, notices) = start(bridge, Language.DE).ride(onTheBridge(to = 1040.0) + aroundTheTurn())

    assertEquals(listOf("Nach der Brücke umkehren"), turns(notices).map { it.speech })
  }

  @Test
  fun `Turn-back without a bridge`() {
    val (navigation, notices) = start(geometry()).ride(onTheBridge(to = 1040.0) + aroundTheTurn())

    assertEquals(knot12, navigation.nextKnot)
    assertEquals(listOf("In 100 m, turn back"), turns(notices).map { it.text })
    assertEquals(listOf("In 100 meters, turn back"), turns(notices).map { it.speech })
  }

  @Test
  fun `Turn-back without a bridge told once when the position jumps back`() {
    val (_, notices) =
      start(geometry())
        .ride(
          onTheBridge(to = 1040.0) +
            fix(1052.0, north = 15.0) +
            fix(960.0, north = 15.0) +
            fix(1000.0, north = 15.0) +
            fix(1060.0, north = 15.0) +
            fix(1100.0, north = 15.0)
        )

    assertEquals(listOf("In 100 m, turn back"), turns(notices).map { it.text })
  }

  @Test
  fun `Turn-back right after a knot`() {
    // From 45 the course turns back 60 m on, then goes south and east to 12.
    val turning =
      geometry(
        course24To45 = listOf(at(0.0, 0.0), at(1000.0, 0.0)),
        course45To12 =
          listOf(
            at(1000.0, 0.0),
            at(1060.0, 0.0),
            at(1000.0, -20.0),
            at(1000.0, -300.0),
            at(2000.0, -300.0),
            at(2000.0, 0.0),
          ),
      )

    val (navigation, notices) =
      start(turning).ride((1..25).map { fix(it * 40.0) } + fix(1040.0) + fix(1020.0, -10.0))

    assertEquals(knot12, navigation.nextKnot)
    val told = notices.filter { it.kind == NoticeKind.NEXT || it.kind == NoticeKind.TURN }
    assertEquals(listOf("Next 12, then 31", "Turn back now"), told.map { it.text })
  }

  @Test
  fun `Off route before a turn-back`() {
    val (navigation, notices) =
      start(geometry())
        .ride(
          onTheBridge(to = 600.0) +
            listOf(
              fix(800.0, north = 150.0),
              fix(1000.0, north = 200.0),
              fix(1060.0, north = 200.0),
              fix(1100.0, north = 200.0),
              fix(1150.0, north = 200.0),
            )
        )

    assertTrue(navigation.offRoute)
    assertEquals(listOf(), turns(notices))
  }

  @Test
  fun `the turn-back after a bridge in the four languages`() {
    assertEquals(
      listOf(
        "After the bridge, turn back",
        "Nach der Brücke umkehren",
        "Na de brug omkeren",
        "Après le pont, faites demi-tour",
      ),
      Language.entries.map { it.texts.turnBackAfterBridge },
    )
  }

  private companion object {
    const val ORIGIN_LATITUDE = 52.0
    const val ORIGIN_LONGITUDE = 5.0
    const val METERS_PER_DEGREE = 6_371_008.8 * PI / 180

    fun latitude(north: Double) = ORIGIN_LATITUDE + north / METERS_PER_DEGREE

    fun longitude(east: Double) =
      ORIGIN_LONGITUDE + east / (METERS_PER_DEGREE * cos(ORIGIN_LATITUDE * PI / 180))

    fun at(east: Double, north: Double) = GeoPoint(latitude(north), longitude(east))

    fun knot(id: Long, ref: String, east: Double) =
      Knot(id, ref, NetworkType.CYCLING, latitude(0.0), longitude(east))
  }
}
