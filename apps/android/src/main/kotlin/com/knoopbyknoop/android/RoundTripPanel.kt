package com.knoopbyknoop.android

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.knoopbyknoop.core.RouteDescription
import com.knoopbyknoop.core.roundTripLengths

/**
 * The panel while choosing a round trip from the start: the lengths, and the suggestion shown on
 * the map with its distance, time and knots, see `map-planning` "Round trip from a length",
 * "Choosing a suggested round trip" and "No fitting round trip".
 */
@Composable
fun RoundTripPanel(choice: RoundTripChoice, viewModel: AppViewModel) {
  val found = choice.found
  val description = found?.description
  Column(
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
  ) {
    if (found == null || description == null) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          val start = choice.session.waypoints.single()
          val name = start.ref.ifEmpty { start.routePoint?.placeName }
          Text(
            if (name != null) stringResource(R.string.round_trip_from, name)
            else stringResource(R.string.round_trip),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            if (found == null) stringResource(R.string.round_trip_length_question)
            else stringResource(R.string.round_trip_none, kilometers(found.wantedMeters)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
          )
        }
        CloseRoundTrips(viewModel)
      }
      Lengths(choice, viewModel)
    } else {
      Lengths(choice, viewModel)
      Suggestion(found, description, viewModel)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Lengths(choice: RoundTripChoice, viewModel: AppViewModel) {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    roundTripLengths(choice.session.network).forEach { meters ->
      FilterChip(
        selected = choice.wantedMeters == meters,
        onClick = { viewModel.chooseRoundTripLength(meters) },
        label = { Text(kilometers(meters), maxLines = 1, softWrap = false) },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Suggestion(
  found: FoundRoundTrips,
  description: RouteDescription.Complete,
  viewModel: AppViewModel,
) {
  val lengthNote = lengthNote(found)
  // Below each other where they do not fit next to each other, at large text sizes.
  FlowRow(
    horizontalArrangement = Arrangement.SpaceBetween,
    itemVerticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Text(description.distance, style = MaterialTheme.typography.titleLarge, softWrap = false)
      Text(
        description.duration,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        softWrap = false,
      )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      val several = found.suggestions.size > 1
      if (several)
        StepButton(
          stringResource(R.string.round_trip_previous),
          back = true,
          enabled = found.shown > 0,
        ) {
          viewModel.stepRoundTrip(-1)
        }
      val position =
        stringResource(R.string.round_trip_position, found.shown + 1, found.suggestions.size)
      Text(
        position,
        style = MaterialTheme.typography.titleSmall,
        softWrap = false,
        modifier =
          Modifier.semantics {
            contentDescription =
              listOfNotNull(position, description.distance, lengthNote).joinToString(", ")
            liveRegion = LiveRegionMode.Polite
          },
      )
      if (several)
        StepButton(
          stringResource(R.string.round_trip_next),
          back = false,
          enabled = found.shown < found.suggestions.lastIndex,
        ) {
          viewModel.stepRoundTrip(1)
        }
    }
  }
  // Announced with the position above, as it comes and goes from one suggestion to the next.
  if (lengthNote != null)
    Text(
      lengthNote,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  RouteKnots(description)
  Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Button(
      onClick = viewModel::takeRoundTrip,
      colors =
        ButtonDefaults.buttonColors(
          containerColor = ActionColors.green,
          contentColor = Color.White,
        ),
      modifier = Modifier.weight(1f).heightIn(min = 48.dp),
    ) {
      Text(stringResource(R.string.round_trip_take))
    }
    CloseRoundTrips(viewModel)
  }
}

/** How the suggestion shown misses the wanted length, `null` if it fits it. */
@Composable
private fun lengthNote(found: FoundRoundTrips): String? {
  val suggestion = found.suggestions[found.shown]
  if (suggestion.fits) return null
  val note =
    when {
      found.suggestions.size == 1 -> R.string.round_trip_closest
      suggestion.lengthMeters > found.wantedMeters -> R.string.round_trip_longer
      else -> R.string.round_trip_shorter
    }
  return stringResource(note, kilometers(found.wantedMeters))
}

/** The arrow of "Show less", turned to the side, for the suggestion before or after. */
@Composable
private fun StepButton(label: String, back: Boolean, enabled: Boolean, onClick: () -> Unit) {
  NamedAction(label) {
    IconButton(onClick = onClick, enabled = enabled) {
      Icon(
        painterResource(R.drawable.ic_expand),
        contentDescription = label,
        modifier = Modifier.size(28.dp).rotate(if (back) 90f else -90f),
      )
    }
  }
}

@Composable
private fun CloseRoundTrips(viewModel: AppViewModel) {
  IconAction(
    stringResource(R.string.round_trip_close),
    R.drawable.ic_remove,
    viewModel::closeRoundTrips,
  )
}

private fun kilometers(meters: Int) = "${meters / 1000} km"
