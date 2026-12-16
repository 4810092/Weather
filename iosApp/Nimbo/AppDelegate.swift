import UIKit
@preconcurrency import BackgroundTasks
import Dispatch
import NimboShared
import WidgetKit
import OSLog
@preconcurrency import WatchConnectivity

private let nimboBackgroundColor = UIColor { traits in
    if traits.userInterfaceStyle == .dark {
        return UIColor(red: 16 / 255, green: 24 / 255, blue: 32 / 255, alpha: 1)
    }
    return UIColor(red: 243 / 255, green: 247 / 255, blue: 252 / 255, alpha: 1)
}

private let nimboThemePreferenceKey = "theme_preference"
private let weatherRefreshTaskIdentifier = "uz.ganikhodjaev.weather.refresh"

private final class BackgroundRefreshState: @unchecked Sendable {
    private let lock = NSLock()
    private var completed = false
    private var refreshHandle: BackgroundRefreshHandle?

    func install(_ handle: BackgroundRefreshHandle) {
        let shouldCancel = lock.withLock {
            guard !completed else { return true }
            refreshHandle = handle
            return false
        }
        if shouldCancel {
            handle.cancel()
        }
    }

    func expire(task: BGAppRefreshTask) {
        let result: (shouldComplete: Bool, handle: BackgroundRefreshHandle?) = lock.withLock {
            guard !completed else { return (false, nil) }
            completed = true
            let handle = refreshHandle
            refreshHandle = nil
            return (true, handle)
        }
        result.handle?.cancel()
        if result.shouldComplete {
            task.setTaskCompleted(success: false)
        }
    }

    func finish(task: BGAppRefreshTask, success: Bool) {
        let shouldComplete = lock.withLock {
            guard !completed else { return false }
            completed = true
            refreshHandle = nil
            return true
        }
        if shouldComplete {
            task.setTaskCompleted(success: success)
        }
    }
}

// These factories deliberately live outside the @MainActor AppDelegate.
// A closure created inside AppDelegate inherits MainActor isolation, but the
// Kotlin background updater invokes its completion from Dispatchers.Default.
// The nonisolated outer closures may run on either queue and explicitly hop to
// MainActor before touching the BGTask lifecycle.
private func makeBackgroundRefreshExpirationHandler(
    state: BackgroundRefreshState,
    task: BGAppRefreshTask
) -> @Sendable () -> Void {
    {
        Task { @MainActor in
            state.expire(task: task)
        }
    }
}

private func makeBackgroundRefreshCompletion(
    state: BackgroundRefreshState,
    task: BGAppRefreshTask
) -> @Sendable (KotlinBoolean) -> Void {
    { result in
        let success = result.boolValue
        Task { @MainActor in
            state.finish(task: task, success: success)
        }
    }
}

// Query in layoutSubviews so UIKit observes the reservation as the hinge moves,
// including when the window itself does not change size.
@available(iOS 27.1, *)
private final class ForecastRegionObserver: UIView {
    let forecast: ForecastWindow

    init(in view: UIView, forecast: ForecastWindow) {
        self.forecast = forecast
        super.init(frame: view.bounds)
        autoresizingMask = [.flexibleWidth, .flexibleHeight]
        isUserInteractionEnabled = false
        accessibilityElementsHidden = true
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { fatalError() }

    override func layoutSubviews() {
        super.layoutSubviews()
        let safe = bounds.inset(by: safeAreaInsets)
        let divisions = reservedRegions(kind: .division, options: .includeInactive)
        guard let region = divisions.first(where: { $0.isActive }) ?? divisions.first else {
            forecast.clearDivision()
            return
        }
        let rect = region.frame
        let vertical = rect.height > rect.width
        forecast.setDivision(
            vertical: vertical,
            start: vertical ? rect.minX - safe.minX : rect.minY - safe.minY,
            end: vertical ? rect.maxX - safe.minX : rect.maxY - safe.minY,
            extent: vertical ? safe.width : safe.height,
            active: region.isActive
        )
    }
}

private func storedInterfaceStyle() -> UIUserInterfaceStyle {
    switch UserDefaults.standard.string(forKey: nimboThemePreferenceKey) {
    case "Light":
        return .light
    case "Dark":
        return .dark
    default:
        return .unspecified
    }
}

@main
@MainActor
final class AppDelegate: UIResponder, UIApplicationDelegate, WCSessionDelegate {
    private var weatherObserver: NSObjectProtocol?
    private lazy var backgroundUpdater = BackgroundWeatherUpdater(platformContext: PlatformContext())
    private let refreshLogger = Logger(subsystem: "uz.ganikhodjaev.weather", category: "BackgroundRefresh")

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        WidgetRefreshInterop.shared.install(bridge: WidgetRefreshBridgeAdapter())
        BGTaskScheduler.shared.register(
            forTaskWithIdentifier: weatherRefreshTaskIdentifier,
            using: .main
        ) { [weak self] task in
            guard let refreshTask = task as? BGAppRefreshTask else {
                task.setTaskCompleted(success: false)
                return
            }
            self?.handleBackgroundRefresh(refreshTask)
        }
        if WCSession.isSupported() {
            let session = WCSession.default
            session.delegate = self
            session.activate()
        }
        weatherObserver = NotificationCenter.default.addObserver(
            forName: Notification.Name("NimboWeatherDidUpdate"),
            object: nil,
            queue: .main
        ) { [weak self] _ in
            Task { @MainActor in
                self?.weatherDidUpdate()
            }
        }
        return true
    }

    func scheduleBackgroundRefresh() {
        let request = BGAppRefreshTaskRequest(identifier: weatherRefreshTaskIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: 60 * 60)
        do {
            try BGTaskScheduler.shared.submit(request)
            refreshLogger.info("Background refresh scheduled")
        } catch {
            refreshLogger.error("Background refresh scheduling unavailable")
        }
    }

    private func handleBackgroundRefresh(_ task: BGAppRefreshTask) {
        refreshLogger.info("Background refresh started")
        scheduleBackgroundRefresh()
        let state = BackgroundRefreshState()
        task.expirationHandler = makeBackgroundRefreshExpirationHandler(
            state: state,
            task: task
        )
        let handle = backgroundUpdater.startRefresh(
            onComplete: makeBackgroundRefreshCompletion(state: state, task: task)
        )
        state.install(handle)
    }

    private func weatherDidUpdate() {
        WidgetCenter.shared.reloadAllTimelines()
        guard WCSession.isSupported() else { return }
        let snapshot = WidgetRefreshStore.shared.readState().snapshot
        let context = snapshot?.applicationContext ?? [:]
        try? WCSession.default.updateApplicationContext(context)
    }

    nonisolated func session(
        _ session: WCSession,
        activationDidCompleteWith activationState: WCSessionActivationState,
        error: Error?
    ) {
        if activationState == .activated {
            Task { @MainActor [weak self] in
                self?.weatherDidUpdate()
            }
        }
    }

    nonisolated func sessionDidBecomeInactive(_ session: WCSession) {}

    nonisolated func sessionDidDeactivate(_ session: WCSession) {
        session.activate()
    }

    nonisolated func sessionWatchStateDidChange(_ session: WCSession) {
        Task { @MainActor [weak self] in
            self?.weatherDidUpdate()
        }
    }

    nonisolated func sessionReachabilityDidChange(_ session: WCSession) {
        guard session.isReachable else { return }
        Task { @MainActor [weak self] in
            self?.weatherDidUpdate()
        }
    }
}

@MainActor
final class SceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(
        _ scene: UIScene,
        willConnectTo session: UISceneSession,
        options connectionOptions: UIScene.ConnectionOptions
    ) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let window = UIWindow(windowScene: windowScene)
        let forecast = ForecastWindow()
        let rootViewController = MainViewControllerKt.MainViewController(window: forecast)
        let interfaceStyle = storedInterfaceStyle()
        window.overrideUserInterfaceStyle = interfaceStyle
        rootViewController.overrideUserInterfaceStyle = interfaceStyle
        rootViewController.view.backgroundColor = nimboBackgroundColor
        window.backgroundColor = nimboBackgroundColor
        window.rootViewController = rootViewController
        if #available(iOS 27.1, *) {
            let view = rootViewController.view!
            view.insertSubview(ForecastRegionObserver(in: view, forecast: forecast), at: 0)
        }
        window.makeKeyAndVisible()
        self.window = window
    }

    func sceneDidEnterBackground(_ scene: UIScene) {
        (UIApplication.shared.delegate as? AppDelegate)?.scheduleBackgroundRefresh()
    }
}
