package com.knoopbyknoop.core

/**
 * A few knots of a route around one of them, for a preview with badges, see `map-planning`
 * "Changing what a tapped knot became".
 *
 * @property knots up to three knots of the route with their roles, in riding order
 * @property highlighted the position of the knot the preview is about in [knots]
 * @property moreBefore whether the route has knots before [knots]
 * @property moreAfter whether the route has knots after [knots]
 */
data class KnotPreview(
  val knots: List<RouteKnot>,
  val highlighted: Int,
  val moreBefore: Boolean,
  val moreAfter: Boolean,
) {
  companion object {

    /** At most this many knots in a preview. */
    const val SIZE = 3

    /** The preview of [knot] in the route of [session], or `null` if the route does not have it. */
    fun of(session: PlanningSession, knot: Knot): KnotPreview? {
      val knots = MapFeatures.routeKnots(session)
      // The waypoint, not a place where the route only passes the knot.
      val ridden = MapFeatures.ridden(session)
      val index =
        ridden
          .indexOfFirst { it.knot.id == knot.id && it.role != KnotRole.PASSED }
          .takeIf { it >= 0 }
          ?: ridden.indexOfFirst { it.knot.id == knot.id }.takeIf { it >= 0 }
          ?: return null
      val from = (index - 1).coerceAtMost(knots.size - SIZE).coerceAtLeast(0)
      val to = (from + SIZE).coerceAtMost(knots.size)
      return KnotPreview(knots.subList(from, to), index - from, from > 0, to < knots.size)
    }
  }
}

/**
 * What a tapped knot became in a route, and the three roles it can take in a fixed order, see
 * `map-planning` "Changing what a tapped knot became"; a knot of the network or a route point from
 * a spot or a place. For a tapped waypoint, what it is, see "Note for a tapped waypoint".
 *
 * @property role what the knot became, or is
 * @property choices the start, the stop and the end, in this order, those the knot can take; the
 *   one of [role] is [TapChoice.current]
 * @property remove the route without the knot, offered only in the note for a tapped waypoint
 * @property fromWaypoint whether the note is for a tapped waypoint, which says what the knot is
 *   rather than what it became
 * @property roundTrip whether the note is for the shared start and end of a round trip: its end is
 *   the round trip, its start the route ending at the waypoint before, see "Start only from a round
 *   trip"
 */
class TapOptions(
  val knot: Knot,
  val role: WaypointRole,
  val choices: List<TapChoice>,
  val remove: PlanningSession? = null,
  val fromWaypoint: Boolean = false,
  val roundTrip: Boolean = false,
) {

  /**
   * The note after [choice] was used: the same choices with that one selected, see `map-planning`
   * "Changing what a tapped knot became".
   */
  fun chosen(choice: TapChoice): TapOptions =
    TapOptions(
      knot,
      choice.role,
      choices.map { TapChoice(it.role, it.session, it.preview, it.role == choice.role) },
      remove,
      fromWaypoint,
      roundTrip,
    )

  companion object {

    /**
     * The options after [knot] was tapped on the route of [before] and gave [after], or `null` when
     * the tap added nothing to an existing route.
     */
    fun of(before: PlanningSession, after: PlanningSession, knot: Knot): TapOptions? {
      if (before.route == null || after === before) return null
      val position =
        after.waypoints.indexOfFirst { it.id == knot.id }.takeIf { it >= 0 } ?: return null
      val role = after.roleOf(position)
      return TapOptions(knot, role, choices(before, after, knot, role, ALL_ROLES))
    }

    /**
     * The note for [knot], a waypoint of the route of [session], tapped again: nothing changes
     * until a choice, see `map-planning` "Note for a tapped waypoint" and "Waypoint note on short
     * routes and round trips". The roles are those a tap would give on the route without the knot,
     * so a choice gives the same route as a fresh tap. `null` without a route, for a knot that is
     * no waypoint, and for the shared start and end of a round trip.
     */
    fun forWaypoint(session: PlanningSession, knot: Knot): TapOptions? {
      if (session.route == null) return null
      val waypoints = session.waypoints
      val position = waypoints.indexOfFirst { it.id == knot.id }.takeIf { it >= 0 } ?: return null
      val roundTrip = waypoints.size >= 3 && waypoints.first().id == waypoints.last().id
      if (roundTrip && (position == 0 || position == waypoints.lastIndex)) {
        return roundTripOptions(session)
      }
      val before = session.removeWaypoint(position)
      val role = session.roleOf(position)
      val roles =
        when {
          // Start or end would end the round trip.
          roundTrip -> listOf(WaypointRole.STOP)
          // A stop needs a start and an end besides the knot.
          before.waypoints.size < 2 -> listOf(WaypointRole.START, WaypointRole.END)
          else -> ALL_ROLES
        }
      val tapped = waypoints[position]
      val choices =
        choices(before, session, tapped, role, roles).map { choice ->
          when {
            // The start made the end returns to it, see "Round trip from the start's note".
            role == WaypointRole.START && choice.role == WaypointRole.END ->
              roundTripChoice(session, tapped)
            // The end made the start turns the route around, see "Reverse from the end's note".
            role == WaypointRole.END && choice.role == WaypointRole.START ->
              reversedChoice(session, tapped)
            else -> choice
          }
        }
      return TapOptions(tapped, role, choices, remove = before, fromWaypoint = true)
    }

    /**
     * The note for the shared start and end of the round trip [session]: the round trip selected,
     * and the start only, which ends the route at the waypoint before.
     */
    private fun roundTripOptions(session: PlanningSession): TapOptions {
      val start = session.waypoints.first()
      val startOnly = session.removeWaypoint(session.waypoints.lastIndex)
      val startPreview =
        KnotPreview(
          listOf(
            RouteKnot(start, KnotRole.START),
            RouteKnot(startOnly.waypoints[1], knotRole(startOnly.roleOf(1))),
          ),
          0,
          moreBefore = false,
          moreAfter = false,
        )
      val roundTrip = roundTripChoice(startOnly, start)
      return TapOptions(
        start,
        WaypointRole.END,
        listOf(
          TapChoice(WaypointRole.START, startOnly, startPreview, current = false),
          TapChoice(WaypointRole.END, session, roundTrip.preview, current = true),
        ),
        fromWaypoint = true,
        roundTrip = true,
      )
    }

    /** The start for [end], the end of [session]: the route turned around. */
    private fun reversedChoice(session: PlanningSession, end: Knot): TapChoice {
      val reversed = session.reversed()
      val preview =
        KnotPreview(
          listOf(
            RouteKnot(end, KnotRole.START),
            RouteKnot(reversed.waypoints[1], knotRole(reversed.roleOf(1))),
          ),
          0,
          moreBefore = false,
          moreAfter = false,
        )
      return TapChoice(WaypointRole.START, reversed, preview, current = false)
    }

    /** The end for [start], the start of [session]: the route returns to it. */
    private fun roundTripChoice(session: PlanningSession, start: Knot): TapChoice {
      val roundTrip = session.returnToStart()
      val position = roundTrip.waypoints.lastIndex - 1
      val preview =
        KnotPreview(
          listOf(
            RouteKnot(roundTrip.waypoints[position], knotRole(roundTrip.roleOf(position))),
            RouteKnot(start, KnotRole.ROUND_TRIP),
          ),
          1,
          moreBefore = false,
          moreAfter = false,
        )
      return TapChoice(WaypointRole.END, roundTrip, preview, current = false)
    }

    private val ALL_ROLES = listOf(WaypointRole.START, WaypointRole.STOP, WaypointRole.END)

    private fun knotRole(role: WaypointRole): KnotRole =
      when (role) {
        WaypointRole.START -> KnotRole.START
        WaypointRole.STOP -> KnotRole.STOP
        WaypointRole.END -> KnotRole.END
      }

    /**
     * The start, the stop and the end for [knot] on the route of [before]; the one of [current] is
     * [after].
     */
    private fun choices(
      before: PlanningSession,
      after: PlanningSession,
      knot: Knot,
      current: WaypointRole,
      roles: List<WaypointRole>,
    ): List<TapChoice> {
      return roles.mapNotNull { choice ->
        val isCurrent = choice == current
        val session =
          when {
            isCurrent -> after
            choice == WaypointRole.START -> before.startAt(knot)
            choice == WaypointRole.END -> before.endAt(knot)
            else -> before.stopAt(knot)
          }
        // Start and end show only what changes: the knot next to the start or end it takes over,
        // in the role it gets there, a stop or, on a route of two knots, the other end.
        val preview =
          when (choice) {
            WaypointRole.START -> {
              val next = session.waypoints[1]
              KnotPreview(
                listOf(
                  RouteKnot(knot, KnotRole.START),
                  RouteKnot(next, knotRole(session.roleOf(1))),
                ),
                0,
                moreBefore = false,
                moreAfter = false,
              )
            }
            WaypointRole.END -> {
              val position = session.waypoints.lastIndex - 1
              val previous = session.waypoints[position]
              KnotPreview(
                listOf(
                  RouteKnot(previous, knotRole(session.roleOf(position))),
                  RouteKnot(knot, KnotRole.END),
                ),
                1,
                moreBefore = false,
                moreAfter = false,
              )
            }
            WaypointRole.STOP -> KnotPreview.of(session, knot) ?: return@mapNotNull null
          }
        TapChoice(choice, session, preview, isCurrent)
      }
    }
  }
}

/**
 * One role a knot can take, with the route it gives and its preview; [current] for the role a
 * tapped knot got.
 */
class TapChoice(
  val role: WaypointRole,
  val session: PlanningSession,
  val preview: KnotPreview,
  val current: Boolean,
) {

  /** Whether the choice is the end that makes the route a round trip, labelled as such. */
  val roundTrip: Boolean
    get() =
      role == WaypointRole.END &&
        session.waypoints.size >= 3 &&
        session.waypoints.first().id == session.waypoints.last().id
}
