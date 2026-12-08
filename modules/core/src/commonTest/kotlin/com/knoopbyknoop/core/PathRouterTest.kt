package com.knoopbyknoop.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PathRouterTest {

  private val origin = GeoPoint(50.80, 7.20)

  /** A point [east] and [north] meters from [origin]. */
  private fun at(east: Double, north: Double) =
    GeoPoint(origin.latitude + north / 111_195.0, origin.longitude + east / 70_300.0)

  private fun segment(
    from: Long,
    to: Long,
    vararg points: GeoPoint,
    kind: PathKind = PathKind.STREET,
    forward: Boolean = true,
    backward: Boolean = true,
    cost: Double = 1.2,
    name: String? = null,
  ) = PathSegment(from, to, kind, forward, backward, cost, name, points.toList())

  private fun routerOf(vararg segments: PathSegment): PathRouter {
    val squares = HashMap<PathSquare, MutableList<PathSegment>>()
    segments.forEach { segment ->
      val ends = listOf(segment.points.first(), segment.points.last())
      ends
        .map { PathSquare.of(it.latitude, it.longitude) }
        .distinct()
        .forEach { squares.getOrPut(it) { mutableListOf() }.add(segment) }
    }
    val bytes = PathFile.toBytes(squares, "2026-11-02", "OSM")
    return PathRouter(
      PathFile.open { offset, size ->
        bytes.copyOfRange(offset.toInt(), offset.toInt() + size)
      }
    )
  }

  /** Two places 1 km apart, over a straight way and a detour 20 % longer through [detourNorth]. */
  private val start = at(0.0, 0.0)
  private val end = at(1000.0, 0.0)

  private fun straightAndDetour(straight: PathSegment, detour: PathSegment) =
    routerOf(straight, detour)

  private fun detourOf(
    cost: Double,
    kind: PathKind = PathKind.CYCLE,
    north: Double = 330.0,
  ) = segment(1, 2, start, at(500.0, north), end, kind = kind, cost = cost)

  private fun usesDetour(way: PathWay?, north: Double = 330.0) =
    assertNotNull(way).points.any { it.latitude > at(0.0, north / 2).latitude }

  @Test
  fun `Without network access a way is found from the installed squares`() {
    val way = routerOf(segment(1, 2, start, end)).way(start, end)
    assertEquals(1000.0, assertNotNull(way).lengthMeters, 15.0)
  }

  @Test
  fun `Cycle path beside a main road is preferred when 20 percent longer`() {
    val router =
      straightAndDetour(
        segment(1, 2, start, end, kind = PathKind.MAJOR, cost = 4.0),
        detourOf(cost = 1.0),
      )
    assertTrue(usesDetour(router.way(start, end)))
  }

  @Test
  fun `A much longer detour loses to a tertiary road`() {
    val router =
      straightAndDetour(
        segment(1, 2, start, end, kind = PathKind.MAIN, cost = 1.7),
        detourOf(cost = 1.0, north = 1400.0),
      )
    assertTrue(!usesDetour(router.way(start, end), north = 1400.0))
  }

  // Scenario: Poor surface
  @Test
  fun `Poor surface loses to a paved path of about the same length`() {
    val router =
      straightAndDetour(
        segment(1, 2, start, end, kind = PathKind.PATH, cost = 1.4 * 2.5),
        detourOf(cost = 1.05, north = 100.0),
      )
    assertTrue(usesDetour(router.way(start, end), north = 100.0))
  }

  // Scenario: Closed to bicycles
  @Test
  fun `Ways closed to bicycles are not used`() {
    val router =
      straightAndDetour(
        segment(1, 2, start, end, kind = PathKind.MAJOR, forward = false, backward = false),
        detourOf(cost = 1.2),
      )
    assertTrue(usesDetour(router.way(start, end)))
  }

  @Test
  fun `One-way street is not ridden against its direction`() {
    val router = routerOf(segment(1, 2, start, end, backward = false))
    assertNull(router.way(end, start))
    assertNotNull(router.way(start, end))
  }

  @Test
  fun `One-way street open to bicycles is ridden both ways`() {
    assertNotNull(routerOf(segment(1, 2, start, end)).way(end, start))
  }

  @Test
  fun `A stray piece of path nearest to the rider is skipped`() {
    val stray = segment(8, 9, at(-100.0, 10.0), at(100.0, 10.0), kind = PathKind.PATH)
    val connected = segment(1, 2, at(-100.0, -60.0), end)
    val way = routerOf(stray, connected).way(start, end)
    assertNotNull(way)
  }

  @Test
  fun `Far from any path no way is found`() {
    assertNull(routerOf(segment(1, 2, at(500.0, 0.0), end)).way(at(0.0, 0.0), end))
  }

  @Test
  fun `Squares missing in between give no way`() {
    val far = GeoPoint(origin.latitude + 0.2, origin.longitude)
    val router =
      routerOf(
        segment(1, 2, start, end),
        segment(3, 4, far, GeoPoint(far.latitude, far.longitude + 0.01)),
      )
    assertNull(router.way(start, far))
  }

  // Scenario: Turning back to change sides
  @Test
  fun `A way does not turn back when a slightly longer one continues`() {
    val junction = at(500.0, 0.0)
    val hairpin = at(400.0, 30.0)
    val target = at(100.0, 150.0)
    val router =
      routerOf(
        segment(1, 2, start, junction),
        segment(2, 3, junction, hairpin, target),
        segment(1, 4, start, at(150.0, 80.0), at(150.0, 100.0)),
        segment(4, 3, at(150.0, 100.0), target),
      )
    val way = assertNotNull(router.way(start, target))
    assertTrue(way.points.none { it.longitude > at(450.0, 0.0).longitude })
  }

  @Test
  fun `A way along one segment follows it between the two places`() {
    val course = segment(1, 2, at(-500.0, 0.0), at(1500.0, 0.0))
    val way = assertNotNull(routerOf(course).way(start, end))
    assertEquals(1000.0, way.lengthMeters, 15.0)
    assertEquals(listOf(), way.turns)
  }

  private fun crossing(east: Double, north: Double, name: String? = "Weierstraße") =
    routerOf(
      segment(1, 2, start, at(500.0, 0.0)),
      segment(2, 3, at(500.0, 0.0), at(500.0 + east, north), name = name),
      segment(2, 4, at(500.0, 0.0), at(1000.0, 0.0)),
      segment(2, 5, at(500.0, 0.0), at(500.0, -500.0)),
    )

  @Test
  fun `A left turn at a junction is a turn of the way`() {
    val way = assertNotNull(crossing(0.0, 500.0).way(start, at(500.0, 500.0)))
    val turn = way.turns.single()
    assertEquals(TurnDirection.LEFT, turn.direction)
    assertEquals(500.0, turn.atMeters, 15.0)
    assertEquals("Weierstraße", turn.name)
  }

  @Test
  fun `A right turn at a junction is a turn of the way`() {
    val way = assertNotNull(crossing(0.0, -500.0).way(start, at(500.0, -500.0)))
    assertEquals(TurnDirection.RIGHT, way.turns.single().direction)
  }

  // Scenario: Straight on
  @Test
  fun `Straight on over a junction needs no turn`() {
    val way = assertNotNull(crossing(0.0, 500.0).way(start, at(1000.0, 0.0)))
    assertEquals(listOf(), way.turns)
  }

  @Test
  fun `A bend without another way is no turn`() {
    val way =
      assertNotNull(
        routerOf(
            segment(1, 2, start, at(500.0, 0.0)),
            segment(2, 3, at(500.0, 0.0), at(500.0, 500.0)),
          )
          .way(start, at(500.0, 500.0))
      )
    assertEquals(listOf(), way.turns)
  }

  // Scenario: Two turns together
  @Test
  fun `Two turns close together give one with their overall direction`() {
    val router =
      routerOf(
        segment(1, 2, start, at(500.0, 0.0)),
        segment(2, 3, at(500.0, 0.0), at(500.0, -30.0)),
        segment(3, 4, at(500.0, -30.0), at(1000.0, -530.0)),
        segment(2, 5, at(500.0, 0.0), at(1000.0, 0.0)),
        segment(3, 6, at(500.0, -30.0), at(0.0, -30.0)),
        segment(3, 7, at(500.0, -30.0), at(500.0, -500.0)),
      )
    val way = assertNotNull(router.way(start, at(1000.0, -530.0)))
    assertEquals(1, way.turns.size)
    assertEquals(TurnDirection.SLIGHT_RIGHT, way.turns.single().direction)
  }

  private val riderPlace = at(400.0, 0.0)

  /** A path east past the rider at 400 m, with a way on to the target from each end. */
  private fun pathBothWays(westMeters: Double, eastMeters: Double): PathRouter {
    val target = at(400.0, 500.0)
    return routerOf(
      segment(1, 2, at(0.0, 0.0), at(1000.0, 0.0), cost = 1.0),
      segment(1, 3, at(0.0, 0.0), at(0.0, 500.0), target, cost = westMeters / 900.0),
      segment(2, 3, at(1000.0, 0.0), at(1000.0, 500.0), target, cost = eastMeters / 1100.0),
    )
  }

  private val pathTarget = at(400.0, 500.0)

  // Scenario: Riding on a path
  @Test
  fun `A way starts on the path the rider is on and not on one 120 m away`() {
    val target = at(1000.0, 120.0)
    val router =
      routerOf(
        segment(1, 2, at(-1000.0, 0.0), at(1000.0, 0.0), cost = 3.0),
        segment(2, 3, at(1000.0, 0.0), target, cost = 3.0),
        segment(4, 3, at(0.0, 120.0), target, cost = 1.0),
      )
    val way = assertNotNull(router.way(at(0.0, 0.0), target))
    assertTrue(
      way.points.none {
        it.latitude > at(0.0, 60.0).latitude && it.longitude < at(900.0, 0.0).longitude
      }
    )
  }

  @Test
  fun `A way ahead about as short as the way back is taken`() {
    val way = assertNotNull(pathBothWays(900.0, 800.0).way(riderPlace, pathTarget, heading = 90.0))
    assertTrue(way.points.any { it.longitude > at(900.0, 0.0).longitude })
    assertTrue(!way.startsBack)
  }

  // Scenario: The way back much shorter
  @Test
  fun `A way back much shorter is taken and reported`() {
    val way = assertNotNull(pathBothWays(500.0, 1500.0).way(riderPlace, pathTarget, heading = 90.0))
    assertTrue(way.points.any { it.longitude < at(100.0, 0.0).longitude })
    assertTrue(way.startsBack)
  }

  // Scenario: Standing still
  @Test
  fun `Without a riding direction the cheapest way is taken and not reported`() {
    val way = assertNotNull(pathBothWays(500.0, 1000.0).way(riderPlace, pathTarget))
    assertTrue(way.points.any { it.longitude < at(100.0, 0.0).longitude })
    assertTrue(!way.startsBack)
  }

  @Test
  fun `A way setting off to the side of the riding direction starts with that turn`() {
    val router = routerOf(segment(1, 2, start, at(500.0, 0.0)))

    assertEquals(
      TurnDirection.RIGHT,
      router.way(start, at(500.0, 0.0), heading = 0.0)?.startTurn,
      "east, riding north",
    )
    assertNull(router.way(start, at(500.0, 0.0), heading = 70.0)?.startTurn, "nearly ahead")
    val back = assertNotNull(router.way(start, at(500.0, 0.0), heading = 270.0))
    assertTrue(back.startsBack)
    assertNull(back.startTurn, "back, not to the side")
    assertNull(router.way(start, at(500.0, 0.0))?.startTurn, "without a direction")
  }

  /** At 500 m, the way on to the north-east, and another one at [otherEast], [otherNorth]. */
  private fun bend(otherEast: Double, otherNorth: Double) =
    routerOf(
      segment(1, 2, start, at(500.0, 0.0)),
      segment(2, 3, at(500.0, 0.0), at(1000.0, -400.0)),
      segment(2, 4, at(500.0, 0.0), at(otherEast, otherNorth)),
    )

  @Test
  fun `A bend without a choice needs no turn`() {
    val way = assertNotNull(bend(300.0, 400.0).way(start, at(1000.0, -400.0)))
    assertEquals(listOf(), way.turns)
  }

  @Test
  fun `A bend with a choice is a turn`() {
    val way = assertNotNull(bend(1000.0, 0.0).way(start, at(1000.0, -400.0)))
    assertEquals(TurnDirection.SLIGHT_RIGHT, way.turns.single().direction)
  }

  // Scenario: Crossing with an offset
  @Test
  fun `A crossing with an offset is said as straight on`() {
    val router =
      routerOf(
        segment(1, 2, start, at(500.0, 0.0)),
        segment(2, 3, at(500.0, 0.0), at(500.0, -30.0)),
        segment(3, 4, at(500.0, -30.0), at(1000.0, -30.0)),
        segment(2, 5, at(500.0, 0.0), at(500.0, 400.0)),
        segment(3, 6, at(500.0, -30.0), at(500.0, -400.0)),
      )
    val way = assertNotNull(router.way(start, at(1000.0, -30.0)))
    assertEquals(TurnDirection.STRAIGHT, way.turns.single().direction)
  }

  /** A street to the east, and at 500 m a way of [kind] beside it, 5 m to the right. */
  private fun besideTheStreet(kind: PathKind, first: PathKind = PathKind.STREET) =
    routerOf(
      segment(1, 2, start, at(500.0, 0.0), kind = first),
      segment(2, 3, at(500.0, 0.0), at(1000.0, 0.0)),
      segment(2, 4, at(500.0, 0.0), at(540.0, -5.0), at(1000.0, -5.0), kind = kind, cost = 1.0),
    )

  @Test
  fun `Leaving the street for the cycle path beside it is a switch without a turn`() {
    val way = assertNotNull(besideTheStreet(PathKind.CYCLE).way(start, at(1000.0, -5.0)))
    val turn = way.turns.single()
    assertEquals(TurnDirection.STRAIGHT, turn.direction)
    assertEquals(PathSwitch.CYCLE_PATH, turn.switchTo)
    assertEquals(500.0, turn.atMeters, 15.0)
  }

  @Test
  fun `Leaving the street for a path beside it is a switch to the path`() {
    val way = assertNotNull(besideTheStreet(PathKind.PATH).way(start, at(1000.0, -5.0)))
    assertEquals(PathSwitch.PATH, way.turns.single().switchTo)
  }

  @Test
  fun `Leaving a cycle path for the street beside it is a switch to the street`() {
    val router =
      routerOf(
        segment(1, 2, start, at(500.0, 0.0), kind = PathKind.CYCLE),
        segment(2, 3, at(500.0, 0.0), at(1000.0, 0.0), kind = PathKind.CYCLE),
        segment(2, 4, at(500.0, 0.0), at(540.0, -5.0), at(1000.0, -5.0)),
      )
    val turn = assertNotNull(router.way(start, at(1000.0, -5.0))).turns.single()
    assertEquals(TurnDirection.STRAIGHT, turn.direction)
    assertEquals(PathSwitch.STREET, turn.switchTo)
  }

  @Test
  fun `From one path to another is no switch`() {
    val router = besideTheStreet(PathKind.PATH, first = PathKind.CYCLE)
    val turns = assertNotNull(router.way(start, at(1000.0, -5.0))).turns
    // The street beside it leaves within 35°, a doubtful junction, but no switch.
    assertTrue(turns.all { it.switchTo == null && it.direction == TurnDirection.STRAIGHT })
  }

  @Test
  fun `Turning right from a street onto a cycle path is a turn with the switch`() {
    val router =
      routerOf(
        segment(1, 2, start, at(500.0, 0.0)),
        segment(2, 3, at(500.0, 0.0), at(1000.0, 0.0)),
        segment(2, 4, at(500.0, 0.0), at(500.0, -500.0), kind = PathKind.CYCLE),
      )
    val turn = assertNotNull(router.way(start, at(500.0, -500.0))).turns.single()
    assertEquals(TurnDirection.RIGHT, turn.direction)
    assertEquals(PathSwitch.CYCLE_PATH, turn.switchTo)
  }

  // Scenario: Crossing a street on a path
  @Test
  fun `Crossing a street on a cycle path is no switch`() {
    val router =
      routerOf(
        segment(1, 2, start, at(500.0, 0.0), kind = PathKind.CYCLE),
        segment(6, 2, at(500.0, 300.0), at(500.0, 0.0)),
        segment(2, 3, at(500.0, 0.0), at(500.0, -20.0)),
        segment(3, 7, at(500.0, -20.0), at(500.0, -300.0)),
        segment(3, 4, at(500.0, -20.0), at(1000.0, -20.0), kind = PathKind.CYCLE),
      )
    val way = assertNotNull(router.way(start, at(1000.0, -20.0)))
    assertTrue(way.turns.all { it.switchTo == null }, "Turns: ${way.turns}")
  }

  // Scenario: Ways all along a long route
  @Test
  fun `On a long ride squares do not pile up and ways are still found`() {
    val step = 4500.0
    val chain =
      (0 until 60).map { index ->
        segment(index.toLong(), index + 1L, at(index * step, 0.0), at((index + 1) * step, 0.0))
      }
    val router = routerOf(*chain.toTypedArray())
    var most = 0
    for (index in 0 until 59) {
      val way = router.way(at(index * step + 100, 0.0), at((index + 1) * step + 100, 0.0))
      assertEquals(step, assertNotNull(way).lengthMeters, 50.0)
      most = maxOf(most, router.loadedSquares)
    }
    assertTrue(most <= 30, "At most $most squares")
    assertTrue(most >= 10, "Squares stay loaded between searches: at most $most")
  }

  @Test
  fun `the way knows the name of the way it starts on`() {
    val router =
      routerOf(
        segment(1, 2, start, at(500.0, 0.0), name = "Weierstraße"),
        segment(2, 3, at(500.0, 0.0), end, name = "Ringstraße"),
      )

    assertEquals("Weierstraße", assertNotNull(router.way(start, end)).firstName)
    assertNull(assertNotNull(routerOf(segment(1, 2, start, end)).way(start, end)).firstName)
  }

  @Test
  fun `turns by their angle to either side`() {
    assertEquals(TurnDirection.STRAIGHT, turnOf(-10.0))
    assertEquals(TurnDirection.STRAIGHT, turnOf(10.0))
    assertEquals(TurnDirection.SLIGHT_LEFT, turnOf(-40.0))
    assertEquals(TurnDirection.SLIGHT_RIGHT, turnOf(40.0))
    assertEquals(TurnDirection.LEFT, turnOf(-90.0))
    assertEquals(TurnDirection.RIGHT, turnOf(90.0))
    assertEquals(TurnDirection.SHARP_LEFT, turnOf(-140.0))
    assertEquals(TurnDirection.SHARP_RIGHT, turnOf(140.0))
    assertEquals(TurnDirection.BACK, turnOf(-170.0))
    assertEquals(TurnDirection.BACK, turnOf(170.0))
  }

  @Test
  fun `A written file reads back the same`() {
    val square = PathSquare.of(start.latitude, start.longitude)
    val written = segment(1, 2, start, at(500.0, 100.0), end, name = "Weierstraße", cost = 1.25)
    val bytes = PathFile.toBytes(mapOf(square to listOf(written)), "2026-11-02", "OSM")
    val file = PathFile.open { offset, size ->
      bytes.copyOfRange(offset.toInt(), offset.toInt() + size)
    }
    assertEquals("2026-11-02", file.dataDate)
    assertEquals("OSM", file.attribution)
    val read = file.segments(square).single()
    assertEquals(listOf(1L, 2L), listOf(read.fromId, read.toId))
    assertEquals("Weierstraße", read.name)
    assertEquals(1.25, read.costFactor)
    assertEquals(3, read.points.size)
    assertEquals(at(500.0, 100.0).latitude, read.points[1].latitude, 0.00001)
    assertEquals(listOf(), file.segments(PathSquare(0, 0)))
  }

  @Test
  fun `Squares are packed in the file`() {
    val square = PathSquare.of(start.latitude, start.longitude)
    val many =
      (0L until 200L).map { index ->
        segment(index, index + 1, start, at(index * 10.0, 5.0), end, name = "Weierstraße")
      }
    val encoded = PathFile.encode(square, many)
    assertTrue(encoded.bytes.size < encoded.rawSize / 2)
    assertEquals(encoded.rawSize, inflate(encoded.bytes, encoded.rawSize).size)
  }

  @Test
  fun `Packed bytes that do not unpack to their size are refused`() {
    val packed = deflate(ByteArray(100) { 7 })
    assertFailsWith<GraphFormatException> { inflate(packed, 50 + 100) }
    assertFailsWith<GraphFormatException> { inflate(ByteArray(20) { 1 }, 100) }
  }

  @Test
  fun `A file in another format version is refused`() {
    val bytes = PathFile.toBytes(mapOf(), "2026-11-02", "OSM")
    bytes[4] = 99
    assertFailsWith<UnsupportedFormatVersionException> {
      PathFile.open { offset, size -> bytes.copyOfRange(offset.toInt(), offset.toInt() + size) }
    }
  }

  @Test
  fun `A broken square is refused`() {
    val square = PathSquare.of(start.latitude, start.longitude)
    val bytes = PathFile.toBytes(mapOf(square to listOf(segment(1, 2, start, end))), "d", "OSM")
    bytes[bytes.lastIndex] = (bytes.last() + 1).toByte()
    val file = PathFile.open { offset, size ->
      bytes.copyOfRange(offset.toInt(), offset.toInt() + size)
    }
    assertFailsWith<GraphFormatException> { file.segments(square) }
  }

  @Test
  fun `Broken path data finds no way and the next search works again`() {
    val bytes =
      PathFile.toBytes(
        mapOf(
          PathSquare.of(start.latitude, start.longitude) to
            listOf(segment(1, 2, start, end, kind = PathKind.CYCLE))
        ),
        "2026-11-02",
        "OSM",
      )
    val file = PathFile.open { offset, size ->
      bytes.copyOfRange(offset.toInt(), offset.toInt() + size)
    }
    var broken = true
    val router =
      PathRouter(
        object : PathSquareSource {
          override fun segments(square: PathSquare): List<PathSegment> {
            if (broken) throw GraphFormatException("Can't unpack: -3")
            return file.segments(square)
          }
        }
      )

    assertNull(router.way(start, end))
    assertEquals(0, router.loadedSquares)
    assertNull(router.way(start, CourseStretch(listOf(at(900.0, 0.0), end), 0.0, end)))
    assertEquals(0, router.loadedSquares, "also for a way to the course")

    broken = false
    assertNotNull(router.way(start, end))
  }

  /**
   * A course running south along east 0, a rider on a bank path 250 m to its west, and a road from
   * the bank path's south end to the course 500 m further south.
   */
  private val courseSouth = listOf(at(0.0, 300.0), at(0.0, -500.0), at(0.0, -1000.0))

  private fun bankAndRoad() =
    routerOf(
      segment(1, 2, at(-250.0, 100.0), at(-250.0, -500.0), kind = PathKind.CYCLE),
      segment(2, 3, at(-250.0, -500.0), at(0.0, -500.0)),
      segment(4, 3, at(0.0, 300.0), at(0.0, -500.0), kind = PathKind.CYCLE),
      segment(3, 5, at(0.0, -500.0), at(0.0, -1000.0), kind = PathKind.CYCLE),
    )

  @Test
  fun `Meeting the course ahead - the way ends where the road meets the course`() {
    val way =
      assertNotNull(
        bankAndRoad().way(at(-250.0, 0.0), CourseStretch(courseSouth, 500.0, at(0.0, 0.0)), 180.0)
      )
    // Along the bank and the road, not on north along the course to its point nearest the rider.
    assertEquals(750.0, way.lengthMeters, 20.0)
    assertTrue(
      way.points.none {
        it.latitude > at(0.0, -450.0).latitude && it.longitude > at(-10.0, 0.0).longitude
      }
    )
  }

  @Test
  fun `the way to a stretch of course has the turn onto the course as its last turn`() {
    val way =
      assertNotNull(
        bankAndRoad().way(at(-250.0, 0.0), CourseStretch(courseSouth, 500.0, at(0.0, 0.0)), 180.0)
      )
    assertEquals(TurnDirection.RIGHT, way.turns.last().direction)
    assertEquals(750.0, way.turns.last().atMeters, 20.0)
    assertTrue(way.tailMeters > 0.0)
  }

  // Scenario: Shortest way plus route
  @Test
  fun `Weighted by the rest of the route - the way ends where the route goes on least`() {
    // The course makes a 900 m loop between A (0, 0) and B (0, -100).
    val course =
      listOf(
        at(0.0, 300.0),
        at(0.0, 0.0),
        at(400.0, 0.0),
        at(400.0, -100.0),
        at(0.0, -100.0),
        at(0.0, -1000.0),
      )
    val router =
      routerOf(
        segment(1, 2, at(-200.0, 20.0), at(0.0, 0.0)),
        segment(1, 3, at(-200.0, 20.0), at(0.0, -100.0)),
        segment(4, 2, at(0.0, 300.0), at(0.0, 0.0), kind = PathKind.CYCLE),
        segment(
          2,
          3,
          at(0.0, 0.0),
          at(400.0, 0.0),
          at(400.0, -100.0),
          at(0.0, -100.0),
          kind = PathKind.CYCLE,
        ),
        segment(3, 5, at(0.0, -100.0), at(0.0, -1000.0), kind = PathKind.CYCLE),
      )
    val way = assertNotNull(router.way(at(-200.0, 20.0), CourseStretch(course, 0.0, at(0.0, 0.0))))
    // To B, 233 m against 201 m to A, as the route goes on 900 m less from there.
    assertEquals(233.0, way.lengthMeters, 10.0)
  }

  @Test
  fun `Stretch out of reach - no way is found`() {
    val far = listOf(at(5000.0, 0.0), at(5000.0, -1000.0))
    assertNull(bankAndRoad().way(at(-250.0, 0.0), CourseStretch(far, 0.0, at(5000.0, 0.0))))
  }
}
