package com.knoopbyknoop.web

/** A key pressed, as the browser's `keydown` tells it. */
data class KeyPress(
  val key: String,
  val ctrl: Boolean = false,
  val meta: Boolean = false,
  val shift: Boolean = false,
  val alt: Boolean = false,
)

/** What is open on top of the planner, closed one by one with Escape, the first on top. */
enum class Layer {
  /** Save/Share, as a menu or over the map. */
  SHARE,
  NOTE,
  CARD,
  HITS,
}

/** Where the key was pressed, and what the planner has to act on. */
data class ShortcutContext(
  val inTextField: Boolean = false,
  val inSearch: Boolean = false,
  val hasRoute: Boolean = false,
  val topLayer: Layer? = null,
  val listOpen: Boolean = false,
)

enum class ShortcutAction {
  /** Opens the place search with the focus in its field. */
  FOCUS_SEARCH,
  UNDO,
  REDO,
  /** Opens Save/Share over the map, see `web-planner` "Save/Share in the planner". */
  SAVE,
  OPEN,
  CLOSE_TOP,
  SHOW_SHORTCUTS,
}

/**
 * The planner's keyboard shortcuts, see `web-planner` "Keyboard shortcuts in the planner", "Escape
 * closes the top layer", "List of keyboard shortcuts" and "Shortcut hints in the planner". Cmd and
 * Ctrl are taken alike on every device; only what is shown depends on it being an Apple device.
 */
object Shortcuts {

  /** What [press] does in [context], or `null` to leave it to the browser. */
  fun action(press: KeyPress, context: ShortcutContext): ShortcutAction? {
    if (press.alt || context.listOpen) return null
    val command = press.ctrl || press.meta
    val key = press.key.lowercase()
    return when {
      command && key == "f" && !press.shift ->
        if (context.inSearch) null else ShortcutAction.FOCUS_SEARCH
      command && key == "z" ->
        when {
          context.inTextField -> null
          press.shift -> ShortcutAction.REDO
          else -> ShortcutAction.UNDO
        }
      command && key == "y" && !press.shift ->
        if (context.inTextField) null else ShortcutAction.REDO
      command && key == "s" && !press.shift -> if (context.hasRoute) ShortcutAction.SAVE else null
      command && key == "o" && !press.shift -> ShortcutAction.OPEN
      command -> null
      key == "escape" -> if (context.topLayer != null) ShortcutAction.CLOSE_TOP else null
      press.key == "?" -> if (context.inTextField) null else ShortcutAction.SHOW_SHORTCUTS
      else -> null
    }
  }

  /** The layer Escape closes: Save/Share, the note, the place card, then the search. */
  fun topLayer(
    noteOpen: Boolean,
    cardOpen: Boolean,
    hitsOpen: Boolean,
    shareOpen: Boolean = false,
  ): Layer? =
    when {
      shareOpen -> Layer.SHARE
      noteOpen -> Layer.NOTE
      cardOpen -> Layer.CARD
      hitsOpen -> Layer.HITS
      else -> null
    }

  /** A row of the list of shortcuts: the text key of what it does, and the keys as shown. */
  data class Row(val labelKey: String, val keys: String)

  /** The list of shortcuts, in the order shown. */
  fun list(apple: Boolean): List<Row> =
    listOf(
      Row("shortcuts.search", hint(ShortcutAction.FOCUS_SEARCH, apple)),
      Row("shortcuts.undo", hint(ShortcutAction.UNDO, apple)),
      Row("shortcuts.redo", hint(ShortcutAction.REDO, apple)),
      Row("shortcuts.save", hint(ShortcutAction.SAVE, apple)),
      Row("shortcuts.open", hint(ShortcutAction.OPEN, apple)),
      Row("shortcuts.close", hint(ShortcutAction.CLOSE_TOP, apple)),
      Row("shortcuts.list", hint(ShortcutAction.SHOW_SHORTCUTS, apple)),
    )

  /** The keys of [action] as shown, such as "⌘Z" on Apple devices and "Ctrl+Z" elsewhere. */
  fun hint(action: ShortcutAction, apple: Boolean): String =
    when (action) {
      ShortcutAction.FOCUS_SEARCH -> command("F", apple)
      ShortcutAction.UNDO -> command("Z", apple)
      ShortcutAction.REDO -> if (apple) "⇧⌘Z" else "Ctrl+Shift+Z"
      ShortcutAction.SAVE -> command("S", apple)
      ShortcutAction.OPEN -> command("O", apple)
      ShortcutAction.CLOSE_TOP -> "Esc"
      ShortcutAction.SHOW_SHORTCUTS -> "?"
    }

  /** The keys of [action] for `aria-keyshortcuts`. */
  fun ariaKeys(action: ShortcutAction, apple: Boolean): String {
    val modifier = if (apple) "Meta" else "Control"
    return when (action) {
      ShortcutAction.FOCUS_SEARCH -> "$modifier+F"
      ShortcutAction.UNDO -> "$modifier+Z"
      ShortcutAction.REDO -> "$modifier+Shift+Z"
      ShortcutAction.SAVE -> "$modifier+S"
      ShortcutAction.OPEN -> "$modifier+O"
      ShortcutAction.CLOSE_TOP -> "Escape"
      ShortcutAction.SHOW_SHORTCUTS -> "?"
    }
  }

  /** [text] followed by the keys of [action], such as "Search a place (⌘F)". */
  fun withHint(text: String, action: ShortcutAction, apple: Boolean): String =
    "$text (${hint(action, apple)})"

  private fun command(letter: String, apple: Boolean) = if (apple) "⌘$letter" else "Ctrl+$letter"
}
