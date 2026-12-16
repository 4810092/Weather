import SwiftUI
import WidgetKit

private struct WeatherEntry: TimelineEntry {
    let date: Date
    let state: SurfaceWeatherState

    static let placeholder = WeatherEntry(
        date: .now,
        state: .fresh(.preview(updatedAt: .now))
    )
}

private struct WeatherProvider: TimelineProvider {
    func placeholder(in context: Context) -> WeatherEntry {
        .placeholder
    }

    func getSnapshot(in context: Context, completion: @escaping (WeatherEntry) -> Void) {
        completion(readEntry())
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<WeatherEntry>) -> Void) {
        let now = Date()
        WidgetBackgroundSession.shared.refreshIfNeeded()
        let entry = readEntry(now: now)
        var entries = [entry]
        if let boundary = SurfaceWeatherStateReader.freshnessBoundaryRefreshDate(
            for: entry.state,
            now: now
        ) {
            // The cached entry becomes stale even if iOS defers the next fetch.
            entries.append(WeatherEntry(
                date: boundary,
                state: SurfaceWeatherStateReader.state(for: entry.state.snapshot, now: boundary)
            ))
        }
        completion(Timeline(
            entries: entries,
            policy: .after(WidgetRefreshStore.shared.nextRefreshDate(now: now))
        ))
    }

    private func readEntry(now: Date = Date()) -> WeatherEntry {
        return WeatherEntry(
            date: now,
            state: WidgetRefreshStore.shared.readState(now: now)
        )
    }
}

private struct NimboWidgetView: View {
    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var colorScheme
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize
    let entry: WeatherEntry

    @ViewBuilder
    var body: some View {
        switch entry.state {
        case .empty:
            emptyWidget
        case let .fresh(snapshot):
            weatherWidget(snapshot, isStale: false)
        case let .stale(snapshot):
            weatherWidget(snapshot, isStale: true)
        }
    }

    @ViewBuilder
    private var emptyWidget: some View {
        if #available(iOS 16.0, *) {
            switch family {
            case .accessoryInline, .accessoryCircular, .accessoryRectangular:
                Text(String(localized: "Open Nimbo"))
                    .font(.caption.weight(.semibold))
                    .lineLimit(2)
                    .minimumScaleFactor(0.65)
                    .multilineTextAlignment(.center)
            default:
                emptyHomeWidget
            }
        } else {
            emptyHomeWidget
        }
    }

    private var emptyHomeWidget: some View {
        VStack(spacing: 8) {
            Image(systemName: "cloud.sun")
                .font(.title2)
                .foregroundStyle(weatherTint)
                .accessibilityHidden(true)
            Text(String(localized: "Open Nimbo"))
                .font(.subheadline.weight(.semibold))
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity, alignment: .center)
        .nimboWidgetBackground(widgetBackgroundColor, compact: family == .systemSmall)
        .accessibilityElement(children: .combine)
    }

    @ViewBuilder
    private func weatherWidget(
        _ snapshot: SurfaceWeatherSnapshot,
        isStale: Bool
    ) -> some View {
        if #available(iOS 16.0, *) {
            switch family {
            case .accessoryInline:
                Text(accessoryInlineText(snapshot, isStale: isStale))
            case .accessoryCircular:
                accessoryCircular(snapshot, isStale: isStale)
            case .accessoryRectangular:
                accessoryRectangular(snapshot, isStale: isStale)
            default:
                homeWidget(snapshot, isStale: isStale)
            }
        } else {
            homeWidget(snapshot, isStale: isStale)
        }
    }

    private func accessoryCircular(
        _ snapshot: SurfaceWeatherSnapshot,
        isStale: Bool
    ) -> some View {
        VStack(spacing: 0) {
            Text(symbol(snapshot.weatherCode))
            Text(temperature(snapshot)).font(.caption.bold())
            if isStale {
                Text(String(localized: "Saved"))
                    .font(.system(size: 11, weight: .semibold))
                    .lineLimit(2)
                    .accessibilityLabel(String(localized: "Saved weather · update needed"))
            } else if snapshot.hasDailyRange {
                Text(rangeText(snapshot))
                    .font(.system(size: 10, weight: .semibold))
                    .lineLimit(1)
                    .accessibilityLabel(dailyRangeAccessibilityLabel(snapshot))
            }
        }
    }

    private func accessoryRectangular(
        _ snapshot: SurfaceWeatherSnapshot,
        isStale: Bool
    ) -> some View {
        VStack(alignment: .leading, spacing: 1) {
            Text(snapshot.location).font(.headline).lineLimit(1)
            let conditions = "\(symbol(snapshot.weatherCode)) \(temperature(snapshot))"
            Text([conditions, snapshot.precipitationLabel].compactMap { $0 }.joined(separator: " · "))
                .font(.caption)
            if snapshot.hasDailyRange {
                Text(rangeText(snapshot)).font(.caption2.weight(.semibold))
            }
            if isStale {
                staleStatus
            }
        }
    }

    private func homeWidget(
        _ snapshot: SurfaceWeatherSnapshot,
        isStale: Bool
    ) -> some View {
        let compact = family == .systemSmall
        let airQuality = isStale ? nil : snapshot.airQuality
        return VStack(alignment: .leading, spacing: 0) {
            Text(snapshot.location)
                .font(.subheadline.weight(.semibold))
                .foregroundStyle(.primary)
                .lineLimit(1)
                .truncationMode(.tail)
            Spacer(minLength: 3)
            HStack(alignment: .center, spacing: compact ? 0 : 12) {
                VStack(alignment: .leading, spacing: 2) {
                    HStack(spacing: 6) {
                        Text(temperature(snapshot))
                            .font(.system(size: compact ? 36 : 42, weight: .regular, design: .rounded))
                            .monospacedDigit()
                            .lineLimit(1)
                            .minimumScaleFactor(0.65)
                        Image(systemName: homeWeatherSymbol(snapshot.weatherCode))
                            .font(.system(size: compact ? 21 : 27, weight: .medium))
                            .symbolRenderingMode(.hierarchical)
                            .foregroundStyle(weatherTint)
                    }
                    homeDetails(snapshot, compact: compact, airQuality: airQuality)
                }
                if !compact && (snapshot.rainChance != nil || airQuality != nil) {
                    Spacer(minLength: 0)
                    VStack(alignment: .leading, spacing: 5) {
                        if let precipitation = snapshot.precipitationLabel {
                            Text(precipitation)
                        }
                        if let airQuality {
                            airQualityBadge(airQuality, compact: false)
                        }
                    }
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(detailColor)
                    .monospacedDigit()
                    .lineLimit(2)
                    .minimumScaleFactor(0.82)
                }
            }
            Spacer(minLength: 3)
            HStack(spacing: 4) {
                Image(systemName: "clock")
                    .accessibilityHidden(true)
                Text(homeUpdateTime(snapshot.updatedAt, compact: compact))
                    .monospacedDigit()
                if isStale {
                    Text("·").accessibilityHidden(true)
                    Text(String(localized: "Saved")).fontWeight(.semibold)
                }
            }
            .font(.caption2)
            .lineLimit(1)
            .minimumScaleFactor(0.8)
            .foregroundStyle(detailColor)
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(updateLabel(snapshot.updatedAt))
            .accessibilityValue(isStale ? String(localized: "Saved weather · update needed") : "")
        }
        .nimboWidgetBackground(
            homeBackground(snapshot.weatherCode, isStale: isStale),
            compact: compact
        )
    }

    @ViewBuilder
    private func homeDetails(
        _ snapshot: SurfaceWeatherSnapshot,
        compact: Bool,
        airQuality: Int?
    ) -> some View {
        if snapshot.hasDailyRange {
            let range = Text(rangeText(snapshot))
                .font(.caption.weight(.medium))
                .monospacedDigit()
                .foregroundStyle(detailColor)
                .lineLimit(1)
                .minimumScaleFactor(0.8)
                .accessibilityLabel(dailyRangeAccessibilityLabel(snapshot))
            if compact, let airQuality {
                let combined = HStack(spacing: 5) {
                    range
                    airQualityBadge(airQuality, compact: true)
                }
                if #available(iOS 16.0, *) {
                    ViewThatFits(in: .horizontal) {
                        combined.fixedSize(horizontal: true, vertical: false)
                        range
                    }
                } else if dynamicTypeSize <= .large && rangeText(snapshot).count <= 12 && airQuality < 1000 {
                    // Keep the existing range legible on small iOS 15 home screens.
                    combined
                } else {
                    range
                }
            } else {
                range
            }
        } else if compact, let airQuality {
            airQualityBadge(airQuality, compact: true)
        }
    }

    private func airQualityBadge(_ value: Int, compact: Bool) -> some View {
        let tint: Color
        switch value {
        case ...50: tint = skyColor(0x0B6C4D, 0x6AE0B2)
        case ...100: tint = skyColor(0x934D0B, 0xFFCA6B)
        default: tint = skyColor(0xAB334F, 0xFF94A8)
        }
        return HStack(spacing: 4) {
            Circle()
                .fill(tint)
                .frame(width: compact ? 6 : 7, height: compact ? 6 : 7)
                .accessibilityHidden(true)
            Text("AQI \(value)")
                .font(compact ? .caption2.weight(.semibold) : .subheadline.weight(.semibold))
                .foregroundStyle(.primary)
                .monospacedDigit()
                .lineLimit(1)
                .minimumScaleFactor(0.8)
        }
        .padding(.horizontal, compact ? 0 : 7)
        .padding(.vertical, compact ? 0 : 3)
        .background(Capsule().fill(tint.opacity(compact ? 0 : 0.12)))
    }

    private func skyColor(_ light: UInt32, _ dark: UInt32) -> Color {
        let rgb = colorScheme == .dark ? dark : light
        return Color(
            red: Double((rgb >> 16) & 0xFF) / 255,
            green: Double((rgb >> 8) & 0xFF) / 255,
            blue: Double(rgb & 0xFF) / 255
        )
    }

    private func homeBackground(_ code: Int, isStale: Bool) -> LinearGradient {
        let colors: [Color]
        if isStale {
            colors = [widgetBackgroundColor, widgetBackgroundColor]
        } else {
            switch code {
            case 0, 1, 2:
                colors = [skyColor(0xCDEBFF, 0x13283C), skyColor(0xFFF2D7, 0x40332E)]
            case 3, 45, 48:
                colors = [skyColor(0xE9F0F5, 0x162837), skyColor(0xD7E2F1, 0x2D3947)]
            case 51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82:
                colors = [skyColor(0xCFE7F9, 0x142B48), skyColor(0xD8F5EF, 0x153E40)]
            case 71, 73, 75, 77, 85, 86:
                colors = [skyColor(0xF8FBFF, 0x162F48), skyColor(0xD8EDFF, 0x254253)]
            case 95, 96, 99:
                colors = [skyColor(0xDEE3FC, 0x242842), skyColor(0xF1E9F9, 0x3C324D)]
            default:
                colors = [widgetBackgroundColor, widgetBackgroundColor]
            }
        }
        return LinearGradient(colors: colors, startPoint: .topLeading, endPoint: .bottomTrailing)
    }

    private func homeUpdateTime(_ date: Date, compact: Bool) -> String {
        let calendar = Calendar.autoupdatingCurrent
        if calendar.isDateInToday(date) {
            return date.formatted(date: .omitted, time: .shortened)
        }
        if compact {
            let day = Date.FormatStyle.dateTime.month(.abbreviated).day()
            let showYear = !calendar.isDate(date, equalTo: .now, toGranularity: .year)
            return date.formatted(showYear ? day.year(.twoDigits) : day)
        }
        return date.formatted(date: .numeric, time: .shortened)
    }

    private func homeWeatherSymbol(_ code: Int) -> String {
        switch code {
        case 0: "sun.max.fill"
        case 1, 2: "cloud.sun.fill"
        case 3: "cloud.fill"
        case 45, 48: "cloud.fog.fill"
        case 51, 53, 55, 56, 57: "cloud.drizzle.fill"
        case 61, 63, 65, 66, 67, 80, 81, 82: "cloud.rain.fill"
        case 71, 73, 75, 77, 85, 86: "cloud.snow.fill"
        case 95, 96, 99: "cloud.bolt.rain.fill"
        default: "thermometer"
        }
    }

    private var weatherTint: Color {
        colorScheme == .dark
            ? Color(red: 0.58, green: 0.78, blue: 0.92)
            : Color(red: 0.22, green: 0.40, blue: 0.53)
    }

    private var detailColor: Color {
        colorScheme == .dark
            ? Color(red: 0.75, green: 0.81, blue: 0.86)
            : Color(red: 0.28, green: 0.35, blue: 0.40)
    }

    private var staleStatus: some View {
        Text(String(localized: "Saved"))
            .font(.caption2.weight(.semibold))
            .foregroundStyle(.secondary)
            .lineLimit(2)
            .accessibilityLabel(String(localized: "Saved weather · update needed"))
    }

    private func rangeText(_ snapshot: SurfaceWeatherSnapshot) -> String {
        guard let maximum = snapshot.maximum, let minimum = snapshot.minimum else { return "—" }
        return "↑\(maximum)°  ↓\(minimum)°"
    }

    private func dailyRangeAccessibilityLabel(_ snapshot: SurfaceWeatherSnapshot) -> String {
        let high = String(localized: "High")
        let low = String(localized: "Low")
        return "\(high) \(snapshot.maximum ?? 0)°, \(low) \(snapshot.minimum ?? 0)°"
    }

    private func temperature(_ snapshot: SurfaceWeatherSnapshot) -> String {
        "\(snapshot.temperature)\(snapshot.temperatureUnit)"
    }

    private func symbol(_ weatherCode: Int) -> String {
        switch weatherCode {
        case 0: "☀︎"
        case 1, 2: "🌤"
        case 3: "☁︎"
        case 45, 48: "≋"
        case 51, 53, 55, 56, 57: "☂︎"
        case 61, 63, 65, 66, 67, 80, 81, 82: "☔︎"
        case 71, 73, 75, 77, 85, 86: "❄︎"
        case 95, 96, 99: "ϟ"
        default: "N"
        }
    }

    private func accessoryInlineText(
        _ snapshot: SurfaceWeatherSnapshot,
        isStale: Bool
    ) -> String {
        let conditions = "\(symbol(snapshot.weatherCode)) \(temperature(snapshot))"
        let detail = snapshot.hasDailyRange ? rangeText(snapshot) : snapshot.precipitationLabel
        let weather = [conditions, detail].compactMap { $0 }.joined(separator: " · ")
        if isStale {
            return "\(weather) · \(String(localized: "Saved"))"
        }
        return weather
    }

    private var widgetBackgroundColor: Color {
        colorScheme == .dark
            ? Color(red: 0.063, green: 0.094, blue: 0.125)
            : Color(red: 0.953, green: 0.969, blue: 0.988)
    }
}

private extension SurfaceWeatherSnapshot {
    static func preview(updatedAt: Date) -> SurfaceWeatherSnapshot {
        SurfaceWeatherSnapshot(
            updatedAt: updatedAt,
            location: "Tashkent",
            temperature: 24,
            temperatureUnit: "°C",
            weatherCode: 1,
            rainChance: 10,
            airQuality: 42,
            maximum: 27,
            minimum: 18
        )
    }
}

#if DEBUG
@available(iOS 16.0, *)
private struct NimboWidgetViewPreviews: PreviewProvider {
    private static let empty = WeatherEntry(date: .now, state: .empty)
    private static let fresh = WeatherEntry(
        date: .now,
        state: .fresh(.preview(updatedAt: .now))
    )
    private static let stale = WeatherEntry(
        date: .now,
        state: .stale(
            .preview(
                updatedAt: .now.addingTimeInterval(
                    -(SurfaceWeatherStateReader.staleAfterSeconds + 1)
                )
            )
        )
    )

    static var previews: some View {
        Group {
            Group {
                preview(empty, family: .systemSmall, name: "Small · Empty")
                preview(fresh, family: .systemSmall, name: "Small · Fresh")
                preview(stale, family: .systemSmall, name: "Small · Stale")
                preview(empty, family: .systemMedium, name: "Medium · Empty")
                preview(fresh, family: .systemMedium, name: "Medium · Fresh")
                preview(stale, family: .systemMedium, name: "Medium · Stale")
            }
            Group {
                preview(empty, family: .accessoryInline, name: "Inline · Empty")
                preview(fresh, family: .accessoryInline, name: "Inline · Fresh")
                preview(stale, family: .accessoryInline, name: "Inline · Stale")
                preview(empty, family: .accessoryCircular, name: "Circular · Empty")
                preview(fresh, family: .accessoryCircular, name: "Circular · Fresh")
                preview(stale, family: .accessoryCircular, name: "Circular · Stale")
                preview(empty, family: .accessoryRectangular, name: "Rectangular · Empty")
                preview(fresh, family: .accessoryRectangular, name: "Rectangular · Fresh")
                preview(stale, family: .accessoryRectangular, name: "Rectangular · Stale")
            }
        }
    }

    private static func preview(
        _ entry: WeatherEntry,
        family: WidgetFamily,
        name: String
    ) -> some View {
        NimboWidgetView(entry: entry)
            .previewContext(WidgetPreviewContext(family: family))
            .previewDisplayName(name)
    }
}
#endif

private extension View {
    @ViewBuilder
    func nimboWidgetBackground<Surface: View>(_ color: Surface, compact: Bool) -> some View {
        if #available(iOS 17.0, *) {
            frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
                .containerBackground(for: .widget) { color }
        } else {
            // WidgetKit started supplying its own content margins in iOS 17.
            padding(.horizontal, compact ? 14 : 17)
                .padding(.vertical, compact ? 12 : 13)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
                .background(color)
        }
    }
}

@main
struct NimboWidget: Widget {
    let kind = "NimboWeather"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: WeatherProvider()) { entry in
            NimboWidgetView(entry: entry)
        }
        .configurationDisplayName(String(localized: "Nimbo Weather"))
        .description(String(localized: "Weather you can understand at a glance."))
        .supportedFamilies(supportedWidgetFamilies)
        .onBackgroundURLSessionEvents(
            matching: WidgetBackgroundSession.identifier,
            makeWidgetBackgroundEventHandler()
        )
    }

    private var supportedWidgetFamilies: [WidgetFamily] {
        var families: [WidgetFamily] = [.systemSmall, .systemMedium]
        if #available(iOS 16.0, *) {
            families.append(contentsOf: [
                .accessoryInline,
                .accessoryCircular,
                .accessoryRectangular
            ])
        }
        return families
    }
}

private func updateLabel(_ date: Date) -> String {
    let formatter = DateFormatter()
    formatter.dateStyle = .short
    formatter.timeStyle = .short
    let formatted = formatter.string(from: date)
    return String(format: String(localized: "Updated %@"), formatted)
}
