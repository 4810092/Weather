package uz.ganikhodjaev.weather.shared.ui

import platform.Foundation.NSLocale
import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle

internal actual fun decimalFormatter(localeTag: String): (Double) -> String {
    val formatter = NSNumberFormatter().apply {
        locale = NSLocale(localeIdentifier = localeTag)
        numberStyle = NSNumberFormatterDecimalStyle
        maximumFractionDigits = 2u
        usesGroupingSeparator = false
    }
    return { formatter.stringFromNumber(NSNumber(double = it)) ?: it.toString() }
}
