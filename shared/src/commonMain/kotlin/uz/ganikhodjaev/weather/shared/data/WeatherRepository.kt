package uz.ganikhodjaev.weather.shared.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.serialization.json.Json
import uz.ganikhodjaev.weather.db.NimboDatabase
import uz.ganikhodjaev.weather.shared.domain.localDateDaysAgo
import uz.ganikhodjaev.weather.shared.domain.timelineWithinHours
import uz.ganikhodjaev.weather.shared.model.AirQualityHour
import uz.ganikhodjaev.weather.shared.model.DailyForecast
import uz.ganikhodjaev.weather.shared.model.Location
import uz.ganikhodjaev.weather.shared.model.UnitPreference
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot
import uz.ganikhodjaev.weather.shared.model.weatherHourAt

internal interface WeatherDataSource {
    fun activeLocation(): Location?

    fun savedLocations(): List<Location>

    fun observe(location: Location): Flow<WeatherSnapshot?>

    suspend fun refreshPrimary(location: Location): Long

    suspend fun refreshAirQuality(location: Location)

    suspend fun refreshHistory(location: Location)

    suspend fun searchCities(query: String, language: String): List<Location>

    suspend fun setActiveLocation(location: Location)

    fun deleteLocation(locationId: String)

    fun updateLocationDetails(location: Location)

    fun unitPreference(): UnitPreference

    fun setUnitPreference(preference: UnitPreference)

    /** Imports an extension-owned download before the normal cache freshness gate. */
    suspend fun importPendingWidgetRefresh(): Boolean = false
}

internal class SavedLocationLimitReachedException :
    IllegalStateException("Saved location limit reached")

internal class WeatherRepository(
    private val database: NimboDatabase,
    private val service: OpenMeteoService,
    private val observationEpochSeconds: Flow<Long> = weatherObservationEpochSeconds()
) : WeatherDataSource {
    private val queries = database.weatherQueries

    override fun activeLocation(): Location? {
        val stored = queries.selectActiveLocation().executeAsOneOrNull()
        return stored?.let {
            Location(
                id = stored.id,
                name = stored.name,
                country = stored.country,
                latitude = stored.latitude,
                longitude = stored.longitude,
                timezone = stored.timezone,
                region = stored.region
            )
        }
    }

    override fun savedLocations(): List<Location> = queries.selectAllLocations {
            id,
            name,
            country,
            latitude,
            longitude,
            timezone,
            _,
            region
        ->
        Location(id, name, country, latitude, longitude, timezone, region)
    }.executeAsList()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun observe(location: Location): Flow<WeatherSnapshot?> =
        observationEpochSeconds.flatMapLatest { now ->
            val timelineFlow = queries.selectTimeline(
                location_id = location.id,
                epoch_seconds = now - HISTORY_SECONDS,
                epoch_seconds_ = now + TIMELINE_SECONDS
            ) {
                    _,
                    epoch,
                    temperature,
                    apparent,
                    code,
                    rainChance,
                    rainMm,
                    wind,
                    gust,
                    humidity,
                    uv,
                    _,
                    fetchedAt,
                    missingFields
                ->
                WeatherHour(
                    epochSeconds = epoch,
                    temperatureC = temperature,
                    apparentTemperatureC = apparent,
                    weatherCode = code.toInt(),
                    precipitationProbability = rainChance.toInt(),
                    precipitationMm = rainMm,
                    windKph = wind,
                    gustKph = gust,
                    humidityPercent = humidity.toInt(),
                    uvIndex = uv,
                    fetchedAtEpochSeconds = fetchedAt,
                    missingFields = missingFields.toInt()
                )
            }.asFlow().mapToList(Dispatchers.Default)
            val zone = runCatching { TimeZone.of(location.timezone) }.getOrElse { TimeZone.UTC }
            val dayStart = localDateDaysAgo(
                now,
                location.timezone,
                0
            ).atStartOfDayIn(zone).epochSeconds
            val dailyFlow = queries.selectDailyForecast(location.id, dayStart) {
                    _,
                    epoch,
                    code,
                    max,
                    min,
                    apparentMax,
                    apparentMin,
                    rainChance,
                    rain,
                    wind,
                    gust,
                    uv,
                    sunrise,
                    sunset,
                    fetchedAt
                ->
                DailyForecast(
                    epoch,
                    code.toInt(),
                    max,
                    min,
                    apparentMax,
                    apparentMin,
                    rainChance?.toInt(),
                    rain,
                    wind,
                    gust,
                    uv,
                    sunrise,
                    sunset,
                    fetchedAt
                )
            }.asFlow().mapToList(Dispatchers.Default)
            val airFlow = queries.selectAirQuality(location.id, now - SECONDS_PER_HOUR) {
                    _,
                    epoch,
                    aqi,
                    pm25,
                    pm10,
                    dust,
                    ozone,
                    nitrogenDioxide,
                    fetchedAt
                ->
                AirQualityHour(
                    epoch,
                    aqi?.toInt(),
                    pm25,
                    pm10,
                    dust,
                    ozone,
                    nitrogenDioxide,
                    fetchedAt
                )
            }.asFlow().mapToList(Dispatchers.Default)

            combine(timelineFlow, dailyFlow, airFlow) { allHours, daily, airQuality ->
                if (allHours.isEmpty()) return@combine null
                val resolvedLocation = activeLocation()?.takeIf { it.id == location.id } ?: location
                val current = allHours.weatherHourAt(now) ?: return@combine null
                val fetchedAt = queries.selectSetting("primary_updated:${location.id}")
                    .executeAsOneOrNull()?.toLongOrNull() ?: current.fetchedAtEpochSeconds
                WeatherSnapshot(
                    location = resolvedLocation,
                    current = current,
                    timeline = timelineWithinHours(allHours, current.epochSeconds, hours = 24) {
                        it.epochSeconds
                    },
                    recentHistory = allHours.filter { it.epochSeconds < current.epochSeconds },
                    dailyForecast = daily,
                    airQuality = airQuality,
                    observedAtEpochSeconds = now,
                    fetchedAtEpochSeconds = fetchedAt,
                    isStale = now - fetchedAt > STALE_AFTER_SECONDS
                )
            }
        }

    override suspend fun refreshPrimary(location: Location): Long {
        val response = service.forecast(location, pastDays = 1, forecastDays = 10)
        return persistResponse(location, response, recordForecast = true)
    }

    override suspend fun refreshAirQuality(location: Location) {
        val fetchedAt = Clock.System.now().epochSeconds
        val rows = service.airQuality(location).toAirQualityRows(fetchedAt)
        database.transaction {
            rows.forEach { row ->
                queries.insertOrReplaceAirQualityHour(
                    location_id = location.id,
                    epoch_seconds = row.epochSeconds,
                    us_aqi = row.usAqi?.toLong(),
                    pm25 = row.pm25,
                    pm10 = row.pm10,
                    dust = row.dust,
                    ozone = row.ozone,
                    nitrogen_dioxide = row.nitrogenDioxide,
                    fetched_at_epoch_seconds = fetchedAt
                )
            }
            queries.deleteAirQualityBefore(fetchedAt - AIR_QUALITY_RETENTION_SECONDS)
        }
    }

    override suspend fun refreshHistory(location: Location) {
        val response = service.forecast(location, pastDays = 7, forecastDays = 1)
        persistResponse(location, response, recordForecast = false)
    }

    private fun persistResponse(
        location: Location,
        response: ForecastResponse,
        recordForecast: Boolean,
        fetchedAt: Long = Clock.System.now().epochSeconds,
        onlyIfNewer: Boolean = false
    ): Long {
        val rows = response.toWeatherRows(fetchedAt)
        require(rows.isNotEmpty()) { "Provider response contained no usable hourly weather rows" }
        val issuedAt = fetchedAt - fetchedAt % SECONDS_PER_HOUR

        database.transaction {
            if (onlyIfNewer) {
                require(queries.selectActiveLocation().executeAsOneOrNull()?.id == location.id)
            }
            var wroteWeather = false
            rows.forEach { row ->
                // History enrichment must never restamp the current/future forecast.
                if (!recordForecast && row.epochSeconds >= fetchedAt - SECONDS_PER_HOUR) {
                    return@forEach
                }
                val existing = queries.selectWeatherFetchedAt(location.id, row.epochSeconds)
                    .executeAsOneOrNull()
                if (onlyIfNewer &&
                    existing != null &&
                    existing > row.fetchedAtEpochSeconds
                ) {
                    return@forEach
                }
                queries.insertOrReplaceWeatherHour(
                    location_id = location.id,
                    epoch_seconds = row.epochSeconds,
                    temperature_c = row.temperatureC,
                    apparent_temperature_c = row.apparentTemperatureC,
                    weather_code = row.weatherCode.toLong(),
                    precipitation_probability = row.precipitationProbability.toLong(),
                    precipitation_mm = row.precipitationMm,
                    wind_kph = row.windKph,
                    gust_kph = row.gustKph,
                    humidity_percent = row.humidityPercent.toLong(),
                    uv_index = row.uvIndex,
                    source = "open-meteo",
                    fetched_at_epoch_seconds = fetchedAt,
                    missing_fields = row.missingFields.toLong()
                )
                wroteWeather = true
                if (
                    recordForecast &&
                    row.epochSeconds >= fetchedAt &&
                    row.epochSeconds <= fetchedAt + FORECAST_SNAPSHOT_HORIZON_SECONDS
                ) {
                    queries.insertForecastSnapshot(
                        location_id = location.id,
                        issued_at_epoch_seconds = issuedAt,
                        valid_at_epoch_seconds = row.epochSeconds,
                        temperature_c = row.temperatureC,
                        weather_code = row.weatherCode.toLong(),
                        precipitation_probability = row.precipitationProbability.toLong()
                    )
                }
            }
            if (wroteWeather &&
                response.timezone.isNotBlank() &&
                response.timezone != location.timezone
            ) {
                queries.updateLocationTimezone(response.timezone, location.id)
            }
            if (wroteWeather && recordForecast) {
                val previous = queries.selectSetting("primary_updated:${location.id}")
                    .executeAsOneOrNull()?.toLongOrNull() ?: 0L
                queries.upsertSetting(
                    "primary_updated:${location.id}",
                    maxOf(previous, fetchedAt).toString()
                )
            }
            (if (recordForecast) response.toDailyRows(fetchedAt) else emptyList()).forEach { day ->
                val existing = queries.selectDailyForecastFetchedAt(location.id, day.epochSeconds)
                    .executeAsOneOrNull()
                if (onlyIfNewer &&
                    existing != null &&
                    existing > day.fetchedAtEpochSeconds
                ) {
                    return@forEach
                }
                queries.insertOrReplaceDailyForecast(
                    location_id = location.id,
                    epoch_seconds = day.epochSeconds,
                    weather_code = day.weatherCode.toLong(),
                    temperature_max_c = day.temperatureMaxC,
                    temperature_min_c = day.temperatureMinC,
                    apparent_temperature_max_c = day.apparentTemperatureMaxC,
                    apparent_temperature_min_c = day.apparentTemperatureMinC,
                    precipitation_probability_max = day.precipitationProbabilityMax?.toLong(),
                    precipitation_mm = day.precipitationMm,
                    wind_max_kph = day.windMaxKph,
                    gust_max_kph = day.gustMaxKph,
                    uv_index_max = day.uvIndexMax,
                    sunrise_epoch_seconds = day.sunriseEpochSeconds,
                    sunset_epoch_seconds = day.sunsetEpochSeconds,
                    fetched_at_epoch_seconds = fetchedAt
                )
            }
            val retentionAt = maxOf(fetchedAt, Clock.System.now().epochSeconds)
            queries.deleteWeatherOutsideWindow(
                location_id = location.id,
                epoch_seconds = retentionAt - WEATHER_RETENTION_SECONDS,
                epoch_seconds_ = retentionAt + WEATHER_FUTURE_RETENTION_SECONDS
            )
            queries.deleteOldForecastSnapshots(retentionAt - SNAPSHOT_RETENTION_SECONDS)
        }
        return fetchedAt
    }

    override suspend fun searchCities(query: String, language: String): List<Location> =
        service.searchCities(query, language)

    override suspend fun setActiveLocation(location: Location) {
        val alreadySaved = queries.selectLocationById(location.id).executeAsOneOrNull() != null
        database.transaction {
            queries.deactivateLocations()
            if (alreadySaved) {
                queries.updateLocation(
                    name = location.name,
                    country = location.country,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    timezone = location.timezone,
                    is_active = 1,
                    region = location.region,
                    id = location.id
                )
            } else {
                if (savedLocations().size >= MAX_SAVED_LOCATIONS) {
                    throw SavedLocationLimitReachedException()
                }
                queries.insertOrReplaceLocation(
                    id = location.id,
                    name = location.name,
                    country = location.country,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    timezone = location.timezone,
                    is_active = 1,
                    region = location.region
                )
            }
        }
    }

    override fun deleteLocation(locationId: String) {
        database.transaction {
            queries.deleteWeatherForLocation(locationId)
            queries.deleteDailyForecastForLocation(locationId)
            queries.deleteAirQualityForLocation(locationId)
            queries.deleteLocationById(locationId)
        }
    }

    override fun updateLocationDetails(location: Location) {
        queries.updateLocationDetails(
            name = location.name,
            country = location.country,
            region = location.region,
            id = location.id
        )
    }

    override fun unitPreference(): UnitPreference = queries.selectSetting(UNIT_PREFERENCE_KEY)
        .executeAsOneOrNull()
        ?.let { stored -> UnitPreference.entries.firstOrNull { it.name == stored } }
        ?: UnitPreference.Automatic

    override fun setUnitPreference(preference: UnitPreference) {
        queries.upsertSetting(UNIT_PREFERENCE_KEY, preference.name)
    }

    override suspend fun importPendingWidgetRefresh(): Boolean =
        importPendingWidgetRefreshFromPlatform(this)

    internal fun importWidgetRefresh(
        payload: WidgetRefreshImportPayload,
        isCurrent: () -> Boolean = { true }
    ): Boolean {
        val active = activeLocation() ?: return false
        if (
            active.id != payload.locationId ||
            active.latitude != payload.latitude ||
            active.longitude != payload.longitude ||
            payload.fetchedAtEpochSeconds <= 0 ||
            payload.fetchedAtEpochSeconds >
            Clock.System.now().epochSeconds + MAX_WIDGET_FUTURE_SECONDS
        ) {
            return false
        }
        val forecast = try {
            WIDGET_JSON.decodeFromString(ForecastResponse.serializer(), payload.forecast)
        } catch (_: Throwable) {
            return false
        }
        if (forecast.toWeatherRows(payload.fetchedAtEpochSeconds).isEmpty()) return false
        val airRows = payload.airQuality?.let { raw ->
            try {
                val airQualityFetchedAt =
                    payload.airQualityFetchedAtEpochSeconds ?: payload.fetchedAtEpochSeconds
                require(airQualityFetchedAt > 0)
                require(
                    airQualityFetchedAt <=
                        Clock.System.now().epochSeconds + MAX_WIDGET_FUTURE_SECONDS
                )
                WIDGET_JSON.decodeFromString(AirQualityResponse.serializer(), raw)
                    .toAirQualityRows(airQualityFetchedAt)
            } catch (_: Throwable) {
                // AQI enrichment is optional; a malformed optional response must not discard weather.
                emptyList()
            }
        }.orEmpty()
        return try {
            database.transaction {
                require(isCurrent())
                require(queries.selectActiveLocation().executeAsOneOrNull()?.id == active.id)
                persistResponse(
                    location = active,
                    response = forecast,
                    recordForecast = true,
                    fetchedAt = payload.fetchedAtEpochSeconds,
                    onlyIfNewer = true
                )
                airRows.forEach { row ->
                    if ((
                            queries.selectAirQualityFetchedAt(active.id, row.epochSeconds)
                                .executeAsOneOrNull() ?: Long.MIN_VALUE
                            ) <= row.fetchedAtEpochSeconds
                    ) {
                        queries.insertOrReplaceAirQualityHour(
                            active.id, row.epochSeconds, row.usAqi?.toLong(), row.pm25, row.pm10,
                            row.dust, row.ozone, row.nitrogenDioxide, row.fetchedAtEpochSeconds
                        )
                    }
                }
                queries.deleteAirQualityBefore(
                    maxOf(payload.fetchedAtEpochSeconds, Clock.System.now().epochSeconds) -
                        AIR_QUALITY_RETENTION_SECONDS
                )
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    private companion object {
        const val TIMELINE_SECONDS = 24L * 60L * 60L
        const val HISTORY_SECONDS = 7L * 24L * 60L * 60L
        const val STALE_AFTER_SECONDS = 6L * 60L * 60L
        const val SNAPSHOT_RETENTION_SECONDS = 14L * 24L * 60L * 60L
        const val FORECAST_SNAPSHOT_HORIZON_SECONDS = 48L * 60L * 60L
        const val WEATHER_RETENTION_SECONDS = 8L * 24L * 60L * 60L
        const val WEATHER_FUTURE_RETENTION_SECONDS = 11L * 24L * 60L * 60L
        const val SECONDS_PER_HOUR = 60L * 60L
        const val SECONDS_PER_DAY = 24L * SECONDS_PER_HOUR
        const val AIR_QUALITY_RETENTION_SECONDS = 7L * SECONDS_PER_DAY
        const val UNIT_PREFERENCE_KEY = "unit_preference"
        const val MAX_WIDGET_FUTURE_SECONDS = 5L * 60L
    }
}

internal data class WidgetRefreshImportPayload(
    val deliveryId: String,
    val locationId: String,
    val latitude: Double,
    val longitude: Double,
    val fetchedAtEpochSeconds: Long,
    val forecast: String,
    val airQuality: String?,
    val airQualityFetchedAtEpochSeconds: Long?
)

internal expect suspend fun importPendingWidgetRefreshFromPlatform(
    repository: WeatherRepository
): Boolean

private val WIDGET_JSON = Json { ignoreUnknownKeys = true }

internal const val MAX_SAVED_LOCATIONS = 10

private fun weatherObservationEpochSeconds(): Flow<Long> = flow {
    while (true) {
        val now = Clock.System.now().epochSeconds
        emit(now)
        val secondsIntoInterval = now % OBSERVATION_REEVALUATION_SECONDS
        val secondsUntilNextInterval = OBSERVATION_REEVALUATION_SECONDS - secondsIntoInterval
        delay(secondsUntilNextInterval * 1_000L)
    }
}

private const val OBSERVATION_REEVALUATION_SECONDS = 15L * 60L

internal fun ForecastResponse.toDailyRows(fetchedAt: Long): List<DailyForecast> {
    val requiredSize = listOf(
        daily.time.size,
        daily.weatherCode.size,
        daily.temperatureMax.size,
        daily.temperatureMin.size,
        daily.apparentTemperatureMax.size,
        daily.apparentTemperatureMin.size,
        daily.windSpeedMax.size,
        daily.sunrise.size,
        daily.sunset.size
    ).min()
    return List(requiredSize) { index ->
        DailyForecast(
            epochSeconds = daily.time[index],
            weatherCode = daily.weatherCode[index],
            temperatureMaxC = daily.temperatureMax[index],
            temperatureMinC = daily.temperatureMin[index],
            apparentTemperatureMaxC = daily.apparentTemperatureMax[index],
            apparentTemperatureMinC = daily.apparentTemperatureMin[index],
            precipitationProbabilityMax = daily.precipitationProbabilityMax.getOrNull(index),
            precipitationMm = daily.precipitationSum.getOrNull(index),
            windMaxKph = daily.windSpeedMax[index],
            gustMaxKph = daily.windGustsMax.getOrNull(index),
            uvIndexMax = daily.uvIndexMax.getOrNull(index),
            sunriseEpochSeconds = daily.sunrise[index],
            sunsetEpochSeconds = daily.sunset[index],
            fetchedAtEpochSeconds = fetchedAt
        )
    }
}

internal fun AirQualityResponse.toAirQualityRows(fetchedAt: Long): List<AirQualityHour> =
    hourly.time.mapIndexed { index, epoch ->
        AirQualityHour(
            epochSeconds = epoch,
            usAqi = hourly.usAqi.getOrNull(index),
            pm25 = hourly.pm25.getOrNull(index),
            pm10 = hourly.pm10.getOrNull(index),
            dust = hourly.dust.getOrNull(index),
            ozone = hourly.ozone.getOrNull(index),
            nitrogenDioxide = hourly.nitrogenDioxide.getOrNull(index),
            fetchedAtEpochSeconds = fetchedAt
        )
    }

internal fun ForecastResponse.toWeatherRows(fetchedAt: Long): List<WeatherHour> {
    val requiredSize = listOf(
        hourly.time.size,
        hourly.temperature.size,
        hourly.apparentTemperature.size,
        hourly.weatherCode.size,
        hourly.windSpeed.size,
        hourly.humidity.size
    ).min()
    return (0 until requiredSize).mapNotNull { index ->
        if (!hourly.temperature[index].isFinite() ||
            !hourly.apparentTemperature[index].isFinite() ||
            !hourly.windSpeed[index].isFinite() ||
            hourly.windSpeed[index] < 0
        ) {
            return@mapNotNull null
        }
        val probability = hourly.precipitationProbability.getOrNull(index)?.takeIf { it in 0..100 }
        val rain = hourly.precipitation.getOrNull(index)?.takeIf { it.isFinite() && it >= 0 }
        val gust = hourly.windGusts.getOrNull(index)?.takeIf { it.isFinite() && it >= 0 }
        val uv = hourly.uvIndex.getOrNull(index)?.takeIf { it.isFinite() && it >= 0 }
        WeatherHour(
            epochSeconds = hourly.time[index],
            temperatureC = hourly.temperature[index],
            apparentTemperatureC = hourly.apparentTemperature[index],
            weatherCode = hourly.weatherCode[index],
            precipitationProbability = probability ?: 0,
            precipitationMm = rain ?: 0.0,
            windKph = hourly.windSpeed[index],
            gustKph = gust ?: 0.0,
            humidityPercent = hourly.humidity[index],
            uvIndex = uv ?: 0.0,
            fetchedAtEpochSeconds = fetchedAt,
            missingFields = (if (probability == null) WeatherHour.RAIN_PROBABILITY else 0) or
                (if (rain == null) WeatherHour.RAIN_AMOUNT else 0) or
                (if (gust == null) WeatherHour.GUST else 0) or
                (if (uv == null) WeatherHour.UV else 0)
        )
    }
}
