package uz.ganikhodjaev.weather.shared.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import kotlin.test.Test
import uz.ganikhodjaev.weather.shared.model.WeatherHour

@OptIn(ExperimentalTestApi::class)
class HourlyAccessibilityUnitsTest {
    @Test
    fun russianSpokenForecastUsesTheMeasuredQuantity() = withTestLocale("ru-RU") {
        runAndroidComposeUiTest<NimboLocaleTestActivity> {
            val base = contentState()
            var value by mutableStateOf(0)
            setContent {
                val hour = base.weather.current.copy(
                    temperatureC = -value.toDouble(),
                    apparentTemperatureC = value.toDouble(),
                    precipitationProbability = value
                )
                TestWeatherScreen(
                    base.copy(weather = base.weather.copy(current = hour, timeline = listOf(hour)))
                )
            }
            for ((number, degrees, percent) in listOf(
                Triple(1, "градус", "процент"),
                Triple(4, "градуса", "процента"),
                Triple(5, "градусов", "процентов"),
                Triple(11, "градусов", "процентов"),
                Triple(14, "градусов", "процентов"),
                Triple(21, "градус", "процент")
            )) {
                runOnIdle { value = number }
                val phrase = "-$number $degrees. Ощущается как $number $degrees. " +
                    "Вероятность осадков $number $percent."
                onNode(
                    isSelected() and hasContentDescription(phrase, substring = true)
                ).assertIsDisplayed()
            }
        }
    }

    @Test
    fun englishSingularDegreeWorksForBothSignsWithUnknownRain() = withTestLocale("en-US") {
        runAndroidComposeUiTest<NimboLocaleTestActivity> {
            val base = contentState()
            val hour = base.weather.current.copy(
                temperatureC = 1.0,
                apparentTemperatureC = -1.0,
                missingFields = WeatherHour.RAIN_PROBABILITY
            )
            setContent {
                TestWeatherScreen(
                    base.copy(weather = base.weather.copy(current = hour, timeline = listOf(hour)))
                )
            }
            val unknown = "Feels like -1 degree. Chance of precipitation unavailable."
            onNode(
                isSelected() and hasContentDescription("1 degree,", substring = true) and
                    hasContentDescription(unknown, substring = true)
            ).assertIsDisplayed()
        }
    }
}
