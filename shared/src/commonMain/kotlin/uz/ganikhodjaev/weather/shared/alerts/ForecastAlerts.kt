package uz.ganikhodjaev.weather.shared.alerts

import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import uz.ganikhodjaev.weather.shared.model.DisplayUnits
import uz.ganikhodjaev.weather.shared.model.WeatherCondition
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot
import uz.ganikhodjaev.weather.shared.model.weatherCondition

internal enum class ForecastAlert { Rain, Air, Morning }

internal data class AlertPlan(
    val kind: ForecastAlert,
    val deliverAt: Long,
    val eventAt: Long,
    val detail: String
)

private const val HOUR = 3_600L
private const val LEAD = HOUR / 2
private val wet = setOf(
    WeatherCondition.Rain,
    WeatherCondition.Drizzle,
    WeatherCondition.Showers,
    WeatherCondition.Thunderstorm
)

/** One upcoming transition of each type, in the selected city's local time. */
internal fun planAlerts(weather: WeatherSnapshot, units: DisplayUnits, now: Long): List<AlertPlan> {
    fun fresh(fetched: Long) = now - fetched in 0..6 * HOUR
    if (weather.isStale || !fresh(weather.fetchedAtEpochSeconds)) return emptyList()
    val zone = runCatching { TimeZone.of(weather.location.timezone) }.getOrNull()
        ?: return emptyList()
    fun upcoming(start: Long) = start - now in (LEAD + 1)..(6 * HOUR)
    val alerts = mutableListOf<AlertPlan>()
    val rain = weather.timeline.zipWithNext().firstOrNull { (before, next) ->
        upcoming(next.epochSeconds) &&
            next.epochSeconds - before.epochSeconds == HOUR &&
            fresh(before.fetchedAtEpochSeconds) &&
            fresh(next.fetchedAtEpochSeconds) &&
            before.hasField(WeatherHour.RAIN_PROBABILITY) &&
            next.hasField(WeatherHour.RAIN_PROBABILITY) &&
            before.precipitationProbability in 0..59 &&
            weatherCondition(before.weatherCode) !in wet &&
            next.precipitationProbability in 60..100 &&
            weatherCondition(next.weatherCode) in wet
    }?.second
    if (rain != null) {
        alerts += AlertPlan(
            ForecastAlert.Rain,
            rain.epochSeconds - LEAD,
            rain.epochSeconds,
            "${rain.precipitationProbability}%"
        )
    }
    val air = weather.airQuality.zipWithNext().firstOrNull { (before, next) ->
        upcoming(next.epochSeconds) &&
            next.epochSeconds - before.epochSeconds == HOUR &&
            fresh(before.fetchedAtEpochSeconds) &&
            fresh(next.fetchedAtEpochSeconds) &&
            before.usAqi != null &&
            before.usAqi in 0..100 &&
            next.usAqi != null &&
            next.usAqi > 100
    }?.second
    if (air != null) {
        alerts +=
            AlertPlan(
                ForecastAlert.Air,
                air.epochSeconds - LEAD,
                air.epochSeconds,
                "AQI ${air.usAqi}"
            )
    }
    for (day in weather.dailyForecast) {
        val date = Instant.fromEpochSeconds(day.epochSeconds).toLocalDateTime(zone).date
        val morning = LocalDateTime(date, LocalTime(7, 0)).toInstant(zone).epochSeconds
        if (morning - now !in 1..25 * HOUR || !fresh(day.fetchedAtEpochSeconds)) continue
        val low = units.temperature(day.temperatureMinC)
        val high = units.temperature(day.temperatureMaxC)
        val range = "↓ $low°   ↑ $high${units.temperatureSymbol}"
        val chance = day.precipitationProbabilityMax?.takeIf { it in 0..100 }
        alerts += AlertPlan(
            ForecastAlert.Morning,
            morning,
            morning,
            if (chance == null) range else "$range   ·   ☂ $chance%"
        )
        break
    }
    return alerts
}
