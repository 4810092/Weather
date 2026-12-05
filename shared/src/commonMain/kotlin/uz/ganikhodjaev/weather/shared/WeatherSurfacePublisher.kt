package uz.ganikhodjaev.weather.shared

import kotlin.time.Clock
import uz.ganikhodjaev.weather.shared.model.DailyForecast
import uz.ganikhodjaev.weather.shared.model.DisplayUnits
import uz.ganikhodjaev.weather.shared.model.Location
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot
import uz.ganikhodjaev.weather.shared.model.latestAirQualityAt

internal data class SurfaceForecast(
    val location: Location,
    val displayUnits: DisplayUnits,
    val current: WeatherHour,
    val today: DailyForecast?,
    val cachedAqi: Int?,
    val freshAqi: Int?,
    val fetchedAtEpochSeconds: Long
)

internal fun WeatherSnapshot.surfaceForecast(
    units: DisplayUnits,
    now: Long = Clock.System.now().epochSeconds
): SurfaceForecast {
    val air = latestAirQualityAt(airQuality, observedAtEpochSeconds)
    return SurfaceForecast(
        location = location,
        displayUnits = units,
        current = current,
        today = dailyForecast.firstOrNull(),
        cachedAqi = air?.usAqi,
        freshAqi = air?.takeIf { now - it.fetchedAtEpochSeconds in 0..(6 * 3_600L) }?.usAqi,
        fetchedAtEpochSeconds = fetchedAtEpochSeconds
    )
}

internal expect fun publishWeatherSnapshot(
    platformContext: PlatformContext,
    snapshot: SurfaceForecast
)

internal expect fun configureWidgetRefresh(
    platformContext: PlatformContext,
    location: Location?,
    displayUnits: DisplayUnits?
)
