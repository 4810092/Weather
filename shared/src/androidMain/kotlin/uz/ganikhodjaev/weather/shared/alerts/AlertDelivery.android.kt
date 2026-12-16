package uz.ganikhodjaev.weather.shared.alerts

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit
import uz.ganikhodjaev.weather.shared.PlatformContext

private const val CHANNEL = "nimbo_forecast"
private const val GROUP = "nimbo_alerts"
private val managerId = { kind: ForecastAlert -> "forecast_${kind.name}" }

private fun Context.canNotify(): Boolean {
    val manager = getSystemService(NotificationManager::class.java)
    return manager.areNotificationsEnabled() &&
        (
            Build.VERSION.SDK_INT < 26 ||
                manager.getNotificationChannel(CHANNEL)?.importance !=
                NotificationManager.IMPORTANCE_NONE
            )
}

@Composable
internal actual fun rememberAlertPermission(
    context: PlatformContext,
    result: (Boolean) -> Unit
): () -> Unit {
    val app = context.applicationContext
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        result(it && app.canNotify())
    }
    return {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            request.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            result(app.canNotify())
        }
    }
}

internal actual fun alertDelivery(context: PlatformContext): AlertDelivery =
    AndroidAlerts(context.applicationContext)

private class AndroidAlerts(val app: Context) : AlertDelivery {
    private val preferences = app.getSharedPreferences(GROUP, Context.MODE_PRIVATE)

    override fun enabled(kind: ForecastAlert): Boolean = preferences.getBoolean(kind.name, false)

    override fun enable(kind: ForecastAlert, value: Boolean) {
        preferences.edit().putBoolean(kind.name, value).apply()
    }

    override fun replace(kind: ForecastAlert, item: Delivery?) {
        val work = WorkManager.getInstance(app)
        val id = managerId(kind)
        val now = System.currentTimeMillis() / 1000
        if (item == null || item.time <= now || !app.canNotify()) {
            work.cancelUniqueWork(id)
            if (!enabled(kind)) app.getSystemService(NotificationManager::class.java).cancel(id, 0)
            return
        }
        val request = OneTimeWorkRequestBuilder<ForecastAlertWorker>()
            .setInitialDelay(item.time - now, TimeUnit.SECONDS)
            .setInputData(
                workDataOf(
                    "kind" to kind.name,
                    "time" to item.time,
                    "title" to item.title,
                    "body" to item.body
                )
            ).build()
        work.enqueueUniqueWork(id, ExistingWorkPolicy.REPLACE, request)
    }
}

class ForecastAlertWorker(private val app: Context, params: WorkerParameters) :
    Worker(app, params) {
    override fun doWork(): Result {
        val kind = ForecastAlert.entries.firstOrNull { it.name == inputData.getString("kind") }
            ?: return Result.failure()
        val scheduled = inputData.getLong("time", 0)
        val delay = System.currentTimeMillis() / 1000 - scheduled
        val validFor = if (kind == ForecastAlert.Morning) 3600L else 1800L
        if (isStopped ||
            delay !in 0 until validFor ||
            !app.canNotify() ||
            !AndroidAlerts(app).enabled(kind)
        ) {
            return Result.success()
        }
        val intent =
            app.packageManager.getLaunchIntentForPackage(app.packageName) ?: return Result.failure()
        val open = PendingIntent.getActivity(app, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val manager = app.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "Nimbo", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val notice = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(uz.ganikhodjaev.weather.shared.R.drawable.ic_nimbo_forecast)
            .setContentTitle(inputData.getString("title"))
            .setContentText(inputData.getString("body"))
            .setContentIntent(open)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setTimeoutAfter((validFor - delay) * 1000)
            .build()
        if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            if (!isStopped) manager.notify(managerId(kind), 0, notice)
        }
        return Result.success()
    }
}
