package uz.ganikhodjaev.weather.shared.alerts

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import uz.ganikhodjaev.weather.shared.model.AirQualityHour
import uz.ganikhodjaev.weather.shared.model.DailyForecast
import uz.ganikhodjaev.weather.shared.model.DisplayUnits
import uz.ganikhodjaev.weather.shared.model.Location
import uz.ganikhodjaev.weather.shared.model.UnitSystem
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot

class ForecastAlertsTest {
    private val midnight = Instant.parse("2026-12-15T19:00:00Z").epochSeconds
    private val now = midnight + 6 * 3600
    private val dry = WeatherHour(now, 10.0, 9.0, 0, 20, 0.0, 0.0, 0.0, 60, 0.0, now)
    private val rain = dry.copy(
        epochSeconds = now + 3600,
        weatherCode = 61,
        precipitationProbability = 60
    )
    private val air = AirQualityHour(now, 100, null, null, null, null, null, now)
    private val day = DailyForecast(
        midnight, 61, 18.0, 4.0, 16.0, 3.0, 60, 1.0, 10.0, 20.0, 2.0,
        now, now + 36000, now
    )
    private val weather = WeatherSnapshot(
        location = Location("t", "Toshkent", "UZ", 41.0, 69.0, "Asia/Tashkent"),
        current = dry,
        timeline = listOf(dry, rain),
        dailyForecast = listOf(day),
        airQuality = listOf(air, air.copy(epochSeconds = now + 3600, usAqi = 101)),
        observedAtEpochSeconds = now,
        fetchedAtEpochSeconds = now,
        isStale = false
    )

    private fun plans(data: WeatherSnapshot = weather, clock: Long = now) =
        planAlerts(data, DisplayUnits(UnitSystem.Metric), clock)

    @Test
    fun schedulesLocalMorningAndTwoTransitionsWithLeadTime() {
        val alerts = plans()
        assertEquals(ForecastAlert.entries.toSet(), alerts.map { it.kind }.toSet())
        assertEquals(listOf(now + 1800, now + 1800, now + 3600), alerts.map { it.deliverAt })
        assertEquals(
            listOf("60%", "AQI 101", "↓ 4°   ↑ 18°C   ·   ☂ 60%"),
            alerts.map {
                it.detail
            }
        )
    }

    @Test
    fun ignoresUnknownProbabilityDryCodesSnowOngoingRainAndGaps() {
        for ((previous, next) in listOf(
            dry to rain.copy(missingFields = WeatherHour.RAIN_PROBABILITY),
            dry.copy(missingFields = WeatherHour.RAIN_PROBABILITY) to rain,
            dry to rain.copy(weatherCode = 0),
            dry to rain.copy(weatherCode = 71),
            dry to rain.copy(precipitationProbability = 59),
            dry.copy(weatherCode = 61) to rain,
            dry to rain.copy(epochSeconds = now + 7200)
        )) {
            assertFalse(
                plans(weather.copy(timeline = listOf(previous, next))).any {
                    it.kind ==
                        ForecastAlert.Rain
                }
            )
        }
    }

    @Test
    fun airMustCrossThresholdWithAdjacentFreshMeasurements() {
        val next = weather.airQuality.last()
        for (pair in listOf(
            air to next.copy(usAqi = 100),
            air.copy(usAqi = null) to next,
            air.copy(usAqi = 120) to next,
            air to next.copy(epochSeconds = now + 7200),
            air to next.copy(fetchedAtEpochSeconds = now - 21601)
        )) {
            assertFalse(
                plans(weather.copy(airQuality = pair.toList())).any {
                    it.kind ==
                        ForecastAlert.Air
                }
            )
        }
    }

    @Test
    fun noPastEventsNoStaleOrMismatchedClock() {
        assertEquals(ForecastAlert.Morning, plans(clock = now + 1800).single().kind)
        assertTrue(plans(clock = now + 3600).isEmpty())
        assertTrue(plans(clock = now - 1).isEmpty())
        assertTrue(plans(weather.copy(isStale = true)).isEmpty())
        assertTrue(plans(weather.copy(fetchedAtEpochSeconds = now - 21601)).isEmpty())
        assertTrue(
            plans(
                weather.copy(location = weather.location.copy(timezone = "Invalid/Zone"))
            ).isEmpty()
        )
    }

    @Test
    fun nextDayUsesLocalTimeAndUserUnitsWithoutInventingMissingRain() {
        val tomorrow = day.copy(epochSeconds = midnight + 86400, precipitationProbabilityMax = null)
        val reminder = planAlerts(
            weather.copy(dailyForecast = listOf(day, tomorrow)),
            DisplayUnits(UnitSystem.Imperial),
            now + 3601
        ).single()
        assertEquals(now + 90000, reminder.deliverAt)
        assertEquals("↓ 39°   ↑ 64°F", reminder.detail)
    }
}
