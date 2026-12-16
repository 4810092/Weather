package uz.ganikhodjaev.weather.shared

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ComposeUIViewController
import uz.ganikhodjaev.weather.shared.ui.ForecastDivision
import uz.ganikhodjaev.weather.shared.ui.LocalForecastDivision
import uz.ganikhodjaev.weather.shared.ui.NimboDynamicType

// One per scene. Moving between displays must not recreate the app or its back stack.
class ForecastWindow {
    internal var division by mutableStateOf<ForecastDivision?>(null)
        private set

    fun clearDivision() {
        division = null
    }

    fun setDivision(
        vertical: Boolean,
        start: Double,
        end: Double,
        extent: Double,
        active: Boolean
    ) {
        division =
            ForecastDivision(vertical, start.toFloat(), end.toFloat(), extent.toFloat(), active)
    }
}

fun MainViewController(window: ForecastWindow) = ComposeUIViewController {
    CompositionLocalProvider(LocalForecastDivision provides window.division) {
        NimboDynamicType {
            NimboApp(PlatformContext())
        }
    }
}
