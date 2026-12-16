package uz.ganikhodjaev.weather.shared.alerts

import androidx.compose.runtime.Composable
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.getString
import uz.ganikhodjaev.weather.shared.PlatformContext
import uz.ganikhodjaev.weather.shared.model.DisplayUnits
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot
import uz.ganikhodjaev.weather.shared.resources.*
import uz.ganikhodjaev.weather.shared.ui.formatLocalHour

internal val ForecastAlert.label
    get() = when (this) {
        ForecastAlert.Rain -> Res.string.alert_rain
        ForecastAlert.Air -> Res.string.alert_air
        ForecastAlert.Morning -> Res.string.alert_morning
    }

internal data class Delivery(val time: Long, val title: String, val body: String)

internal interface AlertDelivery {
    fun enabled(kind: ForecastAlert): Boolean

    fun enable(kind: ForecastAlert, value: Boolean)

    fun replace(kind: ForecastAlert, item: Delivery?)
}

internal expect fun alertDelivery(context: PlatformContext): AlertDelivery

@Composable
internal expect fun rememberAlertPermission(
    context: PlatformContext,
    result: (Boolean) -> Unit
): () -> Unit

private val scheduling = Mutex()

// Reminders are optional. Scheduler failures must not prevent a weather refresh.
internal suspend fun scheduleForecastAlerts(
    context: PlatformContext,
    weather: WeatherSnapshot,
    units: DisplayUnits,
    isCurrent: suspend () -> Boolean
) {
    try {
        scheduling.withLock {
            val store = alertDelivery(context)
            if (ForecastAlert.entries.none(store::enabled)) return
            val plans = planAlerts(weather, units, Clock.System.now().epochSeconds)
            val city = weather.location.name.ifBlank { weather.location.country }
            val items = plans.associate { plan ->
                val time = formatLocalHour(plan.eventAt, weather.location.timezone)
                val title = getString(plan.kind.label)
                plan.kind to Delivery(
                    plan.deliverAt,
                    "$city · $title",
                    if (plan.kind ==
                        ForecastAlert.Morning
                    ) {
                        plan.detail
                    } else {
                        "$time · ${plan.detail}"
                    }
                )
            }
            if (!isCurrent()) return
            for (kind in ForecastAlert.entries) {
                if (store.enabled(kind)) store.replace(kind, items[kind])
            }
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        println("Forecast reminders unavailable")
    }
}

internal fun cancelForecastAlerts(context: PlatformContext) {
    val store = alertDelivery(context)
    ForecastAlert.entries.filter(store::enabled).forEach { kind ->
        runCatching { store.replace(kind, null) }
    }
}
