import KnoopByKnoopCore
import SwiftUI
import os

private let searchLog = Logger(subsystem: "com.knoopbyknoop", category: "Search")

/// The map with the network, the network switch and the place search, next to the panel with the
/// waypoints, which also shows the info, see `map-planning`, `network-sync` and `place-search`. In
/// portrait, the panel is a sheet over the map, with the search right above it; in landscape and on
/// screens at least 600 points wide, it is shown next to the map, with the search at the bottom of
/// the map.
struct PlannerView: View {

  @ObservedObject var model: AppModel
  @ObservedObject private var navigator = Navigator.shared
  @State private var pendingNetwork: IndexedNetworkType?
  @State private var showInfo = false
  /// Whether places useful on a ride are highlighted, see `map-planning` "Switch for places on the map".
  @AppStorage("places") private var places = true
  @State private var detent: PresentationDetent = smallestDetent
  /// The height of the summary and the actions, the knots and the switch while planning, with their
  /// padding, see `planningDetent`.
  @State private var summaryHeight: CGFloat = 0
  /// How far the sheet reaches up from the bottom of the screen, on every frame of its move. Not
  /// observed here, only by the attribution: as this view's state, every frame redrew the planner,
  /// the map and the waypoints, which made the sheet stutter on the iPhone.
  @State private var sheet = SheetHeight()
  /// The sheet's height once it has come to rest, for the map's buttons.
  @State private var restingSheetHeight: CGFloat = 0
  /// The height of the number to follow and the progress strip while navigating, see
  /// `navigationDetent`.
  @State private var navigationHeight: CGFloat = 0
  /// The text size `navigationHeight` was measured at, and whether a junction picture was shown:
  /// another one gives the navigation part another height, also a lower one, so it is measured anew.
  @State private var navigationHeightKey: NavigationHeightKey?
  /// The attribution's height above the search, see `searchOverlay`.
  @State private var attributionHeight: CGFloat = 0
  /// The tap note's height, so the map's buttons stand on it, see `map-planning` "Map buttons in
  /// groups".
  /// Whether the place search is open in the panel, see `place-search` "Search while typing".
  @State private var searching = false
  /// The sheet's height before the search opened, to go back to when it closes.
  @State private var detentBeforeSearch: PresentationDetent?

  private static let smallestDetent = PresentationDetent.height(170)

  /// The smallest sheet while planning: at least the summary and the actions, which are below it at
  /// large text sizes, see `map-planning` "Route summary at large text sizes". The 24 points are the
  /// space above the summary.
  /// Whether the planning height is taller than the sheet's medium height, half the screen.
  private func planningAboveMedium(_ screen: GeometryProxy) -> Bool {
    let fullHeight = screen.size.height + screen.safeAreaInsets.top + screen.safeAreaInsets.bottom
    return navigationDetent == nil && summaryHeight + 34 > fullHeight / 2
  }

  private var planningDetent: PresentationDetent {
    // Plus the home indicator's area, which the sheet's content ends above.
    summaryHeight + 34 > 170 ? .height((summaryHeight + 34).rounded(.up)) : Self.smallestDetent
  }

  /// While navigating, the sheet's smallest height: the number to follow and the whole strip, see
  /// `knot-navigation` "Panel height while navigating". Rounded up, so a relayout does not move the
  /// sheet by fractions of a point.
  private var navigationDetent: PresentationDetent? {
    guard navigator.state != nil, navigationHeight > 0 else { return nil }
    return .height(navigationHeight.rounded(.up))
  }

  /// Whether an on-screen keyboard covers the bottom of the screen. Its safe area counts as the
  /// bottom inset, which is at most the home indicator's 34 points without one. A hardware keyboard
  /// brings up no on-screen keyboard, or only a small bar, so the search stays above the sheet.
  private static func keyboardShown(_ screen: GeometryProxy) -> Bool {
    screen.safeAreaInsets.bottom > 100
  }

  var body: some View {
    GeometryReader { geometry in
      // The keyboard's safe area counts as height, so the keyboard does not turn portrait into
      // landscape on small phones. A screen at least 600 points wide counts as landscape also in
      // portrait, e.g. the unfolded inner screen of the iPhone Duo, see `map-planning` "Landscape
      // layout".
      let landscape =
        geometry.size.width > geometry.size.height + geometry.safeAreaInsets.bottom
        || geometry.size.width >= 600
      let keyboardShown = Self.keyboardShown(geometry)
      // The map stays the first view of this stack in both orientations, so rotating keeps it,
      // with its position, instead of creating a new one.
      HStack(spacing: 0) {
        content(landscape: landscape, keyboardShown: keyboardShown, screen: geometry)
        if landscape {
          Divider()
          panel
            .environment(\.besidePanel, true)
            .frame(width: min(380, geometry.size.width * 0.4))
            .background(Color(.systemBackground))
            // Navigate and Stop at the panel's bottom right, for the right thumb, see `map-planning`
            // "Clear actions in the planner panel"; not over the search, the info or a question.
            .overlay(alignment: .bottomTrailing) {
              if let mainAction, !searching, !showInfo, model.ferryDetour == nil {
                MainActionButton(action: mainAction).padding(16)
              }
            }
        }
      }
      // Without the sheet, the messages are shown from here.
      .modifier(MessageAlert(model: model, active: landscape))
      // Presented from here, outside the switch between map and loading view: a sheet attached to
      // a view that is replaced, e.g. while the other knot network loads, is dismissed for good.
      .sheet(isPresented: .constant(!landscape)) {
        panel
          // The keyboard covers the sheet while typing in the search above it; without this, the
          // sheet's content moved up and reported the keyboard as part of the sheet's height.
          .ignoresSafeArea(.keyboard)
          // The sheet's content ends above the home indicator; the sheet itself does not.
          .onGeometryChange(for: CGFloat.self) { $0.size.height + $0.safeAreaInsets.bottom } action: {
            height in
            sheet.live = height
            sheet.settle?.cancel()
            sheet.settle = Task {
              try? await Task.sleep(for: .milliseconds(120))
              if !Task.isCancelled, restingSheetHeight != height { restingSheetHeight = height }
            }
          }
          .presentationDetents(
            [navigationDetent ?? planningDetent, .medium, .large], selection: $detent
          )
          // While searching, a touch on the places found that moves a little scrolls them instead
          // of dragging the sheet, which swallowed taps on the phone.
          .presentationContentInteraction(searching ? .scrolls : .automatic)
          // The map stays usable and undimmed below the sheet up to half the screen, or up to the
          // planning height if that is taller, as at the largest text sizes: above the heights
          // given here, the system swallowed the first tap on the map and its buttons and pulled
          // the sheet down, see `place-search` "Search at the largest text size".
          .presentationBackgroundInteraction(
            .enabled(upThrough: planningAboveMedium(geometry) ? planningDetent : .medium))
          .interactiveDismissDisabled()
          // A sheet keeps the system's appearance unless told otherwise.
          .appAppearance()
          // From the sheet while it is shown: presented from below it, the dialog dismissed the
          // sheet for good, as the sheet is never presented again.
          .modifier(MessageAlert(model: model, active: !landscape))
      }
      // Half the screen while asking about a closed ferry, so the question fits and the way around
      // shows above it.
      .onChange(of: model.ferryDetour != nil) { _, asking in
        if !landscape { detent = asking ? .medium : planningDetent }
      }
      // The sheet comes down, so the suggested round trips show on the map.
      .onChange(of: model.roundTrips != nil) { _, choosing in
        if choosing && !landscape && !searching { detent = planningDetent }
      }
      // The keyboard covers the smallest sheet, but not a higher one, which would hide the field.
      .onChange(of: keyboardShown) { _, shown in
        if shown && !landscape && !searching { detent = planningDetent }
      }
      // Starting navigation brings the sheet to the navigation height whatever its height was, and
      // ending it brings it back to the smallest planning height.
      // A sheet the rider pulled up stays up when the navigation height changes, e.g. off route.
      .onChange(of: navigationDetent) { previous, navigation in
        if previous == nil || navigation == nil || detent == previous {
          detent = navigation ?? planningDetent
        }
      }
      // A sheet at its smallest stays there when that height changes.
      .onChange(of: planningDetent) { previous, planning in
        if detent == previous { detent = planning }
      }
    }
    .onAppear { DebugTiming.start() }
    // The display stays on while navigating with the app open, see `knot-navigation` "Display on
    // while navigating in the app"; iOS applies it only while the app is active.
    .onChange(of: navigator.state != nil, initial: true) { _, navigating in
      UIApplication.shared.isIdleTimerDisabled = navigating
      if !navigating { navigationHeight = 0 }
    }
    // No search once Navigate was chosen, see `map-planning` "Planning tools close on Navigate".
    .onChange(of: model.findingStart) { _, finding in
      if finding && searching { closeSearch() }
    }
  }

  /// The waypoints, or the info. The info and the confirmation are shown in the panel itself: while
  /// the panel is a sheet, anything presented from the view behind it is not reliably shown and
  /// dismisses the sheet.
  private var panel: some View {
    // Pinned to the top: at the largest text sizes the content is taller than the sheet, and
    // centred it lost its top, the search field and the route's distance, under the grabber, see
    // `place-search` "Search at the largest text size".
    GeometryReader { space in
      panelStack.frame(width: space.size.width, height: space.size.height, alignment: .top)
    }
  }

  private var panelStack: some View {
    ZStack(alignment: .top) {
      panelContent
        // Kept under the search rather than rebuilt when it closes, which held up the main thread
        // for a quarter of a second on the phone.
        .opacity(searching ? 0 : 1)
        .allowsHitTesting(!searching)
        .accessibilityHidden(searching)
      if searching {
        PlaceSearchView(model: model, search: model.placeSearch, onClose: closeSearch, onPick: pick)
          .padding(.horizontal, 16)
          .padding(.top, 20)
      }
    }
  }

  private var panelContent: some View {
    Group {
      if showInfo {
        InfoSheet(model: model, onDone: { showInfo = false })
      } else if let detour = model.ferryDetour {
        // In the panel, opaque, rather than a dialog over the map, which was hard to read on it.
        FerryDetourQuestion(model: model, detour: detour)
      } else if let session = model.session, model.layers != nil, !model.loading {
        WaypointSheet(
          // The highest the navigation part was while navigating, so the sheet does not jump when
          // the header switches to the number to follow near a knot, see `knot-navigation` "Number
          // to follow"; 0 again when navigation ends.
          model: model, session: session,
          onNavigationHeight: { height, key in
            navigationHeight = navigationHeightKey == key ? max(navigationHeight, height) : height
            navigationHeightKey = key
          },
          onSummaryHeight: { summaryHeight = $0 },
          // The sheet comes down, so the knot is not hidden by it, see `knot-navigation` "Showing a
          // coming knot on the map".
          onShowKnot: { knot in
            model.showOnMap(knot)
            if let navigationDetent { detent = navigationDetent }
          },
          onSearch: navigator.state == nil && !searching ? openSearch : nil)
      } else {
        ProgressView().frame(maxWidth: .infinity, maxHeight: .infinity)
      }
    }
    .confirmationDialog(
      "Where do you want to start?",
      isPresented: Binding(
        get: { model.startChoice != nil }, set: { if !$0 { model.dismissStartChoice() } }),
      titleVisibility: .visible, presenting: model.startChoice
    ) { choice in
      // See `knot-navigation` "Start on the route nearby".
      let language = AppLanguage.current
      let nearby = MapFeatures.shared.formatDistance(meters: choice.nearbyMeters, language: language)
      let start = MapFeatures.shared.formatDistance(meters: choice.startMeters, language: language)
      Button("Start on the route nearby · \(nearby)") { model.startNearby(choice) }
        .accessibilityIdentifier("startNearby")
      if choice.start.isRoutePoint {
        Button("Ride to the start · \(start)") { model.rideToStart() }
      } else {
        Button("Ride to \(choice.start.ref) · \(start)") { model.rideToStart() }
      }
      Button("Cancel", role: .cancel) { model.dismissStartChoice() }
    } message: { _ in
      Text("You are closer to the route than to its start.")
    }
    .confirmationDialog(
      pendingNetwork == .hiking ? LocalizedStringKey("Switch to hiking?") : "Switch to cycling?", isPresented: Binding(
        get: { pendingNetwork != nil }, set: { if !$0 { pendingNetwork = nil } }), titleVisibility: .visible
    ) {
      Button("Switch", role: .destructive) {
        if let network = pendingNetwork { model.switchNetwork(network) }
        pendingNetwork = nil
      }
    } message: {
      Text("The current route will be discarded.")
    }
  }

  /// Navigate, or Stop while navigating, see `map-planning` "Clear actions in the planner panel".
  private var mainAction: MapMainAction? {
    navigator.state?.navigation != nil
      ? .stop { model.stopNavigation() }
      : model.canNavigate ? .navigate(finding: model.findingStart) { model.startNavigation() } : nil
  }

  /// The map is shown right away; the network follows when it is loaded, see `map-planning`.
  private func content(landscape: Bool, keyboardShown: Bool, screen: GeometryProxy) -> some View {
    ZStack(alignment: .top) {
      NetworkMapView(
        places: places,
        graph: model.session?.graph,
        // A suggested round trip is shown as the route will be, until it is taken or closed.
        layers: model.roundTrips?.found?.layers ?? model.layers,
        focus: model.roundTrips?.found?.suggestion?.knots ?? model.session.map(focus) ?? [],
        // A tap on the map closes the search, see `place-search` "Back above the sheet on iOS".
        onTap: { latitude, longitude, radius, point, place in
          if searching {
            closeSearch()
          } else {
            model.tap(latitude: latitude, longitude: longitude, radiusMeters: radius, at: point, place: place)
          }
        },
        online: model.online,
        initialPlace: model.initialPlace,
        onLeave: model.saveCamera,
        marker: model.marker,
        onMove: model.mapMoved,
        position: navigator.state?.position,
        nextKnot: navigator.state?.navigation?.nextKnot,
        navigating: navigator.state?.navigation != nil,
        besidePanel: landscape,
        mainAction: landscape ? nil : mainAction,
        courseAhead: navigator.state?.navigation?.courseAhead,
        arrowsAhead: navigator.state?.navigation?.arrowsAhead ?? [],
        riddenRoute: navigator.state?.navigation?.riddenRoute ?? [],
        wayToRoute: navigator.state.flatMap { state in
          state.position.flatMap { state.navigation?.wayToRoute(fix: $0) }
        },
        mapFocus: navigator.state.flatMap { state in
          state.position.flatMap { state.navigation?.mapFocus(fix: $0, guidedWay: state.guidedWay) }
        },
        guidedWay: navigator.state.flatMap { state in
          state.navigation?.guidedLines(guidedWay: state.guidedWay)
        },
        track: navigator.state?.track,
        direction: navigator.state?.direction?.doubleValue,
        myPosition: navigator.state == nil ? model.myPosition : nil,
        locating: model.locating,
        onLocate: locateAction,
        findingNearest: model.findingNearest,
        onShowNearest: showNearestAction,
        nearestKnots: model.nearestKnots,
        onSearch: navigator.state == nil && !searching ? openSearch : nil,
        // Above the sheet, or the bottom safe area in landscape, and the attribution right above it.
        bottomInset: (landscape ? screen.safeAreaInsets.bottom + 8 : restingSheetHeight) + attributionHeight + 8,
        onIdle: model.mapIdle,
        shownKnot: model.shownKnot,
        routesOpened: model.routesOpened,
        // Any tap closes the round trips, also zoomed out, see `map-planning` "Choosing a suggested
        // round trip".
        onAnyTap: model.roundTrips == nil || searching ? nil : { model.closeRoundTrips() },
        keepWhole: model.roundTrips?.found?.layers != nil,
        detour: model.ferryDetour,
        // The question is in the panel, which is at half the whole screen while asking; the map
        // reaches behind the safe areas.
        detourBottomPadding: (screen.size.height + screen.safeAreaInsets.top + screen.safeAreaInsets.bottom) * 0.5
          + attributionHeight + 8,
        offerPlace: model.offer?.offer.position,
        offerFlag: model.offer?.nameOnly != true,
        offerKind: model.offer?.offer.place?.kind,
        onOfferMoved: { point in DispatchQueue.main.async { model.offerMoved(to: point) } },
        noteAt: model.tapNote.map { GeoPoint(latitude: $0.options.knot.latitude, longitude: $0.options.knot.longitude) },
        onNoteMoved: { point in model.tapNoteMoved(to: point) }
      )
      .ignoresSafeArea()
      // Also while typing in landscape: the hits are in the side panel, see `map-planning`
      // "Landscape layout". Not while navigating: the route is fixed then, see `knot-navigation` "Switching the network
      // while navigating", and the info sheet is not needed on the ride, see `network-sync` "Info
      // sheet".
      if navigator.state == nil { networkSwitch }
      if model.layers == nil {
        // Only without bundled graphs, e.g. a debug build that was built without internet access,
        // or for the moment it takes to read the graph.
        LoadingNote(
          text: model.status.dataDate == nil && !model.online
            ? LocalizedStringKey("The knot networks need an internet connection once")
            : model.network == .hiking ? "Loading the hiking knot network…" : "Loading the cycling knot network…"
        )
        .padding(.top, notesTop)
      } else if let showing = model.showingHit {
        // Right after a hit is picked, so the app does not look frozen while the map gets there,
        // see `place-search` "Showing a far place on iOS".
        HStack(spacing: 8) {
          ProgressView()
          Text("Showing \(showing)…").font(.callout).lineLimit(1)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 6)
        .floatingBackground(in: Capsule())
        .padding(.top, notesTop)
      } else if !model.status.hasGeometry {
        CoursesNote(online: model.online).padding(.top, notesTop)
      }
      // The choices for a tapped place, at its flag and above the controls, see `map-planning`
      // "Choose a route point on the map". In the map's coordinates, which ignore the safe area.
      // A tapped spot or place being added, see "Choose a route point on the map".
      if let adding = model.addingAt {
        ProgressView()
          .position(x: adding.x, y: adding.y - 30)
          .ignoresSafeArea()
      }
      // Below the tapped knot, following it like the place card, see `map-planning` "Changing what
      // a tapped knot became".
      if let note = model.tapNote, let point = model.tapNotePoint {
        OfferPlacement(
          anchor: point,
          top: screen.safeAreaInsets.top + notesTop,
          bottom: (landscape ? screen.safeAreaInsets.bottom + 8 : restingSheetHeight) + attributionHeight + 8
        ) {
          TapNoteCard(note: note, model: model)
        }
        .ignoresSafeArea()
      }
      if let offer = model.offer {
        // Below the place, kept between the controls at the top and the sheet, and scrolled when
        // taller than that, e.g. with opening hours and contacts in a large text size. Above the
        // attribution, like the map controls.
        OfferPlacement(
          anchor: offer.point,
          top: screen.safeAreaInsets.top + notesTop,
          bottom: (landscape ? screen.safeAreaInsets.bottom + 8 : restingSheetHeight) + attributionHeight + 8
        ) {
          PlaceOfferMenu(
            canAddStop: offer.offer.canAddStop, place: offer.offer.place, nameOnly: offer.nameOnly,
            details: offer.details, addToRoute: model.addOfferToRoute)
        }
        .ignoresSafeArea()
      }
    }
    .overlay(alignment: .bottom) { searchOverlay(landscape: landscape, keyboardShown: keyboardShown, screen: screen) }
  }

  /// Just below the network switch.
  private let notesTop: CGFloat = 64

  /// The position on request, only while planning, see `map-planning` "Show my position".
  private var locateAction: (() -> Void)? {
    guard navigator.state == nil else { return nil }
    return { [model] in model.locate() }
  }

  /// The nearest knots, while planning with no knots in view, see `map-planning` "Nearest knots".
  private var showNearestAction: (() -> Void)? {
    guard navigator.state == nil, model.noKnotsInView else { return nil }
    return { [model] in model.showNearestKnots() }
  }

  /// The network switch at the top left of the map and the gear at the top right.
  private var networkSwitch: some View {
    HStack {
      IconChoices(
        selection: networkBinding,
        choices: [
          IconChoice(
            value: IndexedNetworkType.cycling, word: String(localized: "Cycling", bundle: AppLanguage.bundle),
            icon: Image(systemName: "bicycle")),
          IconChoice(
            value: IndexedNetworkType.hiking, word: String(localized: "Hiking", bundle: AppLanguage.bundle),
            icon: Image(systemName: "figure.hiking")),
        ]
      )
      .fixedSize()
      .accessibilityLabel(String(localized: "Knot network", bundle: AppLanguage.bundle))
      .padding(8)
      .floatingBackground(in: RoundedRectangle(cornerRadius: 12))
      Spacer(minLength: 8)
      // The settings on their own, at the top right, see `network-sync` "Info sheet".
      infoButton
    }
    // Without a fixed width, larger text would push the gear off a narrow phone.
    .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
    .padding(.horizontal, 12)
    .padding(.top, 8)
  }

  /// The attribution at the bottom of the map, see `AttributionOverlay`.
  @ViewBuilder private func searchOverlay(landscape: Bool, keyboardShown: Bool, screen: GeometryProxy) -> some View {
    AttributionOverlay(
      sheet: sheet, landscape: landscape,
      visible: landscape || (!searching && !keyboardShown),
      atSmallestWhilePlanning: navigator.state == nil && detent == planningDetent,
      fullHeight: screen.size.height + screen.safeAreaInsets.top + screen.safeAreaInsets.bottom,
      bottomSafeArea: screen.safeAreaInsets.bottom,
      onHeight: { attributionHeight = $0 })
  }

  /// Opens the place search in the panel, the sheet at its full height, see `place-search` "Typing
  /// on iOS".
  private func openSearch() {
    detentBeforeSearch = detent
    searching = true
    detent = .large
  }

  /// Picks a hit: the search closes at once, and the map moves to the hit once the sheet has come
  /// down, as the sheet's move would cut the map's short, see `place-search` "Back above the sheet
  /// on iOS".
  private func pick(_ hit: PlaceHit) {
    searchLog.notice("pick")
    DebugTiming.note("pick \(hit.name)")
    model.willShow(hit)
    closeSearch()
    DispatchQueue.main.asyncAfter(deadline: .now() + 0.35) { model.choose(hit) }
  }

  /// Closes the place search, the sheet back at the height it had, see `place-search` "Back above
  /// the sheet on iOS".
  private func closeSearch() {
    searching = false
    if let detentBeforeSearch { detent = detentBeforeSearch }
    detentBeforeSearch = nil
  }

  /// A round gear on glass, see `network-sync` "Info sheet", read as "Settings".
  private var infoButton: some View {
    Button {
      showInfo = true
      detent = .medium
    } label: {
      Image(systemName: "gearshape")
        .font(.system(size: 20))
        .foregroundStyle(.primary)
        .frame(width: 48, height: 48)
        .floatingBackground(in: Circle())
    }
    .buttonStyle(.plain)
    .accessibilityLabel("Settings")
  }

  /// The knots the map shows when it opens: the whole route if there is one.
  private func focus(_ session: PlanningSession) -> [Knot] {
    (session.route?.summary as? RouteSummaryComplete)?.knots ?? session.waypoints
  }

  private var networkBinding: Binding<IndexedNetworkType> {
    Binding(
      get: { model.network },
      set: { network in
        if network == model.network { return }
        if model.session?.waypoints.isEmpty ?? true { model.switchNetwork(network) } else { pendingNetwork = network }
      })
  }
}

/// The route summary and the waypoints: drag to move one, swipe to remove one.
private struct WaypointSheet: View {

  @ObservedObject var model: AppModel
  let session: PlanningSession
  @ObservedObject private var navigator = Navigator.shared
  @State private var rows: [WaypointRow] = []
  /// The exported GPX file while the share sheet shows it.
  @State private var sharedFile: SharedFile?
  /// The height of the number to follow and the progress strip while navigating, 0 otherwise, and
  /// the text size it was measured at.
  let onNavigationHeight: (CGFloat, NavigationHeightKey) -> Void
  @Environment(\.dynamicTypeSize) private var dynamicTypeSize
  /// The height of the summary and the actions, the knots and the switch while planning.
  let onSummaryHeight: (CGFloat) -> Void
  /// Shows a coming knot on the map.
  let onShowKnot: (Knot) -> Void
  /// Opens the place search, `nil` while it is open.
  var onSearch: (() -> Void)? = nil
  @Environment(\.besidePanel) private var besidePanel

  var body: some View {
    let complete = model.routeDescription as? RouteDescriptionComplete
    // While navigating, where the rider is on the route, see `knot-navigation` "Progress strip".
    let progress = navigator.state.flatMap { state in
      state.position.flatMap { state.navigation?.progress(fix: $0, guidedWay: state.guidedWay) }
    }
    VStack(alignment: .leading, spacing: 0) {
      // The header stays in place; below it, the ferries and the waypoints scroll together, see
      // `map-planning` "Long routes in the panel".
      VStack(alignment: .leading, spacing: 8) {
        if let navigation = navigator.state {
          NavigationHeader(state: navigation, geometry: navigator.geometry)
        } else {
          // The distance and time stay in one line each, with the actions below them where they do
          // not fit next to them, see `map-planning` "Route summary at large text sizes".
          Group {
            if let choice = model.roundTrips {
              RoundTripPanel(choice: choice, model: model)
            // Fewer than two waypoints, see `map-planning` "Panel before a route".
            } else if model.routeDescription is RouteDescriptionEmpty || model.routeDescription is RouteDescriptionStartOnly {
              EmptyRoute(
                description: model.routeDescription as? RouteDescriptionStartOnly,
                noKnotsInView: model.noKnotsInView, onSearch: onSearch,
                onNearest: { model.showNearestKnots() }, onRoundTrip: { model.openRoundTrips() },
                onClear: { model.clear() },
                onUndo: model.canUndo ? { model.undo() } : nil)
            } else {
              // Navigate is over the map on the sheet's edge, where Stop is while navigating, see
              // `map-planning` "Clear actions in the planner panel".
              summary.frame(maxWidth: .infinity, alignment: .leading)
            }
          }
          // Presented from the planner sheet itself: presented from the map behind it, it would
          // dismiss the sheet, see `PlannerView`.
          .sheet(item: $sharedFile) { exported in
            ShareSheet(url: exported.url)
              .presentationDetents([.medium, .large])
              .appAppearance()
          }
        }
        // While navigating, where the rider is on the route instead of the badges, see
        // `knot-navigation` "Progress strip".
        if let progress, let navigation = navigator.state?.navigation {
          ProgressPanel(progress: progress, ferries: complete?.ferries ?? [], navigation: navigation)
        } else if let complete {
          RouteKnots(description: complete)
          routeActions
          // See `map-planning` "No path data".
          if session.hasStraightLines {
            Text("The way to a chosen place is only a straight line so far, and so is its length")
              .font(.caption)
              .foregroundStyle(.secondary)
          }
        }
      }
      .padding([.horizontal, .top])
      .padding(.bottom, 8)
      // Measured for the sheet's smallest height, see `PlannerView`.
      .onGeometryChange(for: CGFloat.self) { $0.size.height } action: {
        onNavigationHeight(
          navigator.state == nil ? 0 : $0,
          NavigationHeightKey(
            typeSize: dynamicTypeSize, picture: navigator.state?.guidedWay?.junctionAhead() != nil))
        if navigator.state == nil { onSummaryHeight($0) }
      }
      // A suggestion can't be edited before it is taken.
      if model.roundTrips == nil { waypoints(complete, progress) }
    }
    .onAppear { rows = WaypointRow.rows(of: session) }
    .onChange(of: WaypointRow.rows(of: session)) { _, newRows in rows = newRows }
  }

  /// The ferries and the waypoints, or the coming knots while navigating.
  private func waypoints(_ complete: RouteDescriptionComplete?, _ progress: KnoopByKnoopCore.ProgressView?) -> some View {
    List {
      // While navigating, the ferries are on the progress strip, see `knot-navigation` "Ferries on
      // the strip".
      if let complete, !complete.ferries.isEmpty, navigator.state == nil {
        // Each ferry in its own row: a row sends taps anywhere in it to its first link, so with
        // one row for all, a ferry without a website opened the website of another.
        RouteFerries(ferries: complete.ferries, navigation: navigator.state?.navigation)
          .moveDisabled(true)
          .deleteDisabled(true)
      }
      // While navigating, the coming knots in place of the waypoints, as the route is fixed then,
      // see `knot-navigation` "Coming knots" and `map-planning` "Waypoint list with badges".
      ForEach(Array((progress?.coming ?? []).enumerated()), id: \.offset) { _, coming in
        comingRow(coming)
          .listRowInsets(EdgeInsets(top: 2, leading: 16, bottom: 2, trailing: 16))
          .listRowBackground(Color.clear)
      }
      ForEach(Array((navigator.state == nil ? rows : []).enumerated()), id: \.element.id) { index, row in
        HStack(spacing: 12) {
          KnotBadge(
            ref: row.knot.ref, role: role(index), plate: .of(row.knot.signRegion),
            place: row.knot.routePoint?.placeKind
          ).frame(width: 40)
          // A route point made from a place shows its name, see `map-planning` "Route points from a
          // place"; read with a comma, not the dot.
          // Its own text from a route file instead, see `route-sharing` "Knot texts in a route file".
          if let placeName = session.labelOf(knot: row.knot) ?? Self.placeName(of: row.knot) {
            // On a second line rather than cut off in a narrow side panel, see `map-planning`
            // "Landscape layout".
            Text(verbatim: "\(Self.roleName(role(index))) · \(placeName)").font(.callout)
              .lineLimit(besidePanel ? 2 : 1)
              .accessibilityLabel(Text(verbatim: "\(Self.roleName(role(index))), \(placeName)"))
          } else {
            Text(Self.roleName(role(index))).font(.callout)
          }
        }
        .deleteDisabled(!session.canRemoveWaypoints)
        .listRowInsets(EdgeInsets(top: 2, leading: 16, bottom: 2, trailing: 16))
        .listRowBackground(Color.clear)
      }
      .onMove { source, destination in
        guard let from = source.first else { return }
        // Show the new order at once; the route follows as soon as it is computed.
        rows.move(fromOffsets: source, toOffset: destination)
        // List counts the destination before removing the moved row.
        model.moveWaypoint(from: from, to: destination > from ? destination - 1 : destination)
      }
      .onDelete { positions in
        guard let position = positions.first else { return }
        rows.remove(atOffsets: positions)
        model.removeWaypoint(at: position)
      }
    }
    .listStyle(.plain)
    // Beside the map, the list's rows start at the panel's edge, where the sheet has its own
    // margin: in from the edge as far as the summary above, see `map-planning` "Landscape layout".
    .padding(.leading, besidePanel ? 13 : 0)
    // Beside the map, the last row scrolls clear of Navigate or Stop at the panel's bottom right.
    .contentMargins(.bottom, besidePanel ? MainActionButton.size + 32 : 0, for: .scrollContent)
    // One compact line per waypoint, as high as a touch target.
    .environment(\.defaultMinListRowHeight, 44)
    // Always editing while planning, so every waypoint shows the system's reorder grip and, where
    // allowed, its remove control, see `map-planning` "Edit the waypoint list".
    .environment(\.editMode, .constant(navigator.state == nil ? .active : .inactive))
    // So the sheet's own background shows, Liquid Glass on iOS 26 and later.
    .scrollContentBackground(.hidden)
  }

  /// A coming knot or ferry with its distance and arrival; tapping a knot shows it on the map.
  @ViewBuilder private func comingRow(_ coming: ComingKnot) -> some View {
    if let knot = coming.knot {
      Button { onShowKnot(knot) } label: { comingContent(coming) }
        .buttonStyle(.plain)
    } else {
      comingContent(coming)
    }
  }

  private func comingContent(_ coming: ComingKnot) -> some View {
    let description: String = coming.description_
    return HStack(spacing: 12) {
      comingBadge(coming).frame(width: 40)
      VStack(alignment: .leading, spacing: 2) {
        if besidePanel {
          // Beside the map, the arrival next to the distance, so the place has the row's whole
          // width below them and wraps between words, e.g. "Nieuw- / Lekkerland", see
          // `map-planning` "Landscape layout".
          HStack(alignment: .firstTextBaseline) {
            Text(coming.distance).bold()
            Spacer(minLength: 8)
            comingArrival(coming)
          }
        } else {
          Text(coming.distance).bold()
        }
        // The place a knot lies in, or what lies beyond a border, see `knot-navigation` "Coming knots".
        if let line = coming.placeName ?? coming.border {
          Text(verbatim: line).font(.callout).foregroundStyle(.secondary).lineLimit(besidePanel ? 2 : 1)
        }
      }
      if !besidePanel {
        Spacer()
        comingArrival(coming)
      }
    }
    .contentShape(Rectangle())
    .accessibilityElement(children: .ignore)
    .accessibilityLabel(Text(description))
  }

  @ViewBuilder private func comingArrival(_ coming: ComingKnot) -> some View {
    if let arrival = coming.arrival {
      let color: Color = ProgressPanel.arrivalColor(coming.state)
      Text(arrival)
        .fontWeight(coming.state == .warning ? .bold : coming.state == nil ? .regular : .medium)
        .foregroundStyle(color)
    }
  }

  @ViewBuilder private func comingBadge(_ coming: ComingKnot) -> some View {
    if coming.kind == .border {
      // A border: a dashed line across, as on a map.
      Path { path in
        path.move(to: CGPoint(x: 4, y: 12))
        path.addLine(to: CGPoint(x: 36, y: 12))
      }
      .stroke(.secondary, style: StrokeStyle(lineWidth: 3, dash: [6, 4]))
      .frame(width: 40, height: 24)
    } else if coming.knot == nil {
      FerryBadge(warning: coming.state == FerryArrivalState.warning)
    } else {
      KnotBadge(
        ref: coming.label, role: Self.role(of: coming.kind), plate: .of(coming.knot?.signRegion),
        place: coming.knot?.routePoint?.placeKind)
    }
  }

  /// The waypoint's role in the list, e.g. `Start`; keys of their own, as Stop also ends navigation.
  /// The name of the place a route point was made from, or its kind's name; for a knot the village,
  /// town or city it lies in, see `map-planning` "Waypoint list with badges"; `nil` for others.
  private static func placeName(of knot: Knot) -> String? {
    guard let point = knot.routePoint else { return knot.place?.nameIn(language: AppLanguage.current) }
    // A route point from a route file has a name but no kind.
    return point.placeName ?? point.placeKind.map { PlaceIcons.kindName($0) }
  }

  private static func roleName(_ role: KnotRole) -> String {
    switch role {
    case .start: String(localized: "waypoint.start", defaultValue: "Start", bundle: AppLanguage.bundle)
    case .end: String(localized: "waypoint.end", defaultValue: "End", bundle: AppLanguage.bundle)
    default: String(localized: "waypoint.stop", defaultValue: "Stop", bundle: AppLanguage.bundle)
    }
  }

  private static func role(of kind: ProgressMarkKind) -> KnotRole {
    switch kind {
    case .start: .start
    case .stop: .stop
    case .end: .end
    default: .passed
    }
  }

  /// Back to start with its label, Reverse, Share, Clear and Undo, each when available, in one row
  /// below the route's knots, with the download symbols at its end, see `map-planning` "Clear actions
  /// in the planner panel" and `network-sync` "Base map ready for the ride". Where the row does not
  /// fit, Back to start shows its icon only, and then the gaps narrow.
  @ViewBuilder private var routeActions: some View {
    let undo = model.canUndo && !model.navigating
    let reverse = session.canReverse && !model.navigating
    let downloads = model.baseMap != nil || model.pathData != nil
    if session.canReturnToStart || reverse || model.canShareRoute || !session.waypoints.isEmpty || undo
      || downloads
    {
      ViewThatFits(in: .horizontal) {
        actionRow(backToStartLabel: true, reverse: reverse, undo: undo)
        actionRow(backToStartLabel: false, reverse: reverse, undo: undo)
        actionRow(backToStartLabel: false, reverse: reverse, undo: undo, spacing: 4)
      }
    }
  }

  private func actionRow(backToStartLabel: Bool, reverse: Bool, undo: Bool, spacing: CGFloat = 8) -> some View {
    HStack(spacing: spacing) {
      if session.canReturnToStart {
        if backToStartLabel {
          Button("Back to start", systemImage: "arrow.uturn.backward") { model.returnToStart() }
            .buttonStyle(.bordered)
            .buttonBorderShape(.capsule)
            .tint(.actionIconGreen)
            .fixedSize()
        } else {
          IconAction(title: "Back to start", systemImage: "arrow.uturn.backward") { model.returnToStart() }
        }
      }
      if reverse {
        IconAction(title: "Reverse", systemImage: "arrow.up.arrow.down") { model.reverse() }
      }
      if model.canShareRoute {
        // The route file for Knoop by Knoop and, where it can be made, GPX for other apps, see
        // `route-sharing` "Share the route".
        Menu {
          Button("Route for Knoop by Knoop") { sharedFile = model.shareRouteFile() }
          if model.canExportGpx {
            Button("GPX for other apps") { sharedFile = model.exportGpx() }
          }
        } label: {
          Label("Share", systemImage: "square.and.arrow.up")
        }
        .labelStyle(.iconOnly)
        .buttonStyle(.bordered)
        .buttonBorderShape(.circle)
        .tint(.actionIconGreen)
      }
      if !session.waypoints.isEmpty {
        IconAction(title: "Clear", systemImage: "trash") { model.clear() }
      }
      if undo {
        IconAction(title: "Undo", systemImage: "arrow.counterclockwise") { model.undo() }
      }
      if model.baseMap != nil || model.pathData != nil {
        Spacer(minLength: 0)
        DownloadSymbols(baseMap: model.baseMap, pathData: model.pathData)
      }
    }
  }

  @ViewBuilder private var summary: some View {
    switch model.routeDescription {
    case let complete as RouteDescriptionComplete:
      VStack(alignment: .leading, spacing: 0) {
        Text(complete.distance).font(.title2.bold()).lineLimit(1)
        // The time at the assumed pace, see `map-planning` "Show the route".
        Text(complete.duration).font(.caption).foregroundStyle(.secondary).lineLimit(1)
      }
    case let unreachable as RouteDescriptionUnreachable:
      Text("No route for \(unreachable.legs.joined(separator: ", "))").font(.headline).foregroundStyle(.red)
    // Fewer than two waypoints are in `EmptyRoute`.
    default:
      EmptyView()
    }
  }

  private func role(_ index: Int) -> KnotRole {
    if session.endFirst { return .end }
    return switch index {
    case 0: .start
    case rows.count - 1: .end
    default: .stop
    }
  }
}

/// The route's knots like on the map, with the chosen waypoints standing out, in one line that
/// scrolls sideways.
struct RouteKnots: View {

  let description: RouteDescriptionComplete

  var body: some View {
    let ferryPositions = Set(description.ferries.map { Int($0.fromPosition) })
    ScrollView(.horizontal, showsIndicators: false) {
      HStack(spacing: 4) {
        ForEach(Array(description.knots.enumerated()), id: \.offset) { position, routeKnot in
          KnotBadge(
            ref: routeKnot.knot.ref, role: routeKnot.role, plate: .of(routeKnot.knot.signRegion),
            place: routeKnot.knot.routePoint?.placeKind)
          if ferryPositions.contains(position) { FerryBadge() }
        }
        // Room for the waypoints' corner symbols, which reach beyond their badges.
        .padding(.vertical, 6)
        .padding(.trailing, 6)
      }
      // Room for the larger badges of the waypoints and their rings.
      .padding(.vertical, 2)
    }
  }
}

/// The question whether to skip the next knot, below the header row, with the time left until it is
/// skipped without an answer, see `knot-navigation` "Question before skipping".
private struct SkipQuestionBanner: View {

  let question: SkipQuestion

  var body: some View {
    VStack(alignment: .leading, spacing: 8) {
      Text(question.question).font(.headline)
      // The question's time is the position's, which comes from the same clock as this one.
      TimelineView(.periodic(from: .now, by: 0.2)) { context in
        let waited = context.date.timeIntervalSince1970 * 1000 - Double(question.askedAtMillis)
        ProgressView(value: min(max(waited / Double(question.waitMillis), 0), 1))
      }
      HStack(spacing: 8) {
        Spacer()
        Button(question.keep) { Navigator.shared.answerSkip(false) }
          .buttonStyle(.bordered)
        Button(question.skip) { Navigator.shared.answerSkip(true) }
          .buttonStyle(.borderedProminent)
      }
    }
    .padding(12)
    .background(RoundedRectangle(cornerRadius: 12).fill(Color(.secondarySystemBackground)))
  }
}

/// The number to follow at the next knot as the most prominent information, with the knots as
/// badges and the distance to the next knot, and Stop, see `knot-navigation` "Number to follow".
private struct NavigationHeader: View {

  let state: NavigationState
  /// The network's courses, to tell whether the rider is on a path of the knot network off route.
  let geometry: NetworkGeometry?
  @Environment(\.colorScheme) private var colorScheme

  /// What to look for on the signs, see `knot-navigation` "Number to follow".
  private var row: HeaderRow? {
    guard let navigation = state.navigation, let position = state.position else { return nil }
    return navigation.header(
      fix: position, ridingDirection: state.direction,
      guidedWay: state.guidedWay, network: geometry)
  }

  var body: some View {
    let row = row
    // Off route and riding the wrong way, the header turns dark, light in dark mode, instead of red,
    // see `map-planning` "Light and dark appearance".
    let inverted = row is HeaderRow.WrongWay || (row as? HeaderRow.ToRoute)?.offRoute == true
    let content = HStack(alignment: .center) {
      if let row {
        HeaderRowView(row: row)
      } else {
        Text("Waiting for your position…").font(.headline)
      }
      // Stop is on the sheet's edge over the map, so the row has the sheet's whole width and the
      // next knot sits in its middle, see `map-planning` "Clear actions in the planner panel".
    }
    .frame(maxWidth: .infinity, alignment: .leading)
    VStack(alignment: .leading, spacing: 8) {
      header(content, inverted: inverted)
      // The picture of a doubtful junction close ahead, below the row, so the row keeps its height,
      // see `knot-navigation` "Picture in the app".
      if let guided = (row as? HeaderRow.ToRoute)?.guided, let picture = guided.picture {
        HStack(alignment: .center, spacing: 12) {
          JunctionPictureView(encoded: picture.encoded())
            .frame(width: 104, height: 104)
            .accessibilityHidden(true)
          if let sentence = guided.pictureSentence {
            Text(sentence).font(.headline).fixedSize(horizontal: false, vertical: true)
          }
        }
        .accessibilityElement(children: .combine)
        .accessibilityLabel(guided.pictureSentence ?? "")
      }
      if let question = state.navigation?.skipQuestion {
        SkipQuestionBanner(question: question)
      }
    }
  }

  @ViewBuilder private func header(_ content: some View, inverted: Bool) -> some View {
    if inverted {
      content
        .foregroundStyle(colorScheme == .dark ? Color.knoopInk : Color.white)
        .padding(.horizontal, 10)
        .padding(.vertical, 6)
        .background(
          RoundedRectangle(cornerRadius: 12)
            .fill(colorScheme == .dark ? Color(red: 0xE6 / 255, green: 0xE8 / 255, blue: 0xE6 / 255) : Color.knoopInk))
        .environment(\.colorScheme, colorScheme == .dark ? .light : .dark)
    } else {
      content
    }
  }
}

/// A waypoint with an identity that survives moving it, so the list animates moves correctly.
private struct WaypointRow: Equatable {
  let id: String
  let knot: Knot

  static func == (left: WaypointRow, right: WaypointRow) -> Bool { left.id == right.id }

  /// Waypoints are distinct knots, except the end of a round trip, which repeats the start.
  static func rows(of session: PlanningSession) -> [WaypointRow] {
    var seen = Set<Int64>()
    return session.waypoints.map { knot in
      let repeated = !seen.insert(knot.id).inserted
      return WaypointRow(id: repeated ? "\(knot.id)-again" : "\(knot.id)", knot: knot)
    }
  }
}

/// The choices for a tapped place, shown below its flag on the map and following it while the map
/// moves. Dismissed by tapping the map elsewhere.
/// Places the tapped place's card in the map's coordinates: its top 40 points below the place (below
/// its flag), moved up when it would reach `bottom`, never above `top`, and kept 10 points inside
/// the sides, at most as wide as the map. A card taller than the space scrolls.
private struct OfferPlacement<Card: View>: View {
  /// The map's button column with its margins: 12 to the edge, Navigate's 56 and 8 to the card.
  static var buttonColumn: CGFloat { 76 }
  let anchor: CGPoint
  let top: CGFloat
  let bottom: CGFloat
  @ViewBuilder let card: Card

  var body: some View {
    CardLayout(anchor: anchor, top: top, bottom: bottom) {
      ViewThatFits(in: .vertical) {
        card
        ScrollView { card }.scrollBounceBehavior(.basedOnSize)
          .floatingBackground(in: RoundedRectangle(cornerRadius: 14))
          .clipShape(RoundedRectangle(cornerRadius: 14))
      }
    }
  }

  private struct CardLayout: Layout {
    let anchor: CGPoint
    let top: CGFloat
    let bottom: CGFloat

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
      proposal.replacingUnspecifiedDimensions()
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
      guard let card = subviews.first else { return }
      let lowest = bounds.maxY - bottom
      let highest = bounds.minY + top
      // Left of the map's buttons, so Navigate, Stop and Recenter stay free, see `map-planning`
      // "Clear actions in the planner panel".
      let right = bounds.maxX - OfferPlacement.buttonColumn
      let size = card.sizeThatFits(
        ProposedViewSize(width: right - bounds.minX - 10, height: max(lowest - highest, 88)))
      let x = min(max(anchor.x - size.width / 2, bounds.minX + 10), right - size.width)
      let y = max(min(bounds.minY + anchor.y + 40, lowest - size.height), highest)
      card.place(at: CGPoint(x: x, y: y), anchor: .topLeading, proposal: ProposedViewSize(size))
    }
  }
}

private struct PlaceOfferMenu: View {
  let canAddStop: Bool
  /// The tapped place, shown with its icon and name, see `map-planning` "Tapping a place on the map".
  let place: MapPlace?
  /// Whether only the place's name is shown, without choices.
  let nameOnly: Bool
  /// What OpenStreetMap tells about the place, see `map-planning` "Contacts on the place card".
  let details: PlaceDetails?
  let addToRoute: () -> Void
  @Environment(\.openURL) private var openURL
  /// 240 points in the default text size, wider for larger text, up to the map's width.
  @ScaledMetric(relativeTo: .body) private var width: CGFloat = 240

  var body: some View {
    VStack(alignment: .leading, spacing: 0) {
      if let place {
        HStack(spacing: 12) {
          Image(uiImage: PlaceIcons.image(place.kind)).accessibilityHidden(true)
          Group {
            if let name = place.name { Text(verbatim: name) } else { Text(kindName(place.kindKey)) }
          }
          .font(.headline)
        }
        .frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
        .padding(.horizontal, 16)
        if let details { detailRows(details) }
        if !nameOnly { Divider() }
      }
      if !nameOnly { choices }
    }
    .frame(maxWidth: width)
    // In the map's glass, see `map-planning` "Glass on the map".
    .floatingBackground(in: RoundedRectangle(cornerRadius: 14))
  }

  /// Whether the place is open now with its opening hours, its website and its phone number, each
  /// left out when OpenStreetMap doesn't have it.
  @ViewBuilder private func detailRows(_ details: PlaceDetails) -> some View {
    if let hours = details.openingHours {
      // Kept current every minute like the ferries, see "Closing while the card is shown".
      TimelineView(.everyMinute) { context in
        let status = details.openingStatusAt(
          now: RouteFerries.ferryMoment(context.date), language: AppLanguage.current)
        HStack(alignment: .top, spacing: 12) {
          Image(systemName: "clock").foregroundStyle(.secondary).accessibilityHidden(true)
          VStack(alignment: .leading, spacing: 2) {
            if let status {
              Text(verbatim: status.text).font(.subheadline).foregroundStyle(status.open ? .green : .red)
            }
            Text(verbatim: hours).font(.footnote).foregroundStyle(.secondary)
              .fixedSize(horizontal: false, vertical: true)
          }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 16)
        .padding(.vertical, 6)
        .accessibilityElement(children: .combine)
      }
    }
    if let website = details.displayWebsite, let uri = details.websiteUri, let url = URL(string: uri) {
      detailButton("globe", website) { openURL(url) }
        .accessibilityLabel(Text("\(website), opens the website in the browser", bundle: AppLanguage.bundle))
    }
    if let phone = details.displayPhone, let uri = details.dialUri, let url = URL(string: uri) {
      // iOS asks before calling, see "Calling a hotel".
      detailButton("phone", phone) { openURL(url) }
        .accessibilityLabel(Text("\(phone), opens the phone app to call", bundle: AppLanguage.bundle))
    }
  }

  private func detailButton(_ symbol: String, _ text: String, action: @escaping () -> Void) -> some View {
    Button(action: action) {
      HStack(spacing: 12) {
        Image(systemName: symbol).accessibilityHidden(true)
        Text(verbatim: text).lineLimit(1).truncationMode(.middle)
      }
      .font(.subheadline)
      .frame(maxWidth: .infinity, minHeight: 36, alignment: .leading)
      .padding(.horizontal, 16)
    }
  }

  /// The name of a kind of place, for a place without a name of its own.
  private func kindName(_ kindKey: String) -> LocalizedStringKey {
    switch kindKey {
    case "food": return "Food and drink"
    case "supermarket": return "Supermarket"
    case "bicycle": return "Bicycle shop"
    case "railway": return "Railway station"
    case "toilets": return "Toilets"
    case "campsite": return "Campsite"
    case "lodging": return "Hotel or guest house"
    default: return "Drinking water"
    }
  }

  /// "Add to route", which adds the place as a tapped spot is added, see "Tapping a place on the
  /// map".
  private var choices: some View {
    Button(action: addToRoute) {
      Text("Add to route").frame(maxWidth: .infinity, minHeight: 44, alignment: .leading)
        .padding(.horizontal, 16)
    }
    .accessibilityIdentifier("addToRoute")
  }
}

/// The app's messages, e.g. "Your position could not be found", as a dialog shown from the view on
/// top when `active`: a dialog presented from below the planner's sheet dismisses the sheet.
private struct MessageAlert: ViewModifier {
  @ObservedObject var model: AppModel
  let active: Bool

  func body(content: Content) -> some View {
    content.alert(
      model.message ?? "",
      isPresented: Binding(get: { active && model.message != nil }, set: { if !$0 { model.message = nil } })
    ) {
      if model.messageOpensSettings {
        Button("Settings") {
          model.message = nil
          model.messageOpensSettings = false
          if let url = URL(string: UIApplication.openSettingsURLString) { UIApplication.shared.open(url) }
        }
      }
      Button("OK") {
        model.message = nil
        model.messageOpensSettings = false
      }
    }
  }
}

/// The sheet's height on every frame of its move, observed only where it must be followed live.
@MainActor
private final class SheetHeight: ObservableObject {
  @Published var live: CGFloat = 0
  /// Sets the planner's resting height once the sheet stopped moving.
  var settle: Task<Void, Never>?
}

/// The attribution at the bottom of the map: right above the sheet in portrait, following it when
/// it is dragged, and hidden while the sheet is pulled up over the map. Its own view, so following
/// the sheet redraws only this, see `SheetHeight`. The place search is in the panel, see
/// `place-search` "Search while typing".
private struct AttributionOverlay: View {

  @ObservedObject var sheet: SheetHeight
  let landscape: Bool
  /// In portrait the sheet covers the map while searching; in landscape the map stays as it is.
  let visible: Bool
  let atSmallestWhilePlanning: Bool
  let fullHeight: CGFloat
  let bottomSafeArea: CGFloat
  let onHeight: (CGFloat) -> Void

  var body: some View {
    let sheetUp = !landscape && sheet.live > fullHeight * 0.6 && !atSmallestWhilePlanning
    // This view ends at the bottom safe area, the sheet's height is measured from the screen's
    // bottom.
    let bottom = landscape ? 8 : max(sheet.live - bottomSafeArea, 0) + 8
    if !sheetUp && visible {
      HStack {
        Spacer(minLength: 0)
        Text("© OpenStreetMap contributors")
          .font(.caption2)
          // Like the network switch, so large text leaves the credit in full, on one line.
          .dynamicTypeSize(...DynamicTypeSize.xxxLarge)
          .padding(.horizontal, 6)
          .padding(.vertical, 2)
          .floatingBackground(in: Capsule())
          .onGeometryChange(for: CGFloat.self) { $0.size.height } action: { onHeight($0) }
      }
      .padding(.horizontal, 12)
      .padding(.bottom, bottom)
    }
  }
}

/// What the navigation part's height depends on besides the route: the text size, and whether a
/// junction picture shows, which makes it taller only while it does, see `knot-navigation`
/// "Picture in the app".
struct NavigationHeightKey: Equatable {
  let typeSize: DynamicTypeSize
  let picture: Bool
}

/// Navigate's question about ferries closed by the time the rider gets there, see
/// `knot-navigation` "Riding around a closed ferry".
private struct FerryDetourQuestion: View {
  @ObservedObject var model: AppModel
  let detour: FerryDetour

  var body: some View {
    ScrollView {
      VStack(alignment: .leading, spacing: 12) {
        Group {
          if detour.count > 1 {
            Text("Closed ferry \(Int(detour.number)) of \(Int(detour.count))")
          } else {
            Text("Closed ferry ahead")
          }
        }
          .font(.title3.weight(.semibold))
          .accessibilityAddTraits(.isHeader)
          .accessibilityIdentifier("closedFerry")
        ForEach(detour.warnings, id: \.self) { warning in
          Text(warning).font(.body).fixedSize(horizontal: false, vertical: true)
        }
        if detour.around == nil {
          Text("There is no way around it.").font(.body)
        }
        VStack(spacing: 10) {
          if detour.around != nil {
            Button {
              model.rideAroundFerries()
            } label: {
              Text("Ride around it · \(detour.extraDistance ?? "") longer, about \(detour.extraTime ?? "")")
                .frame(maxWidth: .infinity)
            }
            .buttonStyle(.borderedProminent)
            Button {
              model.keepFerries()
            } label: {
              Text("Keep the ferry").frame(maxWidth: .infinity)
            }
            .buttonStyle(.bordered)
          } else {
            Button {
              model.keepFerries()
            } label: {
              Text("Navigate with the ferry").frame(maxWidth: .infinity)
            }
            .buttonStyle(.borderedProminent)
          }
          Button("Cancel", role: .cancel) { model.dismissFerryDetour() }
        }
        .controlSize(.large)
        .padding(.top, 4)
      }
      .padding(.horizontal, 20)
      .padding(.top, 24)
      .padding(.bottom, 16)
    }
  }
}

/// What a tapped knot became, in one line, with the buttons start, stop and end, each previewing
/// that role with badges, the current one selected and inactive, see `map-planning`
/// "Changing what a tapped knot became". Goes away after 6 seconds, but not while VoiceOver is on.
private struct TapNoteCard: View {
  let note: TapNote
  @ObservedObject var model: AppModel
  @State private var pop: CGFloat = 0.3

  private var line: String {
    // A knot by its number, a place by its name or kind, a spot by its role alone.
    let knot = note.options.knot
    let point = knot.routePoint
    let name: String? =
      knot.ref.isEmpty ? (point?.placeName ?? point?.placeKind.map { PlaceIcons.kindName($0) }) : knot.ref
    guard let name else {
      if note.options.fromWaypoint {
        if note.options.roundTrip && note.options.role == .end {
          return String(localized: "This is the start and end", bundle: AppLanguage.bundle)
        }
        switch note.options.role {
        case .start: return String(localized: "This is the start", bundle: AppLanguage.bundle)
        case .end: return String(localized: "This is the end", bundle: AppLanguage.bundle)
        default: return String(localized: "This is a stop", bundle: AppLanguage.bundle)
        }
      }
      switch note.options.role {
      case .start: return String(localized: "Added as the start", bundle: AppLanguage.bundle)
      case .end: return String(localized: "Added as the end", bundle: AppLanguage.bundle)
      default: return String(localized: "Added as a stop", bundle: AppLanguage.bundle)
      }
    }
    // A tapped waypoint: what it is, see "Note for a tapped waypoint".
    if note.options.fromWaypoint {
      if note.options.roundTrip && note.options.role == .end {
        return String(localized: "\(name) is the start and end", bundle: AppLanguage.bundle)
      }
      switch note.options.role {
      case .start: return String(localized: "\(name) is the start", bundle: AppLanguage.bundle)
      case .end: return String(localized: "\(name) is the end", bundle: AppLanguage.bundle)
      default: return String(localized: "\(name) is a stop", bundle: AppLanguage.bundle)
      }
    }
    switch note.options.role {
    case .start: return String(localized: "\(name) added as the start", bundle: AppLanguage.bundle)
    case .end: return String(localized: "\(name) added as the end", bundle: AppLanguage.bundle)
    default: return String(localized: "\(name) added as a stop", bundle: AppLanguage.bundle)
    }
  }

  private func label(_ choice: TapChoice) -> String {
    if choice.roundTrip { return String(localized: "As a round trip", bundle: AppLanguage.bundle) }
    return switch choice.role {
    case .start: String(localized: "As the start", bundle: AppLanguage.bundle)
    case .end: String(localized: "As the end", bundle: AppLanguage.bundle)
    default: String(localized: "As a stop", bundle: AppLanguage.bundle)
    }
  }

  var body: some View {
    VStack(alignment: .leading, spacing: 8) {
      HStack(spacing: 8) {
        Text(line).font(.subheadline.weight(.semibold))
          .frame(maxWidth: .infinity, alignment: .leading)
        if note.options.remove != nil {
          Button { model.removeFromNote() } label: {
            Label(String(localized: "Remove from route", bundle: AppLanguage.bundle), systemImage: "trash")
              .labelStyle(.iconOnly)
          }
          .buttonStyle(.bordered)
          .buttonBorderShape(.capsule)
          .tint(.secondary)
        }
      }
      HStack(spacing: 6) {
        ForEach(Array(note.options.choices.enumerated()), id: \.offset) { _, choice in
          Button { model.chooseTap(choice) } label: {
            KnotPreviewRow(preview: choice.preview, highlightScale: choice.current ? pop : 1)
              .frame(maxWidth: .infinity)
          }
          .buttonStyle(.bordered)
          .buttonBorderShape(.capsule)
          .tint(choice.current ? .accentColor : .secondary)
          .overlay {
            if choice.current { Capsule().strokeBorder(Color.accentColor, lineWidth: 2) }
          }
          .allowsHitTesting(!choice.current)
          .accessibilityLabel(label(choice))
          .accessibilityAddTraits(choice.current ? .isSelected : [])
        }
      }
    }
    .padding(12)
    .frame(maxWidth: .infinity, alignment: .leading)
    // Liquid Glass like the map's other floating controls.
    .floatingBackground(in: RoundedRectangle(cornerRadius: 24))
    .task(id: note.id) {
      pop = 0.3
      withAnimation(.spring(duration: 0.5, bounce: 0.5)) { pop = 1 }
      UIAccessibility.post(notification: .announcement, argument: line)
      guard !UIAccessibility.isVoiceOverRunning else { return }
      try? await Task.sleep(for: .seconds(6))
      if !Task.isCancelled { model.dismissTapNote(id: note.id) }
    }
  }
}

/// The knots of `preview` as badges, the highlighted one larger by `highlightScale` and ringed,
/// with "…" where the route goes on.
private struct KnotPreviewRow: View {
  let preview: KnotPreview
  var highlightScale: CGFloat = 1

  var body: some View {
    // Without "…" where the button is too narrow, rather than squeezed to a dot.
    ViewThatFits(in: .horizontal) {
      row(ellipses: true)
      row(ellipses: false)
    }
    .accessibilityHidden(true)
  }

  private func row(ellipses: Bool) -> some View {
    // Room for the corner symbols, which reach beyond the badges.
    HStack(spacing: 7) {
      if ellipses && preview.moreBefore { Text("…").font(.headline).foregroundStyle(.secondary).fixedSize() }
      ForEach(Array(preview.knots.enumerated()), id: \.offset) { index, routeKnot in
        let highlighted = index == Int(preview.highlighted)
        KnotBadge(
          ref: routeKnot.knot.ref, role: routeKnot.role, plate: .of(routeKnot.knot.signRegion),
          scale: highlighted ? 0.85 : 0.66, place: routeKnot.knot.routePoint?.placeKind
        )
        // The knot the preview is about stands out by its size; the ones around it are dimmed.
        .opacity(highlighted ? 1 : 0.55)
        .scaleEffect(highlighted ? highlightScale : 1)
      }
      if ellipses && preview.moreAfter { Text("…").font(.headline).foregroundStyle(.secondary).fixedSize() }
    }
    .fixedSize()
  }
}

extension EnvironmentValues {
  /// Whether the planner panel is beside the map rather than a sheet over it, see `map-planning`
  /// "Landscape layout".
  @Entry var besidePanel = false
}

/// Navigate, or Stop while navigating, at the side panel's bottom right, as the map shows it on the
/// sheet's edge in portrait, see `map-planning` "Clear actions in the planner panel".
struct MainActionButton: View {
  let action: MapMainAction
  static let size: CGFloat = NetworkMapView.Coordinator.mainSize

  var body: some View {
    let finding: Bool
    let symbol: String
    let color: Color
    let label: LocalizedStringKey
    let identifier: String
    switch action {
    case .navigate(let busy, _):
      (finding, symbol, color, identifier) = (busy, "location.north.fill", .actionGreen, "navigate")
      label = busy ? "Finding your position" : "Navigate"
    case .stop:
      (finding, symbol, color, label, identifier) = (false, "stop.fill", .actionRed, "Stop", "stop")
    }
    return Button {
      switch action {
      case .navigate(let busy, let run): if !busy { run() }
      case .stop(let run): run()
      }
    } label: {
      ZStack {
        Circle().fill(color)
        if finding {
          ProgressView().tint(.white)
        } else {
          Image(systemName: symbol).font(.system(size: 20, weight: .bold)).foregroundStyle(.white)
        }
      }
      .frame(width: Self.size, height: Self.size)
    }
    .buttonStyle(.plain)
    .accessibilityLabel(label)
    .accessibilityIdentifier(identifier)
  }
}
