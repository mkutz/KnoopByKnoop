package com.knoopbyknoop.web

import com.knoopbyknoop.core.IndexedNetworkType
import com.knoopbyknoop.core.Knot
import com.knoopbyknoop.core.Language
import com.knoopbyknoop.core.MapFeatures
import com.knoopbyknoop.core.PlanningSession
import com.knoopbyknoop.core.RouteDescription
import com.knoopbyknoop.core.RouteFile
import com.knoopbyknoop.core.RouteListItem
import com.knoopbyknoop.core.RouteSummary
import com.knoopbyknoop.core.WaypointRole
import com.knoopbyknoop.web.TestNetwork.K02
import com.knoopbyknoop.web.TestNetwork.K12
import com.knoopbyknoop.web.TestNetwork.K29
import com.knoopbyknoop.web.TestNetwork.K34
import com.knoopbyknoop.web.TestNetwork.K40
import com.knoopbyknoop.web.TestNetwork.K73
import com.knoopbyknoop.web.TestNetwork.K83
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

class PlannerTest {

  private val graph = TestNetwork.graph()

  private fun knot(id: Long): Knot = graph.knots.getValue(id)

  private fun Planner.clickOn(id: Long) {
    val knot = knot(id)
    click(knot.latitude, knot.longitude, 30.0, null)
  }

  private val Planner.waypoints: List<String>
    get() = session!!.waypoints.map { it.ref }

  private suspend fun TestScope.ready(planner: Planner = TestNetwork.planner(this)): Planner {
    advanceUntilIdle()
    return planner
  }

  @Test
  fun `Start, end and a stop - the route the core finds for the same waypoints`() = runTest {
    val planner = ready()

    planner.clickOn(K02)
    planner.clickOn(K73)
    planner.clickOn(K83)

    assertEquals(listOf("02", "83", "73"), planner.waypoints)
    val expected = PlanningSession.start(graph, listOf(knot(K02), knot(K83), knot(K73))).route!!
    assertEquals(
      (expected.summary as RouteSummary.Complete).knots.map { it.id },
      (planner.session!!.route!!.summary as RouteSummary.Complete).knots.map { it.id },
    )
  }

  @Test
  fun `Double click on a waypoint - the route stays`() = runTest {
    val planner = ready()
    planner.clickOn(K02)
    planner.clickOn(K83)

    planner.clickOn(K02)
    planner.clickOn(K02)

    assertEquals(listOf("02", "83"), planner.waypoints)
    val note = assertNotNull(planner.note)
    assertTrue(note.fromWaypoint)
    assertEquals(WaypointRole.START, note.role)
  }

  @Test
  fun `Note for a clicked stop - the route stays, the start, the end and Remove offered`() =
    runTest {
      val planner = ready()
      listOf(K02, K73, K83).forEach { planner.clickOn(it) }
      assertEquals(listOf("02", "83", "73"), planner.waypoints)

      planner.clickOn(K83)

      assertEquals(listOf("02", "83", "73"), planner.waypoints)
      val note = assertNotNull(planner.note)
      assertTrue(note.fromWaypoint)
      assertEquals(WaypointRole.STOP, note.role)
      assertEquals(
        listOf(WaypointRole.START, WaypointRole.STOP, WaypointRole.END),
        note.choices.map { it.role },
      )
      assertNotNull(note.remove)
    }

  @Test
  fun `Remove in the planner's note - one edit Undo takes back`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }
    planner.clickOn(K83)

    planner.removeFromNote()

    assertEquals(listOf("02", "73"), planner.waypoints)
    assertNull(planner.note)
    planner.undo()
    assertEquals(listOf("02", "83", "73"), planner.waypoints)
  }

  @Test
  fun `Reorder by dragging - the dragged waypoint takes its new place`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }

    planner.move(2, 1)

    assertEquals(listOf("02", "73", "83"), planner.waypoints)
  }

  @Test
  fun `Opened leg after a reorder - only the same two waypoints keep it open`() = runTest {
    val planner = ready()
    listOf(K02, K83, K73).forEach { planner.clickOn(it) }
    val openLegs = OpenLegs()
    fun legs() = MapFeatures.routeList(planner.session!!).filterIsInstance<RouteListItem.Leg>()
    fun openEnds() = legs().filter { openLegs.isOpen(it) }.map { it.from.ref to it.to.ref }
    assertEquals(listOf("02", "83", "73"), planner.waypoints)

    openLegs.toggle(legs().first())
    assertEquals(listOf("02" to "83"), openEnds())

    planner.move(2, 1)
    assertEquals(listOf("02", "73", "83"), planner.waypoints)
    assertEquals(listOf(), openEnds())

    planner.move(2, 1)
    assertEquals(listOf("02" to "83"), openEnds())
  }

  @Test
  fun `Reorder by keys - the up arrow moves a waypoint one up`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }
    assertEquals(listOf("02", "83", "73"), planner.waypoints)

    // The handle's up arrow moves the waypoint at 2 to 1.
    planner.move(2, 1)

    assertEquals(listOf("02", "73", "83"), planner.waypoints)
  }

  @Test
  fun `Round trip in the planner - back to the start`() = runTest {
    val planner = ready()
    planner.clickOn(K02)
    planner.clickOn(K83)

    planner.returnToStart()

    assertEquals(listOf("02", "83", "02"), planner.waypoints)
  }

  @Test
  fun `Reverse in the planner - the route turned around, and Undo brings it back`() = runTest {
    val planner = ready()
    listOf(K02, K83, K73).forEach { planner.clickOn(it) }
    assertEquals(listOf("02", "83", "73"), planner.waypoints)

    planner.reverse()
    assertEquals(listOf("73", "83", "02"), planner.waypoints)

    planner.undo()
    assertEquals(listOf("02", "83", "73"), planner.waypoints)
  }

  @Test
  fun `Reverse a round trip in the planner - same start, stops the other way`() = runTest {
    val planner = ready()
    listOf(K02, K83, K73).forEach { planner.clickOn(it) }
    planner.returnToStart()
    assertEquals(listOf("02", "83", "73", "02"), planner.waypoints)

    planner.reverse()

    assertEquals(listOf("02", "73", "83", "02"), planner.waypoints)
  }

  @Test
  fun `Distance and knots - the panel's summary in riding order`() = runTest {
    val planner = ready()
    planner.clickOn(K02)
    planner.clickOn(K83)

    val description = assertIs<RouteDescription.Complete>(planner.description)

    assertEquals("8.0 km", description.distance)
    assertEquals(listOf("02", "28", "29", "30", "83"), description.knots.map { it.knot.ref })
  }

  @Test
  fun `Planner in Dutch - distances in Dutch`() = runTest {
    val planner = ready(TestNetwork.planner(this, language = Language.NL))
    planner.clickOn(K02)
    planner.clickOn(K12)

    assertEquals("3,0 km", assertIs<RouteDescription.Complete>(planner.description).distance)
  }

  @Test
  fun `Route point at a café - a spot off the network joins it`() = runTest {
    val source = TestNetwork.Source()
    val planner = ready(TestNetwork.planner(this, source = source))
    planner.clickOn(K02)
    planner.clickOn(K83)
    val spot = TestNetwork.position(-5_000.0, 300.0)

    val offer = assertIs<Clicked.Offer>(planner.click(spot.latitude, spot.longitude, 30.0, null))
    planner.add(offer.offer)
    advanceUntilIdle()

    val point = planner.session!!.waypoints.single { it.isRoutePoint }
    assertEquals(spot.latitude, point.latitude, 1e-9)
    assertTrue(planner.session!!.route!!.summary is RouteSummary.Complete)
    assertTrue(source.squareLoads > 0, "path data around the route is asked for")
  }

  // Requirement: Changing what a clicked knot became

  /** The refs of each choice's preview, the knot it is about marked with `*`. */
  private val Planner.previews: List<String>
    get() =
      note!!.choices.map { choice ->
        choice.preview.knots.withIndex().joinToString(" ") { (index, routeKnot) ->
          routeKnot.knot.ref + if (index == choice.preview.highlighted) "*" else ""
        }
      }

  @Test
  fun `Note after a click - what 29 became and the three roles`() = runTest {
    val planner = ready()
    planner.clickOn(K02)
    planner.clickOn(K83)
    assertNull(planner.note, "the first two clicks make the start and the end")

    planner.clickOn(K29)

    val note = assertNotNull(planner.note)
    assertEquals("29", note.knot.ref)
    assertEquals(WaypointRole.STOP, note.role)
    assertEquals(
      listOf(WaypointRole.START, WaypointRole.STOP, WaypointRole.END),
      note.choices.map { it.role },
    )
    assertEquals(listOf(false, true, false), note.choices.map { it.current })
    assertEquals(
      listOf(listOf("29", "02", "83"), listOf("02", "29", "83"), listOf("02", "83", "29")),
      note.choices.map { choice -> choice.session.waypoints.map { it.ref } },
    )
    // Start and end show what changes; the stop shows the route around 29, as in the apps.
    assertEquals(listOf("29* 02", "28 29* 30", "83 29*"), planner.previews)
  }

  @Test
  fun `Stop made the end - one edit, the note stays with the end selected`() = runTest {
    val planner = ready()
    listOf(K02, K83, K29).forEach { planner.clickOn(it) }

    planner.choose(planner.note!!.choices.single { it.role == WaypointRole.END })

    assertEquals(listOf("02", "83", "29"), planner.waypoints)
    assertEquals(WaypointRole.END, planner.note!!.role)
    assertEquals(listOf(false, false, true), planner.note!!.choices.map { it.current })
    planner.undo()
    assertEquals(listOf("02", "29", "83"), planner.waypoints)
    assertNull(planner.note)
  }

  @Test
  fun `Note for an added spot - added as the end, previewed with the flag`() = runTest {
    val planner = ready()
    planner.clickOn(K02)
    planner.clickOn(K83)
    val spot = TestNetwork.position(-8_600.0, 300.0)

    val offer = assertIs<Clicked.Offer>(planner.click(spot.latitude, spot.longitude, 30.0, null))
    assertNull(planner.note)
    planner.add(offer.offer)

    val note = assertNotNull(planner.note)
    assertTrue(note.knot.isRoutePoint)
    assertEquals(WaypointRole.END, note.role)
    val end = note.choices.single { it.role == WaypointRole.END }.preview
    assertTrue(end.knots[end.highlighted].knot.isRoutePoint)
  }

  @Test
  fun `Note replaced by the next click - the note of the knot clicked last`() = runTest {
    val planner = ready()
    listOf(K02, K83, K29).forEach { planner.clickOn(it) }

    planner.clickOn(K12)

    assertEquals("12", planner.note!!.knot.ref)
  }

  @Test
  fun `a click that adds nothing closes the note`() = runTest {
    val planner = ready()
    listOf(K02, K83, K29).forEach { planner.clickOn(it) }
    val far = TestNetwork.position(-4_000.0, -40_000.0)

    planner.click(far.latitude, far.longitude, 30.0, null)

    assertNull(planner.note)
  }

  @Test
  fun `clearing the route closes the note`() = runTest {
    val planner = ready()
    listOf(K02, K83, K29).forEach { planner.clickOn(it) }

    planner.clear()

    assertNull(planner.note)
  }

  @Test
  fun `Undo a removed stop - the route is back`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }

    planner.remove(1)
    assertEquals(listOf("02", "73"), planner.waypoints)
    planner.undo()

    assertEquals(listOf("02", "83", "73"), planner.waypoints)
    assertTrue(planner.canUndo)
  }

  @Test
  fun `Redo an undone edit - the stop is removed again`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }
    planner.remove(1)
    planner.undo()
    assertTrue(planner.canRedo)

    planner.redo()

    assertEquals(listOf("02", "73"), planner.waypoints)
    assertFalse(planner.canRedo)
    planner.undo()
    assertEquals(listOf("02", "83", "73"), planner.waypoints)
  }

  @Test
  fun `New edit drops redo - after Undo, a click leaves nothing to redo`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }
    planner.undo()
    assertTrue(planner.canRedo)

    planner.clickOn(K40)

    assertFalse(planner.canRedo)
  }

  @Test
  fun `Redo is dropped by a switch of network`() = runTest {
    val planner = ready()
    listOf(K02, K73).forEach { planner.clickOn(it) }
    planner.undo()

    planner.switchNetwork(IndexedNetworkType.HIKING)
    advanceUntilIdle()

    assertFalse(planner.canRedo)
  }

  // Scenario: Reload
  @Test
  fun `Reload - the route and its undo history come back`() = runTest {
    val storage = TestNetwork.Storage()
    val first = ready(TestNetwork.planner(this, storage))
    listOf(K02, K73, K83).forEach { first.clickOn(it) }

    val reloaded = ready(TestNetwork.planner(this, storage))

    assertEquals(listOf("02", "83", "73"), reloaded.waypoints)
    reloaded.undo()
    assertEquals(listOf("02", "73"), reloaded.waypoints)
  }

  @Test
  fun `Language switch keeps the route - the German page finds the English page's route`() =
    runTest {
      val storage = TestNetwork.Storage()
      val english = ready(TestNetwork.planner(this, storage))
      listOf(K02, K83).forEach { english.clickOn(it) }

      val german = ready(TestNetwork.planner(this, storage, language = Language.DE))

      assertEquals(listOf("02", "83"), german.waypoints)
    }

  @Test
  fun `Browser storage unavailable - the planner works without it`() = runTest {
    val blocked =
      object : Kept {
        override fun read(key: String): String? = throw IllegalStateException("SecurityError")

        override fun write(key: String, value: String) =
          throw IllegalStateException("SecurityError")
      }
    val planner = ready(TestNetwork.planner(this, blocked))

    listOf(K02, K83).forEach { planner.clickOn(it) }

    assertEquals(listOf("02", "83"), planner.waypoints)
  }

  @Test
  fun `Switch to hiking - the hiking route, empty before any was planned`() = runTest {
    val planner = ready()
    listOf(K02, K83).forEach { planner.clickOn(it) }

    planner.switchNetwork(IndexedNetworkType.HIKING)
    advanceUntilIdle()

    assertEquals(IndexedNetworkType.HIKING, planner.network)
    assertEquals(listOf(), planner.waypoints)
    assertFalse(planner.canUndo)
  }

  private fun fileOf(vararg ids: Long, on: Planner): String {
    val route =
      PlanningSession.start(on.session!!.graph, ids.map { on.session!!.graph.knots.getValue(it) })
        .route!!
    return RouteFile.write(route, RouteFile.titleOf(route))
  }

  // Scenario: Dropped file
  @Test
  fun `Dropped file - a hiking route opened while planning cycling`() = runTest {
    val planner = ready()
    listOf(K02, K83).forEach { planner.clickOn(it) }
    val hikingFile = "# Hike\nNetwork: hiking\n\n- 12 ${K12} Siegburg\n- 34\n"

    planner.open(hikingFile)
    advanceUntilIdle()

    assertEquals(IndexedNetworkType.HIKING, planner.network)
    assertEquals(listOf("12", "34"), planner.waypoints)
    assertEquals(1, planner.openedRoutes)
  }

  @Test
  fun `Not a route - the route stays and the visitor is told`() = runTest {
    val planner = ready()
    listOf(K02, K83).forEach { planner.clickOn(it) }

    planner.open("# Shopping\n\n- milk\n- bread\n")
    advanceUntilIdle()

    assertEquals(listOf("02", "83"), planner.waypoints)
    assertEquals(TestNetwork.texts["routeFileNone"], planner.message)
  }

  @Test
  fun `an opened route on the same network is an edit Undo takes back`() = runTest {
    val planner = ready()
    listOf(K02, K83).forEach { planner.clickOn(it) }
    val file = fileOf(K12, K34, on = planner)

    planner.open(file)
    assertEquals(listOf("12", "34"), planner.waypoints)
    planner.undo()

    assertEquals(listOf("02", "83"), planner.waypoints)
  }

  @Test
  fun `Copy the link - the link opens the same route`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }

    val link = assertNotNull(planner.link())
    val other = ready()
    other.open(link)

    assertTrue(link.startsWith("https://knoopbyknoop.com/route/#"), link)
    assertEquals(listOf("02", "83", "73"), other.waypoints)
  }

  @Test
  fun `Same file as the app - name and text as the core writes them`() = runTest {
    val planner = ready()
    listOf(K12, K34, K40).forEach { planner.clickOn(it) }
    val route = planner.session!!.route!!

    val (name, text) = assertNotNull(planner.routeFile())

    assertEquals("knoop-by-knoop-cycling-12-34.knoop", name)
    assertEquals(RouteFile.write(route, RouteFile.titleOf(route)), text)
  }

  /** What a key press does in the planner, as the page acts on it. */
  private fun Planner.press(press: KeyPress): ShortcutAction? {
    val action =
      Shortcuts.action(press, ShortcutContext(hasRoute = routeFile() != null)) ?: return null
    when (action) {
      ShortcutAction.UNDO -> undo()
      ShortcutAction.REDO -> redo()
      else -> {}
    }
    return action
  }

  @Test
  fun `Undo by key - Cmd+Z takes back, Cmd+Shift+Z brings back`() = runTest {
    val planner = ready()
    listOf(K02, K73, K83).forEach { planner.clickOn(it) }
    planner.remove(1)

    planner.press(KeyPress("z", meta = true))
    assertEquals(listOf("02", "83", "73"), planner.waypoints)

    planner.press(KeyPress("Z", meta = true, shift = true))
    assertEquals(listOf("02", "73"), planner.waypoints)
  }

  @Test
  fun `Save by key - Ctrl+S opens Save-Share, whose route file is the app's`() = runTest {
    val planner = ready()
    listOf(K12, K34, K40).forEach { planner.clickOn(it) }

    assertEquals(ShortcutAction.SAVE, planner.press(KeyPress("s", ctrl = true)))
    assertEquals("knoop-by-knoop-cycling-12-34.knoop", planner.routeFile()?.first)
  }

  // Scenario: GPX
  @Test
  fun `the GPX download holds the route's line and knots`() = runTest {
    val planner = ready()
    listOf(K12, K34, K40).forEach { planner.clickOn(it) }

    val (name, gpx) = assertNotNull(planner.gpx())

    assertEquals("knoop-by-knoop-cycling-12-34.gpx", name)
    assertEquals(1, Regex("<trk>").findAll(gpx).count())
    assertTrue(gpx.contains("<name>40</name>"), gpx)
  }

  @Test
  fun `an incomplete route has nothing to download or link`() = runTest {
    val planner = ready()
    planner.clickOn(K02)

    assertNull(planner.routeFile())
    assertNull(planner.gpx())
    assertNull(planner.link())
  }

  @Test
  fun `a click far from the network tells how far knots are`() = runTest {
    val planner = ready()
    val far = TestNetwork.position(60_000.0, 60_000.0)

    assertIs<Clicked.Done>(planner.click(far.latitude, far.longitude, 30.0, null))
    assertEquals(true, planner.message?.startsWith("No cycling knots within"))
  }

  /** A source whose courses arrive only when [courses] completes. */
  private class SlowCourses(private val courses: kotlinx.coroutines.CompletableDeferred<Unit>) :
    NetworkSource {
    private val source = TestNetwork.Source()

    override suspend fun graph(network: IndexedNetworkType) = source.graph(network)

    override suspend fun courses(loaded: NetworkSource.Loaded): LoadedNetwork {
      courses.await()
      return source.courses(loaded)
    }

    override suspend fun <T> withSquares(load: (com.knoopbyknoop.core.PathDataOrigin) -> T): T? =
      null
  }

  @Test
  fun `Network still loading - and then the courses, and then nothing`() = runTest {
    val courses = kotlinx.coroutines.CompletableDeferred<Unit>()
    val planner =
      Planner(
        SlowCourses(courses),
        TestNetwork.Storage(),
        Language.EN,
        TestNetwork.texts,
        this,
        nowMillis = { 0L },
      )

    planner.start()
    assertEquals(Planner.Loading.NETWORK, planner.loadingStage)
    testScheduler.runCurrent()
    // Scenario: Courses still loading
    assertEquals(Planner.Loading.COURSES, planner.loadingStage)
    courses.complete(Unit)
    advanceUntilIdle()

    assertEquals(Planner.Loading.NOTHING, planner.loadingStage)
  }

  @Test
  fun `Kept route with a ferry - a redraw failing on it still lets the courses load`() = runTest {
    val storage = TestNetwork.Storage()
    val first = ready(TestNetwork.planner(this, storage))
    listOf(K02, K73).forEach { first.clickOn(it) }

    val reopened = TestNetwork.planner(this, storage)
    reopened.onChange = {
      if (reopened.description is RouteDescription.Complete) error("panel failed")
    }
    advanceUntilIdle()

    assertEquals(listOf("02", "73"), reopened.waypoints)
    assertEquals(Planner.Loading.NOTHING, reopened.loadingStage)
    assertTrue(reopened.loaded!!.hasGeometry)
  }
}

class RoutesPerNetworkTest {

  private val graph = TestNetwork.graph()

  private fun Planner.clickOn(id: Long) {
    val knot = graph.knots.getValue(id)
    click(knot.latitude, knot.longitude, 30.0, null)
  }

  private val Planner.waypoints: List<String>
    get() = session!!.waypoints.map { it.ref }

  @Test
  fun `Back to cycling - the cycling route and its undo history come back`() = runTest {
    val planner = TestNetwork.planner(this)
    advanceUntilIdle()
    listOf(TestNetwork.K02, TestNetwork.K83).forEach { planner.clickOn(it) }

    planner.switchNetwork(IndexedNetworkType.HIKING)
    advanceUntilIdle()
    listOf(TestNetwork.K12, TestNetwork.K34).forEach { planner.clickOn(it) }
    planner.switchNetwork(IndexedNetworkType.CYCLING)
    advanceUntilIdle()

    assertEquals(listOf("02", "83"), planner.waypoints)
    planner.undo()
    assertEquals(listOf("02"), planner.waypoints)
    planner.switchNetwork(IndexedNetworkType.HIKING)
    advanceUntilIdle()
    assertEquals(listOf("12", "34"), planner.waypoints)
  }

  @Test
  fun `Route changed in another tab - the other tab takes it over with its undo history`() =
    runTest {
      val storage = TestNetwork.Storage()
      val first = TestNetwork.planner(this, storage)
      advanceUntilIdle()
      listOf(TestNetwork.K02, TestNetwork.K83).forEach { first.clickOn(it) }
      val second = TestNetwork.planner(this, storage)
      advanceUntilIdle()

      second.clickOn(TestNetwork.K73)
      first.keptElsewhere(Planner.historyKey(IndexedNetworkType.CYCLING))
      first.keptElsewhere(Planner.routeKey(IndexedNetworkType.CYCLING))

      assertEquals(listOf("02", "83", "73"), first.waypoints)
      first.undo()
      assertEquals(listOf("02", "83"), first.waypoints)
      val reloaded = TestNetwork.planner(this, storage)
      advanceUntilIdle()
      assertEquals(listOf("02", "83"), reloaded.waypoints)
    }

  @Test
  fun `a change in another tab to the other network's route leaves this one`() = runTest {
    val storage = TestNetwork.Storage()
    val planner = TestNetwork.planner(this, storage)
    advanceUntilIdle()
    listOf(TestNetwork.K02, TestNetwork.K83).forEach { planner.clickOn(it) }
    storage.write(Planner.routeKey(IndexedNetworkType.HIKING), "")

    planner.keptElsewhere(Planner.routeKey(IndexedNetworkType.HIKING))

    assertEquals(listOf("02", "83"), planner.waypoints)
  }

  @Test
  fun `the route's area takes in its courses once they are loaded`() = runTest {
    val bendNorth = 1_000.0
    val planner = TestNetwork.planner(this, source = TestNetwork.Source(bendNorth))
    advanceUntilIdle()
    listOf(TestNetwork.K02, TestNetwork.K28).forEach { planner.clickOn(it) }
    val knotsNorth =
      maxOf(
        graph.knots.getValue(TestNetwork.K02).latitude,
        graph.knots.getValue(TestNetwork.K28).latitude,
      )

    val bounds = planner.routeBounds()!!

    assertTrue(planner.routeBoundsFollowCourses)
    assertTrue(bounds.maxLatitude > knotsNorth + 0.8 * bendNorth / 111_320.0)
  }

  @Test
  fun `a cleared route comes back with Undo`() = runTest {
    val planner = TestNetwork.planner(this)
    advanceUntilIdle()
    listOf(TestNetwork.K02, TestNetwork.K83, TestNetwork.K73).forEach { planner.clickOn(it) }

    planner.clear()

    assertTrue(planner.canUndo)
    planner.undo()
    assertEquals(listOf("02", "83", "73"), planner.waypoints)
  }

  @Test
  fun `the network shown last opens with its route after a reload`() = runTest {
    val storage = TestNetwork.Storage()
    val planner = TestNetwork.planner(this, storage)
    advanceUntilIdle()
    planner.switchNetwork(IndexedNetworkType.HIKING)
    advanceUntilIdle()
    listOf(TestNetwork.K12, TestNetwork.K34).forEach { planner.clickOn(it) }

    val reloaded = TestNetwork.planner(this, storage)
    advanceUntilIdle()

    assertEquals(IndexedNetworkType.HIKING, reloaded.network)
    assertEquals(listOf("12", "34"), reloaded.waypoints)
  }

  @Test
  fun `Hiking file opened while cycling - Undo brings back the hiking route`() = runTest {
    val planner = TestNetwork.planner(this)
    advanceUntilIdle()
    planner.switchNetwork(IndexedNetworkType.HIKING)
    advanceUntilIdle()
    listOf(TestNetwork.K12, TestNetwork.K34).forEach { planner.clickOn(it) }
    planner.switchNetwork(IndexedNetworkType.CYCLING)
    advanceUntilIdle()
    listOf(TestNetwork.K02, TestNetwork.K83).forEach { planner.clickOn(it) }

    planner.open("# Hike\nNetwork: hiking\n\n- 02 ${TestNetwork.K02} Siegburg\n- 28\n")
    advanceUntilIdle()
    assertEquals(listOf("02", "28"), planner.waypoints)
    planner.undo()

    assertEquals(IndexedNetworkType.HIKING, planner.network)
    assertEquals(listOf("12", "34"), planner.waypoints)
    planner.switchNetwork(IndexedNetworkType.CYCLING)
    advanceUntilIdle()
    assertEquals(listOf("02", "83"), planner.waypoints)
  }

  @Test
  fun `a route kept before routes were kept per network still opens`() = runTest {
    val storage = TestNetwork.Storage()
    val old = TestNetwork.planner(this, storage)
    advanceUntilIdle()
    listOf(TestNetwork.K02, TestNetwork.K83).forEach { old.clickOn(it) }
    storage.values[Planner.LEGACY_ROUTE_KEY] =
      storage.values.getValue(Planner.routeKey(IndexedNetworkType.CYCLING))
    storage.values.remove(Planner.routeKey(IndexedNetworkType.CYCLING))
    storage.values.remove(Planner.NETWORK_KEY)

    val reloaded = TestNetwork.planner(this, storage)
    advanceUntilIdle()

    assertEquals(listOf("02", "83"), reloaded.waypoints)
  }
}

class QrCodeTest {

  @Test
  fun `a route link fits a QR code`() {
    val svg = qrSvg("https://knoopbyknoop.com/route/#" + "%20-%2028%0A".repeat(60))

    assertTrue(svg != null && svg.startsWith("<svg"), svg)
  }

  @Test
  fun `a link too long for a QR code gives none instead of failing`() {
    assertEquals(null, qrSvg("https://knoopbyknoop.com/route/#" + "%20-%2028%0A".repeat(400)))
  }
}

class LocalTimeTest {

  @Test
  fun `the covered area's local time, in summer and winter`() {
    // 2026-07-01 10:00 UTC is 12:00 in Amsterdam (CEST), 2026-12-01 10:00 UTC is 11:00 (CET).
    val summer = nowInCoveredArea(1_782_900_000_000.0)
    val winter = nowInCoveredArea(1_796_119_200_000.0)

    assertEquals(com.knoopbyknoop.core.CalendarDay(2026, 7, 1), summer.day)
    assertEquals(12 * 60, summer.minute)
    assertEquals(com.knoopbyknoop.core.CalendarDay(2026, 12, 1), winter.day)
    assertEquals(11 * 60, winter.minute)
  }
}
