package uz.ganikhodjaev.weather.shared.domain

import uz.ganikhodjaev.weather.shared.model.WeatherCondition
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot
import uz.ganikhodjaev.weather.shared.model.weatherCondition

internal enum class Outfit {
    WinterCoat,
    WarmJacket,
    LightJacket,
    LightLayers,
    BreathableClothes
}

internal data class ClothingAdvice(val outfit: Outfit, val waterproofShoes: Boolean)

private const val HOUR_SECONDS = 3_600L
private const val MAX_AGE_SECONDS = 6 * HOUR_SECONDS

/** Everyday comfort suggestions for the selected hour, independent of the display units. */
internal fun clothingAdvice(
    weather: WeatherSnapshot,
    hour: WeatherHour,
    now: Long
): ClothingAdvice? {
    val feelsLike = hour.apparentTemperatureC
    if (weather.isStale ||
        now - weather.fetchedAtEpochSeconds !in -300..MAX_AGE_SECONDS ||
        now - hour.fetchedAtEpochSeconds !in -300..MAX_AGE_SECONDS ||
        hour.epochSeconds <= now - HOUR_SECONDS ||
        hour.epochSeconds > now + 24 * HOUR_SECONDS ||
        !feelsLike.isFinite()
    ) {
        return null
    }
    val outfit = when {
        feelsLike < 0 -> Outfit.WinterCoat
        feelsLike < 10 -> Outfit.WarmJacket
        feelsLike < 17 -> Outfit.LightJacket
        feelsLike < 24 -> Outfit.LightLayers
        else -> Outfit.BreathableClothes
    }
    val likely = hour.hasField(WeatherHour.RAIN_PROBABILITY) &&
        hour.precipitationProbability in 60..100
    val measurable = hour.hasField(WeatherHour.RAIN_AMOUNT) &&
        hour.precipitationMm.isFinite() &&
        hour.precipitationMm >= 0.5
    val wet = when (weatherCondition(hour.weatherCode)) {
        WeatherCondition.Drizzle,
        WeatherCondition.Rain,
        WeatherCondition.Snow,
        WeatherCondition.Showers,
        WeatherCondition.Thunderstorm -> true
        else -> likely || measurable
    }
    return ClothingAdvice(outfit, wet)
}
