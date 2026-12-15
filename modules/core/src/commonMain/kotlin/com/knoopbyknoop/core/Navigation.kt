package com.knoopbyknoop.core

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A position of the rider, as the platforms deliver it.
 *
 * @property accuracyMeters the radius the true position lies within, as the platform estimates it
 */
data class Fix(
  val latitude: Double,
  val longitude: Double,
  val accuracyMeters: Double,
  val timeMillis: Long,
)

/** How precisely the apps sample the position next, see `knot-navigation` and the design. */
enum class Precision {
  /** Far from the next knot and on route: rarely, mostly without GPS. */
  COARSE,

  /** Close to the next knot, off route, or to confirm a coarse fix far from the course. */
  FINE,

  /** The app is visible: as often and as precisely as possible. */
  LIVE,
}

/** What a notice is about. */
enum class NoticeKind {
  NEXT,
  REMINDER,
  OFF_ROUTE,
  BACK_ON_ROUTE,

  /** Riding along the route the wrong way, see `knot-navigation` "Riding the wrong way". */
  WRONG_WAY,
  ARRIVED,
  /** Whether to skip the next knot, see `knot-navigation` "Question before skipping". */
  SKIP_QUESTION,

  /** A ferry ahead is closed when the rider gets there, see `knot-navigation` "Ferry warning". */
  FERRY,

  /**
   * Off route, the distance and direction to the next knot again, see `knot-navigation` "Off
   * route".
   */
  GUIDANCE,

  /** A turn on the guided way, see `knot-navigation` "Turn notices on the guided way". */
  TURN,
}

/**
 * The straight way to the next knot while off route, see `knot-navigation` "Direction to the
 * route".
 *
 * @property distance e.g. `1.7 km`
 * @property bearing the direction to the knot in degrees clockwise from north
 * @property direction the compass direction in words, e.g. `north-east`
 */
data class Guidance(
  val distance: String,
  val bearing: Double,
  val direction: String,
  /** What screen readers say after the next knot, e.g. `1.7 km to the north-east`. */
  val text: String = EnglishTexts.way(distance, direction),
)

/**
 * Something to tell the rider, see `knot-navigation`.
 *
 * @property text the text to show, e.g. `Next 08, then 12`
 * @property speech the text to speak, with numbers spelled so both apps speak them alike, e.g.
 *   `Next 8, then 12`
 */
data class Notice(val kind: NoticeKind, val text: String, val speech: String)

/**
 * The question whether to skip the next knot, see `knot-navigation` "Question before skipping": the
 * [question], the labels of the choices to [skip] and to [keep] the knot, and when it was asked,
 * [askedAtMillis] (the position's time); without an answer the knot is skipped after [waitMillis].
 */
data class SkipQuestion(
  val question: String,
  val skip: String,
  val keep: String,
  val askedAtMillis: Long,
  val waitMillis: Long,
)

/**
 * The number to follow, the most prominent information while navigating, see `knot-navigation`
 * "Number to follow".
 *
 * @property next the next knot's number
 * @property follow the number to follow at the next knot, or `null` if it is the end of the route
 * @property close whether the rider is close to the next knot, from its reminder on: only then is
 *   the number to follow the most prominent, see `knot-navigation` "Number to follow"
 * @property wrongWay whether the rider rides back along the route, see `knot-navigation` "Riding
 *   the wrong way"
 * @property nextRole the role of the next knot if it is a route point, which has no number; the
 *   apps draw a flag in place of [next], see `knot-navigation` "Navigating with route points"
 * @property followRole the same for [follow]
 */
data class NavigationDisplay(
  val next: String,
  val follow: String?,
  val offRoute: Boolean,
  val language: Language = Language.EN,
  val close: Boolean = true,
  val wrongWay: Boolean = false,
  val nextRole: WaypointRole? = null,
  val followRole: WaypointRole? = null,
) {

  private val nextSpot: Spot
    get() = Spot(next, nextRole)

  /**
   * E.g. `At 45 follow 12` when [close], `Next 45, then 12` before, `31 is the end`, or `Wrong
   * direction, next 45` when [wrongWay].
   */
  val text: String
    get() =
      when {
        wrongWay -> language.texts.wrongWayNext(nextSpot)
        follow == null -> language.texts.isTheEnd(nextSpot)
        close -> language.texts.follow(nextSpot, Spot(follow, followRole))
        else -> language.texts.nextOutside(nextSpot, Spot(follow, followRole))
      }

  /** E.g. `Off route, next 45`, shown instead of [text] while off route. */
  val offRouteText: String
    get() = language.texts.offRouteNext(nextSpot)
}

/**
 * The result of a fix: the new navigation, what to tell the rider, and how precisely to sample
 * next.
 */
data class NavigationUpdate(
  val navigation: Navigation,
  val notices: List<Notice>,
  val precision: Precision,
)

/**
 * Following a complete route knot by knot, see `knot-navigation`. Immutable: every fix returns a
 * new navigation in a [NavigationUpdate].
 *
 * @property knots the route's knots in riding order
 * @property nextIndex the position of the next knot in [knots]
 */
class Navigation private constructor(private val setup: RideSetup, private val state: RideState) {

  /** What stays the same for the whole ride. */
  private class RideSetup(
    val knots: List<Knot>,
    val courses: List<List<GeoPoint>>?,
    val signpostCourses: List<List<List<GeoPoint>>>,
    val drawnCourses: List<List<GeoPoint>>,
    val locator: KnotLocator,
    val routeKnotIds: Set<Long>,
    val route: RouteProgress,
    val localTime: ((Long) -> LocalMoment)?,
    /** Per leg, where its way along paths leaves or joins the network, see [LegTurns]. */
    val legTurns: List<LegTurns?>,
    /**
     * The route's tricky spots, joined where they follow on, see `knot-navigation` "Tricky spots on
     * the route" and "Zoom at a tricky spot".
     */
    val tricky: List<RouteTricky>,
    /**
     * Per leg, the turn-backs on its course, see `knot-navigation` "Turn-back notice on the route";
     * empty without courses.
     */
    val turnBacks: List<List<LegTurnBack>>,
  ) {
    /** [drawnCourses] as lines, for the ridden part of the route. */
    val drawnLines: List<Polyline> by lazy { drawnCourses.map(::Polyline) }
  }

  /** What changes with the fixes; a new one only through [with]. */
  private data class RideState(
    val nextIndex: Int,
    val offRoute: Boolean,
    val arrived: Boolean,
    val remindedIndex: Int?,
    val offRouteKnot: Knot?,
    /**
     * The knot passed last while the rider has not been more than [REMINDER_METERS] from it since,
     * see `knot-navigation` "A knot the route visits twice".
     */
    val passedKnot: Knot?,
    val confirming: Boolean,
    val lastPreciseFix: Fix?,
    val lastFix: Fix,
    val ferryWatch: FerryWatch?,
    val pace: Pace,
    val place: Double,
    val progressLine: String,
    /** Where on the route [progressLine] was last renewed. */
    val linePlace: Double,
    val guided: Guided?,
    val directionWatch: DirectionWatch?,
    /**
     * Whether the rider has been on the route since navigation started, see `knot-navigation`
     * "Header on the way to the route"; kept by [with].
     */
    val joinedRoute: Boolean,
    /** When the last knot was passed, for "Zoom out after passing a knot". */
    val passedAtMillis: Long?,
    val language: Language,
    val speechLanguage: Language,
    /** Where the line back to the route ends, kept while off route, see [wayToRoute]. */
    val rejoin: RouteProgress.Rejoin? = null,
    /**
     * The meters the rider has come along the current leg's course and each of its signpost
     * courses, in the order of [legLines], followed fix by fix, see `knot-navigation` "Passing a
     * knot"; empty right after passing a knot, `null` off route, without courses and before the
     * first knot.
     */
    val coursePlaces: List<Double>? = null,
    /**
     * The furthest meters the rider has come along the current leg's drawn course, see
     * `knot-navigation` "Ridden part of the route muted": 0 right after passing a knot, kept off
     * route, `null` before the first knot and until the rider is first on the leg's courses.
     */
    val riddenMeters: Double? = null,
    /**
     * How many of the current leg's turn-backs are told or passed, see `knot-navigation` "Turn-back
     * notice on the route"; 0 right after passing a knot.
     */
    val turnBacksTold: Int = 0,
    /**
     * Where along the route and with which fix the knot passed last was passed, see
     * `knot-navigation` "Riding the wrong way": short of the end of its course at another node of a
     * merged knot, else that end; `null` before the first knot is passed.
     */
    val passedAt: PassedAt? = null,
    /**
     * The watch on the course of the leg after the next knot while the rider stays on it away from
     * the current leg's course, see `knot-navigation` "Skipping ahead on the next leg"; `null`
     * while they are not.
     */
    val nextLeg: NextLegWatch? = null,
    /** The open question whether to skip the next knot, see "Question before skipping". */
    val pendingSkip: PendingSkip? = null,
    /** The knot the rider chose to keep when asked, until it is passed. */
    val keptIndex: Int? = null,
  )

  /**
   * Where along the next leg's course the rider came onto it, [from], and was at the last fix,
   * [last], in meters; [reached] once they rode far enough along it to be asked.
   */
  private data class NextLegWatch(val from: Double, val last: Double, val reached: Boolean = false)

  /** The question about skipping the route's knot at [index], asked at [askedAtMillis]. */
  private data class PendingSkip(val index: Int, val askedAtMillis: Long)

  /** Where along the route, [place], and with which [fix] a knot was passed. */
  data class PassedAt(val place: Double, val fix: Fix)

  /**
   * This navigation with its state changed by [change]; the one way to a new navigation, so the
   * rider counts as having joined the route once they are on it, see `knot-navigation` "Header on
   * the way to the route".
   */
  private fun with(change: (RideState) -> RideState): Navigation {
    val changed = change(state)
    return Navigation(setup, changed.copy(joinedRoute = changed.joinedRoute || !changed.offRoute))
  }

  /** This state back on the route, the knot off it and the guidance off it forgotten. */
  private fun RideState.backOnRoute(): RideState =
    copy(offRoute = false, offRouteKnot = null, guided = null)

  /**
   * This state on the route heading for the knot at [index], at [place] on the route at [pace] with
   * [fix], its line renewed there and its direction watched anew.
   */
  private fun RideState.headingFor(index: Int, place: Double, pace: Pace, fix: Fix): RideState =
    backOnRoute()
      .copy(
        nextIndex = index,
        pace = pace,
        place = place,
        progressLine =
          route.line(place, index, pace.metersPerSecond, fix.timeMillis, localTime, language),
        linePlace = place,
        directionWatch = null,
        coursePlaces = listOf(),
        riddenMeters = 0.0,
        turnBacksTold = 0,
      )

  val knots: List<Knot>
    get() = setup.knots

  private val courses
    get() = setup.courses

  private val signpostCourses
    get() = setup.signpostCourses

  private val drawnCourses
    get() = setup.drawnCourses

  private val locator
    get() = setup.locator

  private val routeKnotIds
    get() = setup.routeKnotIds

  private val route
    get() = setup.route

  private val localTime
    get() = setup.localTime

  private val legTurns
    get() = setup.legTurns

  private val tricky
    get() = setup.tricky

  val nextIndex: Int
    get() = state.nextIndex

  val offRoute: Boolean
    get() = state.offRoute

  val arrived: Boolean
    get() = state.arrived

  val lastFix: Fix
    get() = state.lastFix

  /**
   * The line outside the app, e.g. `0.8 km to 45 · end around 19:05`, renewed about every
   * [LINE_METERS] of the route, see `knot-navigation` "Navigation with the screen off".
   */
  val progressLine: String
    get() = state.progressLine

  /** The language of the texts, see `app-languages`. */
  val language: Language
    get() = state.language

  /**
   * The language of the spoken notices: [language], or English where the phone has no voice for it,
   * see `app-languages` "Spoken notices in the language".
   */
  private val speechLanguage
    get() = state.speechLanguage

  private val remindedIndex
    get() = state.remindedIndex

  private val offRouteKnot
    get() = state.offRouteKnot

  private val passedKnot
    get() = state.passedKnot

  private val confirming
    get() = state.confirming

  private val lastPreciseFix
    get() = state.lastPreciseFix

  private val ferryWatch
    get() = state.ferryWatch

  private val pace
    get() = state.pace

  private val place
    get() = state.place

  private val linePlace
    get() = state.linePlace

  private val guided
    get() = state.guided

  private val directionWatch
    get() = state.directionWatch

  private val joinedRoute
    get() = state.joinedRoute

  private val passedAtMillis
    get() = state.passedAtMillis

  private val rejoin
    get() = state.rejoin

  private val texts = language.texts
  private val speech = speechLanguage.texts

  /**
   * What the rider was last told off route: the distance and bearing of the last notice, and the
   * distance in [progressLine].
   */
  private data class Guided(
    val noticeMeters: Double,
    val noticeBearing: Double,
    val lineMeters: Double,
  )

  /**
   * Which way the rider goes along the current leg, see `knot-navigation` "Riding the wrong way".
   *
   * @property furthestPlace the highest place reached on the leg
   * @property furthestFix where the rider was there
   * @property wrongWay whether the rider was told they ride the wrong way
   * @property lowestPlace how far back they got since
   * @property backPlace the place last measured on the previous leg's course, riding back past the
   *   knot just passed, see "Turning back after the last knot"; `null` when not on it
   */
  private data class DirectionWatch(
    val furthestPlace: Double,
    val furthestFix: Fix,
    val wrongWay: Boolean = false,
    val lowestPlace: Double = furthestPlace,
    val backPlace: Double? = null,
  )

  /** Whether the rider rides back along the route, see `knot-navigation` "Riding the wrong way". */
  val wrongWay: Boolean
    get() = directionWatch?.wrongWay == true && !offRoute && !arrived

  /** The straight way to the next knot from [fix] while off route, else `null`. */
  fun guidance(fix: Fix): Guidance? {
    if (!offRoute || arrived) return null
    return wayTo(fix, headedFor(nextIndex), language)
  }

  /**
   * Where the line back to the route ends from [fix] while off route, else `null`: the nearest
   * point of the course ahead of the last place on the route, or the next knot without a course,
   * see `knot-navigation` "Way to the route on the map".
   */
  fun wayToRoute(fix: Fix): GeoPoint? {
    if (!offRoute || arrived) return null
    return route.rejoinAhead(fix, nextIndex, place, rejoin)?.point ?: headedFor(nextIndex)
  }

  /**
   * The course ahead a way back to the route may end on from [fix] while off route, see
   * `knot-navigation` "Guided way back to the route"; `null` without courses, before the first
   * knot, or on route.
   */
  fun stretchToRoute(fix: Fix): CourseStretch? {
    if (!offRoute || arrived) return null
    val rejoin = route.rejoinAhead(fix, nextIndex, place, rejoin) ?: return null
    return route.stretchAhead(nextIndex, place, rejoin)
  }

  /** This navigation with the line back to the route renewed for [fix], see [wayToRoute]. */
  private fun withRejoin(fix: Fix): Navigation = with {
    it.copy(
      rejoin = if (offRoute && !arrived) route.rejoinAhead(fix, nextIndex, place, rejoin) else null
    )
  }

  /**
   * What the header shows with the rider at [fix], see `knot-navigation` "Number to follow",
   * "Direction to the route" and "Header on the way to the route".
   *
   * @param ridingDirection the rider's direction in degrees clockwise from north, or `null` when
   *   they have not moved recently, so the arrow points relative to north as the map
   * @param guidedWay the way back to the route the rider follows, if any
   * @param network the installed network's courses, to tell whether the rider is on a path of the
   *   knot network while off route
   */
  fun header(
    fix: Fix,
    ridingDirection: Double? = null,
    guidedWay: GuidedWay? = null,
    network: NetworkGeometry? = null,
  ): HeaderRow {
    val texts = language.texts
    val next = spotAt(nextIndex)
    if (offRoute && !arrived) {
      val target = wayToRoute(fix) ?: headedFor(nextIndex)
      val meters = distanceTo(fix, target)
      val bearing = bearing(fix.point, target)
      val distance = MapFeatures.formatDistance(meters.roundToInt(), language)
      val onNetwork =
        network
          ?.nearestOnCourses(GeoPoint(fix.latitude, fix.longitude), ON_NETWORK_METERS)
          ?.isNotEmpty() == true
      val guided = guidedWay?.headerTurn(language)
      val way = texts.way(distance, compass(bearing, language))
      return HeaderRow.ToRoute(
        offRoute = joinedRoute,
        arrowDegrees = normalized(bearing - (ridingDirection ?: 0.0)),
        distance = distance,
        next = if (onNetwork) badge(nextIndex, sign = true) else null,
        guided = guided,
        spoken =
          when {
            !joinedRoute -> texts.guidance(next, guided?.description ?: way)
            else -> "${texts.offRouteNext(next)}, ${guided?.description ?: way}"
          },
      )
    }
    val offNetwork = offNetworkTarget()
    if (offNetwork != null) {
      // On the way of a route point off the network, as on the way to the route, see
      // "Guidance to a route point off the network".
      val bearing = bearing(fix.point, offNetwork)
      val distance = MapFeatures.formatDistance(distanceTo(fix, offNetwork).roundToInt(), language)
      val guided = guidedWay?.headerTurn(language)
      val way = texts.way(distance, compass(bearing, language))
      return HeaderRow.ToRoute(
        offRoute = false,
        arrowDegrees = normalized(bearing - (ridingDirection ?: 0.0)),
        distance = distance,
        next = badge(nextIndex, sign = true),
        guided = guided,
        spoken = texts.guidance(next, guided?.description ?: way),
      )
    }
    val progress = progress(fix, guidedWay)
    val distance = progress.nextKnotDistance
    val time = progress.nextKnotTime
    val after = knots.getOrNull(nextIndex + 1)?.let { spotAt(nextIndex + 1) }
    val display = display
    return when {
      wrongWay ->
        HeaderRow.WrongWay(badge(nextIndex), distance, "${texts.wrongWayNext(next)}, $distance")
      after == null || arrived ->
        HeaderRow.End(
          badge(nextIndex),
          distance,
          "${texts.isTheEnd(next)}, $distance, ${texts.about(time)}",
          time,
        )
      // A route point has no signs to follow, so it is shown as before the reminder.
      display.close && next.role == null && after.role == null -> {
        val turn = turnAt(nextIndex)
        val follow = texts.follow(next, after)
        HeaderRow.Close(
          badge(nextIndex),
          distance,
          badge(nextIndex + 1, sign = true, onPlate = true),
          if (turn == null) "$follow, $distance" else "$follow ${texts.towards(turn)}, $distance",
          turn,
        )
      }
      else ->
        HeaderRow.Far(
          badge(nextIndex),
          distance,
          badge(nextIndex + 1, sign = true),
          texts.nextAt(next, distance, time),
          time,
        )
    }
  }

  /**
   * What navigation shows outside the app with the rider at [fix], see `knot-navigation`
   * "Navigation with the screen off"; the parameters as for [header].
   */
  fun outside(
    fix: Fix,
    ridingDirection: Double? = null,
    guidedWay: GuidedWay? = null,
    network: NetworkGeometry? = null,
  ): OutsideView =
    header(fix, ridingDirection, guidedWay, network).outside(endArrival(fix, guidedWay))

  /** When the rider gets to the end at their pace, e.g. `19:05`, where the local time is known. */
  fun endArrival(fix: Fix, guidedWay: GuidedWay? = null): String? =
    progress(fix, guidedWay).strip.marks.lastOrNull { it.kind == ProgressMarkKind.END }?.arrival

  /**
   * The turn the route makes at the knot at [index], comparing its direction over the [TURN_METERS]
   * before the knot with the [TURN_METERS] after it, along the drawn courses and across knots
   * within them, see `knot-navigation` "Turn at the next knot"; `null` at the start, at the end,
   * without courses, or where a leg is too short to tell.
   */
  internal fun turnAt(index: Int): TurnDirection? = turnAt(knots, courses, drawnCourses, index)

  /** The doubtful junction on [guidedWay] at most [MapFocus.TRICKY_AHEAD_METERS] ahead, if any. */
  private fun doubtfulAhead(guided: GuidedWay) =
    guided.way.doubtful.withIndex().firstOrNull { (_, doubt) ->
      doubt.startMeters - guided.place <= MapFocus.TRICKY_AHEAD_METERS &&
        guided.place <= doubt.endMeters + MapFocus.TRICKY_PAST_METERS
    }

  /**
   * The badge of the knot at [index] in the header: filled as at the knot itself, or with [sign] as
   * on the arrow signs pointing to it, which are white in the Netherlands, see `knot-navigation`
   * "Number to follow".
   */
  private fun badge(index: Int, sign: Boolean = false, onPlate: Boolean = false): HeaderBadge {
    val knot = knots[index]
    return HeaderBadge(
      ref = knot.ref,
      plate = KnotPlate.of(knot.signRegion),
      filled = !sign || knot.signRegion != SignRegion.NETHERLANDS,
      role =
        when (index) {
          0 -> KnotRole.START
          knots.lastIndex -> KnotRole.END
          in route.stops -> KnotRole.STOP
          else -> KnotRole.PASSED
        },
      onPlate = onPlate,
    )
  }

  /**
   * The rider's pace over the last [PACE_WINDOW_METERS] of the route, without standing still, see
   * `knot-navigation` "Ferry arrival estimate".
   *
   * @property lastOffset where the rider was when the last stretch ended
   * @property lastMillis when the rider was there
   * @property stretches the newest stretches ridden, oldest first
   * @property coveredMeters the route covered in all
   */
  internal data class Pace(
    val lastOffset: Double,
    val lastMillis: Long,
    val metersPerSecond: Double,
    val stretches: List<Stretch> = listOf(),
    val coveredMeters: Double = 0.0,
  ) {

    /** A stretch of the route ridden in [seconds], leaving out standing still, see [at]. */
    data class Stretch(val meters: Double, val seconds: Double)

    /** The pace with the rider at [offset] at [timeMillis]; short steps wait for more. */
    fun at(offset: Double, timeMillis: Long, assumed: Double): Pace {
      val meters = offset - lastOffset
      if (meters < PACE_STRETCH_METERS) return this
      val seconds = (timeMillis - lastMillis) / 1000.0
      // Much faster than anyone rides, the place on the route jumped, e.g. on a leg there and back.
      if (seconds * MAX_PLAUSIBLE_PACE < meters) return restartedAt(offset, timeMillis)
      // Slower than a third of the assumed pace counts as standing still.
      val stretch = Stretch(meters, min(seconds, meters * STANDING_STILL_RATIO / assumed))
      var windowMeters = 0.0
      val window =
        (stretches + stretch).asReversed().takeWhile { newer ->
          (windowMeters < PACE_WINDOW_METERS).also { windowMeters += newer.meters }
        }
      val covered = coveredMeters + meters
      val windowSeconds = window.sumOf { it.seconds }
      return copy(
        lastOffset = offset,
        lastMillis = timeMillis,
        metersPerSecond =
          if (covered >= OWN_PACE_AFTER_METERS && windowSeconds > 0)
            window.sumOf { it.meters } / windowSeconds
          else assumed,
        stretches = window.asReversed(),
        coveredMeters = covered,
      )
    }

    /** Measures anew from [offset] at [timeMillis]: the way there does not count. */
    fun restartedAt(offset: Double, timeMillis: Long): Pace =
      copy(lastOffset = offset, lastMillis = timeMillis)
  }

  /**
   * The progress strip and the distances and times ahead with the rider at [fix], see
   * `knot-navigation` "Progress strip" and "Distances and times ahead"; on [guidedWay], along it,
   * see "Distances ahead on a guided way".
   */
  fun progress(fix: Fix, guidedWay: GuidedWay? = null): ProgressView {
    val straightDistance =
      when {
        offRoute && !arrived && guidedWay != null -> alongGuidedWay(guidedWay, fix)
        offRoute && !arrived -> route.straightTo(fix, nextIndex)
        else -> straightToFirst(fix)
      }
    val place =
      if (offRoute || arrived || fix.accuracyMeters > PRECISE_ACCURACY_METERS) this.place
      else route.placeOf(fix, nextIndex)
    return route.view(
      place,
      nextIndex,
      straightDistance,
      (offRoute || wrongWay) && !arrived,
      pace.metersPerSecond,
      fix.timeMillis,
      localTime,
      { ferryWatch?.arrivalAt(it)?.state },
      language,
    )
  }

  /** How far the next knot is along [guidedWay] and then along the route. */
  private fun alongGuidedWay(guidedWay: GuidedWay, fix: Fix): Double {
    val end = guidedWay.way.points.last()
    val endPlace =
      route.placeOf(fix.copy(latitude = end.latitude, longitude = end.longitude), nextIndex)
    return guidedWay.remainingMeters + max(0.0, route.offsets[nextIndex] - endPlace)
  }

  val nextKnot: Knot
    get() = knots[nextIndex]

  /**
   * The signpost the route's line uses at the knot at [index], see `knot-navigation` "Straight ways
   * to a knot with several signposts".
   */
  private fun headedFor(index: Int): GeoPoint = route.headedFor[index]

  /**
   * The course to the next knot as the map draws it, or `null` before the first knot, see
   * `knot-navigation` "Leg ahead on the map".
   */
  val courseAhead: List<GeoPoint>?
    get() {
      if (arrived) return null
      val course = drawnCourses.getOrNull(nextIndex - 1) ?: return null
      val ridden = state.riddenMeters ?: return course
      val line = drawnLine(nextIndex - 1) ?: return course
      return line.stretch(ridden, line.length)
    }

  /**
   * The arrows on [courseAhead], at fixed places along the leg's drawn course beyond the furthest
   * place reached, see `knot-navigation` "Leg ahead on the map"; none before the first knot or
   * after arriving.
   */
  val arrowsAhead: List<LegArrow>
    get() {
      if (arrived) return listOf()
      val line = drawnLine(nextIndex - 1) ?: return listOf()
      return LegArrows.along(line, state.riddenMeters ?: 0.0)
    }

  /**
   * The route the rider has ridden so far as the map draws it: the courses of the legs passed, and
   * the current leg's up to the furthest place reached, see `knot-navigation` "Ridden part of the
   * route muted".
   */
  val riddenRoute: List<List<GeoPoint>>
    get() {
      if (arrived) return drawnCourses.filter { it.size >= 2 }
      if (nextIndex < 1) return listOf()
      val passed = drawnCourses.take(nextIndex - 1).filter { it.size >= 2 }
      val ridden = state.riddenMeters?.takeIf { it > 0 } ?: return passed
      val current = drawnLine(nextIndex - 1)?.stretch(0.0, ridden) ?: return passed
      return passed + listOfNotNull(current.takeIf { it.size >= 2 })
    }

  /** The drawn course of the leg at [leg] as a line, or `null` where it has no length. */
  private fun drawnLine(leg: Int): Polyline? =
    setup.drawnLines.getOrNull(leg)?.takeIf { it.points.size >= 2 && it.length > 0 }

  val display: NavigationDisplay
    get() =
      NavigationDisplay(
        nextKnot.ref,
        knots.getOrNull(nextIndex + 1)?.ref,
        offRoute,
        language,
        close = remindedIndex == nextIndex,
        wrongWay = wrongWay,
        nextRole = spotAt(nextIndex).role,
        followRole = knots.getOrNull(nextIndex + 1)?.let { spotAt(nextIndex + 1).role },
      )

  /** What sentences call the knot at [index]: its number, or a route point's role. */
  private fun spotAt(index: Int): Spot = Spot.at(knots, index)

  /**
   * When the rider gets to the ferry on the leg from the knot at [fromPosition] of [knots], as
   * estimated at the last knot passed, or `null` once it is passed or without an estimate, see
   * `knot-navigation` "Ferry arrival estimate".
   */
  fun ferryArrival(fromPosition: Int): FerryArrival? = ferryWatch?.arrivalAt(fromPosition)

  /**
   * This navigation in other languages with the rider at [fix], everything else as it was, see
   * `app-languages` "Language change while navigating".
   */
  /**
   * This navigation, started without courses, along the courses of [geometry] from now on, see
   * `knot-navigation` "Courses loaded after the start": the knots passed stay passed, the next knot
   * moves up only when the rider is already past it along the course, and nothing is told. Whether
   * the rider is off route is decided by the next fix. Unchanged when it has courses already or
   * [geometry] has none for the route.
   *
   * @param graph and [stops] as for [start]
   */
  fun withCourses(geometry: NetworkGeometry, graph: NetworkGraph, stops: Set<Int>): Navigation {
    if (setup.courses != null || arrived) return this
    val newSetup = setupOf(knots, graph, geometry, stops, localTime)
    val courses = newSetup.courses ?: return this
    val fix = lastFix
    val leg = legOnCourse(fix, courses, OFF_COURSE_METERS)
    // On the way to the start nothing moves up, see `knot-navigation` "Start navigation".
    val next = if (leg != null && leg + 1 > nextIndex && !onTheWayToStart) leg + 1 else nextIndex
    val newRoute = newSetup.route
    val newPlace = newRoute.placeOf(fix, next)
    val newPace = pace.copy(lastOffset = newPlace, lastMillis = fix.timeMillis)
    return Navigation(
      newSetup,
      state.copy(
        nextIndex = next,
        offRoute = onTheWayToStart,
        offRouteKnot = null,
        place = newPlace,
        pace = newPace,
        ferryWatch =
          ferryWatch?.onRoute(
            newRoute.offsets,
            newPlace,
            fix.timeMillis,
            next,
            newPace.metersPerSecond,
          ),
        progressLine =
          newRoute.line(
            newPlace,
            next,
            newPace.metersPerSecond,
            fix.timeMillis,
            localTime,
            language,
            if (next == 0) newRoute.straightTo(fix, 0) else null,
          ),
        linePlace = newPlace,
        guided = null,
        directionWatch = null,
        rejoin = null,
      ),
    )
  }

  fun inLanguage(newLanguage: Language, newSpeechLanguage: Language, fix: Fix): Navigation {
    val navigation = with {
      it.copy(
        language = newLanguage,
        speechLanguage = newSpeechLanguage,
        ferryWatch =
          ferryWatch?.inLanguage(
            newLanguage,
            newSpeechLanguage,
            place,
            fix.timeMillis,
            nextIndex,
            pace.metersPerSecond,
          ),
      )
    }
    val line =
      if (offRoute && !arrived) {
        val way = wayTo(fix, headedFor(nextIndex), newLanguage)
        newLanguage.texts.wayTo(way.distance, way.direction, spotAt(nextIndex))
      } else {
        navigation.routeLine(fix)
      }
    return navigation.with { it.copy(progressLine = line) }
  }

  /**
   * What the map shows while following the rider at [fix], see `knot-navigation` "Zoom while
   * following": close before and at a tricky spot, on and off route, otherwise the navigation zoom,
   * or off route the way to the route within [MapFocus.OFF_ROUTE_FARTHEST_METERS]. A doubtful
   * junction on [guidedWay] counts as a tricky spot, also off route.
   */
  fun mapFocus(fix: Fix, guidedWay: GuidedWay? = null): MapFocus {
    if (arrived) return MapFocus.BASE
    // A doubtful junction close ahead on the guided way is a tricky spot, and off route it wins
    // over keeping the end of the way in view, see "Doubtful junction off route".
    guidedWay?.let { guided ->
      val junction = doubtfulAhead(guided)
      if (junction != null)
        return MapFocus(
          MapFocusKind.TRICKY_SPOT,
          GUIDED_TRICKY_KEYS + junction.index,
          Polyline(guided.way.points, guided.way.meters)
            .stretch(
              junction.value.startMeters,
              junction.value.endMeters + MapFocus.TRICKY_AFTER_METERS,
            ),
          MapFocus.TRICKY_CLOSEST_METERS,
          null,
        )
    }
    if (offRoute) {
      // The end of the way back, and the next turn on a guided way, see "Off-route view at most
      // 1.5 km".
      val nextTurn = guidedWay?.let { guided ->
        guided.way.turns
          .firstOrNull { it.atMeters >= guided.place }
          ?.let { Polyline(guided.way.points, guided.way.meters).pointAt(it.atMeters) }
      }
      return MapFocus(
        MapFocusKind.OFF_ROUTE,
        nextIndex,
        listOfNotNull(wayToRoute(fix), nextTurn),
        null,
        MapFocus.OFF_ROUTE_FARTHEST_METERS,
      )
    }
    val spot =
      tricky.withIndex().firstOrNull { (_, spot) ->
        spot.start - place <= MapFocus.TRICKY_AHEAD_METERS &&
          place <= spot.end + MapFocus.TRICKY_PAST_METERS
      } ?: return MapFocus.BASE
    return MapFocus(
      MapFocusKind.TRICKY_SPOT,
      spot.index,
      spot.value.points,
      MapFocus.TRICKY_CLOSEST_METERS,
      null,
    )
  }

  /**
   * The lines of [guidedWay] to draw on the map, see `knot-navigation` "Way to the route on the
   * map": off route the whole way ahead; on route only where it differs from the planned route,
   * more than [DIFFERS_METERS] from the leg's course, joined to the course at both ends, as the
   * route already shows the rest.
   */
  fun guidedLines(guidedWay: GuidedWay?): List<List<GeoPoint>> {
    val points = guidedWay?.pointsAhead()?.takeIf { it.size >= 2 } ?: return listOf()
    if (offRoute || arrived) return listOf(points)
    val course = courses?.getOrNull(nextIndex - 1)?.takeIf { it.size >= 2 } ?: return listOf(points)
    val dense = densified(points, DENSE_METERS)
    val far = dense.map {
      Polyline(course).distanceTo(GeoPoint(it.latitude, it.longitude)) > DIFFERS_METERS
    }
    val lines = mutableListOf<List<GeoPoint>>()
    var start = -1
    for (index in 0..dense.size) {
      val isFar = index < dense.size && far[index]
      if (isFar && start < 0) start = index
      if (!isFar && start >= 0) {
        val line = dense.subList((start - 1).coerceAtLeast(0), (index + 1).coerceAtMost(dense.size))
        if (line.size >= 2) lines += line.toList()
        start = -1
      }
    }
    return lines
  }

  /** How precisely to sample next; [visible] is whether the app is on screen. */
  fun precision(visible: Boolean): Precision =
    when {
      visible -> Precision.LIVE
      arrived -> Precision.COARSE
      offRoute || wrongWay || confirming -> Precision.FINE
      lastFix.accuracyMeters > FINE_DISTANCE_METERS -> Precision.FINE
      distanceTo(lastFix, headedFor(nextIndex)) <= FINE_DISTANCE_METERS -> Precision.FINE
      else -> Precision.COARSE
    }

  /** Follows the route with [fix]; [visible] is whether the app is on screen. */
  fun update(fix: Fix, visible: Boolean = false): NavigationUpdate {
    if (arrived) return NavigationUpdate(this, listOf(), precision(visible))
    // A position delivered again, e.g. by iOS after a changed request, counts only once, see
    // `knot-navigation` "Off route confirmed by a precise position".
    if (fix.timeMillis <= lastFix.timeMillis)
      return NavigationUpdate(this, listOf(), precision(visible))
    if (fix.accuracyMeters > PRECISE_ACCURACY_METERS) return updateCoarse(fix, visible)
    // Each step starts from the navigation the one before it gave; `this` is the navigation before
    // the fix.
    val followed = forgetPassedKnot(fix).followingCourses(fix)
    val passing = followed.passedRouteIndex(fix)
    val start = if (passing == null) followed.watchingNextLeg(fix) else followed
    // On the course of the leg after the next knot, the rider is asked whether to skip it, and
    // skipping it counts as passing it, see `knot-navigation` "Skipping ahead on the next leg" and
    // "Question before skipping".
    val pending = start.state.pendingSkip
    val asks = passing == null && pending == null && start.state.nextLeg?.reached == true
    val skipsNext =
      passing == null &&
        pending != null &&
        fix.timeMillis - pending.askedAtMillis >= SKIP_QUESTION_MILLIS &&
        start.onNextLegOnly(fix)
    val passedIndex = passing?.last ?: if (skipsNext) nextIndex else null
    val step =
      Step(start)
        .then {
          when {
            passing != null ->
              it.passKnot(passing.last, fix, skipped = nextIndex until passing.first)
            skipsNext ->
              it.passKnot(nextIndex, fix, skipped = nextIndex..nextIndex, onNextLeg = true)
            else -> it.towardsStart(fix) ?: it.followCourse(fix)
          }
        }
        .then { if (asks) it.askingToSkip(fix) else Step(it) }
        .then { it.remind(fix) }
        .then {
          if (passedIndex == null && !it.offRoute) it.followPlace(fix, before = this) else Step(it)
        }
        .then { if (passedIndex == null) it.turnBackAhead() else Step(it) }
        .then { if (it.offRoute) it.guide(fix, startedNow = !offRoute) else Step(it) }
    val navigation =
      step.navigation
        .with { it.copy(lastPreciseFix = fix, lastFix = fix, confirming = step.confirming) }
        .withRejoin(fix)
    return NavigationUpdate(navigation, step.notices, navigation.precision(visible))
  }

  /**
   * A navigation part way through a fix, with what to tell the rider so far, and whether being off
   * route waits for a precise fix, see [update].
   */
  private class Step(
    val navigation: Navigation,
    val notices: List<Notice> = listOf(),
    val confirming: Boolean = false,
  ) {

    /** This step followed by [next], which starts from its navigation. */
    fun then(next: (Navigation) -> Step): Step {
      val step = next(navigation)
      return Step(step.navigation, notices + step.notices, confirming || step.confirming)
    }
  }

  /**
   * This navigation without the knot passed last once the rider is more than [REMINDER_METERS] from
   * it, see `knot-navigation` "A knot the route visits twice".
   */
  private fun forgetPassedKnot(fix: Fix): Navigation =
    if (state.passedKnot != null && distanceToNearestNode(fix, state.passedKnot) > REMINDER_METERS)
      with { it.copy(passedKnot = null) }
    else this

  /**
   * Passing the route's knot at [index] with [fix]: on to the next one, or arrived at the end. The
   * knots at [skipped] were not passed; a stop among them is told, see `knot-navigation` "Skipped
   * stops told". [onNextLeg] is whether the rider skipped to the leg after [index] on its course.
   */
  private fun passKnot(
    index: Int,
    fix: Fix,
    skipped: IntRange = IntRange.EMPTY,
    onNextLeg: Boolean = false,
  ): Step {
    if (index == knots.lastIndex) {
      return Step(
        with {
          it.copy(
            nextIndex = index,
            passedKnot = knots[index],
            passedAtMillis = null,
            arrived = true,
            offRoute = false,
            directionWatch = null,
          )
        },
        listOf(arrivedNotice()),
      )
    }
    val newNext = index + 1
    // Reaching the start is told as passing a knot, see `knot-navigation` "Reaching the start".
    val passingNotice =
      if (offRoute && !onTheWayToStart && !onNextLeg) backOnRouteNotice(newNext)
      else nextNotice(newNext)
    val notice =
      skipped.firstOrNull { isStop(it) }?.let { skippedStop(it, passingNotice) } ?: passingNotice
    val place = route.offsets[index]
    val pace = paceAt(place, fix)
    val ferries = ferryWatch?.atKnot(index, fix.timeMillis, pace.metersPerSecond)
    // A turn-back right after the knot follows its notice, see "Turn-back notice on the route".
    val closeBack =
      guidelessTurnBacks(index).withIndex().lastOrNull { it.value.at < TurnNotice.NOTICE_METERS }
    return Step(
      with {
        it
          .headingFor(newNext, place, pace, fix)
          .copy(
            passedKnot = knots[index],
            passedAtMillis = fix.timeMillis,
            passedAt = passedAt(index, fix),
            nextLeg = null,
            pendingSkip = null,
            keptIndex = null,
            remindedIndex = if (closeToPrevious(newNext)) newNext else remindedIndex,
            ferryWatch = ferries?.first ?: ferryWatch,
            turnBacksTold = closeBack?.let { back -> back.index + 1 } ?: 0,
          )
      },
      listOfNotNull(notice, closeBack?.let { turnBackNotice(0.0, afterBridge = false) }) +
        ferries?.second.orEmpty(),
    )
  }

  /** Whether the route's knot at [index] is a stop: a stop of the route, or a route point. */
  private fun isStop(index: Int): Boolean =
    index in 1 until knots.lastIndex && (index in route.stops || knots[index].isRoutePoint)

  /** [notice] led by the skipped stop at [index], see `knot-navigation` "Skipped stops told". */
  private fun skippedStop(index: Int, notice: Notice): Notice {
    val ref = knots[index].takeUnless { it.isRoutePoint }?.ref
    return notice.copy(
      text = "${texts.skippedStop(ref)} ${notice.text}",
      speech = "${speech.skippedStop(ref?.let(::spoken))} ${notice.speech}",
    )
  }

  /**
   * Where along the route the rider passed the route's knot at [index] with [fix]: the nearest
   * place on the course of the leg to it, or the knot's place within [PASS_RADIUS_METERS] of the
   * course's end, as at most knots. Short of the end at another node of a merged knot, whose course
   * the pipeline extends to the knot's position, see `knot-navigation` "Riding the wrong way".
   */
  private fun passedAt(index: Int, fix: Fix): PassedAt {
    val knotPlace = PassedAt(route.offsets[index], fix)
    val leg = index - 1
    val course = courses?.getOrNull(leg)?.takeIf { leg >= 0 && it.size >= 2 } ?: return knotPlace
    val line = Polyline(course)
    val fraction = line.nearest(GeoPoint(fix.latitude, fix.longitude)).fraction
    if ((1 - fraction) * line.length <= PASS_RADIUS_METERS) return knotPlace
    return PassedAt(route.offsets[leg] + fraction * route.legLength(leg), fix)
  }

  /**
   * The turn-backs on the course of the leg at [leg], none where a guided way leads along it, as
   * that tells its own turns, see "Guidance to a route point off the network".
   */
  private fun guidelessTurnBacks(leg: Int): List<LegTurnBack> =
    if (legTurns.getOrNull(leg) != null) listOf() else setup.turnBacks.getOrElse(leg) { listOf() }

  /**
   * The next turn-back on the current leg, once, when the rider on the route comes within
   * [TurnNotice.NOTICE_METERS] of it along the course, see `knot-navigation` "Turn-back notice on
   * the route". Followed along the course fix by fix, so a jump of the position back does not tell
   * it again.
   */
  private fun turnBackAhead(): Step {
    if (offRoute || arrived || onTheWayToStart || nextIndex == 0) return Step(this)
    val along = coursePlaces?.firstOrNull() ?: return Step(this)
    val told = state.turnBacksTold
    val ahead =
      guidelessTurnBacks(nextIndex - 1).withIndex().drop(told).firstOrNull { it.value.at > along }
        ?: return Step(this)
    val meters = ahead.value.at - along
    if (meters > TurnNotice.NOTICE_METERS) {
      // The ones passed without a notice stay untold.
      return if (ahead.index == told) Step(this)
      else Step(with { it.copy(turnBacksTold = ahead.index) })
    }
    return Step(
      with { it.copy(turnBacksTold = ahead.index + 1) },
      listOf(turnBackNotice(meters, ahead.value.afterBridge)),
    )
  }

  /**
   * "In 100 m, turn back", "After the bridge, turn back" with [afterBridge], or within
   * [TurnNotice.NOW_METERS] "Turn back now", see `knot-navigation` "Turn-back notice on the route".
   */
  private fun turnBackNotice(meters: Double, afterBridge: Boolean): Notice {
    fun sentence(texts: Texts, distance: String) =
      when {
        meters <= TurnNotice.NOW_METERS -> texts.turnNow(TurnDirection.BACK)
        afterBridge -> texts.turnBackAfterBridge
        else -> texts.turnAhead(TurnDirection.BACK, distance)
      }
    val rounded = TurnNotice.rounded(meters)
    return notice(
      NoticeKind.TURN,
      sentence(texts, MapFeatures.formatDistance(rounded, language)),
      sentence(speech, speech.spokenDistanceAhead(rounded)),
    )
  }

  /**
   * On the way to the start, nothing but reaching it joins the route, see `knot-navigation` "Start
   * navigation": the rider stays on the way there, without notices. `null` elsewhere, and within
   * [REMINDER_METERS] of the start, where the first leg's course counts as the way there.
   */
  private fun towardsStart(fix: Fix): Step? =
    if (onTheWayToStart && distanceTo(fix, headedFor(0)) > REMINDER_METERS) Step(this) else null

  /** Whether the rider is still on the way to the start of the route, not yet having reached it. */
  private val onTheWayToStart: Boolean
    get() = nextIndex == 0 && !joinedRoute

  /**
   * Between knots: off route and back by the distance to the course or through a knot not on the
   * route, see `knot-navigation` "Off route", and never off a straight line.
   */
  private fun followCourse(fix: Fix): Step {
    val offRouteKnot = enteredOffRouteKnot(fix)
    val distanceToCourse = distanceToCourse(fix)
    return when {
      offRouteKnot == null && onStraightLine(fix) ->
        // A straight line cannot be followed, see `knot-navigation` "A straight line".
        Step(
          with { it.backOnRoute() },
          if (offRoute && !onTheWayToStart) listOf(backOnRouteNotice(nextIndex)) else listOf(),
        )
      offRouteKnot != null ->
        Step(
          with { it.copy(offRoute = true, offRouteKnot = offRouteKnot, directionWatch = null) },
          if (offRoute) listOf() else listOf(offRouteNotice(nextIndex, fix)),
        )
      // Off route by distance is confirmed with a fix of CONFIRM_ACCURACY_METERS or better.
      distanceToCourse != null &&
        distanceToCourse > OFF_COURSE_METERS &&
        !offRoute &&
        fix.accuracyMeters > CONFIRM_ACCURACY_METERS -> Step(this, confirming = true)
      distanceToCourse != null && distanceToCourse > OFF_COURSE_METERS ->
        Step(
          with { it.copy(offRoute = true, directionWatch = null) },
          if (offRoute) listOf() else listOf(offRouteNotice(nextIndex, fix)),
        )
      distanceToCourse != null &&
        distanceToCourse <= ON_COURSE_METERS &&
        offRoute &&
        // On the next leg's course only, skipping to it ends being off route, see `knot-navigation`
        // "Skipping ahead on the next leg".
        !(onNextLegOnly(fix) && nextIndex != state.keptIndex) &&
        (state.offRouteKnot == null ||
          distanceToNearestNode(fix, state.offRouteKnot) > OFF_COURSE_METERS) ->
        // On the first leg's course close to the start, the reminder of the start follows.
        Step(
          with { it.backOnRoute() },
          if (onTheWayToStart) listOf() else listOf(backOnRouteNotice(nextIndex)),
        )
      else -> Step(this)
    }
  }

  /** The reminder before the next knot, once, see `knot-navigation` "Reminder before a knot". */
  private fun remind(fix: Fix): Step =
    if (
      !arrived &&
        remindedIndex != nextIndex &&
        distanceTo(fix, headedFor(nextIndex)) <= REMINDER_METERS
    )
      Step(with { it.copy(remindedIndex = nextIndex) }, listOf(reminderNotice()))
    else Step(this)

  /**
   * On route between knots: the place on the route with [fix], the direction watched, the pace and
   * the ferries renewed, and the line outside the app; [before] is the navigation before the fix,
   * as after being off route the pace starts anew and the line is renewed.
   */
  private fun followPlace(fix: Fix, before: Navigation): Step {
    val place = route.placeOf(fix, nextIndex)
    val straight = onStraightLine(fix)
    val watched = if (straight) Step(this) else watchingDirection(place, fix)
    val pace = before.paceAt(place, fix)
    val placed =
      watched.navigation.with {
        it.copy(
          place = place,
          pace = pace,
          ferryWatch =
            it.ferryWatch?.renewed(place, fix.timeMillis, it.nextIndex, pace.metersPerSecond),
        )
      }
    // Also back on route: the route's progress line again, see "Direction outside the app".
    // Before the first knot, the place stands still while the distance to it changes.
    val lined =
      if (straight && knots[nextIndex].isRoutePoint) {
        // The distance and direction to the point, as its line cannot be followed.
        val way = wayTo(fix, headedFor(nextIndex), language)
        placed.with {
          it.copy(progressLine = texts.wayTo(way.distance, way.direction, spotAt(nextIndex)))
        }
      } else if (
        before.offRoute || nextIndex == 0 || abs(place - before.linePlace) >= LINE_METERS
      ) {
        placed.with { it.copy(progressLine = placed.routeLine(fix), linePlace = place) }
      } else placed
    return Step(lined, watched.notices)
  }

  /**
   * This navigation with the rider at [place] and [fix], and what to tell them, see
   * `knot-navigation` "Riding the wrong way". [Navigation.place] is still the place before [fix].
   */
  private fun watchingDirection(place: Double, fix: Fix): Step {
    val course = courses?.getOrNull(nextIndex - 1)?.takeIf { it.size >= 2 } ?: return Step(this)
    val offCourse =
      Polyline(course).distanceTo(GeoPoint(fix.latitude, fix.longitude)) > ON_COURSE_METERS
    val watch =
      directionWatch
        ?: return if (offCourse) {
          // Not on the leg's course yet, e.g. still on the rest of the previous one after passing
          // a merged knot at its other node: the watch starts at the knot, not at a place the fix
          // only projects to.
          watchingBack(fix, DirectionWatch(route.offsets[nextIndex - 1], fix))
        } else Step(with { it.copy(directionWatch = DirectionWatch(place, fix)) })
    // Where a course doubles back past itself, the nearest place can jump: no riding, start anew.
    val moved = lastPreciseFix?.let { distanceBetween(it, fix) } ?: 0.0
    if (abs(place - this.place) > moved * PLACE_JUMP_RATIO + PLACE_JUMP_METERS) {
      return Step(
        with {
          it.copy(
            directionWatch =
              watch.copy(furthestPlace = place, furthestFix = fix, lowestPlace = place)
          )
        }
      )
    }
    if (offCourse) return watchingBack(fix, watch)
    if (watch.wrongWay) {
      if (place >= watch.lowestPlace + TURNED_AROUND_METERS) {
        return Step(
          with { it.copy(directionWatch = DirectionWatch(place, fix)) },
          listOf(backOnRouteNotice(nextIndex)),
        )
      }
      return Step(
        with { it.copy(directionWatch = watch.copy(lowestPlace = min(watch.lowestPlace, place))) }
      )
    }
    if (place > watch.furthestPlace)
      return Step(with { it.copy(directionWatch = DirectionWatch(place, fix)) })
    val wrongWay =
      place <= watch.furthestPlace - WRONG_WAY_METERS &&
        distanceBetween(watch.furthestFix, fix) >= WRONG_WAY_MOVED_METERS
    if (!wrongWay) return Step(this)
    return Step(
      with { it.copy(directionWatch = watch.copy(wrongWay = true, lowestPlace = place)) },
      listOf(wrongWayNotice()),
    )
  }

  /**
   * Off the current leg's course: riding back along the previous leg's course past the knot just
   * passed is watched like the current leg, see `knot-navigation` "Riding the wrong way". The place
   * there counts along the route as on the current leg, so the knot's place is the furthest.
   */
  private fun watchingBack(fix: Fix, current: DirectionWatch): Step {
    val leg = nextIndex - 2
    val previous = courses?.getOrNull(leg)?.takeIf { leg >= 0 && it.size >= 2 }
    val position = GeoPoint(fix.latitude, fix.longitude)
    val line = previous?.let(::Polyline)
    if (line == null || line.distanceTo(position) > ON_COURSE_METERS) {
      return Step(with { it.copy(directionWatch = current.copy(backPlace = null)) })
    }
    val place = route.offsets[leg] + line.nearest(position).fraction * route.legLength(leg)
    // Coming onto it, the rider was last where they passed the knot, as far as they got: at its
    // place, or short of it at another node of a merged knot.
    val knot = knots[nextIndex - 1]
    val knotPlace = route.offsets[leg + 1]
    val watch =
      if (current.backPlace == null && !current.wrongWay && current.furthestPlace <= knotPlace) {
        state.passedAt?.let { DirectionWatch(it.place, it.fix) }
          ?: DirectionWatch(knotPlace, Fix(knot.latitude, knot.longitude, 0.0, fix.timeMillis))
      } else current
    // As on the current leg: a place that jumps, where the course doubles back, starts anew.
    val last = watch.backPlace
    val moved = lastPreciseFix?.let { distanceBetween(it, fix) } ?: 0.0
    if (last != null && abs(place - last) > moved * PLACE_JUMP_RATIO + PLACE_JUMP_METERS) {
      return Step(
        with {
          it.copy(
            directionWatch =
              watch.copy(
                furthestPlace = place,
                furthestFix = fix,
                lowestPlace = place,
                backPlace = place,
              )
          )
        }
      )
    }
    if (watch.wrongWay) {
      if (place >= watch.lowestPlace + TURNED_AROUND_METERS) {
        return Step(
          with { it.copy(directionWatch = DirectionWatch(place, fix, backPlace = place)) },
          listOf(backOnRouteNotice(nextIndex)),
        )
      }
      return Step(
        with {
          it.copy(
            directionWatch =
              watch.copy(lowestPlace = min(watch.lowestPlace, place), backPlace = place)
          )
        }
      )
    }
    if (place > watch.furthestPlace) {
      return Step(with { it.copy(directionWatch = DirectionWatch(place, fix, backPlace = place)) })
    }
    val wrongWay =
      place <= watch.furthestPlace - WRONG_WAY_METERS &&
        distanceBetween(watch.furthestFix, fix) >= WRONG_WAY_MOVED_METERS
    if (!wrongWay) return Step(with { it.copy(directionWatch = watch.copy(backPlace = place)) })
    return Step(
      with {
        it.copy(
          directionWatch = watch.copy(wrongWay = true, lowestPlace = place, backPlace = place)
        )
      },
      listOf(wrongWayNotice()),
    )
  }

  private fun distanceBetween(from: Fix, to: Fix): Double =
    distanceMeters(from.latitude, from.longitude, to.latitude, to.longitude)

  private fun wrongWayNotice(): Notice =
    notice(
      NoticeKind.WRONG_WAY,
      texts.wrongWay(spotAt(nextIndex)),
      speech.wrongWay(spotAt(nextIndex).spoken()),
    )

  /** The pace with the rider at [place] at [fix]; time off route does not count. */
  private fun paceAt(place: Double, fix: Fix): Pace =
    if (offRoute) pace.restartedAt(place, fix.timeMillis)
    else pace.at(place, fix.timeMillis, route.assumedMetersPerSecond)

  private fun updateCoarse(fix: Fix, visible: Boolean): NavigationUpdate {
    // Coarse fixes never count a knot as passed or the rider as off route; one far from the
    // course is confirmed with a fine fix.
    val distanceToCourse = distanceToCourse(fix)
    val navigation = with {
      it.copy(
        lastFix = fix,
        confirming = distanceToCourse != null && distanceToCourse > OFF_COURSE_METERS,
      )
    }
    return NavigationUpdate(navigation, listOf(), navigation.precision(visible))
  }

  /**
   * The current leg's course and its signpost courses, see [RideState.coursePlaces]; empty off
   * route, without courses and before the first knot.
   */
  private fun legLines(): List<Polyline> {
    if (offRoute || arrived || nextIndex == 0) return listOf()
    val leg = nextIndex - 1
    val course = courses?.getOrNull(leg)?.takeIf { it.size >= 2 } ?: return listOf()
    return (listOf(course) + signpostCourses.getOrElse(leg) { listOf() }.filter { it.size >= 2 })
      .map(::Polyline)
  }

  /**
   * This navigation with the places along the current leg's courses followed to [fix]: each near
   * the place before, so it does not jump where a course passes near itself, as over a bridge and
   * down to below it; where the rider is only near another part of the course, as after a short
   * cut, there; off them, the nearest place near the one before. Starts at the place nearest to
   * [fix], or at the start after passing a knot.
   */
  private fun followingCourses(fix: Fix): Navigation {
    val lines = legLines()
    if (lines.isEmpty())
      return if (coursePlaces == null) this else with { it.copy(coursePlaces = null) }
    val position = GeoPoint(fix.latitude, fix.longitude)
    // Right after passing a knot, the rider is at the start of the leg's courses.
    val before =
      coursePlaces
        ?.let { places -> if (places.isEmpty()) lines.map { 0.0 } else places }
        ?.takeIf { it.size == lines.size }
    val moved = lastPreciseFix?.let { distanceBetween(it, fix) } ?: 0.0
    val reach = moved * PLACE_JUMP_RATIO + PLACE_JUMP_METERS
    val places = lines.mapIndexed { index, line ->
      val nearest = line.nearest(position)
      val last = before?.get(index) ?: return@mapIndexed nearest.meters
      val near = line.nearest(position, last - reach, last + reach)
      when {
        near.distance <= ON_COURSE_METERS -> near.meters
        nearest.distance <= ON_COURSE_METERS -> nearest.meters
        else -> near.meters
      }
    }
    return with { it.copy(coursePlaces = places) }.followingRidden(position, reach)
  }

  /**
   * This navigation with the furthest place reached on the current leg's drawn course moved on to
   * [position], searched near the place before within [reach] as for [followingCourses], see
   * `knot-navigation` "Ridden part of the route muted". It never moves back.
   */
  private fun followingRidden(position: GeoPoint, reach: Double): Navigation {
    val line = drawnLine(nextIndex - 1) ?: return this
    val before = state.riddenMeters
    val nearest = line.nearest(position)
    val reached =
      if (before == null) nearest.meters.takeIf { nearest.distance <= ON_COURSE_METERS }
      else {
        val near = line.nearest(position, before - reach, before + reach)
        when {
          near.distance <= ON_COURSE_METERS -> near.meters
          nearest.distance <= ON_COURSE_METERS -> nearest.meters
          else -> null
        }
      } ?: return this
    val furthest = maxOf(before ?: 0.0, reached)
    return if (furthest == before) this else with { it.copy(riddenMeters = furthest) }
  }

  private val coursePlaces: List<Double>?
    get() = state.coursePlaces

  /**
   * Whether the rider at [fix] reached the next knot along the course, see `knot-navigation`
   * "Passing a knot": near one of its nodes where a course of the leg ends, and come along that
   * course to within [PASS_RADIUS_METERS] of its end. `null` where this does not decide: off route,
   * without courses, away from the knot, and near a node where no course of the leg ends.
   */
  private fun reachedAlongCourse(fix: Fix): Boolean? {
    val places = coursePlaces ?: return null
    val lines = legLines().takeIf { it.size == places.size } ?: return null
    val knot = knots[nextIndex]
    if (knot.id == passedKnot?.id) return null
    val near = nodesNear(fix, knot)
    if (near.isEmpty()) return null
    val ending =
      lines.indices.filter { index ->
        val end = lines[index].points.last()
        near.any { distanceMeters(it, end) <= PASS_RADIUS_METERS }
      }
    if (ending.isEmpty()) return null
    return ending.any { places[it] >= lines[it].length - PASS_RADIUS_METERS }
  }

  /**
   * The position of the last route knot passed with [fix], or `null`: the first one from the next
   * one that [fix] entered, and the knots right after it that [fix] is within the circle of, as at
   * a double knot. The end of a round trip only counts once the knots before it are passed, so
   * returning to the start is not taken for arriving. Neither is a later visit of [passedKnot], so
   * riding around at a knot does not skip ahead to it.
   */
  private fun passedRouteIndex(fix: Fix): Passing? {
    // Near the next knot on route with courses, only coming along the course passes it, and no
    // later knot is skipped to meanwhile.
    reachedAlongCourse(fix)?.let { reached ->
      return if (reached) Passing(nextIndex, lastWithin(knots, nextIndex, knots.lastIndex, fix))
      else null
    }
    val roundTrip = knots.size > 2 && knots.first().id == knots.last().id
    val entered =
      // On the way to the start, only the start counts, see `knot-navigation` "Skipping ahead".
      (nextIndex..(if (onTheWayToStart) 0 else knots.lastIndex)).firstOrNull { index ->
        !(roundTrip && index == knots.lastIndex && index != nextIndex) &&
          knots[index].id != passedKnot?.id &&
          entered(fix, knots[index])
      } ?: return null
    return Passing(entered, lastWithin(knots, entered, knots.lastIndex, fix))
  }

  /**
   * The route's knots passed with one fix: from the one entered [first], skipping those before it,
   * to the [last] the fix is within the circle of, as at a double knot.
   */
  private data class Passing(val first: Int, val last: Int)

  /**
   * The course of the leg after the next knot while the rider can skip to it: not on the way to the
   * start, not on the last leg, and not a straight line to a route point, see `knot-navigation`
   * "Skipping ahead on the next leg".
   */
  private fun nextLegCourse(): Polyline? {
    if (onTheWayToStart || nextIndex >= knots.lastIndex) return null
    if (knots[nextIndex].routePoint?.straight == true) return null
    if (knots[nextIndex + 1].routePoint?.straight == true) return null
    return courses?.getOrNull(nextIndex)?.takeIf { it.size >= 2 }?.let(::Polyline)
  }

  /**
   * Whether [fix] is within [ON_COURSE_METERS] of the current leg's course or one of its signpost
   * courses; without courses, `true`.
   */
  private fun onCurrentCourse(fix: Fix): Boolean {
    val courses = courses ?: return true
    val leg = nextIndex - 1
    if (leg !in courses.indices) return true
    val position = GeoPoint(fix.latitude, fix.longitude)
    return (listOf(courses[leg]) + signpostCourses.getOrElse(leg) { listOf() }).any {
      it.size >= 2 && Polyline(it).distanceTo(position) <= ON_COURSE_METERS
    }
  }

  /**
   * Whether [fix] is on the course of the leg after the next knot only, away from the current leg's
   * course.
   */
  private fun onNextLegOnly(fix: Fix): Boolean {
    val line = nextLegCourse() ?: return false
    return line.distanceTo(GeoPoint(fix.latitude, fix.longitude)) <= ON_COURSE_METERS &&
      !onCurrentCourse(fix)
  }

  /**
   * This navigation with [fix] followed on the course of the leg after the next knot: where the
   * rider came onto it, started anew where they fall back behind it, and forgotten off it.
   */
  private fun watchingNextLeg(fix: Fix): Navigation {
    val line = nextLegCourse()
    // Back on the current leg's course, an open question ends without skipping, see
    // "Question before skipping".
    val pendingSkip = state.pendingSkip?.takeUnless { onCurrentCourse(fix) }
    if (line == null || nextIndex == state.keptIndex || !onNextLegOnly(fix)) {
      return if (state.nextLeg == null && pendingSkip == state.pendingSkip) this
      else with { it.copy(nextLeg = null, pendingSkip = pendingSkip) }
    }
    val meters = line.nearest(GeoPoint(fix.latitude, fix.longitude)).fraction * line.length
    val watch = state.nextLeg
    // Where the course passes itself, the nearest place can jump: only meters ridden count.
    val moved = lastPreciseFix?.let { distanceBetween(it, fix) } ?: 0.0
    val jumped =
      watch != null && abs(meters - watch.last) > moved * PLACE_JUMP_RATIO + PLACE_JUMP_METERS
    val newWatch =
      when {
        watch == null || jumped || meters < watch.from -> NextLegWatch(meters, meters)
        meters - watch.from >= SKIP_ON_NEXT_LEG_METERS -> watch.copy(last = meters, reached = true)
        else -> watch.copy(last = meters)
      }
    return with { it.copy(nextLeg = newWatch, pendingSkip = pendingSkip) }
  }

  /** This navigation asking whether to skip the next knot, see "Question before skipping". */
  private fun askingToSkip(fix: Fix): Step =
    Step(
      with { it.copy(pendingSkip = PendingSkip(nextIndex, fix.timeMillis)) },
      listOf(skipQuestionNotice(nextIndex)),
    )

  private fun skipQuestionNotice(index: Int): Notice {
    val ref = knots[index].takeUnless { it.isRoutePoint }?.ref
    val next = knots.getOrNull(index + 1)?.takeUnless { it.isRoutePoint }?.ref
    return notice(
      NoticeKind.SKIP_QUESTION,
      "${texts.skipQuestion(ref)} ${texts.goingOn(next)}",
      "${speech.skipQuestion(ref?.let(::spoken))} ${speech.goingOn(next?.let(::spoken))}",
    )
  }

  /**
   * The open question whether to skip the next knot, in the app's language, see `knot-navigation`
   * "Question before skipping"; `null` if there is none.
   */
  val skipQuestion: SkipQuestion?
    get() =
      state.pendingSkip?.let { pending ->
        val ref = knots[pending.index].takeUnless { it.isRoutePoint }?.ref
        SkipQuestion(
          texts.skipQuestion(ref),
          texts.skipChoice,
          texts.keepChoice(ref),
          pending.askedAtMillis,
          SKIP_QUESTION_MILLIS,
        )
      }

  /**
   * The rider's answer to [skipQuestion]: [skip] passes the knot now, with the usual notice, else
   * it is kept and not asked about again until passed. Without an open question, nothing changes.
   */
  fun answerSkip(skip: Boolean, visible: Boolean = false): NavigationUpdate {
    val pending = state.pendingSkip
    if (pending == null || pending.index != nextIndex || arrived) {
      return NavigationUpdate(this, listOf(), precision(visible))
    }
    if (!skip) {
      val kept = with { it.copy(pendingSkip = null, keptIndex = nextIndex, nextLeg = null) }
      return NavigationUpdate(kept, listOf(), kept.precision(visible))
    }
    val step = passKnot(nextIndex, lastFix, skipped = nextIndex..nextIndex, onNextLeg = true)
    return NavigationUpdate(step.navigation, step.notices, step.navigation.precision(visible))
  }

  private fun enteredOffRouteKnot(fix: Fix): Knot? =
    locator.nearestAtAnyNode(fix.latitude, fix.longitude, PASS_RADIUS_METERS)?.takeIf {
      it.id !in routeKnotIds && entered(fix, it)
    }

  /**
   * Whether the rider entered the circle around [knot], around any of the nodes it is tagged on,
   * with [fix]: checked on the line from the previous precise fix, as fixes can be farther apart
   * than the circle is wide. Being inside a circle already does not count.
   */
  private fun entered(fix: Fix, knot: Knot): Boolean {
    val previous = lastPreciseFix
    if (previous != null && distanceToNearestNode(previous, knot) <= PASS_RADIUS_METERS)
      return false
    return nodesNear(fix, knot).isNotEmpty()
  }

  /**
   * The nodes of [knot] within [PASS_RADIUS_METERS] of [fix], checked on the line from the previous
   * precise fix as in [entered].
   */
  private fun nodesNear(fix: Fix, knot: Knot): List<GeoPoint> {
    val line = lastPreciseFix?.takeIf { fix.timeMillis - it.timeMillis <= LINE_MAX_MILLIS }
    return knot.reachPositions.filter { position ->
      if (line == null)
        distanceMeters(position.latitude, position.longitude, fix.latitude, fix.longitude) <=
          PASS_RADIUS_METERS
      else
        distanceToLine(
          position.latitude,
          position.longitude,
          GeoPoint(line.latitude, line.longitude),
          GeoPoint(fix.latitude, fix.longitude),
        ) <= PASS_RADIUS_METERS
    }
  }

  /**
   * The distance from [fix] to the course of the current leg and its neighbors, or `null` without
   * courses.
   */
  private fun distanceToCourse(fix: Fix): Double? {
    val courses = courses ?: return null
    val current = nextIndex - 1
    return (current - 1..current + 1)
      .filter { it in courses.indices }
      .flatMap { listOf(courses[it]) + signpostCourses.getOrElse(it) { listOf() } }
      .minOfOrNull { Polyline(it).distanceTo(GeoPoint(fix.latitude, fix.longitude)) }
  }

  /**
   * Whether the rider is on the way to or from a route point joined by a straight line only, near
   * enough to it that being away from the line is no detour, see `knot-navigation` "A straight
   * line".
   */
  private fun onStraightLine(fix: Fix): Boolean {
    if (nextIndex == 0) return false
    val toward = knots[nextIndex].routePoint?.takeIf { it.straight }
    val from = knots[nextIndex - 1].routePoint?.takeIf { it.straight }
    val point = if (toward != null) knots[nextIndex] else knots[nextIndex - 1]
    val routePoint = toward ?: from ?: return false
    val line = lengthOf(routePoint.way)
    val position = GeoPoint(point.latitude, point.longitude)
    return distanceTo(fix, position) <= line + OFF_COURSE_METERS
  }

  /** Whether the knot at [index] is so close to the one before it that the notice named it. */
  private fun closeToPrevious(index: Int): Boolean =
    index > 0 &&
      distanceMeters(
        knots[index - 1].latitude,
        knots[index - 1].longitude,
        knots[index].latitude,
        knots[index].longitude,
      ) < REMINDER_METERS

  private fun nextNotice(index: Int): Notice {
    val next = spotAt(index)
    val after = knots.getOrNull(index + 1)?.let { spotAt(index + 1) }
    val towards = towardsOnLeg(index - 1)
    if (towards != null) {
      // Along the course to the route point at [index], see "Guidance to a route point off the
      // network".
      return notice(
        NoticeKind.NEXT,
        texts.towardsThen(towards.ref, texts.name(next)),
        speech.towardsThen(spoken(towards.ref), speech.name(next.spoken())),
      )
    }
    val towardsAfter = towardsOnLeg(index)
    if (towardsAfter != null && after != null) {
      return notice(
        NoticeKind.NEXT,
        texts.next(next.ref, texts.towardsKnot(towardsAfter.ref)),
        speech.next(next.spoken().ref, speech.towardsKnot(spoken(towardsAfter.ref))),
      )
    }
    return notice(
      NoticeKind.NEXT,
      texts.next(next, after),
      speech.next(next.spoken(), after?.spoken()),
    )
  }

  private fun reminderNotice(): Notice {
    val next = spotAt(nextIndex)
    val after = knots.getOrNull(nextIndex + 1)?.let { spotAt(nextIndex + 1) }
    val towardsAfter = towardsOnLeg(nextIndex)
    if (towardsAfter != null && after != null && next.role == null) {
      return notice(
        NoticeKind.REMINDER,
        texts.ahead(next.ref, texts.towardsKnot(towardsAfter.ref)),
        speech.ahead(next.spoken().ref, speech.towardsKnot(spoken(towardsAfter.ref))),
      )
    }
    return notice(
      NoticeKind.REMINDER,
      texts.ahead(next, after),
      speech.ahead(next.spoken(), after?.spoken()),
    )
  }

  /** E.g. `Off route, next 45, 1.7 km to the north-east`, see `knot-navigation` "Off route". */
  private fun offRouteNotice(index: Int, fix: Fix): Notice {
    val way = wayTo(fix, headedFor(index), language).text
    val spokenWay = spokenWay(fix, headedFor(index))
    // On the way to the start, "To the start", see `knot-navigation` "Start navigation".
    if (index == 0 && onTheWayToStart)
      return notice(
        NoticeKind.OFF_ROUTE,
        texts.toStart(spotAt(0), way),
        speech.toStart(spotAt(0).spoken(), spokenWay),
      )
    return notice(
      NoticeKind.OFF_ROUTE,
      texts.offRoute(spotAt(index), way),
      speech.offRoute(spotAt(index).spoken(), spokenWay),
    )
  }

  /** E.g. `528 meters to the south-west`: the voice would read `m` as a letter. */
  private fun spokenWay(fix: Fix, point: GeoPoint): String =
    speech.way(
      speech.spokenDistance(distanceTo(fix, point).roundToInt()),
      compass(bearing(fix.point, point), speechLanguage),
    )

  private fun routeLine(fix: Fix): String =
    route.line(
      place,
      nextIndex,
      pace.metersPerSecond,
      fix.timeMillis,
      localTime,
      language,
      straightToFirst(fix),
    )

  /**
   * The straight distance to the first knot while it is the next one, as there is no route before
   * it, see `knot-navigation` "Number to follow"; else `null`.
   */
  private fun straightToFirst(fix: Fix): Double? =
    if (nextIndex == 0) route.straightTo(fix, 0) else null

  /**
   * While off route: the guidance notice when the rider got [GUIDANCE_METERS] closer or the
   * direction turned by more than [GUIDANCE_DEGREES] since the last notice, and the line outside
   * the app renewed per [LINE_METERS]; [startedNow] when the off-route notice was just given.
   */
  private fun guide(fix: Fix, startedNow: Boolean): Step {
    val target = headedFor(nextIndex)
    val meters = distanceTo(fix, target)
    val bearing = bearing(fix.point, target)
    val way = wayTo(fix, target, language)
    val last = guided
    val notice =
      if (startedNow || last == null) null
      else if (
        meters <= last.noticeMeters - GUIDANCE_METERS ||
          angleBetween(bearing, last.noticeBearing) > GUIDANCE_DEGREES
      )
        notice(
          NoticeKind.GUIDANCE,
          texts.guidance(spotAt(nextIndex), way.text),
          speech.guidance(spotAt(nextIndex).spoken(), spokenWay(fix, target)),
        )
      else null
    val told = startedNow || last == null || notice != null
    val renewLine = last == null || abs(meters - last.lineMeters) >= LINE_METERS
    val guided =
      Guided(
        noticeMeters = if (told) meters else last.noticeMeters,
        noticeBearing = if (told) bearing else last.noticeBearing,
        lineMeters = if (renewLine) meters else last.lineMeters,
      )
    val line =
      if (renewLine) texts.wayTo(way.distance, way.direction, spotAt(nextIndex)) else progressLine
    return Step(with { it.copy(guided = guided, progressLine = line) }, listOfNotNull(notice))
  }

  private fun backOnRouteNotice(index: Int): Notice =
    notice(
      NoticeKind.BACK_ON_ROUTE,
      texts.backOnRoute(spotAt(index)),
      speech.backOnRoute(spotAt(index).spoken()),
    )

  /**
   * The knot the course of leg [leg] leads to while its way to a route point follows it, `null` if
   * the leg has no such way or follows the course for less than [TOWARDS_MIN_METERS].
   */
  private fun towardsOnLeg(leg: Int): Knot? {
    val turns = legTurns.getOrNull(leg) ?: return null
    val turnOff = turns.turnOff ?: return null
    val alongCourse = turnOff.meters - (turns.join?.meters ?: 0.0)
    return turnOff.towards.takeIf { alongCourse >= TOWARDS_MIN_METERS }
  }

  /**
   * The current leg's way to or from a route point off the network, with how far along its course
   * the rider is, or `null` off route, at the end, or on a leg without one, see `knot-navigation`
   * "Guidance to a route point off the network".
   */
  internal fun networkLeg(): NetworkLeg? {
    if (offRoute || arrived || nextIndex == 0) return null
    val leg = nextIndex - 1
    val turns = legTurns.getOrNull(leg) ?: return null
    val length = route.legLength(leg)
    val share = if (length > 0) ((place - route.offsets[leg]) / length).coerceIn(0.0, 1.0) else 0.0
    return NetworkLeg(leg, share * turns.courseMeters, turns, pointOf(knots[nextIndex]))
  }

  /**
   * Where the guided way leads while the rider is on the way of a route point off the network: the
   * place where it joins the course, or after the turn-off the route point; else `null`.
   */
  internal fun offNetworkTarget(): GeoPoint? = networkLeg()?.target

  private fun arrivedNotice(): Notice = notice(NoticeKind.ARRIVED, texts.arrived, speech.arrived)

  private fun notice(kind: NoticeKind, text: String, speech: String) = Notice(kind, text, speech)

  companion object {

    /**
     * Off route within this distance of a course, the rider is on a path of the knot network, see
     * `knot-navigation` "Direction to the route".
     */
    const val ON_NETWORK_METERS = 30.0

    /**
     * Keys of the tricky spots on a guided way start here, apart from the route's own, so a change
     * between them is a change of focus.
     */
    private const val GUIDED_TRICKY_KEYS = 100_000

    /** The turns at a knot that make it a tricky spot, see "Tricky spots on the route". */
    private val TURNING =
      setOf(
        TurnDirection.LEFT,
        TurnDirection.RIGHT,
        TurnDirection.SHARP_LEFT,
        TurnDirection.SHARP_RIGHT,
        TurnDirection.BACK,
      )

    /** How far before and after a knot its turn is measured, see "Turn at the next knot". */
    const val TURN_METERS = 40.0

    /** Shorter than this before or after a knot, its turn cannot be told. */
    const val TURN_MIN_METERS = 2.0

    /**
     * Along a course for less than this, a way to a route point is not said to go towards a knot,
     * see `knot-navigation` "Guidance to a route point off the network".
     */
    const val TOWARDS_MIN_METERS = 30.0

    /** On route, a guided way farther than this from the course is drawn, see [guidedLines]. */
    const val DIFFERS_METERS = 20.0

    /** How finely [guidedLines] compares the guided way with the course. */
    private const val DENSE_METERS = 10.0

    /** A knot counts as passed within this distance, see `knot-navigation` "Passing a knot". */
    const val PASS_RADIUS_METERS = 30.0

    /** The reminder before the next knot, see `knot-navigation` "Reminder before a knot". */
    const val REMINDER_METERS = 200.0

    /** Off route farther from the course, see `knot-navigation` "Off route". */
    const val OFF_COURSE_METERS = 100.0

    /**
     * Off route, back on route only this close to the course, so a path beside it is not the route,
     * see `knot-navigation` "Off route".
     */
    const val ON_COURSE_METERS = 30.0

    /** Fixes less accurate than this are coarse: they only choose the precision. */
    const val PRECISE_ACCURACY_METERS = 50.0

    /**
     * Off route by the distance to the course needs a fix this accurate, see `knot-navigation` "Off
     * route confirmed by a precise position".
     */
    const val CONFIRM_ACCURACY_METERS = 20.0

    /** Within this distance of the next knot, the apps sample with [Precision.FINE]. */
    const val FINE_DISTANCE_METERS = 400.0

    /** Back along the leg from the furthest place, see `knot-navigation` "Riding the wrong way". */
    private const val WRONG_WAY_METERS = 150.0

    /**
     * How far along the leg after the next knot the rider skips to it, see `knot-navigation`
     * "Skipping ahead on the next leg".
     */
    private const val SKIP_ON_NEXT_LEG_METERS = 50.0

    /**
     * How long the question whether to skip the next knot waits for an answer, see
     * `knot-navigation` "Question before skipping".
     */
    const val SKIP_QUESTION_MILLIS = 10_000L

    /** In a straight line from the furthest place, so a jump of the place alone does not count. */
    private const val WRONG_WAY_MOVED_METERS = 100.0

    /** Along the route again after riding the wrong way, so the rider has turned around. */
    private const val TURNED_AROUND_METERS = 50.0

    /**
     * A change of the place by more than this times the distance moved, plus the next, is a jump.
     */
    private const val PLACE_JUMP_RATIO = 3.0

    private const val PLACE_JUMP_METERS = 50.0

    /** Off route, a guidance notice when the rider got this much closer, see "Off route". */
    private const val GUIDANCE_METERS = 500.0

    /** Off route, a guidance notice when the direction turned by more than this. */
    private const val GUIDANCE_DEGREES = 45.0

    /** The line outside the app is renewed when the distance changed by this much. */
    private const val LINE_METERS = 100.0

    /** The assumed pace applies until the rider covered this much of the route. */
    private const val OWN_PACE_AFTER_METERS = 2000.0

    /** At the start, legs this much further than the nearest count as just as near. */
    private const val SAME_LEG_METERS = 10.0

    /**
     * The leg whose course is nearest to [fix] within [maxMeters], or `null`: the earliest of the
     * legs about as near, as on a stretch used both ways a rounding difference must not put the
     * rider on the way back, see `knot-navigation` "Leg ahead on the map".
     */
    private fun legOnCourse(fix: Fix, courses: List<List<GeoPoint>>, maxMeters: Double): Int? {
      val distances =
        courses
          .withIndex()
          .map { (index, course) ->
            index to Polyline(course).distanceTo(GeoPoint(fix.latitude, fix.longitude))
          }
          .filter { (_, distance) -> distance <= maxMeters }
      val nearest = distances.minOfOrNull { (_, distance) -> distance } ?: return null
      return distances.first { (_, distance) -> distance <= nearest + SAME_LEG_METERS }.first
    }

    /** The rider's pace is measured over this much of the route, see "Ferry arrival estimate". */
    private const val PACE_WINDOW_METERS = 5000.0

    /** The pace is measured in stretches at least this long, so GPS noise does not count. */
    private const val PACE_STRETCH_METERS = 100.0

    /** The assumed pace is this many times the pace below which the rider stands still. */
    private const val STANDING_STILL_RATIO = 3.0

    /** Above this many meters per second, 72 km/h, the place on the route jumped. */
    private const val MAX_PLAUSIBLE_PACE = 20.0

    /** Passing is checked on the line between fixes at most this far apart in time. */
    private const val LINE_MAX_MILLIS = 30_000L

    /**
     * What stays the same for a ride through [knots], with the courses of [geometry] or straight
     * lines without; the one place for it, so a start and courses taken later agree, see
     * [withCourses].
     */
    private fun setupOf(
      knots: List<Knot>,
      graph: NetworkGraph,
      geometry: NetworkGeometry?,
      stops: Set<Int>,
      localTime: ((Long) -> LocalMoment)?,
    ): RideSetup {
      val courses = geometry?.let { network ->
        knots.zipWithNext { from, to -> network.courseOf(from, to) ?: return@let null }
      }
      val drawnCourses =
        geometry?.courses(knots)
          ?: knots.zipWithNext { from, to -> listOf(pointOf(from), pointOf(to)) }
      val headedFor = knots.mapIndexed { index, knot ->
        when {
          geometry == null -> pointOf(knot)
          index == 0 -> drawnCourses.firstOrNull()?.firstOrNull() ?: pointOf(knot)
          else ->
            drawnCourses.getOrNull(index - 1)?.let { geometry.firstReachedOn(it, knot) }
              ?: pointOf(knot)
        }
      }
      val route = RouteProgress.of(knots, graph, courses, stops, headedFor)
      return RideSetup(
        knots = knots,
        courses = courses,
        signpostCourses =
          geometry?.let { network ->
            knots.zipWithNext { from, to -> network.signpostCoursesOf(from, to) }
          } ?: listOf(),
        drawnCourses = drawnCourses,
        locator = KnotLocator(graph.knots.values),
        routeKnotIds = knots.map { it.id }.toSet(),
        route = route,
        localTime = localTime,
        legTurns = courses?.let { legTurnsOf(knots, graph, it) } ?: knots.drop(1).map { null },
        tricky =
          joinedTricky(
            routeTricky(
              courses,
              drawnCourses,
              route.offsets,
              knots.indices.filter { turnAt(knots, courses, drawnCourses, it) in TURNING },
            )
          ),
        turnBacks =
          geometry?.let { network -> courses?.map { legTurnBacks(it, network) } }
            ?: knots.drop(1).map { listOf() },
      )
    }

    /**
     * Starts navigating the route through [knots] where [fix] is, see `knot-navigation` "Start
     * navigation".
     *
     * @param graph the network, to tell knots that are not on the route
     * @param geometry the network's courses, or `null` if they are not installed: straight lines do
     *   not count as a course
     * @param stops the positions of the stops in [knots], see `knot-navigation` "Distances and
     *   times ahead"
     * @param localTime the ferries' local time of an instant in epoch milliseconds, for the ferry
     *   warnings and the arrivals; without it, there are none
     * @return the navigation with what to tell the rider, or `null` if [knots] is not a route
     */
    fun start(
      knots: List<Knot>,
      graph: NetworkGraph,
      geometry: NetworkGeometry?,
      fix: Fix,
      visible: Boolean = false,
      stops: Set<Int> = setOf(),
      localTime: ((Long) -> LocalMoment)? = null,
      language: Language = Language.EN,
      speechLanguage: Language = language,
    ): NavigationUpdate? {
      if (knots.size < 2) return null
      val setup = setupOf(knots, graph, geometry, stops, localTime)
      val route = setup.route
      // Only at the start: elsewhere navigation leads there, see `knot-navigation` "Start
      // navigation"; the app asks first where starting on the route nearby makes sense.
      // A position that may be off counts as at the start as far as it may be off, see "Start with
      // an imprecise position".
      val startIndex =
        if (distanceToNearestNode(fix, knots.first()) <= PASS_RADIUS_METERS + fix.accuracyMeters)
          lastWithin(knots, 0, knots.lastIndex - 1, fix)
        else -1
      val (nextIndex, offRoute) = if (startIndex >= 0) startIndex + 1 to false else 0 to true
      val place = if (startIndex >= 0) route.offsets[startIndex] else route.placeOf(fix, nextIndex)
      val pace = Pace(place, fix.timeMillis, route.assumedMetersPerSecond)
      val ferries = localTime?.let {
        FerryWatch.start(
          route,
          graph,
          it,
          place,
          nextIndex,
          fix.timeMillis,
          pace.metersPerSecond,
          language,
          speechLanguage,
        )
      }
      val navigation =
        Navigation(
            setup,
            RideState(
              nextIndex = nextIndex,
              offRoute = offRoute,
              arrived = false,
              remindedIndex = null,
              offRouteKnot = null,
              passedKnot = null,
              confirming = false,
              lastPreciseFix = fix.takeIf { it.accuracyMeters <= PRECISE_ACCURACY_METERS },
              lastFix = fix,
              ferryWatch = ferries?.first,
              pace = pace,
              place = place,
              progressLine =
                route.line(
                  place,
                  nextIndex,
                  pace.metersPerSecond,
                  fix.timeMillis,
                  localTime,
                  language,
                  if (nextIndex == 0) route.straightTo(fix, 0) else null,
                ),
              linePlace = place,
              guided = null,
              directionWatch = null,
              joinedRoute = !offRoute,
              passedAtMillis = null,
              language = language,
              speechLanguage = speechLanguage,
            ),
          )
          .let { if (offRoute) it.guide(fix, startedNow = true).navigation else it }
      val notice =
        if (offRoute) navigation.offRouteNotice(nextIndex, fix)
        else navigation.nextNotice(nextIndex)
      // The notice on starting names the next knot, so a knot close by needs no reminder.
      val reminded =
        if (distanceTo(fix, navigation.headedFor(nextIndex)) <= REMINDER_METERS)
          navigation.with { it.copy(remindedIndex = nextIndex) }
        else navigation
      val notices = listOf(notice) + ferries?.second.orEmpty()
      return NavigationUpdate(reminded, notices, reminded.precision(visible))
    }

    /** How to speak a knot's number: `08` as `8`, so it is spoken as "eight". */
    fun spoken(ref: String): String =
      if (ref.isNotEmpty() && ref.all { it.isDigit() }) ref.trimStart('0').ifEmpty { "0" } else ref
  }
}

/**
 * The position of the last knot in [knots] from [from] up to [until] that [fix] is within the pass
 * circle of without a gap, see `knot-navigation` "Passing a double knot".
 */
private fun lastWithin(knots: List<Knot>, from: Int, until: Int, fix: Fix): Int {
  var index = from
  while (
    index < until && distanceToNearestNode(fix, knots[index + 1]) <= Navigation.PASS_RADIUS_METERS
  ) {
    index++
  }
  return index
}

private fun pointOf(knot: Knot) = GeoPoint(knot.latitude, knot.longitude)

private fun distanceTo(fix: Fix, point: GeoPoint): Double =
  distanceMeters(fix.latitude, fix.longitude, point.latitude, point.longitude)

/** The distance from [fix] to the nearest of the nodes [knot] is tagged on. */
private fun distanceToNearestNode(fix: Fix, knot: Knot): Double =
  knot.reachPositions.minOf {
    distanceMeters(fix.latitude, fix.longitude, it.latitude, it.longitude)
  }

/** The compass direction of [bearing] in words, e.g. `north-east` from 22.5° to 67.5°. */
internal fun compass(bearing: Double, language: Language = Language.EN): String =
  language.texts.compassDirections[(((bearing + 22.5) % 360 + 360) % 360 / 45).toInt() % 8]

private fun wayTo(fix: Fix, point: GeoPoint, language: Language): Guidance {
  val bearing = bearing(fix.point, point)
  val distance = MapFeatures.formatDistance(distanceTo(fix, point).roundToInt(), language)
  val direction = compass(bearing, language)
  return Guidance(distance, bearing, direction, language.texts.way(distance, direction))
}

/**
 * Where the rider reaches [Knot]: its nodes, and for a route point also the end of its way, see
 * `knot-navigation` "A point the way does not reach".
 */
internal val Knot.reachPositions: List<GeoPoint>
  get() = positions + listOfNotNull(routePoint?.wayEnd)

private fun meters(from: GeoPoint, to: GeoPoint): Double =
  distanceMeters(from.latitude, from.longitude, to.latitude, to.longitude)

/** [points] with points added so none are more than [step] meters apart. */
private fun densified(points: List<GeoPoint>, step: Double): List<GeoPoint> {
  val result = mutableListOf(points.first())
  for ((from, to) in points.zipWithNext()) {
    val length = meters(from, to)
    val parts = (length / step).toInt().coerceAtLeast(1)
    for (part in 1..parts) {
      val share = part.toDouble() / parts
      result +=
        GeoPoint(
          from.latitude + (to.latitude - from.latitude) * share,
          from.longitude + (to.longitude - from.longitude) * share,
        )
    }
  }
  return result
}

/**
 * The turn the route through [knots] makes at the knot at [index], comparing its direction over the
 * [Navigation.TURN_METERS] before the knot with the [Navigation.TURN_METERS] after it, along the
 * [drawnCourses] and across knots within them, see `knot-navigation` "Turn at the next knot";
 * `null` at the start, at the end, without [courses], or where a leg is too short to tell.
 */
internal fun turnAt(
  knots: List<Knot>,
  courses: List<List<GeoPoint>>?,
  drawnCourses: List<List<GeoPoint>>,
  index: Int,
): TurnDirection? {
  if (courses == null || index <= 0 || index >= knots.lastIndex) return null
  val arrivedAt = drawnCourses[index - 1].lastOrNull() ?: return null
  val leavesFrom = drawnCourses[index].firstOrNull() ?: return null
  val before =
    pointAlong(
      (index - 1 downTo 0).asSequence().flatMap { drawnCourses[it].asReversed() },
      Navigation.TURN_METERS,
    ) ?: return null
  val after =
    pointAlong(
      (index..drawnCourses.lastIndex).asSequence().flatMap { drawnCourses[it] },
      Navigation.TURN_METERS,
    ) ?: return null
  if (
    meters(before, arrivedAt) < Navigation.TURN_MIN_METERS ||
      meters(leavesFrom, after) < Navigation.TURN_MIN_METERS
  ) {
    return null
  }
  return turnOf(signedAngle(bearing(before, arrivedAt), bearing(leavesFrom, after)))
}
