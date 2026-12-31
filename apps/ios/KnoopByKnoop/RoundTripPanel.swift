import KnoopByKnoopCore
import SwiftUI

/// The panel while choosing a round trip from the start: the lengths, and the suggestion shown on
/// the map with its distance, time and knots, see `map-planning` "Round trip from a length",
/// "Choosing a suggested round trip" and "No fitting round trip".
struct RoundTripPanel: View {

  let choice: RoundTripChoice
  @ObservedObject var model: AppModel
  @Environment(\.dynamicTypeSize) private var dynamicTypeSize

  var body: some View {
    VStack(alignment: .leading, spacing: 10) {
      if let found = choice.found, let description = found.description {
        lengths
        suggestion(found, description)
      } else {
        HStack(alignment: .top) {
          VStack(alignment: .leading, spacing: 2) {
            title.font(.title2.bold())
            Group {
              if let found = choice.found {
                Text("No round trip of about \(Self.kilometers(found.wantedMeters)) from here.")
              } else {
                Text("How far would you like to go?")
              }
            }
            .font(.callout)
            .foregroundStyle(.secondary)
          }
          .fixedSize(horizontal: false, vertical: true)
          Spacer(minLength: 8)
          close
        }
        lengths
      }
    }
    .onChange(of: spoken) { _, spoken in
      if let spoken { UIAccessibility.post(notification: .announcement, argument: spoken) }
    }
  }

  private var title: Text {
    let start = choice.session.waypoints.first
    let name = start.flatMap { $0.ref.isEmpty ? $0.routePoint?.placeName : $0.ref }
    return name.map { Text("Round trip from \($0)") } ?? Text("Round trip")
  }

  private var meters: [Int] {
    RoundTripsKt.roundTripLengths(network: choice.session.network).map { $0.intValue }
  }

  /// A segmented control, or buttons below each other where its text would not grow.
  @ViewBuilder private var lengths: some View {
    if dynamicTypeSize.isAccessibilitySize {
      LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 8) {
        ForEach(meters, id: \.self) { meters in
          let selected = choice.wantedMeters == meters
          Button { model.chooseRoundTripLength(meters) } label: {
            Text(verbatim: Self.kilometers(meters))
              .lineLimit(1)
              .minimumScaleFactor(0.5)
              .frame(maxWidth: .infinity)
          }
          .buttonStyle(.bordered)
          .tint(selected ? .actionIconGreen : .secondary)
          .accessibilityAddTraits(selected ? .isSelected : [])
        }
      }
    } else {
      Picker(
        "Length",
        selection: Binding<Int?>(
          get: { choice.wantedMeters }, set: { if let meters = $0 { model.chooseRoundTripLength(meters) } })
      ) {
        ForEach(meters, id: \.self) { Text(verbatim: Self.kilometers($0)).tag(Int?.some($0)) }
      }
      .pickerStyle(.segmented)
    }
  }

  @ViewBuilder private func suggestion(_ found: FoundRoundTrips, _ description: RouteDescriptionComplete) -> some View {
    // Below each other where they do not fit next to each other, at large text sizes.
    ViewThatFits(in: .horizontal) {
      HStack {
        summary(description)
        Spacer(minLength: 8)
        position(found, description)
      }
      VStack(alignment: .leading, spacing: 8) {
        summary(description)
        position(found, description)
      }
    }
    if let note = lengthNote(found) {
      Text(verbatim: note)
        .font(.callout)
        .foregroundStyle(.secondary)
        .fixedSize(horizontal: false, vertical: true)
    }
    RouteKnots(description: description)
    HStack(spacing: 8) {
      Button { model.takeRoundTrip() } label: {
        Text("Take this one").lineLimit(1).minimumScaleFactor(0.5).frame(maxWidth: .infinity)
      }
      .buttonStyle(.borderedProminent)
      .buttonBorderShape(.capsule)
      .tint(.actionGreen)
      close
    }
  }

  private func summary(_ description: RouteDescriptionComplete) -> some View {
    VStack(alignment: .leading, spacing: 0) {
      Text(description.distance).font(.title2.bold()).lineLimit(1)
      Text(description.duration).font(.caption).foregroundStyle(.secondary).lineLimit(1)
    }
  }

  private func position(_ found: FoundRoundTrips, _ description: RouteDescriptionComplete) -> some View {
    HStack(spacing: 8) {
      if found.suggestions.count > 1 {
        IconAction(title: "Previous round trip", systemImage: "chevron.left") { model.stepRoundTrip(-1) }
          .disabled(found.shown == 0)
      }
      Text("\(found.shown + 1) of \(found.suggestions.count)")
        .font(.callout.weight(.medium))
        .monospacedDigit()
        .lineLimit(1)
      if found.suggestions.count > 1 {
        IconAction(title: "Next round trip", systemImage: "chevron.right") { model.stepRoundTrip(1) }
          .disabled(found.shown == found.suggestions.count - 1)
      }
    }
  }

  private var close: some View {
    IconAction(title: "Close round trips", systemImage: "xmark") { model.closeRoundTrips() }
  }

  /// Announced by VoiceOver when it changes, as the focus stays on the button just used.
  private var spoken: String? {
    guard let found = choice.found else { return nil }
    guard let description = found.description else {
      return String(
        localized: "No round trip of about \(Self.kilometers(found.wantedMeters)) from here.", bundle: AppLanguage.bundle)
    }
    let position = String(localized: "\(found.shown + 1) of \(found.suggestions.count)", bundle: AppLanguage.bundle)
    return ([position, description.distance] + [lengthNote(found)].compactMap { $0 }).joined(separator: ", ")
  }

  /// How the suggestion shown misses the wanted length, `nil` if it fits it.
  private func lengthNote(_ found: FoundRoundTrips) -> String? {
    guard let suggestion = found.suggestion, !suggestion.fits else { return nil }
    let wanted = Self.kilometers(found.wantedMeters)
    if found.suggestions.count == 1 {
      return String(localized: "The closest to \(wanted) from here.", bundle: AppLanguage.bundle)
    }
    return Int(suggestion.lengthMeters) > found.wantedMeters
      ? String(localized: "Longer than \(wanted).", bundle: AppLanguage.bundle)
      : String(localized: "Shorter than \(wanted).", bundle: AppLanguage.bundle)
  }

  private static func kilometers(_ meters: Int) -> String { "\(meters / 1000) km" }
}
