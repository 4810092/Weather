package uz.ganikhodjaev.weather.shared

import android.content.Intent
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import uz.ganikhodjaev.weather.shared.model.DisplayUnits
import uz.ganikhodjaev.weather.shared.model.Location
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot

internal actual fun publishWeatherSnapshot(
    platformContext: PlatformContext,
    snapshot: WeatherSnapshot,
    displayUnits: DisplayUnits
) {
    val context = platformContext.applicationContext
    val airQuality = snapshot.airQuality.minByOrNull {
        kotlin.math.abs(it.epochSeconds - snapshot.current.epochSeconds)
    }
    val today = snapshot.dailyForecast.firstOrNull()
    val hasProbability = snapshot.current.hasField(WeatherHour.RAIN_PROBABILITY)
    val preferences = context.getSharedPreferences(PREFERENCES_NAME, 0)
    val editor = preferences.edit()
        .putString(KEY_LOCATION, snapshot.location.name.ifBlank { snapshot.location.country })
        .putInt(KEY_TEMPERATURE, displayUnits.temperature(snapshot.current.temperatureC))
        .putString(KEY_TEMPERATURE_UNIT, displayUnits.temperatureSymbol)
        .putInt(KEY_WEATHER_CODE, snapshot.current.weatherCode)
        .putInt(KEY_AQI, airQuality?.usAqi ?: -1)
        .putBoolean(KEY_HAS_DAILY_RANGE, today != null)
        .putLong(KEY_UPDATED_AT, snapshot.fetchedAtEpochSeconds)
    if (hasProbability) {
        editor.putInt(KEY_RAIN_CHANCE, snapshot.current.precipitationProbability)
            .remove(KEY_HAS_PRECIPITATION_PROBABILITY)
    } else {
        editor.remove(KEY_RAIN_CHANCE).putBoolean(KEY_HAS_PRECIPITATION_PROBABILITY, false)
    }
    if (today != null) {
        editor
            .putInt(KEY_TEMPERATURE_MAX, displayUnits.temperature(today.temperatureMaxC))
            .putInt(KEY_TEMPERATURE_MIN, displayUnits.temperature(today.temperatureMinC))
    } else {
        editor.remove(KEY_TEMPERATURE_MAX).remove(KEY_TEMPERATURE_MIN)
    }
    editor.apply()

    val watchRequest = PutDataMapRequest.create(WEATHER_DATA_PATH).apply {
        dataMap.putString(
            KEY_LOCATION,
            snapshot.location.name.ifBlank { snapshot.location.country }
        )
        dataMap.putInt(KEY_TEMPERATURE, displayUnits.temperature(snapshot.current.temperatureC))
        dataMap.putString(KEY_TEMPERATURE_UNIT, displayUnits.temperatureSymbol)
        dataMap.putInt(KEY_WEATHER_CODE, snapshot.current.weatherCode)
        if (hasProbability) {
            dataMap.putInt(KEY_RAIN_CHANCE, snapshot.current.precipitationProbability)
        } else {
            dataMap.putBoolean(KEY_HAS_PRECIPITATION_PROBABILITY, false)
        }
        dataMap.putInt(KEY_AQI, airQuality?.usAqi ?: -1)
        dataMap.putBoolean(KEY_HAS_DAILY_RANGE, today != null)
        if (today != null) {
            dataMap.putInt(KEY_TEMPERATURE_MAX, displayUnits.temperature(today.temperatureMaxC))
            dataMap.putInt(KEY_TEMPERATURE_MIN, displayUnits.temperature(today.temperatureMinC))
        }
        dataMap.putLong(KEY_UPDATED_AT, snapshot.fetchedAtEpochSeconds)
    }.asPutDataRequest().setUrgent()
    Wearable.getDataClient(context).putDataItem(watchRequest)

    context.sendBroadcast(
        Intent(ACTION_WIDGET_DATA_CHANGED).setPackage(context.packageName)
    )
}

internal actual fun configureWidgetRefresh(
    platformContext: PlatformContext,
    location: Location?,
    displayUnits: DisplayUnits?
) = Unit

private const val PREFERENCES_NAME = "nimbo_surface_weather"
private const val KEY_LOCATION = "location"
private const val KEY_TEMPERATURE = "temperature_c"
private const val KEY_TEMPERATURE_UNIT = "temperature_unit"
private const val KEY_WEATHER_CODE = "weather_code"
private const val KEY_RAIN_CHANCE = "rain_chance"
private const val KEY_HAS_PRECIPITATION_PROBABILITY = "has_precipitation_probability"
private const val KEY_AQI = "aqi"
private const val KEY_HAS_DAILY_RANGE = "has_daily_range"
private const val KEY_TEMPERATURE_MAX = "temperature_max"
private const val KEY_TEMPERATURE_MIN = "temperature_min"
private const val KEY_UPDATED_AT = "updated_at"
private const val WEATHER_DATA_PATH = "/nimbo/weather"
private const val ACTION_WIDGET_DATA_CHANGED =
    "uz.ganikhodjaev.weather.action.WIDGET_DATA_CHANGED"
