package uz.ganikhodjaev.weather.shared.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import uz.ganikhodjaev.weather.shared.model.Location
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot

class ClothingAdviceTest {
    private val now = 1_775_000_000L
    private val current = WeatherHour(now, 28.0, 24.0, 0, 0, 0.0, 7.0, 10.0, 40, 2.0, now)
    private val forecast = WeatherSnapshot(
        location = Location("tashkent", "Toshkent", "UZ", 41.3, 69.2, "Asia/Tashkent"),
        current = current,
        timeline = listOf(current),
        observedAtEpochSeconds = now,
        fetchedAtEpochSeconds = now,
        isStale = false
    )

    @Test
    fun selectedHoursUseApparentTemperatureAtEachClothingBoundary() {
        val upcoming = current.copy(epochSeconds = now + 3_600)
        for ((temperature, outfit) in listOf(
            -0.1 to Outfit.WinterCoat,
            0.0 to Outfit.WarmJacket,
            9.9 to Outfit.WarmJacket,
            10.0 to Outfit.LightJacket,
            16.9 to Outfit.LightJacket,
            17.0 to Outfit.LightLayers,
            23.9 to Outfit.LightLayers,
            24.0 to Outfit.BreathableClothes
        )) {
            val hour = upcoming.copy(apparentTemperatureC = temperature)
            assertEquals(outfit, clothingAdvice(forecast, hour, now)?.outfit)
        }
        for (invalid in listOf(Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY)) {
            assertNull(clothingAdvice(forecast, current.copy(apparentTemperatureC = invalid), now))
        }
    }

    @Test
    fun precipitationSignalsAreIndependentAndMissingFieldsStayUnknown() {
        val chance = current.copy(precipitationProbability = 60)
        val amount = current.copy(precipitationMm = 0.5)
        assertTrue(needsWaterproofShoes(chance.copy(missingFields = WeatherHour.RAIN_AMOUNT)))
        assertTrue(needsWaterproofShoes(amount.copy(missingFields = WeatherHour.RAIN_PROBABILITY)))
        assertFalse(needsWaterproofShoes(chance.copy(missingFields = WeatherHour.RAIN_PROBABILITY)))
        assertFalse(needsWaterproofShoes(amount.copy(missingFields = WeatherHour.RAIN_AMOUNT)))
        assertFalse(
            needsWaterproofShoes(
                current.copy(precipitationProbability = 59, precipitationMm = 0.49)
            )
        )
        assertFalse(
            needsWaterproofShoes(
                current.copy(
                    precipitationProbability = 101,
                    precipitationMm = Double.POSITIVE_INFINITY
                )
            )
        )
        val legacy = current.copy(missingFields = WeatherHour.ALL_OPTIONAL_FIELDS)
        assertFalse(needsWaterproofShoes(legacy))
        for (code in listOf(51, 61, 71, 80, 95)) {
            assertTrue(needsWaterproofShoes(legacy.copy(weatherCode = code)))
        }
    }

    @Test
    fun pastHoursAndSelectionsOutsideTheForecastWindowHaveNoAdvice() {
        assertNotNull(clothingAdvice(forecast, current, now + 3_599))
        assertNull(clothingAdvice(forecast, current, now + 3_600))
        val last = current.copy(epochSeconds = now + 86_400)
        assertNotNull(clothingAdvice(forecast, last, now))
        assertNull(clothingAdvice(forecast, last.copy(epochSeconds = now + 86_401), now))
    }

    @Test
    fun bothTheSnapshotAndTheSelectedHourMustBeFresh() {
        assertNull(clothingAdvice(forecast.copy(isStale = true), current, now))
        for (age in listOf(-301L, -300L, 21_600L, 21_601L)) {
            val fresh = age in -300L..21_600L
            val snapshot = forecast.copy(fetchedAtEpochSeconds = now - age)
            val hour = current.copy(fetchedAtEpochSeconds = now - age)
            assertEquals(fresh, clothingAdvice(snapshot, current, now) != null)
            assertEquals(fresh, clothingAdvice(forecast, hour, now) != null)
        }
    }

    private fun needsWaterproofShoes(hour: WeatherHour): Boolean =
        assertNotNull(clothingAdvice(forecast, hour, now)).waterproofShoes
}
