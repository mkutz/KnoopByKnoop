package com.knoopbyknoop.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Covers `knot-navigation` "Turn-backs on the route" and "Zoom at a tricky spot" on the real data
 * at 83 in Lülsdorf, where the course of 27 → 83 comes over a bridge past 83, turns back under it
 * and comes back to 83, see `real-rides/bridge-at-83.ride`.
 */
class RealTrickySpotsTest {

  private val script = RideScript.read(REAL_RIDES.resolve("bridge-at-83.ride"))

  @Test
  fun `Over the bridge and back down to the knot`() {
    val course = assertNotNull(script.geometry.courseOf(script.knots[0], script.knots[1]))
    val length = Polyline(course).length

    val back = turnBacks(course).single()

    // The hairpin under the bridge, short of 83 but more than 20 m from it.
    assertTrue(back > TURN_BACK_KNOT_METERS && length - back > TURN_BACK_KNOT_METERS)
    assertTrue(trickyStretches(course).any { back in it.startMeters..it.endMeters })
  }

  @Test
  fun `At the hairpin under the bridge`() {
    val session =
      NavigationSession(NavigationRoute(script.knots, script.graph, script.geometry), null)
    val course = assertNotNull(script.geometry.courseOf(script.knots[0], script.knots[1]))
    val hairpin = Polyline(course).pointAt(turnBacks(course).single())
    var closest = Double.MAX_VALUE
    var acrossThere: Double? = null
    var kindThere: MapFocusKind? = null
    for (rideFix in script.fixes) {
      val fix = rideFix.fix
      session.onFix(fix, rideFix.visible, fix.timeMillis)
      val navigation = session.state.navigation ?: continue
      val focus = navigation.mapFocus(fix, session.state.guidedWay)
      val meters = distanceMeters(GeoPoint(fix.latitude, fix.longitude), hairpin)
      if (meters < closest) {
        closest = meters
        kindThere = focus.kind
        acrossThere = focus.acrossMeters(fix)
      }
    }

    // At the hairpin the view is a tricky spot's, at about 150 m across.
    assertTrue(closest < 15.0, "closest $closest")
    assertEquals(MapFocusKind.TRICKY_SPOT, kindThere)
    assertTrue(
      assertNotNull(acrossThere) <= 2 * MapFocus.TRICKY_CLOSEST_METERS,
      "across $acrossThere",
    )
  }
}
