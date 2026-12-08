package com.knoopbyknoop.core

import com.knoopbyknoop.core.TestNetwork.graph
import com.knoopbyknoop.core.TestNetwork.knot12
import com.knoopbyknoop.core.TestNetwork.knot30
import com.knoopbyknoop.core.TestNetwork.knot45
import com.knoopbyknoop.core.TestNetwork.knot7
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The few knots around a tapped knot in its note, see `map-planning` "Changing what a tapped knot
 * became".
 */
class KnotPreviewTest {

  // 12 → 45 rides 12 – 7 – 45, 45 → 30 and 30 → 7 are direct.
  /** 12 (start), 7, 45 (stop), 30 (end). */
  private val fourKnots = PlanningSession.start(graph, listOf(knot12, knot45, knot30))

  /** 12 (start), 7 (passed), 45 (stop), 30 (stop), 7 (end). */
  private val fiveKnots = PlanningSession.start(graph, listOf(knot12, knot45, knot30, knot7))

  private fun KnotPreview.refs() = knots.map { it.knot.ref }

  @Test
  fun `the start is the first of the preview with more after it`() {
    val preview = assertNotNull(KnotPreview.of(fourKnots, knot12))

    assertEquals(listOf("12", "7", "45"), preview.refs())
    assertEquals(0, preview.highlighted)
    assertFalse(preview.moreBefore)
    assertTrue(preview.moreAfter)
  }

  @Test
  fun `a knot in the middle has its neighbours on both sides and more beyond them`() {
    val preview = assertNotNull(KnotPreview.of(fiveKnots, knot45))

    assertEquals(listOf("7", "45", "30"), preview.refs())
    assertEquals(1, preview.highlighted)
    assertTrue(preview.moreBefore)
    assertTrue(preview.moreAfter)
  }

  @Test
  fun `the end is the last of the preview with more before it`() {
    val preview = assertNotNull(KnotPreview.of(fourKnots, knot30))

    assertEquals(listOf("7", "45", "30"), preview.refs())
    assertEquals(2, preview.highlighted)
    assertTrue(preview.moreBefore)
    assertFalse(preview.moreAfter)
  }

  @Test
  fun `a waypoint the route also passes is previewed where it is the waypoint`() {
    // 7 is passed on 12 → 45 and is the end.
    val preview = assertNotNull(KnotPreview.of(fiveKnots, knot7))

    assertEquals(listOf("45", "30", "7"), preview.refs())
    assertEquals(2, preview.highlighted)
    assertEquals(KnotRole.END, preview.knots[2].role)
    assertTrue(preview.moreBefore)
    assertFalse(preview.moreAfter)
  }

  @Test
  fun `a knot the route only passes is previewed where it passes`() {
    val preview =
      assertNotNull(KnotPreview.of(PlanningSession.start(graph, listOf(knot12, knot45)), knot7))

    assertEquals(listOf("12", "7", "45"), preview.refs())
    assertEquals(1, preview.highlighted)
    assertFalse(preview.moreBefore)
    assertFalse(preview.moreAfter)
  }

  @Test
  fun `no preview for a knot off the route`() {
    assertNull(KnotPreview.of(PlanningSession.start(graph, listOf(knot12, knot45)), knot30))
  }

  @Test
  fun `a short route fits the preview whole`() {
    val preview =
      assertNotNull(KnotPreview.of(PlanningSession.start(graph, listOf(knot12, knot30)), knot30))

    assertEquals(listOf("12", "30"), preview.refs())
    assertEquals(1, preview.highlighted)
    assertFalse(preview.moreBefore)
    assertFalse(preview.moreAfter)
  }

  @Test
  fun `the note for the end of a route that is no round trip is not about a round trip`() {
    val options = assertNotNull(TapOptions.forWaypoint(fourKnots, knot30))

    assertEquals(WaypointRole.END, options.role)
    assertFalse(options.roundTrip)
    assertFalse(options.choices.any { it.roundTrip })
  }

  @Test
  fun `the shortest round trip is a round trip`() {
    val roundTrip = PlanningSession.start(graph, listOf(knot12, knot30, knot12))

    val options = assertNotNull(TapOptions.forWaypoint(roundTrip, knot12))

    assertTrue(options.roundTrip)
    assertTrue(options.choices.single { it.role == WaypointRole.END }.roundTrip)
  }
}
