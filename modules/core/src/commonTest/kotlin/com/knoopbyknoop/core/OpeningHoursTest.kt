package com.knoopbyknoop.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * The forms of OpenStreetMap's `opening_hours` the reader knows, asked directly, see `map-planning`
 * "Ferry open now"; [FerryStatusTest] has them as riders read them.
 */
class OpeningHoursTest {

  // June 2027: Tuesday 1, Saturday 5, Sunday 6, Wednesday 16, Sunday 27.
  private fun june(day: Int) = CalendarDay(2027, 6, day)

  private fun at(day: CalendarDay, time: String): LocalMoment {
    val (hours, minutes) = time.split(":").map { it.toInt() }
    return LocalMoment(day, hours * 60 + minutes)
  }

  private fun status(text: String, day: CalendarDay, time: String): OpeningStatus? =
    assertNotNull(OpeningHours.parse(text), text).statusAt(at(day, time))

  private fun open(until: LocalMoment?) = OpeningStatus(true, until)

  private fun closed(until: LocalMoment?) = OpeningStatus(false, until)

  @Test
  fun `a weekday range across the weekend`() {
    val times = "Fr-Mo 10:00-18:00"

    assertEquals(open(at(june(4), "18:00")), status(times, june(4), "12:00"), "Friday")
    assertEquals(open(at(june(6), "18:00")), status(times, june(6), "12:00"), "Sunday")
    assertEquals(open(at(june(7), "18:00")), status(times, june(7), "12:00"), "Monday")
    assertEquals(closed(at(june(11), "10:00")), status(times, june(8), "12:00"), "Tuesday")
    assertEquals(closed(at(june(11), "10:00")), status(times, june(10), "12:00"), "Thursday")
  }

  @Test
  fun `the first and the last weekday of a month`() {
    val first = "Sa[1] 10:00-12:00"
    assertEquals(open(at(june(5), "12:00")), status(first, june(5), "11:00"))
    assertEquals(closed(at(CalendarDay(2027, 7, 3), "10:00")), status(first, june(12), "11:00"))

    val second = "Sa[2] 10:00-12:00"
    assertEquals(open(at(june(12), "12:00")), status(second, june(12), "11:00"))
    assertEquals(closed(at(june(12), "10:00")), status(second, june(5), "11:00"))

    val last = "Su[-1] 10:00-12:00"
    assertEquals(open(at(june(27), "12:00")), status(last, june(27), "11:00"))
    assertEquals(closed(at(june(27), "10:00")), status(last, june(6), "11:00"))
  }

  @Test
  fun `the nth weekday of a given month`() {
    val times = "Jun Su[1] 10:00-12:00"

    assertEquals(open(at(june(6), "12:00")), status(times, june(6), "11:00"))
    assertEquals(closed(at(june(6), "10:00")), status(times, june(4), "11:00"), "the Friday before")
    assertEquals(
      closed(at(CalendarDay(2028, 6, 4), "10:00")),
      status(times, june(13), "11:00"),
      "the second Sunday",
    )
  }

  @Test
  fun `easter with an offset before and after`() {
    // Easter 2027 is 28 March.
    val goodFriday = "easter -2 days 10:00-18:00"
    assertEquals(
      open(at(CalendarDay(2027, 3, 26), "18:00")),
      status(goodFriday, CalendarDay(2027, 3, 26), "12:00"),
    )
    assertEquals(
      closed(at(CalendarDay(2027, 3, 26), "10:00")),
      status(goodFriday, CalendarDay(2027, 3, 25), "12:00"),
    )
    // Good Friday 2028, 14 April, is more than a year ahead: no change is told.
    assertEquals(closed(null), status(goodFriday, CalendarDay(2027, 3, 28), "12:00"))

    val easterMonday = "easter +1 day 10:00-18:00"
    assertEquals(
      open(at(CalendarDay(2027, 3, 29), "18:00")),
      status(easterMonday, CalendarDay(2027, 3, 29), "12:00"),
    )
  }

  @Test
  fun `dates of a given year`() {
    val times = "2027 Jun 01-2027 Jun 30 10:00-18:00"

    assertEquals(open(at(june(16), "18:00")), status(times, june(16), "12:00"))
    assertEquals(closed(at(june(1), "10:00")), status(times, CalendarDay(2026, 6, 16), "12:00"))
    assertEquals(closed(null), status(times, CalendarDay(2027, 7, 1), "12:00"), "never again")
  }

  @Test
  fun `days of the same month after a date`() {
    val times = "Mo-Su 08:00-18:00; Dec 24,31 off"

    assertEquals(
      closed(at(CalendarDay(2028, 1, 1), "08:00")),
      status(times, CalendarDay(2027, 12, 31), "12:00"),
    )
    assertEquals(
      open(at(CalendarDay(2027, 12, 30), "18:00")),
      status(times, CalendarDay(2027, 12, 30), "12:00"),
    )
  }

  @Test
  fun `a list of days`() {
    val times = "Mo,We 10:00-12:00"

    assertEquals(open(at(june(16), "12:00")), status(times, june(16), "11:00"), "Wednesday")
    assertEquals(closed(at(june(16), "10:00")), status(times, june(15), "11:00"), "Tuesday")
    assertEquals(
      closed(at(june(16), "10:00")),
      status(times, june(14), "15:00"),
      "Monday afternoon",
    )

    val sundaysAndHolidays = "Su,PH 10:00-12:00"
    assertEquals(open(at(june(13), "12:00")), status(sundaysAndHolidays, june(13), "11:00"))
    assertEquals(
      closed(at(june(20), "10:00")),
      status(sundaysAndHolidays, june(13), "15:00"),
      "Sunday afternoon",
    )
  }

  @Test
  fun `several times on the same days`() {
    val times = "Mo 10:00-12:00,14:00-16:00"

    assertEquals(open(at(june(7), "16:00")), status(times, june(7), "15:00"), "Monday")
    assertEquals(closed(at(june(21), "10:00")), status(times, june(16), "15:00"), "Wednesday")
  }

  @Test
  fun `an additional rule closes part of the times`() {
    val times = "Mo-Su 08:00-18:00, We 12:00-13:00 off"

    assertEquals(open(at(june(16), "12:00")), status(times, june(16), "11:00"))
    assertEquals(closed(at(june(16), "13:00")), status(times, june(16), "12:30"))
    assertEquals(open(at(june(16), "18:00")), status(times, june(16), "14:00"))
    assertEquals(open(at(june(15), "18:00")), status(times, june(15), "12:30"), "Tuesday")
  }

  @Test
  fun `around the clock with times off`() {
    val times = "24/7, We 12:00-13:00 off"

    assertEquals(closed(at(june(16), "13:00")), status(times, june(16), "12:30"))
    assertEquals(open(at(june(16), "12:00")), status(times, june(15), "12:30"))
  }

  @Test
  fun `a colon after the days`() {
    assertEquals(open(at(june(16), "18:00")), status("Mo-Fr: 10:00-18:00", june(16), "12:00"))
  }

  @Test
  fun `times the reader does not know`() {
    assertNull(OpeningHours.parse("Mo-Fr 10:00-18:00 \"unclosed comment"))
    assertNull(OpeningHours.parse("Mo-Fr 10:00-18:00 & Sa"))
    assertNull(OpeningHours.parse("Mo 10:00-12:00; ; Tu 10:00-12:00"))
    assertNull(OpeningHours.parse("2027 Foo 10:00-12:00"))
  }
}
