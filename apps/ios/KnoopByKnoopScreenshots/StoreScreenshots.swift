import CoreLocation
import XCTest

/// Takes the five store screenshots of the iPhone app in one language, see `store-screenshots`:
/// the demo route planned, navigating, its waypoint list, a tapped place and dark mode. The
/// language comes from `SCREENSHOT_LANGUAGE` (e.g. `de`), passed by the workflow as
/// `TEST_RUNNER_SCREENSHOT_LANGUAGE`; the clock is set by the workflow before the run. The
/// screenshots are attachments named `<n>-<name>`, copied out of the result bundle.
/// `testDuoScreenshots` takes the three of the iPhone Duo the same way, on its own simulator.
final class StoreScreenshots: XCTestCase {

  private let repository = URL(fileURLWithPath: #filePath)
    .deletingLastPathComponent().deletingLastPathComponent().deletingLastPathComponent()
    .deletingLastPathComponent()

  private var language: String {
    ProcessInfo.processInfo.environment["SCREENSHOT_LANGUAGE"] ?? "en"
  }

  /// The values of `fastlane/screenshots/demo.env`.
  private lazy var demo: [String: String] = {
    let text = (try? String(
      contentsOf: repository.appendingPathComponent("fastlane/screenshots/demo.env"), encoding: .utf8))
      ?? ""
    var values: [String: String] = [:]
    for line in text.split(separator: "\n") where !line.hasPrefix("#") && line.contains("=") {
      let parts = line.split(separator: "=", maxSplits: 1)
      values[String(parts[0])] = parts[1].trimmingCharacters(in: CharacterSet(charactersIn: "\""))
    }
    return values
  }()

  private var routeFile: URL {
    repository.appendingPathComponent("fastlane/screenshots/demo-route.knoop")
  }

  override func setUp() {
    continueAfterFailure = false
  }

  func testScreenshots() throws {
    let positions = try XCTUnwrap(demo["RIDE_POSITIONS"]).split(separator: " ").map(location)
    let placeSearch = try XCTUnwrap(demo["PLACE_SEARCH"])
    let placeName = try XCTUnwrap(demo["PLACE_NAME"])
    XCUIDevice.shared.location = XCUILocation(location: positions[0])

    let app = launch(appearance: "light")

    // 1: the planned route with the panel. Opened twice: on the first start the app shows the
    // position, which can come after the route was fitted.
    openRoute(app)
    openRoute(app)
    shot(app, "1-route")

    // 3: the waypoint list, with the panel pulled up.
    let length = app.staticTexts["11 km"].firstMatch
    XCTAssertTrue(length.waitForExistence(timeout: 30))
    // Dragged from the route's length, which is on the panel; above it is the map. Again if the
    // waypoint list does not show, e.g. when the drag was taken for a tap.
    // A waypoint's row, read e.g. as "Start, Kinderdijk".
    let row = app.staticTexts.matching(NSPredicate(format: "label CONTAINS %@", "Kinderdijk")).firstMatch
    for _ in 0..<3 {
      length.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.5))
        .press(
          forDuration: 0.2,
          thenDragTo: app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.1)))
      if row.waitForExistence(timeout: 3) && row.isHittable { break }
    }
    XCTAssertTrue(row.exists && row.isHittable, "no waypoint list")
    pause(2)
    shot(app, "3-waypoints")

    // 2: navigating between 03 and 21, started on the route nearby. Started again, so the panel is
    // down: on an iPhone, Navigate is over the map, where the pulled-up panel covers it and takes
    // the tap.
    app.terminate()
    let rider = launch(appearance: "light")
    openRoute(rider)
    startNavigating(rider, along: positions)
    ridingShot(along: positions, "2-navigate")
    rider.buttons["stop"].firstMatch.tap()
    pause(2)

    // 4: a highlighted place, found by search so the map centres on it, then tapped. Started
    // again, so the panel is down and the map's buttons, the search among them, show.
    rider.terminate()
    let planner = launch(appearance: "light")
    openRoute(planner)
    // The public search service may be slow or busy; searched again up to three times.
    let result = planner.staticTexts.matching(NSPredicate(format: "label BEGINSWITH %@", placeName))
      .element(boundBy: 0)
    for _ in 0..<3 {
      let field = planner.textFields["searchField"].firstMatch
      if !field.exists {
        // A UIKit button in the map's glass group, which XCUITest does not list as a button.
        planner.descendants(matching: .any).matching(identifier: "search").firstMatch.tap()
        XCTAssertTrue(field.waitForExistence(timeout: 10), "no search field")
      }
      field.tap()
      if let typed = field.value as? String, !typed.isEmpty, typed != field.placeholderValue {
        field.typeText(String(repeating: XCUIKeyboardKey.delete.rawValue, count: typed.count))
      }
      // Searched once with Return, so the public search service gets few requests.
      field.typeText(placeSearch + "\n")
      if result.waitForExistence(timeout: 30) { break }
      pause(10)
    }
    XCTAssertTrue(result.exists, "\(placeName) not found by search")
    result.tap()
    pause(3)
    // The map centres the hit in the part of the screen above the panel, about halfway down.
    planner.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.52)).tap()
    // The place's card, not a spot's: both offer "Add to route".
    let card = planner.staticTexts.matching(NSPredicate(format: "label BEGINSWITH %@", placeName))
      .element(boundBy: 0)
    XCTAssertTrue(card.waitForExistence(timeout: 10), "no card for \(placeName)")
    XCTAssertTrue(planner.buttons["addToRoute"].firstMatch.exists, "no place card")
    shot(planner, "4-place")

    // 5: the planned route in dark mode.
    planner.terminate()
    let dark = launch(appearance: "dark")
    openRoute(dark)
    shot(dark, "5-dark")
  }

  /// Starts navigating on the route between 03 and 21 by starting nearby, and moves along it to the
  /// screenshot's spot.
  private func startNavigating(_ app: XCUIApplication, along positions: [CLLocation]) {
    for position in positions {
      XCUIDevice.shared.location = XCUILocation(location: position)
      pause(1)
    }
    // The question needs the courses and a fresh position, which a fresh install may not have yet:
    // navigation then starts towards the start, and is stopped to ask again.
    var asked = false
    for _ in 0..<5 {
      for position in positions {
        XCUIDevice.shared.location = XCUILocation(location: position)
        pause(1)
      }
      app.buttons["navigate"].firstMatch.tap()
      allowSystemAlert()
      let nearby = app.buttons["startNearby"].firstMatch
      if nearby.waitForExistence(timeout: 15) {
        nearby.tap()
        // The system asks for notifications once navigation runs.
        allowSystemAlert()
        asked = true
        break
      }
      let stop = app.buttons["stop"].firstMatch
      if stop.exists { stop.tap() }
      pause(20)
    }
    XCTAssertTrue(asked, "no question to start nearby")
    pause(3)
    noClosedFerry(app)
    XCTAssertTrue(app.buttons["stop"].firstMatch.waitForExistence(timeout: 30))
    ride(along: positions)
  }

  /// Moves the rider along `positions`, about 30 m every 4 seconds: at 2 seconds they would ride
  /// 15 m/s, where the app takes a position for a jump and shows no riding direction.
  private func ride(along positions: [CLLocation]) {
    for position in positions {
      XCUIDevice.shared.location = XCUILocation(location: position)
      pause(4)
    }
  }

  /// Attaches the screenshot while navigating: once the map has loaded, the rider moves again, as the
  /// app shows a rider standing for 10 seconds without a direction. Fails without the arrow.
  private func ridingShot(along positions: [CLLocation], _ name: String) {
    _ = settledScreenshot()
    for _ in 0..<3 {
      ride(along: positions)
      let screenshot = XCUIScreen.main.screenshot()
      if showsRiderArrow(screenshot) {
        attach(screenshot, name)
        return
      }
    }
    XCTFail("no arrow for the rider")
  }

  /// Whether the map shows the rider's arrow, by its system blue, which neither the ridden line nor
  /// anything else on the screen has. The dot of a standing rider is hidden by the start's flag.
  private func showsRiderArrow(_ screenshot: XCUIScreenshot) -> Bool {
    guard let image = screenshot.image.cgImage, let space = CGColorSpace(name: CGColorSpace.sRGB)
    else { return false }
    let width = image.width
    let height = image.height
    var pixels = [UInt8](repeating: 0, count: width * height * 4)
    let drawn = pixels.withUnsafeMutableBytes { buffer in
      guard
        let context = CGContext(
          data: buffer.baseAddress, width: width, height: height, bitsPerComponent: 8,
          bytesPerRow: width * 4, space: space, bitmapInfo: CGImageAlphaInfo.noneSkipLast.rawValue)
      else { return false }
      context.draw(image, in: CGRect(x: 0, y: 0, width: width, height: height))
      return true
    }
    guard drawn else { return false }
    var found = 0
    for pixel in stride(from: 0, to: pixels.count, by: 4)
    where pixels[pixel] < 6 && abs(Int(pixels[pixel + 1]) - 136) < 6 && pixels[pixel + 2] > 249 {
      found += 1
    }
    return found >= 100
  }

  /// The three iPhone Duo screenshots in one language, see `store-screenshots` "Screenshots on the
  /// iPhone Duo": the inner screen, opened by the hinge and held wide, with the side panel beside the
  /// map. Attached as `duo-<n>-<name>`, in the panel's own orientation; the workflow turns them upright.
  func testDuoScreenshots() throws {
    let positions = try XCTUnwrap(demo["RIDE_POSITIONS"]).split(separator: " ").map(location)
    XCUIDevice.shared.orientation = .portrait
    try openHinge()
    pause(5)
    XCUIDevice.shared.location = XCUILocation(location: positions[0])

    let app = launch(appearance: "light")
    openRoute(app)
    openRoute(app)
    sidePanel(app)
    shot(app, "duo-1-route")

    startNavigating(app, along: positions)
    ridingShot(along: positions, "duo-2-navigate")
    app.buttons["stop"].firstMatch.tap()
    pause(2)

    app.terminate()
    let dark = launch(appearance: "dark")
    openRoute(dark)
    sidePanel(dark)
    shot(dark, "duo-3-dark")
  }

  /// Opens the iPhone Duo fully: `XCUIDevice.hinge` (XCUIAutomation, Xcode 27.3) at π. Looked up by
  /// name, so the screenshot target still builds with older Xcodes, which lack it.
  private func openHinge() throws {
    let device = XCUIDevice.shared
    let hinge = try XCTUnwrap(
      device.responds(to: NSSelectorFromString("hinge")) ? device.value(forKey: "hinge") as? NSObject : nil,
      "no hinge: needs an iPhone Duo and Xcode 27.3 or newer")
    hinge.setValue(CGFloat.pi, forKey: "angle")
  }

  /// Fails unless the side panel shows beside the map: the waypoint list, which the sheet only shows
  /// when pulled up, is there without a drag.
  private func sidePanel(_ app: XCUIApplication) {
    let row = app.staticTexts.matching(NSPredicate(format: "label CONTAINS %@", "Kinderdijk")).firstMatch
    XCTAssertTrue(row.waitForExistence(timeout: 30) && row.isHittable, "no side panel")
  }

  /// Allows the system's question shown now, e.g. for notifications on the first Navigate, by its
  /// second button, Allow, in any language.
  private func allowSystemAlert() {
    let alert = XCUIApplication(bundleIdentifier: "com.apple.springboard").alerts.firstMatch
    guard alert.waitForExistence(timeout: 5), alert.buttons.count > 1 else { return }
    alert.buttons.element(boundBy: 1).tap()
  }

  private func launch(appearance: String) -> XCUIApplication {
    let app = XCUIApplication()
    app.launchArguments = [
      "-language", language, "-AppleLanguages", "(\(language))", "-appearance", appearance,
    ]
    app.launch()
    return app
  }

  /// Opens the demo route as from a file, with the map fitted to it and the panel down.
  private func openRoute(_ app: XCUIApplication) {
    app.open(routeFile)
    XCTAssertTrue(app.buttons["navigate"].firstMatch.waitForExistence(timeout: 180), "no route")
    // The map along the route is loaded after the route shows.
    pause(10)
  }

  /// Fails with the question's text when Navigate asks about a closed ferry, see
  /// `store-screenshots` "Closed ferry".
  private func noClosedFerry(_ app: XCUIApplication) {
    if app.staticTexts["closedFerry"].exists {
      let texts = app.staticTexts.allElementsBoundByIndex.map(\.label).joined(separator: " ")
      XCTFail("a ferry of the demo route is closed at the screenshots' moment: \(texts)")
    }
  }

  /// Waits until the screen stops changing (map tiles loaded): three equal screenshots 3 s apart,
  /// at most 90 seconds, then attaches it.
  private func shot(_ app: XCUIApplication, _ name: String) {
    attach(settledScreenshot(), name)
  }

  private func settledScreenshot() -> XCUIScreenshot {
    var previous = Data()
    var same = 0
    var screenshot = XCUIScreen.main.screenshot()
    for _ in 0..<30 {
      pause(3)
      screenshot = XCUIScreen.main.screenshot()
      let current = screenshot.pngRepresentation
      same = current == previous ? same + 1 : 0
      if same >= 2 { break }
      previous = current
    }
    return screenshot
  }

  private func attach(_ screenshot: XCUIScreenshot, _ name: String) {
    let attachment = XCTAttachment(screenshot: screenshot)
    attachment.name = name
    attachment.lifetime = .keepAlways
    add(attachment)
  }

  private func location(_ text: Substring) -> CLLocation {
    let parts = text.split(separator: ",").compactMap { Double($0) }
    return CLLocation(latitude: parts[0], longitude: parts[1])
  }

  private func pause(_ seconds: Double) {
    Thread.sleep(forTimeInterval: seconds)
  }
}
