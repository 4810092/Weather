package uz.ganikhodjaev.weather.shared.model

data class Location(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val region: String = ""
)

data class WeatherHour(
    val epochSeconds: Long,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val precipitationMm: Double,
    val windKph: Double,
    val gustKph: Double,
    val humidityPercent: Int,
    val uvIndex: Double,
    val fetchedAtEpochSeconds: Long,
    /** Bit mask preserves absent provider fields across cache round trips (legacy rows: all unknown). */
    val missingFields: Int = 0
) {
    fun hasField(field: Int): Boolean = missingFields and field == 0

    companion object {
        const val RAIN_PROBABILITY = 1
        const val RAIN_AMOUNT = 2
        const val GUST = 4
        const val UV = 8
        const val ALL_OPTIONAL_FIELDS = 15
    }
}

data class DailyForecast(
    val epochSeconds: Long,
    val weatherCode: Int,
    val temperatureMaxC: Double,
    val temperatureMinC: Double,
    val apparentTemperatureMaxC: Double,
    val apparentTemperatureMinC: Double,
    val precipitationProbabilityMax: Int?,
    val precipitationMm: Double?,
    val windMaxKph: Double,
    val gustMaxKph: Double?,
    val uvIndexMax: Double?,
    val sunriseEpochSeconds: Long,
    val sunsetEpochSeconds: Long,
    val fetchedAtEpochSeconds: Long
)

data class AirQualityHour(
    val epochSeconds: Long,
    val usAqi: Int?,
    val pm25: Double?,
    val pm10: Double?,
    val dust: Double?,
    val ozone: Double?,
    val nitrogenDioxide: Double?,
    val fetchedAtEpochSeconds: Long
)

data class WeatherSnapshot(
    val location: Location,
    val current: WeatherHour,
    val timeline: List<WeatherHour>,
    val recentHistory: List<WeatherHour> = emptyList(),
    val dailyForecast: List<DailyForecast> = emptyList(),
    val airQuality: List<AirQualityHour> = emptyList(),
    val observedAtEpochSeconds: Long,
    val fetchedAtEpochSeconds: Long,
    val isStale: Boolean
)

internal fun latestAirQualityAt(hours: List<AirQualityHour>, now: Long): AirQualityHour? =
    hours.filter { it.epochSeconds <= now }.maxByOrNull { it.epochSeconds }

/** Hourly values apply from their timestamp, including across midnight and DST. */
internal fun List<WeatherHour>.weatherHourAt(epochSeconds: Long): WeatherHour? =
    filter { it.epochSeconds <= epochSeconds }.maxByOrNull { it.epochSeconds }
        ?: minByOrNull { it.epochSeconds }

enum class WeatherCondition {
    Clear,
    MainlyClear,
    Cloudy,
    Fog,
    Drizzle,
    Rain,
    Snow,
    Showers,
    Thunderstorm,
    Unknown
}

fun weatherCondition(code: Int): WeatherCondition = when (code) {
    0 -> WeatherCondition.Clear
    1, 2 -> WeatherCondition.MainlyClear
    3 -> WeatherCondition.Cloudy
    45, 48 -> WeatherCondition.Fog
    51, 53, 55, 56, 57 -> WeatherCondition.Drizzle
    61, 63, 65, 66, 67 -> WeatherCondition.Rain
    71, 73, 75, 77, 85, 86 -> WeatherCondition.Snow
    80, 81, 82 -> WeatherCondition.Showers
    95, 96, 99 -> WeatherCondition.Thunderstorm
    else -> WeatherCondition.Unknown
}
