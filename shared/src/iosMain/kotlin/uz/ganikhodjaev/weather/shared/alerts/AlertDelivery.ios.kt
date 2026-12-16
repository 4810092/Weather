package uz.ganikhodjaev.weather.shared.alerts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlin.time.Clock
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSUserDefaults
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import uz.ganikhodjaev.weather.shared.PlatformContext

@Composable
internal actual fun rememberAlertPermission(
    context: PlatformContext,
    result: (Boolean) -> Unit
): () -> Unit {
    val callback by rememberUpdatedState(result)
    return {
        UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound
        ) { granted, _ ->
            NSOperationQueue.mainQueue.addOperationWithBlock { callback(granted) }
        }
    }
}

internal actual fun alertDelivery(context: PlatformContext): AlertDelivery = AppleAlerts

private object AppleAlerts : AlertDelivery {
    private fun id(kind: ForecastAlert) = "nimbo.forecast.${kind.name}"

    override fun enabled(kind: ForecastAlert): Boolean =
        NSUserDefaults.standardUserDefaults.boolForKey(id(kind))

    override fun enable(kind: ForecastAlert, value: Boolean) {
        NSUserDefaults.standardUserDefaults.setBool(value, forKey = id(kind))
    }

    override fun replace(kind: ForecastAlert, item: Delivery?) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val now = Clock.System.now().epochSeconds
        val identifier = id(kind)
        if (item == null || item.time <= now) {
            center.removePendingNotificationRequestsWithIdentifiers(listOf(identifier))
            if (!enabled(
                    kind
                )
            ) {
                center.removeDeliveredNotificationsWithIdentifiers(listOf(identifier))
            }
            return
        }
        val content = UNMutableNotificationContent().apply {
            setTitle(item.title)
            setBody(item.body)
            setSound(UNNotificationSound.defaultSound)
        }
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
            (item.time - now).toDouble(),
            repeats = false
        )
        val request = UNNotificationRequest.requestWithIdentifier(identifier, content, trigger)
        center.addNotificationRequest(request) { error ->
            if (error != null) println("Forecast reminder not scheduled")
        }
    }
}
