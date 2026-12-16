package uz.ganikhodjaev.weather.shared.ui

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.flow.first

internal val LocalForecastDivision = compositionLocalOf<ForecastDivision?> { null }

// Coordinates in UIKit points, relative to the safe area, from the physical left or top.
internal data class ForecastDivision(
    val vertical: Boolean,
    val start: Float,
    val end: Float,
    val extent: Float,
    val active: Boolean
)

internal data class ForecastSplit(val stacked: Boolean, val first: Float, val second: Float)

internal fun ForecastDivision.split(width: Float, height: Float, rtl: Boolean): ForecastSplit? {
    val available = if (vertical) width else height
    // During rotation, the native reservation and Compose constraints can arrive a frame apart.
    if (abs(available - extent) > 2f ||
        !start.isFinite() ||
        !end.isFinite() ||
        !extent.isFinite() ||
        start > end
    ) {
        return null
    }
    if (!vertical && !active) {
        return if (width >= 640f) ForecastSplit(false, width / 2, width / 2) else null
    }
    val before = start
    val after = available - end
    if (minOf(before, after) < 260f) return null
    return if (vertical && rtl) {
        ForecastSplit(false, after, before)
    } else {
        ForecastSplit(!vertical, before, after)
    }
}

@Composable
internal fun ForecastPanes(
    split: ForecastSplit?,
    focusDetails: Boolean,
    header: @Composable () -> Unit,
    summary: @Composable () -> Unit,
    timeline: @Composable () -> Unit,
    hour: @Composable () -> Unit,
    details: @Composable () -> Unit
) {
    val single = rememberScrollState()
    val primary = rememberScrollState()
    val secondary = rememberScrollState()
    var boundary by remember { mutableIntStateOf(0) }
    var wasSplit by remember { mutableStateOf(split != null) }
    var readingDetails by remember { mutableStateOf(focusDetails) }
    var stackedHourHeight by remember { mutableIntStateOf(0) }
    val twoPanes = split != null
    LaunchedEffect(focusDetails) { readingDetails = focusDetails }
    LaunchedEffect(primary) {
        primary.interactionSource.interactions.collect {
            if (it is DragInteraction.Start) readingDetails = false
        }
    }
    LaunchedEffect(secondary) {
        secondary.interactionSource.interactions.collect {
            if (it is DragInteraction.Start) readingDetails = true
        }
    }
    LaunchedEffect(twoPanes) {
        if (twoPanes != wasSplit) {
            if (twoPanes) {
                readingDetails = single.value >= boundary && boundary > 0
                if (readingDetails) {
                    secondary.scrollTo(single.value - boundary)
                } else {
                    primary.scrollTo(single.value)
                }
            } else {
                if (boundary == 0) {
                    snapshotFlow { boundary }.first { it > 0 }
                }
                val offset = (secondary.value - stackedHourHeight).coerceAtLeast(0)
                single.scrollTo(if (readingDetails) boundary + offset else primary.value)
            }
            wasSplit = twoPanes
        }
    }
    if (split == null) {
        Column(Modifier.fillMaxSize().padding(vertical = 8.dp)) {
            header()
            Column(
                Modifier.weight(1f).verticalScroll(single).testTag("forecast-scroll")
            ) {
                Column(Modifier.onSizeChanged { boundary = it.height }) {
                    summary()
                    Spacer(Modifier.height(20.dp))
                    timeline()
                    hour()
                }
                details()
            }
        }
        return
    }
    Box(Modifier.fillMaxSize()) {
        val first = if (split.stacked) {
            Modifier.height(split.first.dp).fillMaxWidth()
        } else {
            Modifier.width(split.first.dp).fillMaxHeight()
        }
        val second = if (split.stacked) {
            Modifier.height(split.second.dp).fillMaxWidth()
        } else {
            Modifier.width(split.second.dp).fillMaxHeight()
        }
        Column(first.align(Alignment.TopStart).padding(vertical = 8.dp)) {
            header()
            Column(Modifier.weight(1f).verticalScroll(primary).testTag("forecast-scroll")) {
                if (split.stacked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(0.4f)) { summary() }
                        Column(Modifier.weight(0.6f)) { timeline() }
                    }
                } else {
                    summary()
                    Spacer(Modifier.height(20.dp))
                    timeline()
                    hour()
                }
            }
        }
        Column(
            second.align(Alignment.BottomEnd).padding(vertical = 8.dp)
                .verticalScroll(secondary).testTag("forecast-details")
        ) {
            Column(Modifier.onSizeChanged { stackedHourHeight = it.height }) {
                if (split.stacked) hour()
            }
            details()
        }
    }
}
