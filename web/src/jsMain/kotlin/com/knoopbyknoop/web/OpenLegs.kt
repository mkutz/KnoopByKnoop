package com.knoopbyknoop.web

import com.knoopbyknoop.core.RouteListItem

/**
 * The legs the visitor opened in the route list, by the waypoints at their ends, so a leg stays
 * open while the same two waypoints follow each other and no other leg opens after a reorder, see
 * `web-planner` "Route summary in the planner".
 */
class OpenLegs {
  private val opened = mutableSetOf<Pair<Long, Long>>()

  private val RouteListItem.Leg.ends: Pair<Long, Long>
    get() = from.id to to.id

  fun isOpen(leg: RouteListItem.Leg): Boolean = leg.ends in opened

  /** Opens [leg] when it is closed and closes it when it is open. */
  fun toggle(leg: RouteListItem.Leg) {
    if (!opened.remove(leg.ends)) opened.add(leg.ends)
  }
}
