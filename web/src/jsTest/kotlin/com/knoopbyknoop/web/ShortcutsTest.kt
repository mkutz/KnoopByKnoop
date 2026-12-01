package com.knoopbyknoop.web

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ShortcutsTest {

  private val ctrlF = KeyPress("f", ctrl = true)

  @Test
  fun `Find goes to the search - Ctrl+F or Cmd+F on the map`() {
    assertEquals(ShortcutAction.FOCUS_SEARCH, Shortcuts.action(ctrlF, ShortcutContext()))
    assertEquals(
      ShortcutAction.FOCUS_SEARCH,
      Shortcuts.action(KeyPress("f", meta = true), ShortcutContext()),
    )
  }

  @Test
  fun `Second find for the browser - Ctrl+F in the search is left alone`() {
    assertNull(Shortcuts.action(ctrlF, ShortcutContext(inTextField = true, inSearch = true)))
  }

  @Test
  fun `Undo key while typing - Ctrl+Z and the redo keys are the field's`() {
    val typing = ShortcutContext(inTextField = true, inSearch = true)
    assertNull(Shortcuts.action(KeyPress("z", ctrl = true), typing))
    assertNull(Shortcuts.action(KeyPress("Z", ctrl = true, shift = true), typing))
    assertNull(Shortcuts.action(KeyPress("y", ctrl = true), typing))
  }

  @Test
  fun `Undo and redo keys outside text fields`() {
    val outside = ShortcutContext()
    assertEquals(ShortcutAction.UNDO, Shortcuts.action(KeyPress("z", meta = true), outside))
    assertEquals(
      ShortcutAction.REDO,
      Shortcuts.action(KeyPress("Z", meta = true, shift = true), outside),
    )
    assertEquals(ShortcutAction.REDO, Shortcuts.action(KeyPress("y", ctrl = true), outside))
  }

  @Test
  fun `Save key without a route - left to the browser`() {
    val ctrlS = KeyPress("s", ctrl = true)
    assertNull(Shortcuts.action(ctrlS, ShortcutContext(hasRoute = false)))
    assertEquals(ShortcutAction.SAVE, Shortcuts.action(ctrlS, ShortcutContext(hasRoute = true)))
  }

  @Test
  fun `Save the route by key - Ctrl+S opens Save-Share with a route`() {
    assertEquals(
      ShortcutAction.SAVE,
      Shortcuts.action(KeyPress("s", meta = true), ShortcutContext(hasRoute = true)),
    )
  }

  // Scenario: Save/Share without a route
  @Test
  fun `Save-Share without a route - Ctrl+S is the browser's`() {
    assertNull(Shortcuts.action(KeyPress("s", ctrl = true), ShortcutContext()))
  }

  // Scenario: Escape closes Save/Share
  @Test
  fun `Escape closes Save-Share - before the place card`() {
    val top =
      Shortcuts.topLayer(noteOpen = false, cardOpen = true, hitsOpen = false, shareOpen = true)
    assertEquals(Layer.SHARE, top)
    assertEquals(
      ShortcutAction.CLOSE_TOP,
      Shortcuts.action(KeyPress("Escape"), ShortcutContext(topLayer = top)),
    )
    assertEquals(
      Layer.CARD,
      Shortcuts.topLayer(noteOpen = false, cardOpen = true, hitsOpen = false),
    )
  }

  @Test
  fun `Hints on the file buttons - Cmd+S and Cmd+O on a Mac`() {
    assertEquals("⌘S", Shortcuts.hint(ShortcutAction.SAVE, apple = true))
    assertEquals("⌘O", Shortcuts.hint(ShortcutAction.OPEN, apple = true))
  }

  @Test
  fun `Open key opens the choice of a route file`() {
    assertEquals(
      ShortcutAction.OPEN,
      Shortcuts.action(KeyPress("o", ctrl = true), ShortcutContext(inTextField = true)),
    )
  }

  @Test
  fun `Escape closes the note - before the place card`() {
    val top = Shortcuts.topLayer(noteOpen = true, cardOpen = true, hitsOpen = true)
    assertEquals(Layer.NOTE, top)
    assertEquals(
      ShortcutAction.CLOSE_TOP,
      Shortcuts.action(KeyPress("Escape"), ShortcutContext(topLayer = top)),
    )
    assertEquals(Layer.CARD, Shortcuts.topLayer(noteOpen = false, cardOpen = true, hitsOpen = true))
  }

  @Test
  fun `Escape closes search hits - the last layer`() {
    val top = Shortcuts.topLayer(noteOpen = false, cardOpen = false, hitsOpen = true)
    assertEquals(Layer.HITS, top)
    assertEquals(
      ShortcutAction.CLOSE_TOP,
      Shortcuts.action(
        KeyPress("Escape"),
        ShortcutContext(inTextField = true, inSearch = true, topLayer = top),
      ),
    )
  }

  @Test
  fun `Escape with nothing open is the browser's`() {
    assertNull(Shortcuts.topLayer(noteOpen = false, cardOpen = false, hitsOpen = false))
    assertNull(Shortcuts.action(KeyPress("Escape"), ShortcutContext()))
  }

  @Test
  fun `Question mark while typing - typed, no list`() {
    assertNull(Shortcuts.action(KeyPress("?", shift = true), ShortcutContext(inTextField = true)))
    assertEquals(
      ShortcutAction.SHOW_SHORTCUTS,
      Shortcuts.action(KeyPress("?", shift = true), ShortcutContext()),
    )
  }

  @Test
  fun `Shortcut list opens - with the keys of the device`() {
    val apple = Shortcuts.list(apple = true)
    assertEquals(
      Shortcuts.Row("shortcuts.undo", "⌘Z"),
      apple.first { it.labelKey == "shortcuts.undo" },
    )
    val other = Shortcuts.list(apple = false)
    assertEquals("Ctrl+Z", other.first { it.labelKey == "shortcuts.undo" }.keys)
    assertEquals(7, apple.size)
  }

  @Test
  fun `Keys are left alone while the list is open, with Alt, and when unknown`() {
    assertNull(Shortcuts.action(KeyPress("z", ctrl = true), ShortcutContext(listOpen = true)))
    assertNull(Shortcuts.action(KeyPress("z", ctrl = true, alt = true), ShortcutContext()))
    assertNull(Shortcuts.action(KeyPress("p", ctrl = true), ShortcutContext()))
    assertNull(Shortcuts.action(KeyPress("a"), ShortcutContext()))
  }

  @Test
  fun `Hint on the search field - Ctrl+F on Windows`() {
    assertEquals(
      "Search a place (Ctrl+F)",
      Shortcuts.withHint("Search a place", ShortcutAction.FOCUS_SEARCH, apple = false),
    )
  }

  @Test
  fun `Hint on the Undo button - Cmd+Z on a Mac`() {
    assertEquals("⌘Z", Shortcuts.hint(ShortcutAction.UNDO, apple = true))
    assertEquals("Meta+Z", Shortcuts.ariaKeys(ShortcutAction.UNDO, apple = true))
  }
}
