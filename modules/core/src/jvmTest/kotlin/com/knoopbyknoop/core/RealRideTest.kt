package com.knoopbyknoop.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Scripted rides on cut-outs of the real network data, fix by fix through [NavigationSession] as
 * the apps run it, each way search answered at once with the cut-out's path data, see the change
 * `replay-rides-on-real-data`. Each ride is compared with the text recorded in
 * `src/jvmTest/resources/real-rides/<ride>.txt`; a missing text is recorded and the test fails
 * once. The texts pin today's behavior, findings of the rides included: after a deliberate change,
 * delete the text, run again and review the difference.
 */
class RealRideTest {

  private fun replay(name: String): String {
    val script = RideScript.read(REAL_RIDES.resolve("$name.ride"))
    val area = script.area
    val session =
      NavigationSession(
        NavigationRoute(script.knots, script.graph, script.geometry),
        script.localTime,
      )
    val lines = mutableListOf<String>()
    for ((index, rideFix) in script.fixes.withIndex()) {
      val fix = rideFix.fix
      val step = session.onFix(fix, rideFix.visible, fix.timeMillis)
      val parts = mutableListOf(place(index, fix, rideFix.visible))
      parts += step.notices.joinToString("; ") { "${it.kind} ${it.text}" }
      parts += "${step.precision}"
      step.search?.let { search ->
        val way = area.router.way(search)
        parts += way?.let(::described) ?: "no way"
        session.onWay(way)
      }
      session.state.navigation?.let { navigation ->
        val guidedWay = session.state.guidedWay
        parts += navigation.header(fix, session.state.direction, guidedWay, script.geometry).spoken
        parts += navigation.progressLine
        guidedWay?.let { parts += "guided ${it.view(navigation.language).line}" }
      }
      if (step.end != SessionEnd.NONE) parts += "end ${step.end}"
      lines += parts.filter { it.isNotEmpty() }.joinToString(" | ")
      if (step.end != SessionEnd.NONE) break
    }
    return lines.joinToString("\n", postfix = "\n")
  }

  private fun place(index: Int, fix: Fix, visible: Boolean) =
    "%d %.5f,%.5f ±%.0f%s"
      .format(
        index,
        fix.latitude,
        fix.longitude,
        fix.accuracyMeters,
        if (visible) "" else " off",
      )

  private fun described(way: PathWay) =
    "way %.0f m%s, turns %s"
      .format(
        way.lengthMeters,
        if (way.startsBack) " starting back" else "",
        way.turns.joinToString { "${it.direction} at %.0f m".format(it.atMeters) },
      )

  private fun assertRide(name: String) {
    val actual = replay(name)
    val file = REAL_RIDES.resolve("$name.txt")
    if (!file.exists()) {
      file.writeText(actual)
      fail("Recorded $file, check it and run again")
    }
    val expected = file.readText()
    if (expected != actual) {
      val expectedLines = expected.lines()
      val actualLines = actual.lines()
      val first = expectedLines.indices.first { expectedLines[it] != actualLines.getOrNull(it) }
      assertEquals(expectedLines[first], actualLines.getOrNull(first), "$name, line ${first + 1}")
      assertEquals(expected, actual, name)
    }
  }

  @Test
  fun `every area reads as the apps read it`() {
    // Each area's data date as listed in NOTICE: `- <area> <yyyy-mm-dd> <box> <what it has>`.
    val dates =
      REAL_AREAS.resolve("NOTICE")
        .readLines()
        .mapNotNull { Regex("^- (\\S+)\\s+(\\d{4}-\\d{2}-\\d{2})\\s").find(it) }
        .associate { it.groupValues[1] to it.groupValues[2] }
    REAL_AREAS.listFiles()!!.filter { it.isDirectory }
      .forEach { directory ->
        val area = RealArea.load(directory.name)
        assertEquals(dates[directory.name], area.paths.dataDate, directory.name)
        assertTrue(area.graph.connections.isNotEmpty(), directory.name)
        // Reading a square checks its checksum.
        area.graph.knots.values.forEach {
          area.paths.segments(PathSquare.of(it.latitude, it.longitude))
        }
      }
  }

  @Test fun `Lohmar-Siegburg to the start from Dreesch`() = assertRide("dreesch-to-06")

  @Test fun `Lohmar-Siegburg on the route nearby from Dreesch`() = assertRide("dreesch-nearby")

  @Test fun `Titz 06 to 08 with a detour`() = assertRide("titz-06-08")

  @Test fun `Siegburg-Zange through 02`() = assertRide("siegburg-through-02")

  @Test fun `Siegburg-Zange going on beside the route`() = assertRide("siegburg-going-on")

  @Test
  fun `Siegburg-Zange with the way back behind the rider`() = assertRide("siegburg-way-behind")

  @Test fun `Rhine at Luelsdorf over the ferry`() = assertRide("rhine-ferry")

  @Test fun `Rhine at Luelsdorf visiting 83 twice`() = assertRide("rhine-83-twice")

  @Test
  // Scenario: On the bridge above the knot
  fun `Bridge at 83`() = assertRide("bridge-at-83")

  // Scenario: Turning back after the last knot
  @Test
  fun `Rhine at Luelsdorf turning back at the closed ferry`() = assertRide("rhine-ferry-closed")

  // Scenario: Road beside the route
  @Test fun `Rhine at Rheidt along the bank`() = assertRide("rhine-rheidt-bank")

  @Test
  fun `Rhine at Luelsdorf with coarse fixes and the screen off`() =
    assertRide("rhine-coarse-screen-off")

  @Test fun `Veluwe through the double knot 43`() = assertRide("veluwe-43")

  @Test fun `Merged knot 79 from 80`() = assertRide("79-from-80")

  @Test
  fun `Drifting beside a parallel next leg without an answer at 02`() = assertRide("nl-02-drift")

  @Test
  fun `Drifting beside a parallel next leg`() {
    // The drift of nl-02-drift, answered with "Keep 02" through the session as the apps do.
    val script = RideScript.read(REAL_RIDES.resolve("nl-02-drift.ride"))
    val session =
      NavigationSession(NavigationRoute(script.knots, script.graph, script.geometry), null)
    val notices = mutableListOf<Notice>()
    var kept = false
    for (rideFix in script.fixes) {
      val fix = rideFix.fix
      val step = session.onFix(fix, true, fix.timeMillis)
      step.search?.let { session.onWay(script.area.router.way(it)) }
      notices += step.notices
      if (step.notices.any { it.kind == NoticeKind.SKIP_QUESTION }) {
        assertEquals("Skip 02?", session.state.navigation?.skipQuestion?.question)
        notices += session.onSkipAnswer(skip = false, visible = true, fix.timeMillis).notices
        kept = true
        assertEquals("02", session.state.navigation?.nextKnot?.ref, "02 kept")
      }
      if (step.end != SessionEnd.NONE) break
    }
    assertTrue(kept, "asked")
    assertTrue(notices.none { it.kind == NoticeKind.WRONG_WAY }, notices.toString())
    assertEquals(
      listOf("Next 02, then 07", "Next 07"),
      notices.filter { it.kind == NoticeKind.NEXT }.map { it.text },
    )
    assertEquals(NoticeKind.ARRIVED, notices.last().kind)
  }

  @Test fun `Jumping along the next leg at 80`() = assertRide("80-south-of-the-bridge")

  @Test fun `Missed 80 from 81 onto the bridge`() = assertRide("80-missed-from-81")

  @Test fun `Titz from a start flag off the network`() = assertRide("titz-start-flag")
}
