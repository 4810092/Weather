package uz.ganikhodjaev.weather.shared.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.intl.Locale
import org.jetbrains.compose.resources.stringResource
import uz.ganikhodjaev.weather.shared.model.DisplayUnits
import uz.ganikhodjaev.weather.shared.model.UnitSystem
import uz.ganikhodjaev.weather.shared.resources.*

internal expect fun decimalFormatter(localeTag: String): (Double) -> String

@Composable
internal fun formatWeatherNumber(value: Double): String {
    val localeTag = Locale.current.toLanguageTag()
    val format = remember(localeTag) { decimalFormatter(localeTag) }
    return format(value)
}

internal val DisplayUnits.windSymbol: String
    @Composable get() = stringResource(
        if (system == UnitSystem.Metric) Res.string.unit_kmh else Res.string.unit_mph
    )

internal val DisplayUnits.precipitationSymbol: String
    @Composable get() = stringResource(
        if (system == UnitSystem.Metric) Res.string.unit_mm else Res.string.unit_inch
    )

@Composable
internal fun DisplayUnits.precipitationText(millimetres: Double): String =
    "${formatWeatherNumber(precipitation(millimetres))} $precipitationSymbol"
