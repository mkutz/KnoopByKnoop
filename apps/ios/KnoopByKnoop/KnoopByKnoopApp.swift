import KnoopByKnoopCore
import SwiftUI

@main
struct KnoopByKnoopApp: App {

  @UIApplicationDelegateAdaptor private var appDelegate: AppDelegate
  @StateObject private var model = AppModel()
  @Environment(\.scenePhase) private var scenePhase
  @AppStorage(AppLanguage.storageKey) private var language = "system"

  init() {
    Navigator.shared.endLeftoverSession()
    BaseMapRequests.install()
    AppLanguage.lookUpVoice()
    KotlinHeap_iosKt.keepKotlinHeapTight()
  }

  var body: some Scene {
    WindowGroup {
      PlannerView(model: model)
      .tint(.knoopGreen)
      // Light or dark as chosen in the info sheet, also the status bar.
      .appAppearance()
      .onAppear { appDelegate.downloads = model.downloads }
      // Route files from Files, mail, messengers or AirDrop, see `route-sharing` "Open a route file".
      .onOpenURL { url in model.openRouteFile(at: url) }
      // The app's messages are shown by `PlannerView`, from the view on top, see `MessageAlert`.
      // The language chosen in the info sheet applies right away, see `app-languages` "Language
      // setting".
      .onChange(of: language) {
        AppLanguage.store()
        AppLanguage.lookUpVoice()
        model.languageChanged()
      }
      // While the app is visible, the navigation samples live, see `knot-navigation`. Back in the
      // app, a voice may have been added in the settings, see `app-languages` "Voice looked up
      // ahead".
      .onChange(of: scenePhase) { _, phase in
        Navigator.shared.visible = phase == .active
        if phase == .active { AppLanguage.lookUpVoice() }
      }
    }
  }
}

/// Hands the system's background download events to the downloads, see `NetworkDownloads`.
final class AppDelegate: NSObject, UIApplicationDelegate {

  var downloads: NetworkDownloads?

  /// Closing the app while navigating ends navigation, so the location indicator and the Live
  /// Activity go away right then, see `knot-navigation` "Closing the app while navigating".
  func applicationWillTerminate(_ application: UIApplication) {
    MainActor.assumeIsolated { Navigator.shared.stopBeforeTermination() }
  }

  func application(
    _ application: UIApplication, handleEventsForBackgroundURLSession identifier: String,
    completionHandler: @escaping () -> Void
  ) {
    if identifier == NetworkDownloads.sessionIdentifier {
      downloads?.backgroundCompletionHandler = completionHandler
      downloads?.reconnect()
    } else {
      completionHandler()
    }
  }
}
