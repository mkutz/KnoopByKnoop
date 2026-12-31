package com.knoopbyknoop.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * `route-planning` "Suggested round trips" on the real data around Siegburg and Lohmar
 * (`real-areas/lohmar-siegburg`). The cut-out is too small for 40 km, so 20 km are wanted.
 */
class RealRoundTripsTest {

  private val area = RealArea.load("lohmar-siegburg")
  private val siegburg = area.knot(59469043)

  // Scenario: Round trips around a knot
  @Test
  fun `round trips around 02 in Siegburg are as long as wanted and hardly ride anything twice`() {
    val roundTrips = PlanningSession.start(area.graph, listOf(siegburg)).suggestRoundTrips(20_000)

    assertTrue(roundTrips.size in 1..3, "${roundTrips.size} round trips")
    assertEquals(roundTrips.sortedByDescending { it.fits }, roundTrips, "those that fit first")
    roundTrips.forEach { roundTrip ->
      assertEquals(
        listOf(siegburg, siegburg),
        listOf(roundTrip.knots.first(), roundTrip.knots.last()),
      )
      val lengths = if (roundTrip.fits) 18_000..22_000 else 14_000..26_000
      assertTrue(roundTrip.lengthMeters in lengths, "${roundTrip.lengthMeters} m")
      val ridden =
        roundTrip.knots.zipWithNext { from, to ->
          pairOf(from.id, to.id) to area.graph.connectionBetween(from.id, to.id)!!.lengthMeters
        }
      val again =
        ridden.groupBy { it.first }.values.sumOf { same -> same.drop(1).sumOf { it.second } }
      assertTrue(again <= roundTrip.lengthMeters / 10, "$again m ridden more than once")
    }
  }
}
