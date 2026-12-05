package uz.ganikhodjaev.weather.shared.ui

import java.text.NumberFormat
import java.util.Locale

internal actual fun decimalFormatter(localeTag: String): (Double) -> String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag(localeTag)).apply {
        maximumFractionDigits = 2
        isGroupingUsed = false
    }
    return { formatter.format(it) }
}
