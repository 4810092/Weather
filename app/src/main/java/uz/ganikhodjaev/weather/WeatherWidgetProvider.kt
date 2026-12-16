package uz.ganikhodjaev.weather

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateUtils
import android.text.style.StyleSpan
import android.util.SizeF
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import uz.ganikhodjaev.weather.shared.model.WeatherCondition
import uz.ganikhodjaev.weather.shared.model.weatherCondition
import uz.ganikhodjaev.weather.surface.SurfaceWeatherRenderModel
import uz.ganikhodjaev.weather.surface.buildSurfaceWeatherRenderModel

class WeatherWidgetProvider : AppWidgetProvider() {
    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateWidgets(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_WIDGET_DATA_CHANGED) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, WeatherWidgetProvider::class.java)
            updateWidgets(context, manager, manager.getAppWidgetIds(component))
        }
    }

    private fun updateWidgets(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        val model = buildSurfaceWeatherRenderModel(
            preferences.all,
            System.currentTimeMillis() / 1000
        )
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        appWidgetIds.forEach { id ->
            val views = if (model.showsOpenAction) {
                RemoteViews(context.packageName, R.layout.weather_widget_empty).apply {
                    setOnClickPendingIntent(R.id.widget_root, openApp)
                }
            } else {
                sizedViews(manager.getAppWidgetOptions(id)) { width, height ->
                    weatherViews(context, model, width, height).apply {
                        setOnClickPendingIntent(R.id.widget_root, openApp)
                    }
                }
            }
            manager.updateAppWidget(id, views)
        }
    }

    @Suppress("DEPRECATION")
    private fun sizedViews(options: Bundle, render: (Float, Float) -> RemoteViews): RemoteViews {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sizes = options.getParcelableArrayList<SizeF>(
                AppWidgetManager.OPTION_APPWIDGET_SIZES
            )
            if (!sizes.isNullOrEmpty() && sizes.size <= 16) {
                return RemoteViews(sizes.associateWith { render(it.width, it.height) })
            }
        }
        val minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 180).toFloat()
        val minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110).toFloat()
        val maxWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, minWidth.toInt())
        val maxHeight = options.getInt(
            AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,
            minHeight.toInt()
        )
        return RemoteViews(
            render(maxWidth.toFloat(), minHeight),
            render(minWidth, maxHeight.toFloat())
        )
    }

    private fun weatherViews(
        context: Context,
        model: SurfaceWeatherRenderModel,
        width: Float,
        height: Float
    ): RemoteViews {
        val locale = context.resources.configuration.locales[0]
        val numbers = NumberFormat.getIntegerInstance(locale)
        val temperature = numbers.format(requireNotNull(model.temperature)) + model.temperatureUnit
        val weather = weatherCondition(requireNotNull(model.weatherCode))
        val (icon, label) = conditionResources(weather)
        val background = if (model.showsStaleStatus) {
            R.drawable.widget_background
        } else {
            weatherBackground(weather)
        }
        val condition = context.getString(label)
        val range = if (model.showsDailyRange) {
            context.getString(
                R.string.widget_temperature_range,
                model.temperatureMaximum,
                model.temperatureMinimum
            )
        } else {
            null
        }
        val percent = model.rainChance?.let {
            NumberFormat.getPercentInstance(locale).format(it / 100.0)
        }
        val precipitation = percent?.let { context.getString(R.string.widget_precipitation, it) }
        val airQuality = model.airQuality?.takeUnless { model.showsStaleStatus }
        val aqiLabel = airQuality?.let { context.getString(R.string.widget_aqi, it) }
        val metrics = listOfNotNull(aqiLabel, precipitation).joinToString("  ·  ")
        val updated = Date(requireNotNull(model.updatedAtEpochSeconds) * 1000)
        val time = android.text.format.DateFormat.getTimeFormat(context).format(updated)
        val date = DateFormat.getDateInstance(DateFormat.SHORT, locale).format(updated)
        val timestamp = if (DateUtils.isToday(updated.time)) time else "$date $time"
        val status = if (model.showsStaleStatus) {
            "${context.getString(R.string.saved_weather_short)} · $timestamp"
        } else {
            context.getString(R.string.last_updated, timestamp)
        }
        val description = listOfNotNull(
            model.location,
            temperature,
            condition,
            range?.let {
                context.getString(
                    R.string.widget_spoken_range,
                    model.temperatureMaximum,
                    model.temperatureMinimum
                )
            },
            metrics.takeIf { it.isNotEmpty() },
            context.getString(R.string.saved_weather).takeIf { model.showsStaleStatus },
            context.getString(R.string.last_updated, "$date $time")
        ).joinToString(". ")

        val fontScale = context.resources.configuration.fontScale.coerceAtLeast(1f)
        val compact = height < 126 * fontScale || width < 220 * fontScale
        val narrow = width < 175 * fontScale
        val spacious = height >= 190 * fontScale && width >= 270 * fontScale
        val short = height < 100 * fontScale
        val slim = height < 75 * fontScale
        val showOutlook = width >= 148 * fontScale
        val showMetrics = metrics.isNotEmpty() && !short
        val padding = when {
            slim -> 8
            compact -> 10
            spacious -> 20
            height < 150 * fontScale -> 12
            else -> 16
        }
        // Reserve the marker, its gap and the extra width of the bold AQI label.
        val markerWidth = if (aqiLabel == null) 0f else 14f + 4f * fontScale
        val availableWidth = width - 2 * padding
        val details = if (aqiLabel != null &&
            percent != null &&
            textWidth(context, metrics, 13f) + markerWidth > availableWidth
        ) {
            "$aqiLabel  ·  $percent"
        } else {
            metrics
        }
        val footerWidth = textWidth(context, details, 13f) + markerWidth +
            textWidth(context, status, 12f)
        val inlineStatus = showMetrics &&
            width >= 260 * fontScale &&
            footerWidth + 16 <= availableWidth
        val footer = when {
            !slim -> status
            model.showsStaleStatus -> context.getString(R.string.saved_weather_short)
            else -> time
        }
        val inset = (padding * context.resources.displayMetrics.density + 0.5f).toInt()
        return RemoteViews(context.packageName, R.layout.weather_widget).apply {
            setInt(R.id.widget_root, "setBackgroundResource", background)
            setViewPadding(R.id.widget_root, inset, inset, inset, inset)
            setContentDescription(R.id.widget_root, description)
            setTextViewText(R.id.widget_location, model.location)
            setTextViewText(R.id.widget_temperature, temperature)
            setImageViewResource(R.id.widget_icon, icon)
            setTextViewText(R.id.widget_condition, condition)
            setTextViewText(R.id.widget_temperature_range, range)
            val highlighted = SpannableString(details)
            if (aqiLabel != null) {
                highlighted.setSpan(
                    StyleSpan(Typeface.BOLD),
                    0,
                    aqiLabel.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            setTextViewText(R.id.widget_details, highlighted)
            setTextViewCompoundDrawablesRelative(
                R.id.widget_details,
                airQualityMarker(airQuality),
                0,
                0,
                0
            )
            setTextViewText(R.id.widget_status_inline, status)
            setTextViewText(R.id.widget_status, footer)
            setViewVisibility(R.id.widget_outlook, visible(showOutlook))
            setViewVisibility(R.id.widget_temperature_range, visible(range != null))
            setViewVisibility(R.id.widget_details, visible(showMetrics))
            setViewVisibility(R.id.widget_divider, visible(!short))
            setViewVisibility(R.id.widget_status_inline, visible(inlineStatus))
            setViewVisibility(R.id.widget_status, visible(!inlineStatus))
            val citySize = when {
                slim -> 13f
                compact -> 14f
                spacious -> 18f
                else -> 16f
            }
            val temperatureSize = when {
                slim -> 21f
                narrow -> 26f
                compact -> 32f
                spacious -> 58f
                else -> 42f
            }
            textSize(R.id.widget_location, citySize)
            textSize(R.id.widget_temperature, temperatureSize)
            textSize(R.id.widget_condition, if (spacious) 18f else citySize - 1f)
            textSize(R.id.widget_temperature_range, if (compact) 12f else 13f)
            textSize(R.id.widget_status, if (slim) 11f else 12f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val iconSize = when {
                    spacious -> 40f
                    narrow -> 24f
                    else -> 28f
                }
                setViewLayoutWidth(R.id.widget_icon, iconSize, TypedValue.COMPLEX_UNIT_DIP)
                setViewLayoutHeight(R.id.widget_icon, iconSize, TypedValue.COMPLEX_UNIT_DIP)
            }
        }
    }

    private fun RemoteViews.textSize(id: Int, sp: Float) {
        setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, sp)
    }

    private fun textWidth(context: Context, value: String, sp: Float): Float {
        val metrics = context.resources.displayMetrics
        val paint = Paint().apply {
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, metrics)
        }
        return paint.measureText(value) / metrics.density
    }

    private fun visible(show: Boolean): Int = if (show) View.VISIBLE else View.GONE

    private fun airQualityMarker(aqi: Int?): Int = when {
        aqi == null -> 0
        aqi <= 50 -> R.drawable.widget_aqi_good
        aqi <= 100 -> R.drawable.widget_aqi_moderate
        else -> R.drawable.widget_aqi_elevated
    }

    private fun weatherBackground(weather: WeatherCondition): Int = when (weather) {
        WeatherCondition.Clear, WeatherCondition.MainlyClear -> R.drawable.widget_sky_sun
        WeatherCondition.Cloudy, WeatherCondition.Fog -> R.drawable.widget_sky_cloud
        WeatherCondition.Drizzle,
        WeatherCondition.Rain,
        WeatherCondition.Showers -> R.drawable.widget_sky_rain
        WeatherCondition.Snow -> R.drawable.widget_sky_snow
        WeatherCondition.Thunderstorm -> R.drawable.widget_sky_storm
        WeatherCondition.Unknown -> R.drawable.widget_background
    }

    private fun conditionResources(weather: WeatherCondition): Pair<Int, Int> = when (weather) {
        WeatherCondition.Clear -> R.drawable.widget_clear to R.string.widget_condition_clear
        WeatherCondition.MainlyClear ->
            R.drawable.widget_mainly_clear to
                R.string.widget_condition_mostly_clear
        WeatherCondition.Cloudy -> R.drawable.widget_cloudy to R.string.widget_condition_cloudy
        WeatherCondition.Fog -> R.drawable.widget_fog to R.string.widget_condition_foggy
        WeatherCondition.Drizzle -> R.drawable.widget_drizzle to R.string.widget_condition_drizzle
        WeatherCondition.Rain -> R.drawable.widget_rain to R.string.widget_condition_rain
        WeatherCondition.Snow -> R.drawable.widget_snow to R.string.widget_condition_snow
        WeatherCondition.Showers -> R.drawable.widget_showers to R.string.widget_condition_showers
        WeatherCondition.Thunderstorm ->
            R.drawable.widget_storm to
                R.string.widget_condition_thunderstorm
        WeatherCondition.Unknown ->
            R.drawable.widget_thermometer to R.string.widget_condition_unknown
    }

    private companion object {
        const val PREFERENCES_NAME = "nimbo_surface_weather"
        const val ACTION_WIDGET_DATA_CHANGED =
            "uz.ganikhodjaev.weather.action.WIDGET_DATA_CHANGED"
    }
}
