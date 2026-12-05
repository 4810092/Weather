import Foundation
import XCTest

final class WidgetWeatherClientTests: XCTestCase {
    private let now = Date(timeIntervalSince1970: 1_780_000_000)

    func testForecastURLMatchesTheApplicationOpenMeteoRequest() throws {
        let items = try XCTUnwrap(URLComponents(
            url: WidgetWeatherClient.forecastURL(config: configuration()),
            resolvingAgainstBaseURL: false
        )?.queryItems)
        let values = Dictionary(uniqueKeysWithValues: items.compactMap { item in
            item.value.map { (item.name, $0) }
        })

        XCTAssertEqual(values["past_days"], "1")
        XCTAssertEqual(values["forecast_days"], "10")
        XCTAssertEqual(values["timezone"], "auto")
        XCTAssertEqual(values["timeformat"], "unixtime")
        XCTAssertEqual(values["hourly"], "temperature_2m,apparent_temperature,weather_code,precipitation_probability,precipitation,wind_speed_10m,wind_gusts_10m,relative_humidity_2m,uv_index")
        XCTAssertEqual(values["daily"], "weather_code,temperature_2m_max,temperature_2m_min,apparent_temperature_max,apparent_temperature_min,precipitation_probability_max,precipitation_sum,wind_speed_10m_max,wind_gusts_10m_max,uv_index_max,sunrise,sunset")
    }

    func testMapsCurrentHourlyValueAndTodaysRange() throws {
        let fetchedAt = now.addingTimeInterval(-1)
        let snapshot = try WidgetWeatherClient.snapshot(
            forecast: forecastJSON(hourlyTimes: [1_779_999_600, 1_780_000_400]),
            airQuality: airQualityJSON(times: [1_779_999_600], values: [42]),
            config: configuration(),
            fetchedAt: fetchedAt,
            now: now
        )

        XCTAssertEqual(snapshot.updatedAt, fetchedAt)
        XCTAssertEqual(snapshot.location, "Tashkent")
        XCTAssertEqual(snapshot.temperature, 21)
        XCTAssertEqual(snapshot.temperatureUnit, "°C")
        XCTAssertEqual(snapshot.weatherCode, 3)
        XCTAssertEqual(snapshot.rainChance, 22)
        XCTAssertEqual(snapshot.airQuality, 42)
        XCTAssertEqual(snapshot.maximum, 27)
        XCTAssertEqual(snapshot.minimum, 16)
    }

    func testCurrentWeatherChangesAtTheHourBoundary() throws {
        let hour: Int64 = 1_780_002_000
        let times = [hour, hour + 3_600]
        let forecast = forecastJSON(
            hourlyTimes: times, temperatures: [11, 10],
            weatherCodes: [2, 3], probabilities: [0, 25]
        )
        let airQuality = airQualityJSON(times: times, values: [47, 48])
        for offset in [-1, 0, 1_920, 3_599, 3_600] {
            let now = Date(timeIntervalSince1970: TimeInterval(hour + Int64(offset)))
            let snapshot = try WidgetWeatherClient.snapshot(
                forecast: forecast, airQuality: airQuality, config: configuration(),
                fetchedAt: now, now: now
            )
            let nextHour = offset == 3_600
            XCTAssertEqual(snapshot.temperature, nextHour ? 10 : 11, "offset \(offset)")
            let expectedAqi: Int? = offset < 0 ? nil : (nextHour ? 48 : 47)
            XCTAssertEqual(snapshot.airQuality, expectedAqi, "offset \(offset)")
            XCTAssertEqual(snapshot.weatherCode, nextHour ? 3 : 2, "offset \(offset)")
            XCTAssertEqual(snapshot.rainChance, nextHour ? 25 : 0, "offset \(offset)")
        }
    }

    func testAirQualityGapUsesOnlyReadingsInTheApplicationObservationWindow() throws {
        let hour: Int64 = 1_780_002_000
        let observation = Date(timeIntervalSince1970: TimeInterval(hour + 3_000))
        let cases: [(Int64, Int?)] = [(hour - 600, 32), (hour - 601, nil)]
        for (readingTime, expected) in cases {
            let snapshot = try WidgetWeatherClient.snapshot(
                forecast: forecastJSON(hourlyTimes: [hour]),
                airQuality: airQualityJSON(times: [hour + 3_600, readingTime], values: [80, 32]),
                config: configuration(), fetchedAt: observation, now: observation
            )
            XCTAssertEqual(snapshot.airQuality, expected)
        }
    }

    func testFahrenheitUsesKotlinHalfAwayFromZeroRounding() throws {
        let snapshot = try WidgetWeatherClient.snapshot(
            forecast: forecastJSON(hourlyTimes: [1_780_000_000], temperatures: [20.25]),
            airQuality: nil,
            config: configuration(temperatureUnit: "°F"),
            fetchedAt: now,
            now: now
        )

        XCTAssertEqual(snapshot.temperatureUnit, "°F")
        XCTAssertEqual(snapshot.temperature, 68)
        XCTAssertEqual(snapshot.maximum, 81)
        XCTAssertEqual(snapshot.minimum, 60)
    }

    func testNegativeHalfRoundsTowardPositiveInfinityLikeKotlin() throws {
        let snapshot = try WidgetWeatherClient.snapshot(
            forecast: forecastJSON(hourlyTimes: [1_780_000_000], temperatures: [-1.5]),
            airQuality: nil,
            config: configuration(),
            fetchedAt: now,
            now: now
        )

        XCTAssertEqual(snapshot.temperature, -1)
    }

    func testMalformedOptionalAirQualityDoesNotRejectForecast() throws {
        let snapshot = try WidgetWeatherClient.snapshot(
            forecast: forecastJSON(hourlyTimes: [1_780_000_000]),
            airQuality: Data("{bad json".utf8),
            config: configuration(),
            fetchedAt: now,
            now: now
        )

        XCTAssertNil(snapshot.airQuality)
    }

    func testMissingPrecipitationPreservesForecastAndRealZeroSurvives() throws {
        let inputs: [[Int?]?] = [nil, [], [nil], [0]]
        for probabilities in inputs {
            let snapshot = try WidgetWeatherClient.snapshot(
                forecast: forecastJSON(hourlyTimes: [1_780_000_000], probabilities: probabilities),
                airQuality: nil,
                config: configuration(),
                fetchedAt: now,
                now: now
            )
            XCTAssertEqual(snapshot.temperature, 21)
            XCTAssertEqual(snapshot.rainChance, probabilities?.first ?? nil)
        }
    }

    func testInvalidPrimaryWeatherDoesNotPublish() {
        XCTAssertThrowsError(
            try WidgetWeatherClient.snapshot(
                forecast: forecastJSON(hourlyTimes: [1_780_000_000], weatherCodes: [999]),
                airQuality: nil,
                config: configuration(),
                fetchedAt: now,
                now: now
            )
        )
    }

    private func configuration(temperatureUnit: String = "°C") -> WidgetRefreshConfiguration {
        WidgetRefreshConfiguration(
            id: "1512569",
            name: "Tashkent",
            country: "Uzbekistan",
            latitude: 41.2995,
            longitude: 69.2401,
            timezone: "UTC",
            temperatureUnit: temperatureUnit,
            attemptKey: "last_attempt_1512569"
        )
    }

    private func forecastJSON(
        hourlyTimes: [Int64],
        temperatures: [Double] = [20.5, 21.4],
        weatherCodes: [Int] = [3, 2],
        probabilities: [Int?]? = [22, 41]
    ) -> Data {
        var hourly: [String: Any] = [
            "time": hourlyTimes,
            "temperature_2m": Array(temperatures.prefix(hourlyTimes.count)),
            "apparent_temperature": Array(temperatures.prefix(hourlyTimes.count)),
            "weather_code": Array(weatherCodes.prefix(hourlyTimes.count)),
            "wind_speed_10m": Array(repeating: 10, count: hourlyTimes.count),
            "relative_humidity_2m": Array(repeating: 50, count: hourlyTimes.count)
        ]
        hourly["precipitation_probability"] = probabilities
        let payload: [String: Any] = [
            "latitude": 41.2995,
            "longitude": 69.2401,
            "timezone": "UTC",
            "utc_offset_seconds": 0,
            "hourly": hourly,
            "daily": [
                "time": [1_779_994_800],
                "weather_code": [3],
                "temperature_2m_max": [27.4],
                "temperature_2m_min": [15.6],
                "apparent_temperature_max": [27.4],
                "apparent_temperature_min": [15.6],
                "wind_speed_10m_max": [10],
                "sunrise": [1_780_016_400],
                "sunset": [1_780_066_800]
            ]
        ]
        return try! JSONSerialization.data(withJSONObject: payload)
    }

    private func airQualityJSON(times: [Int64], values: [Int?]) -> Data {
        let payload: [String: Any] = [
            "hourly": ["time": times, "us_aqi": values]
        ]
        return try! JSONSerialization.data(withJSONObject: payload)
    }
}
