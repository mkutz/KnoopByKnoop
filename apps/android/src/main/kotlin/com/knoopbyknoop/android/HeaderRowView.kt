package com.knoopbyknoop.android

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.knoopbyknoop.core.GuidedHeader
import com.knoopbyknoop.core.HeaderBadge
import com.knoopbyknoop.core.HeaderRow
import com.knoopbyknoop.core.TurnDirection

/** The orange of the route line, for the to-the-route symbol. */
private val RouteOrange = Color(0xFFF28C28)

/** The rider's blue, as their position on the map. */
private val RiderArrowBlue = Color(0xFF1A73E8)

/**
 * The header's row without words: badges, arrows and distances, see `knot-navigation` "Number to
 * follow", "Direction to the route" and "Header on the way to the route". Screen readers get
 * [HeaderRow.spoken].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeaderRowView(row: HeaderRow, modifier: Modifier = Modifier) {
  val guided = (row as? HeaderRow.ToRoute)?.guided
  if (row is HeaderRow.ToRoute && guided != null) {
    // On a guided way always one row, so the header keeps its height as the way is found or lost,
    // see `knot-navigation` "Header of steady height on a guided way".
    GuidedRow(row, guided, modifier.clearAndSetSemantics { contentDescription = row.spoken })
    return
  }
  if (row is HeaderRow.Close || row is HeaderRow.Far || row is HeaderRow.End) {
    // The next knot in the centre, the distance on its left and what to follow on its right, see
    // `knot-navigation` "Number to follow"; where that does not fit, as below.
    CentredOrStacked(
      left = { DistanceAndTime(row) },
      centre = { Symbols(row, centreOnly = true) },
      right = {
        // Far away the room of the arrow and the plate is kept empty, so the knot stays where it is
        // when they appear.
        val (badge, turn, shown) =
          when (row) {
            is HeaderRow.Close -> Triple(row.follow, row.turn, true)
            is HeaderRow.Far -> Triple(row.follow, null, false)
            else -> Triple((row as HeaderRow.End).next, null, false)
          }
        Row(
          modifier = Modifier.alpha(if (shown) 1f else 0f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Arrow(28.dp)
          SignPlate(badge, turn)
        }
      },
      stacked = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          FlowRow(
            itemVerticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Symbols(row)
          }
          DistanceAndTime(row, inLine = true)
        }
      },
      modifier = modifier.clearAndSetSemantics { contentDescription = row.spoken },
    )
    return
  }
  // The whole row where it fits; else the badges and arrows in a row with the distance below it,
  // see
  // `knot-navigation` "Number to follow at the largest text size".
  OneRowOrStacked(
    modifier = modifier.clearAndSetSemantics { contentDescription = row.spoken },
    oneRow = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Symbols(row)
        Distance(row)
      }
    },
    stacked = {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FlowRow(
          itemVerticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Symbols(row)
        }
        Distance(row)
      }
    },
  )
}

/**
 * The row's badges, arrows and symbols, without its distance; with [centreOnly], only the next knot
 * of a centred row. The next knot has one size far and close, so it stays in place.
 */
@Composable
private fun Symbols(row: HeaderRow, centreOnly: Boolean = false) {
  when (row) {
    is HeaderRow.Close -> {
      HeaderKnot(row.next, scale = 2f)
      if (!centreOnly) {
        Arrow(28.dp)
        SignPlate(row.follow, row.turn)
      }
    }
    // The knot after next is left out far from the next knot, see `knot-navigation` "Number to
    // follow"; outside the app still shows it.
    is HeaderRow.Far -> HeaderKnot(row.next, scale = 2f)
    is HeaderRow.End -> HeaderKnot(row.next, scale = 2f)
    is HeaderRow.WrongWay -> {
      UTurn(36.dp)
      HeaderKnot(row.next, scale = 1.6f)
    }
    is HeaderRow.ToRoute -> {
      ToRouteSymbol(awayFromRoute = row.offRoute, size = 40.dp, tile = !row.offRoute)
      Icon(
        painterResource(R.drawable.ic_action_navigate),
        contentDescription = null,
        modifier = Modifier.size(40.dp).rotate(row.arrowDegrees.toFloat()),
      )
      row.next?.let { FollowKnot(it) }
    }
  }
}

/** The knot after the next one, small and behind a chevron. */
@Composable
private fun FollowKnot(badge: HeaderBadge) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Chevron(18.dp)
    HeaderKnot(badge, scale = 1.2f)
  }
}

/** The row's distance, in the size the row gives it. */
@Composable
private fun Distance(row: HeaderRow) {
  val style =
    if (row is HeaderRow.Close) MaterialTheme.typography.titleMedium
    else MaterialTheme.typography.headlineMedium
  val distance =
    when (row) {
      is HeaderRow.Close -> row.distance
      is HeaderRow.Far -> row.distance
      is HeaderRow.End -> row.distance
      is HeaderRow.WrongWay -> row.distance
      is HeaderRow.ToRoute -> row.distance
    }
  // Digits of equal width, so the countdown does not wobble.
  Text(distance, style = style.copy(fontFeatureSettings = "tnum"), maxLines = 1)
}

/**
 * The distance with the time below it, smaller, as it is an estimate; close to a knot without the
 * time. [inLine] puts the time after the distance, for the stacked row.
 */
@Composable
private fun DistanceAndTime(row: HeaderRow, inLine: Boolean = false) {
  val time =
    when (row) {
      is HeaderRow.Far -> row.time
      is HeaderRow.End -> row.time
      else -> ""
    }
  val estimate: @Composable () -> Unit = {
    if (time.isNotEmpty())
      Text(
        "≈ $time",
        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
  }
  if (inLine)
    Row(
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Distance(row)
      estimate()
    }
  else
    Column(horizontalAlignment = Alignment.End) {
      Distance(row)
      estimate()
    }
}

/**
 * [centre] in the middle of the width, or as far left of it as [right] needs, [left] aligned to it
 * on its left and [right] on its right, where all fit; else [stacked].
 */
@Composable
private fun CentredOrStacked(
  left: @Composable () -> Unit,
  centre: @Composable () -> Unit,
  right: @Composable () -> Unit,
  stacked: @Composable () -> Unit,
  modifier: Modifier = Modifier,
) {
  SubcomposeLayout(modifier) { constraints ->
    val free = constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity, minHeight = 0)
    val gap = 10.dp.roundToPx()
    val leftParts = subcompose("left", left).map { it.measure(free) }
    val centreParts = subcompose("centre", centre).map { it.measure(free) }
    val rightParts = subcompose("right", right).map { it.measure(free) }
    val leftWidth = leftParts.maxOfOrNull { it.width } ?: 0
    val centreWidth = centreParts.maxOfOrNull { it.width } ?: 0
    val rightWidth = rightParts.maxOfOrNull { it.width } ?: 0
    val width = constraints.maxWidth
    if (width != Constraints.Infinity && leftWidth + centreWidth + rightWidth + 2 * gap <= width) {
      val height = (leftParts + centreParts + rightParts).maxOfOrNull { it.height } ?: 0
      // In the middle, unless the right side needs more than half: then left of it, the same for
      // every state, as the right side keeps its room.
      val centreStart = minOf((width - centreWidth) / 2, width - rightWidth - gap - centreWidth)
      layout(width, height) {
        leftParts.forEach {
          it.placeRelative(centreStart - gap - it.width, (height - it.height) / 2)
        }
        centreParts.forEach { it.placeRelative(centreStart, (height - it.height) / 2) }
        rightParts.forEach {
          it.placeRelative(centreStart + centreWidth + gap, (height - it.height) / 2)
        }
      }
    } else {
      val placeables =
        subcompose("stacked", stacked).map { it.measure(constraints.copy(minWidth = 0)) }
      val stackedWidth = placeables.maxOfOrNull { it.width } ?: 0
      val height = placeables.sumOf { it.height }
      layout(stackedWidth.coerceIn(constraints.minWidth, constraints.maxWidth), height) {
        var y = 0
        placeables.forEach {
          it.placeRelative(0, y)
          y += it.height
        }
      }
    }
  }
}

/** [oneRow] where it fits the width, else [stacked]. */
@Composable
private fun OneRowOrStacked(
  oneRow: @Composable () -> Unit,
  stacked: @Composable () -> Unit,
  modifier: Modifier = Modifier,
) {
  SubcomposeLayout(modifier) { constraints ->
    val wide =
      subcompose("oneRow", oneRow).map {
        it.measure(constraints.copy(minWidth = 0, maxWidth = Constraints.Infinity))
      }
    val fits = wide.all { it.width <= constraints.maxWidth }
    val placeables =
      if (fits) wide
      else subcompose("stacked", stacked).map { it.measure(constraints.copy(minWidth = 0)) }
    val width = placeables.maxOfOrNull { it.width } ?: 0
    val height = placeables.sumOf { it.height }
    layout(width.coerceIn(constraints.minWidth, constraints.maxWidth), height) {
      var y = 0
      placeables.forEach {
        it.placeRelative(0, y)
        y += it.height
      }
    }
  }
}

/**
 * The row on a guided way: the tile, the turn with its distance and street, the distance left and
 * the next knot, in one row whose street is cut short rather than wrapped.
 */
@Composable
private fun GuidedRow(row: HeaderRow.ToRoute, guided: GuidedHeader, modifier: Modifier) {
  // With the distance left where the row fits with it, else without: on the Pixel the next knot ran
  // under Stop. Measured with the turn's distance alone, as the street is cut short anyway.
  SubcomposeLayout(modifier) { constraints ->
    val probe =
      subcompose("probe") { GuidedRowContent(row, guided, withRemaining = true, probe = true) }
        .map { it.measure(Constraints()) }
    val withRemaining = probe.all { it.width <= constraints.maxWidth }
    val placeables =
      subcompose("row") { GuidedRowContent(row, guided, withRemaining, probe = false) }
        .map { it.measure(constraints.copy(minWidth = 0)) }
    layout(
      (placeables.maxOfOrNull { it.width } ?: 0).coerceIn(
        constraints.minWidth,
        constraints.maxWidth,
      ),
      placeables.maxOfOrNull { it.height } ?: 0,
    ) {
      placeables.forEach { it.placeRelative(0, 0) }
    }
  }
}

/**
 * The guided row's content; as a [probe], without the street, to see whether the rest fits in one
 * row.
 */
@Composable
private fun GuidedRowContent(
  row: HeaderRow.ToRoute,
  guided: GuidedHeader,
  withRemaining: Boolean,
  probe: Boolean,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    ToRouteSymbol(awayFromRoute = row.offRoute, size = 40.dp, tile = !row.offRoute)
    Icon(
      painterResource(R.drawable.ic_action_navigate),
      contentDescription = null,
      modifier = Modifier.size(32.dp).rotate((guided.turn?.degrees ?: 0.0).toFloat()),
    )
    Column(if (probe) Modifier else Modifier.weight(1f, fill = false)) {
      Text(
        guided.turnDistance ?: guided.remaining,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
      )
      if (!probe) {
        guided.street?.let {
          Text(
            it,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    if (guided.turnDistance != null && withRemaining) {
      Text(guided.remaining, style = MaterialTheme.typography.titleLarge, maxLines = 1)
    }
    row.next?.let { FollowKnot(it) }
  }
}

/** A knot of the header, filled or white as on its signs, with a picked knot's corner symbol. */
@Composable
private fun HeaderKnot(badge: HeaderBadge, scale: Float) {
  KnotBadge(
    badge.ref,
    badge.role,
    scale = scale,
    plate = badge.plate,
    filled = badge.filled,
  )
}

/**
 * The number to follow on a sign plate, with the arrow to the right of the number, like the knot's
 * arrow signs, see `knot-navigation` "Number to follow".
 */
@Composable
private fun SignPlate(badge: HeaderBadge, turn: TurnDirection?) {
  val plate = badge.plate.color
  val dutch = !badge.filled
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
    modifier =
      Modifier.background(if (dutch) Color.White else plate, RoundedCornerShape(8.dp))
        .then(if (dutch) Modifier.border(3.dp, plate, RoundedCornerShape(8.dp)) else Modifier)
        .padding(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
  ) {
    HeaderKnot(badge, scale = 2f)
    // The turn the route makes at the knot, or a plain → where it cannot be told, see
    // `knot-navigation` "Turn at the next knot".
    val arrowColor = if (dutch) plate else Color.White
    if (turn == TurnDirection.BACK) UTurn(26.dp, arrowColor)
    else Arrow(26.dp, color = arrowColor, degrees = turn?.degrees?.toFloat())
  }
}

/** A plain → between the knot and the number to follow, until it shows the turn. */
@Composable
private fun Arrow(size: Dp, color: Color = LocalContentColor.current, degrees: Float? = null) {
  // Drawn pointing right; a turn points it up first, then turns it by [degrees].
  Canvas(Modifier.size(size).rotate(degrees?.let { it - 90f } ?: 0f)) {
    val width = this.size.width
    val stroke = Stroke(width * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawLine(
      color,
      Offset(width * 0.18f, width / 2),
      Offset(width * 0.78f, width / 2),
      stroke.width,
      StrokeCap.Round,
    )
    drawPath(
      Path().apply {
        moveTo(width * 0.55f, width * 0.27f)
        lineTo(width * 0.8f, width / 2)
        lineTo(width * 0.55f, width * 0.73f)
      },
      color,
      style = stroke,
    )
  }
}

/** A small › before the knot after the next one, or the next knot while off route. */
@Composable
private fun Chevron(size: Dp) {
  val color = LocalContentColor.current.copy(alpha = 0.6f)
  Canvas(Modifier.size(size)) {
    val width = this.size.width
    drawPath(
      Path().apply {
        moveTo(width * 0.38f, width * 0.22f)
        lineTo(width * 0.66f, width / 2)
        lineTo(width * 0.38f, width * 0.78f)
      },
      color,
      style = Stroke(width * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

/** The U-turn of riding the wrong way, see `knot-navigation` "Riding the wrong way". */
@Composable
private fun UTurn(size: Dp, color: Color = LocalContentColor.current) {
  Canvas(Modifier.size(size)) {
    val width = this.size.width
    val stroke = Stroke(width * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(
      Path().apply {
        moveTo(width * 0.68f, width * 0.85f)
        lineTo(width * 0.68f, width * 0.42f)
        arcTo(
          androidx.compose.ui.geometry.Rect(
            width * 0.3f,
            width * 0.2f,
            width * 0.68f,
            width * 0.6f,
          ),
          0f,
          -180f,
          false,
        )
        lineTo(width * 0.3f, width * 0.62f)
      },
      color,
      style = stroke,
    )
    drawPath(
      Path().apply {
        moveTo(width * 0.16f, width * 0.5f)
        lineTo(width * 0.3f, width * 0.68f)
        lineTo(width * 0.44f, width * 0.5f)
      },
      color,
      style = stroke,
    )
  }
}

/**
 * The to-the-route symbol: a small rider arrow joined by a dashed line to the orange route line, as
 * on the map; the arrow points away from the route off route, towards it on the way to it, see
 * `knot-navigation` "Direction to the route".
 */
@Composable
fun ToRouteSymbol(awayFromRoute: Boolean, size: Dp, tile: Boolean) {
  val content = LocalContentColor.current
  Box(
    contentAlignment = Alignment.Center,
    modifier =
      if (tile)
        Modifier.size(size + 12.dp)
          .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
      else Modifier.size(size),
  ) {
    Canvas(Modifier.size(size)) { drawToRouteSymbol(content, awayFromRoute) }
  }
}

private fun DrawScope.drawToRouteSymbol(dashes: Color, awayFromRoute: Boolean) {
  val unit = size.width / 24
  drawPath(
    Path().apply {
      moveTo(9 * unit, 2.5f * unit)
      cubicTo(12 * unit, 7 * unit, 15 * unit, 11 * unit, 21.5f * unit, 13 * unit)
    },
    RouteOrange,
    style = Stroke(3.2f * unit, cap = StrokeCap.Round),
  )
  drawLine(
    dashes,
    Offset(6 * unit, 18.5f * unit),
    Offset(13 * unit, 9.5f * unit),
    2 * unit,
    StrokeCap.Round,
    PathEffect.dashPathEffect(floatArrayOf(2 * unit, 2.6f * unit)),
  )
  val arrow =
    Path().apply {
      moveTo(0f, -4.6f * unit)
      lineTo(3.6f * unit, 4f * unit)
      lineTo(0f, 2f * unit)
      lineTo(-3.6f * unit, 4f * unit)
      close()
    }
  val center = Offset(5.5f * unit, 19 * unit)
  rotate(if (awayFromRoute) 218f else 38f, center) {
    translate(center.x, center.y) {
      drawPath(arrow, RiderArrowBlue)
      drawPath(arrow, Color.White, style = Stroke(1.2f * unit, join = StrokeJoin.Round))
    }
  }
}

private inline fun DrawScope.translate(left: Float, top: Float, block: DrawScope.() -> Unit) {
  drawContext.transform.translate(left, top)
  block()
  drawContext.transform.translate(-left, -top)
}
