package uz.ganikhodjaev.weather.shared.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState as rememberVerticalScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.Clock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import uz.ganikhodjaev.weather.shared.domain.BestTimeOutsideEngine
import uz.ganikhodjaev.weather.shared.domain.OutsideRecommendation
import uz.ganikhodjaev.weather.shared.domain.TemperatureComparison
import uz.ganikhodjaev.weather.shared.domain.UpcomingInsight
import uz.ganikhodjaev.weather.shared.domain.WeatherInsightEngine
import uz.ganikhodjaev.weather.shared.domain.WeatherInsights
import uz.ganikhodjaev.weather.shared.domain.clothingAdvice
import uz.ganikhodjaev.weather.shared.formatShareMessage
import uz.ganikhodjaev.weather.shared.model.DailyForecast
import uz.ganikhodjaev.weather.shared.model.DisplayUnits
import uz.ganikhodjaev.weather.shared.model.Location
import uz.ganikhodjaev.weather.shared.model.ThemePreference
import uz.ganikhodjaev.weather.shared.model.UnitPreference
import uz.ganikhodjaev.weather.shared.model.WeatherCondition
import uz.ganikhodjaev.weather.shared.model.WeatherHour
import uz.ganikhodjaev.weather.shared.model.WeatherSnapshot
import uz.ganikhodjaev.weather.shared.model.latestAirQualityAt
import uz.ganikhodjaev.weather.shared.model.weatherCondition
import uz.ganikhodjaev.weather.shared.onboarding.UzbekistanQuickCity
import uz.ganikhodjaev.weather.shared.onboarding.UzbekistanQuickLocation
import uz.ganikhodjaev.weather.shared.presentation.UiMessage
import uz.ganikhodjaev.weather.shared.presentation.WeatherUiState
import uz.ganikhodjaev.weather.shared.resources.*
import uz.ganikhodjaev.weather.shared.resources.Res

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun WeatherScreen(
    state: WeatherUiState,
    onRetry: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onLocationSelected: (Location) -> Unit,
    onLocationDeleted: (Location) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onChangeLocation: () -> Unit,
    onCancelLocationChange: () -> Unit,
    onUnitPreferenceChanged: (UnitPreference) -> Unit,
    onShareText: (String) -> Unit,
    shareUrl: String,
    reviewUrl: String,
    supportUrl: String,
    onAddLocationFromFirstForecastTip: () -> Unit,
    onDismissFirstForecastTip: () -> Unit,
    themePreference: ThemePreference,
    alertSettings: @Composable () -> Unit = {},
    onThemePreferenceChanged: (ThemePreference) -> Unit
) {
    var page by rememberSaveable { mutableStateOf("forecast") }
    val savedScreens = rememberSaveableStateHolder()
    NimboBackHandler(
        enabled =
        page != "forecast" || (state as? WeatherUiState.ChooseLocation)?.canCancel == true
    ) {
        if (page == "licenses") {
            page = "settings"
        } else if (page == "settings") {
            page = "forecast"
        } else {
            onCancelLocationChange()
        }
    }
    val condition = (state as? WeatherUiState.Content)?.weather?.current?.weatherCode
        ?.let(::weatherCondition) ?: WeatherCondition.Cloudy
    val sceneWeather = (state as? WeatherUiState.Content)?.weather
    val sceneNow = rememberWeatherNow()
    val daylight = sceneWeather?.let { daylightAt(it, sceneNow, sceneNow) } ?: DaylightPhase.Unknown
    NimboGlassScene(condition, daylight) {
        val transitionKey = when (state) {
            is WeatherUiState.Content -> "$page:${state.weather.location.id}"
            is WeatherUiState.ChooseLocation -> "places"
            is WeatherUiState.EmptyError -> "error"
            WeatherUiState.Loading -> "loading"
        }
        Box(Modifier.fillMaxSize().quietTransition(transitionKey)) {
            when (state) {
                WeatherUiState.Loading -> LoadingScreen()
                is WeatherUiState.ChooseLocation -> ChooseLocationScreen(
                    state = state,
                    onQueryChanged = onSearchQueryChanged,
                    onLocationSelected = onLocationSelected,
                    onLocationDeleted = onLocationDeleted,
                    onUseDeviceLocation = onUseDeviceLocation,
                    onCancel = onCancelLocationChange
                )
                is WeatherUiState.EmptyError -> ErrorScreen(
                    message = state.message.localized(),
                    onRetry = onRetry,
                    onChangeLocation = onChangeLocation
                )
                is WeatherUiState.Content -> when (page) {
                    "settings" -> SettingsScreen(
                        state,
                        themePreference,
                        onUnitPreferenceChanged,
                        onThemePreferenceChanged,
                        reviewUrl,
                        alertSettings,
                        { page = "forecast" },
                        { page = "licenses" }
                    )
                    "licenses" -> LibraryLicenses { page = "settings" }
                    // The picker/loading remove Content from composition. Scope restoration by
                    // city too: rememberSaveable inputs alone cannot reject another city's state.
                    else -> savedScreens.SaveableStateProvider(
                        "forecast:${state.weather.location.id}"
                    ) {
                        WeatherContent(
                            state,
                            onRetry,
                            onChangeLocation,
                            onShareText,
                            shareUrl,
                            onAddLocationFromFirstForecastTip,
                            onDismissFirstForecastTip,
                            onSettings = { page = "settings" }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChooseLocationScreen(
    state: WeatherUiState.ChooseLocation,
    onQueryChanged: (String) -> Unit,
    onLocationSelected: (Location) -> Unit,
    onLocationDeleted: (Location) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onCancel: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    val selectLocation: (Location) -> Unit = { location ->
        keyboard?.hide()
        focus.clearFocus()
        onLocationSelected(location)
    }
    var pendingDeletion by remember { mutableStateOf<Location?>(null) }
    pendingDeletion?.let { location ->
        // Dialogs have their own opaque surface rather than the ambient scene.
        CompositionLocalProvider(LocalGlassScene provides false) {
            AlertDialog(
                onDismissRequest = { pendingDeletion = null },
                title = { Text(stringResource(Res.string.remove_saved_place)) },
                text = {
                    Text(
                        stringResource(
                            Res.string.remove_saved_place_message,
                            location.name.ifBlank { stringResource(Res.string.current_location) }
                        )
                    )
                },
                confirmButton = {
                    GlassButton(
                        onClick = {
                            onLocationDeleted(location)
                            pendingDeletion = null
                        }
                    ) {
                        Text(stringResource(Res.string.remove))
                    }
                },
                dismissButton = {
                    GlassButton(onClick = { pendingDeletion = null }) {
                        Text(stringResource(Res.string.cancel))
                    }
                }
            )
        }
    }
    val browsing = state.query.isBlank()
    val searchLabel = stringResource(Res.string.search_city)
    var searchFocused by remember { mutableStateOf(false) }
    val searchShape = RoundedCornerShape(28.dp)
    BoxWithConstraints(Modifier.fillMaxSize().safeContentPadding().imePadding()) {
        val compactHeader = maxHeight < 320.dp
        Column(
            modifier = Modifier.align(Alignment.TopCenter)
                .widthIn(max = 640.dp).fillMaxWidth().fillMaxHeight()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(
                    horizontal = 24.dp,
                    vertical = if (compactHeader) 8.dp else 12.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    if (!compactHeader) {
                        Text(
                            stringResource(Res.string.brand),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        stringResource(Res.string.choose_city),
                        style = if (compactHeader) {
                            MaterialTheme.typography.titleLarge
                        } else {
                            MaterialTheme.typography.headlineSmall
                        },
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                if (state.canCancel) {
                    GlassIconButton(onClick = {
                        keyboard?.hide()
                        focus.clearFocus()
                        onCancel()
                    }) {
                        Icon(
                            painterResource(Res.drawable.ic_weather_clear_search),
                            stringResource(Res.string.cancel)
                        )
                    }
                }
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberVerticalScrollState())
                    .padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (state.isOnboarding && browsing) {
                        Text(
                            stringResource(Res.string.onboarding_title),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    TextField(
                        value = state.query,
                        onValueChange = onQueryChanged,
                        modifier = Modifier.fillMaxWidth()
                            .onFocusChanged { searchFocused = it.isFocused }
                            .semantics { contentDescription = searchLabel }
                            .nimboGlass(shape = searchShape)
                            .border(
                                1.dp,
                                if (searchFocused) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                } else {
                                    Color.Transparent
                                },
                                searchShape
                            ),
                        shape = searchShape,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedPlaceholderColor = MaterialTheme.colorScheme.secondary,
                            unfocusedPlaceholderColor = MaterialTheme.colorScheme.secondary
                        ),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        placeholder = {
                            Text(
                                searchLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clearAndSetSemantics { }
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painterResource(Res.drawable.ic_city_search),
                                null,
                                Modifier.size(22.dp),
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            keyboard?.hide()
                            focus.clearFocus()
                        }),
                        trailingIcon = {
                            if (state.query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChanged("") }) {
                                    Icon(
                                        painterResource(Res.drawable.ic_weather_clear_search),
                                        stringResource(Res.string.clear_search),
                                        Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    )
                }
                when {
                    state.isSearching -> CitySearchStatus(
                        stringResource(Res.string.searching),
                        true
                    )
                    state.message != null -> CitySearchStatus(state.message.localized())
                    !browsing && state.query.length < 2 ->
                        CitySearchStatus(stringResource(Res.string.search_minimum))
                }
                val results = state.results.takeIf {
                    !state.isSearching && state.message == null
                }.orEmpty()
                if (!browsing && results.isNotEmpty()) {
                    CitySection(title = stringResource(Res.string.search_results)) {
                        CityList {
                            results.forEachIndexed { index, location ->
                                if (index > 0) CityDivider()
                                CityRow(
                                    location = location,
                                    isSelected = location.id == state.activeLocationId,
                                    onClick = { selectLocation(location) }
                                )
                            }
                        }
                    }
                }
                if (browsing) {
                    if (state.savedLocations.isNotEmpty()) {
                        CitySection(title = stringResource(Res.string.saved_places)) {
                            CityList {
                                state.savedLocations.forEachIndexed { index, location ->
                                    if (index > 0) CityDivider()
                                    CityRow(
                                        location = location,
                                        isSelected = location.id == state.activeLocationId,
                                        onClick = { selectLocation(location) },
                                        onDelete = if (location.id == state.activeLocationId) {
                                            null
                                        } else {
                                            { pendingDeletion = location }
                                        }
                                    )
                                }
                            }
                        }
                    }
                    if (state.quickLocations.isNotEmpty()) {
                        CitySection(title = stringResource(Res.string.quick_places)) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.quickLocations.forEach { quickLocation ->
                                    val location = quickLocation.localized()
                                    GlassButton(onClick = { selectLocation(location) }) {
                                        Text(
                                            location.name,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Column(
                        Modifier.fillMaxWidth().nimboGlass(interactive = true)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(enabled = !state.isLocating, role = Role.Button) {
                                keyboard?.hide()
                                focus.clearFocus()
                                onUseDeviceLocation()
                            }
                    ) {
                        Row(
                            Modifier.fillMaxWidth().sizeIn(minHeight = 56.dp).padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painterResource(Res.drawable.ic_location),
                                null,
                                Modifier.size(22.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                stringResource(
                                    if (state.isLocating) {
                                        Res.string.finding_area
                                    } else {
                                        Res.string.use_location
                                    }
                                ),
                                modifier = Modifier.weight(1f).semantics {
                                    if (state.isLocating) liveRegion = LiveRegionMode.Polite
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Text(
                            stringResource(Res.string.location_privacy),
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CitySection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.semantics { heading() }
        )
        content()
    }
}

@Composable
private fun CityList(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().nimboGlass().clip(RoundedCornerShape(24.dp))) { content() }
}

@Composable
private fun CityDivider() {
    HorizontalDivider(
        Modifier.padding(horizontal = 16.dp),
        color = LocalNimboThemeTokens.current.divider
    )
}

@Composable
private fun CityRow(
    location: Location,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().background(
            if (isSelected) {
                MaterialTheme.colorScheme.primary.copy(
                    alpha = 0.08f
                )
            } else {
                Color.Transparent
            }
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).sizeIn(minHeight = 76.dp)
                .semantics(mergeDescendants = true) { selected = isSelected }
                .clickable(role = Role.Button, onClick = onClick)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(
                    if (isSelected) {
                        Res.drawable.ic_city_selected
                    } else {
                        Res.drawable.ic_location
                    }
                ),
                null,
                Modifier.size(22.dp),
                tint = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.secondary
                }
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    location.name.ifBlank { stringResource(Res.string.current_location) },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (location.regionAndCountry().isNotBlank()) {
                    Text(
                        location.regionAndCountry(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                if (isSelected) {
                    Text(
                        stringResource(Res.string.active_place),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.padding(end = 8.dp)) {
                Icon(
                    painterResource(Res.drawable.ic_delete),
                    "${location.name}, ${stringResource(Res.string.remove_saved_place)}",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun CitySearchStatus(message: String, loading: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().nimboGlass().padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(
                Modifier.size(20.dp).clearAndSetSemantics {
                },
                strokeWidth = 2.dp
            )
        }
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Composable
private fun UzbekistanQuickLocation.localized(): Location {
    val name = when (city) {
        UzbekistanQuickCity.Tashkent -> stringResource(Res.string.quick_city_tashkent)
        UzbekistanQuickCity.Samarkand -> stringResource(Res.string.quick_city_samarkand)
        UzbekistanQuickCity.Namangan -> stringResource(Res.string.quick_city_namangan)
        UzbekistanQuickCity.Andijan -> stringResource(Res.string.quick_city_andijan)
        UzbekistanQuickCity.Fergana -> stringResource(Res.string.quick_city_fergana)
        UzbekistanQuickCity.Bukhara -> stringResource(Res.string.quick_city_bukhara)
        UzbekistanQuickCity.Nukus -> stringResource(Res.string.quick_city_nukus)
    }
    return localized(
        name = name,
        country = stringResource(Res.string.quick_country_uzbekistan)
    )
}

@Composable
private fun LoadingScreen() {
    val loadingDescription = stringResource(Res.string.loading_weather)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.nimboGlass(shape = RoundedCornerShape(50)).padding(20.dp)
                .semantics {
                    contentDescription = loadingDescription
                    liveRegion =
                        LiveRegionMode.Polite
                }
        )
    }
}

@Composable
private fun ErrorScreen(message: String, onRetry: () -> Unit, onChangeLocation: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(
                    max = 560.dp
                ).fillMaxWidth().verticalScroll(rememberVerticalScrollState()).padding(24.dp)
                    .nimboGlass().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(Res.string.error_title),
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    message,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(24.dp))
                GlassButton(onClick = onRetry) { Text(stringResource(Res.string.try_again)) }
                Spacer(Modifier.height(8.dp))
                GlassButton(onClick = onChangeLocation) {
                    Text(stringResource(Res.string.change_place))
                }
            }
        }
    }
}

@Composable
private fun WeatherContent(
    state: WeatherUiState.Content,
    onRefresh: () -> Unit,
    onChangeLocation: () -> Unit,
    onShareText: (String) -> Unit,
    shareUrl: String,
    onAddLocationFromFirstForecastTip: () -> Unit,
    onDismissFirstForecastTip: () -> Unit,
    onSettings: () -> Unit
) {
    val weather = state.weather
    var selectedEpoch by rememberSaveable(weather.location.id) { mutableStateOf<Long?>(null) }
    val now = rememberWeatherNow()
    val selected =
        selectedForecastHour(weather.timeline, selectedEpoch, weather.observedAtEpochSeconds)
            ?: weather.current
    val condition = weatherCondition(weather.current.weatherCode)
    val insights = remember(weather) {
        WeatherInsightEngine().evaluate(weather, weather.observedAtEpochSeconds)
    }
    val current = weather.current
    val shareConditions = if (current.hasField(WeatherHour.RAIN_PROBABILITY)) {
        stringResource(
            Res.string.share_condition_with_precipitation,
            condition.label(),
            current.precipitationProbability
        )
    } else {
        condition.label()
    }
    val shareTemperature = state.displayUnits.temperature(current.temperatureC)
    val weatherShareSummary = stringResource(
        Res.string.share_weather_text,
        weather.location.name.ifBlank { stringResource(Res.string.current_location) },
        "$shareTemperature${state.displayUnits.temperatureSymbol}",
        shareConditions
    )
    val shareMessage = formatShareMessage(
        weatherSummary = weatherShareSummary,
        storeCallToAction = stringResource(Res.string.share_store_cta),
        websiteUrl = shareUrl
    )
    val outside = remember(weather, now) {
        if (weather.isStale) {
            OutsideRecommendation.Unavailable
        } else {
            BestTimeOutsideEngine().evaluate(
                timeline = weather.timeline,
                timezone = weather.location.timezone,
                nowEpochSeconds = now
            )
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { if (!state.isRefreshing) onRefresh() },
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val split = LocalForecastDivision.current?.split(
                maxWidth.value,
                maxHeight.value,
                LocalLayoutDirection.current == LayoutDirection.Rtl
            )
            val wideLayout = split == null &&
                maxWidth >= 720.dp &&
                LocalDensity.current.fontScale <= 1.4f
            val horizontalPadding = if (wideLayout) 32.dp else NimboLayout.Gutter
            val recentDays = remember(weather) { recentDaySummaries(weather) }
            val openPage = rememberWebPageOpener()
            var selectedDay by rememberSaveable(weather.location.id) { mutableStateOf<Long?>(null) }
            var focusedDay by rememberSaveable(weather.location.id) { mutableStateOf(false) }
            val dayScroll = rememberLazyListState()
            Box(Modifier.align(Alignment.TopCenter).widthIn(max = 1120.dp).fillMaxSize()) {
                ForecastPanes(
                    split = split,
                    focusDetails = focusedDay,
                    header = {
                        CenteredSection(horizontalPadding) {
                            WeatherHeader(state, onRefresh, onChangeLocation, onSettings)
                        }
                    },
                    summary = {
                        CenteredSection(horizontalPadding) {
                            Spacer(Modifier.height(12.dp))
                            CurrentSummary(state, condition, insights, now)
                        }
                    },
                    timeline = {
                        Timeline(
                            weather,
                            selected,
                            state.displayUnits,
                            horizontalPadding,
                            onSelected = {
                                focusedDay = false
                                selectedEpoch = it.epochSeconds
                            },
                            onCurrent = {
                                focusedDay = false
                                selectedEpoch = null
                            },
                            now = weather.observedAtEpochSeconds
                        )
                    },
                    hour = {
                        Spacer(Modifier.height(16.dp))
                        CenteredSection(horizontalPadding) {
                            if (wideLayout) {
                                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        SelectedHour(selected, weather, state.displayUnits, now)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        OutsideCard(
                                            outside,
                                            weather.location.timezone,
                                            state.displayUnits
                                        )
                                    }
                                }
                            } else {
                                SelectedHour(selected, weather, state.displayUnits, now)
                            }
                        }
                    },
                    details = {
                        if (weather.dailyForecast.isNotEmpty()) {
                            Spacer(Modifier.height(18.dp))
                            TenDayForecast(
                                days = weather.dailyForecast,
                                timezone = weather.location.timezone,
                                units = state.displayUnits,
                                contentPadding = horizontalPadding,
                                selectedDay = selectedDay,
                                onDay = {
                                    selectedDay = it
                                    focusedDay = it != null
                                },
                                dayScroll = dayScroll
                            )
                        }
                        if (!wideLayout) {
                            Spacer(Modifier.height(16.dp))
                            CenteredSection(horizontalPadding) {
                                OutsideCard(outside, weather.location.timezone, state.displayUnits)
                            }
                        }
                        if (state.showFirstForecastTip) {
                            Spacer(Modifier.height(16.dp))
                            CenteredSection(horizontalPadding) {
                                FirstForecastTip(
                                    onAddLocationFromFirstForecastTip,
                                    onDismissFirstForecastTip
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        WeatherDetails(state, recentDays, horizontalPadding, now)
                        Spacer(Modifier.height(20.dp))
                        CenteredSection(horizontalPadding) {
                            Text(
                                stringResource(
                                    Res.string.last_updated,
                                    localDateTime(
                                        weather.fetchedAtEpochSeconds,
                                        weather.location.timezone
                                    )
                                ),
                                color = MaterialTheme.colorScheme.secondary,
                                style = MaterialTheme.typography.bodySmall
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                TextButton(onClick = { onShareText(shareMessage) }) {
                                    Icon(
                                        painterResource(Res.drawable.ic_share),
                                        null,
                                        Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(Res.string.share_weather))
                                }
                                TextButton(onClick = { openPage("https://open-meteo.com/") }) {
                                    Text(
                                        stringResource(Res.string.attribution),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun FirstForecastTip(onAddLocation: () -> Unit, onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nimboGlass(shape = RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = stringResource(Res.string.first_forecast_tip_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.first_forecast_tip_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(12.dp))
        GlassButton(
            onClick = onAddLocation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(Res.string.first_forecast_tip_add_city))
        }
        Spacer(Modifier.height(12.dp))
        GlassButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(stringResource(Res.string.got_it))
        }
    }
}

@Composable
private fun CenteredSection(horizontalPadding: Dp, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1120.dp)
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
            content = { content() }
        )
    }
}

@Composable
private fun WeatherHeader(
    state: WeatherUiState.Content,
    onRefresh: () -> Unit,
    onChangeLocation: () -> Unit,
    onSettings: () -> Unit
) {
    val changePlace = stringResource(Res.string.change_place)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).sizeIn(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp)).clickable(onClick = onChangeLocation)
                .semantics {
                    contentDescription = changePlace
                    role = Role.Button
                }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                state.weather.location.name.ifBlank { stringResource(Res.string.current_location) },
                modifier = Modifier.weight(1f, fill = false),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                painterResource(Res.drawable.ic_chevron_down),
                null,
                Modifier.padding(start = 6.dp).size(20.dp)
            )
        }
        val refreshLabel =
            stringResource(if (state.isRefreshing) Res.string.refreshing else Res.string.refresh)
        IconButton(
            onClick = onRefresh,
            enabled = !state.isRefreshing,
            modifier = Modifier.semantics { contentDescription = refreshLabel }
        ) {
            if (state.isRefreshing) {
                CircularProgressIndicator(
                    Modifier.size(20.dp).clearAndSetSemantics {
                    },
                    strokeWidth = 2.dp
                )
            } else {
                Icon(painterResource(Res.drawable.ic_refresh), null, Modifier.size(22.dp))
            }
        }
        IconButton(onClick = onSettings) {
            Icon(
                painterResource(Res.drawable.ic_weather_settings),
                stringResource(Res.string.settings),
                Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun CurrentSummary(
    state: WeatherUiState.Content,
    condition: WeatherCondition,
    insights: WeatherInsights,
    now: Long
) {
    val weather = state.weather
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val heroSize = 76f * minOf(fontScale, 1.5f) / fontScale
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "${state.displayUnits.temperature(weather.current.temperatureC)}°",
            fontSize = heroSize.sp,
            lineHeight = heroSize.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.testTag("current-temperature")
        )
        Column(Modifier.padding(top = 4.dp)) {
            WeatherIcon(condition, Modifier.size(32.dp), daylightAt(weather, now, now))
            Text(condition.label(), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(
                    Res.string.feels_like,
                    state.displayUnits.temperature(weather.current.apparentTemperatureC)
                ),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
    insights.upcoming?.let { upcoming ->
        Spacer(Modifier.height(12.dp))
        Text(
            upcomingInsight(upcoming, weather.location.timezone),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("upcoming-change")
        )
    }
    if (insights.comparison != TemperatureComparison.Unavailable) {
        Spacer(Modifier.height(4.dp))
        Text(
            comparisonInsight(insights.comparison),
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
    val stale = weather.isStale ||
        now - weather.fetchedAtEpochSeconds > 6 * 3_600 ||
        weather.fetchedAtEpochSeconds > now + 300
    if (stale || state.refreshMessage != null) {
        Spacer(Modifier.height(12.dp))
        Column(
            Modifier.fillMaxWidth().background(
                MaterialTheme.colorScheme.errorContainer,
                RoundedCornerShape(12.dp)
            )
                .padding(12.dp).semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            Text(
                state.refreshMessage?.localized() ?: stringResource(Res.string.saved_weather),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                stringResource(
                    Res.string.last_updated,
                    localDateTime(weather.fetchedAtEpochSeconds, weather.location.timezone)
                ),
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun WeatherDetails(
    state: WeatherUiState.Content,
    recentDays: List<RecentDaySummary>,
    horizontalPadding: Dp,
    now: Long
) {
    val weather = state.weather
    CenteredSection(horizontalPadding) {
        AirQualityCard(weather, now)
    }
    if (recentDays.isNotEmpty()) {
        Spacer(Modifier.height(18.dp))
        RecentDays(recentDays, weather.location.id, state.displayUnits, horizontalPadding)
    }
}

@Composable
private fun AirQualityCard(weather: WeatherSnapshot, now: Long) {
    val air = latestAirQualityAt(weather.airQuality, weather.observedAtEpochSeconds)
    val aqi = air?.usAqi
    val label = when {
        aqi == null || aqi < 0 -> stringResource(Res.string.aqi_unavailable)
        aqi <= 50 -> stringResource(Res.string.aqi_good)
        aqi <= 100 -> stringResource(Res.string.aqi_moderate)
        aqi <= 150 -> stringResource(Res.string.aqi_unhealthy_sensitive)
        aqi <= 200 -> stringResource(Res.string.aqi_unhealthy)
        aqi <= 300 -> stringResource(Res.string.aqi_very_unhealthy)
        else -> stringResource(Res.string.aqi_hazardous)
    }
    Column(
        Modifier.fillMaxWidth().nimboGlass().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("${stringResource(Res.string.air_quality)} · US AQI", fontWeight = FontWeight.SemiBold)
        if (aqi != null &&
            aqi >= 0
        ) {
            Text(aqi.toString(), style = MaterialTheme.typography.headlineLarge)
        }
        Text(label, color = MaterialTheme.colorScheme.secondary)
        if (air != null) {
            Text(
                stringResource(
                    Res.string.aqi_time,
                    localDateTime(air.epochSeconds, weather.location.timezone)
                ),
                style = MaterialTheme.typography.bodySmall
            )
            if (isAirQualityStale(
                    air,
                    now,
                    weather.observedAtEpochSeconds
                )
            ) {
                Text(
                    stringResource(Res.string.aqi_stale),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            listOfNotNull(
                air.pm25?.let { "PM2.5 ${it.toInt()} μg/m³" },
                air.pm10?.let { "PM10 ${it.toInt()} μg/m³" }
            ).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
        Text(
            stringResource(Res.string.aqi_scale_description),
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            stringResource(Res.string.air_quality_attribution),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun TenDayForecast(
    days: List<DailyForecast>,
    timezone: String,
    units: DisplayUnits,
    contentPadding: Dp,
    selectedDay: Long?,
    onDay: (Long?) -> Unit,
    dayScroll: LazyListState
) {
    val selected = days.firstOrNull { it.epochSeconds == selectedDay }
    val cardScale = LocalDensity.current.fontScale.coerceAtMost(2f)
    val cardText = days.map { day ->
        listOf(
            ForecastCardText(
                formatLocalDay(day.epochSeconds, timezone),
                MaterialTheme.typography.labelMedium
            ),
            ForecastCardText(
                weatherCondition(day.weatherCode).label(),
                MaterialTheme.typography.bodySmall
            ),
            ForecastCardText(
                stringResource(
                    Res.string.temperature_range,
                    units.temperature(day.temperatureMinC),
                    units.temperature(day.temperatureMaxC)
                ),
                LocalTextStyle.current.copy(fontWeight = FontWeight.SemiBold)
            ),
            ForecastCardText(
                day.precipitationProbabilityMax?.let { "$it%" }.orEmpty(),
                MaterialTheme.typography.bodySmall
            )
        )
    }
    NimboBackHandler(enabled = selected != null) { onDay(null) }
    Column {
        CenteredSection(contentPadding) {
            Text(stringResource(Res.string.ten_day_forecast), fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val dual = LocalForecastDivision.current != null
            val innerWidth = maxWidth - contentPadding * 2
            val columns = ((innerWidth + 8.dp) / (148 * cardScale).dp).toInt().coerceIn(1, 4)
            val cardWidth = if (dual) {
                (innerWidth - 8.dp * (columns - 1)) / columns
            } else {
                (152 * cardScale).dp
            }
            val cardHeight = uniformForecastCardHeight(
                cardText,
                cardWidth - 32.dp,
                listOf(16.dp, 16.dp, 28.dp) + List(4) { 8.dp }
            )
            val offset = with(LocalDensity.current) {
                ((innerWidth - cardWidth) / 2).roundToPx().coerceAtLeast(0)
            }
            LaunchedEffect(maxWidth, cardWidth, dual) {
                val index = days.indexOfFirst { it.epochSeconds == selectedDay }
                if (index >= 0) {
                    if (dual) {
                        dayScroll.scrollToItem(index / columns * columns)
                    } else {
                        dayScroll.scrollToItem(index, -offset)
                    }
                }
            }
            LazyRow(
                state = dayScroll,
                modifier = Modifier.fillMaxWidth().testTag("daily-forecast")
                    .padding(horizontal = if (dual) contentPadding else 0.dp),
                contentPadding = PaddingValues(horizontal = if (dual) 0.dp else contentPadding),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(days.size, key = { days[it].epochSeconds }) { index ->
                    val day = days[index]
                    val texts = cardText[index]
                    Column(
                        Modifier.width(cardWidth).height(cardHeight)
                            .nimboGlass(
                                shape = RoundedCornerShape(18.dp),
                                selected =
                                selectedDay == day.epochSeconds
                            )
                            .clickable {
                                onDay(
                                    if (selectedDay == day.epochSeconds) null else day.epochSeconds
                                )
                            }
                            .semantics(mergeDescendants = true) {
                                this.selected =
                                    selectedDay == day.epochSeconds
                                role = Role.Button
                            }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(texts[0].text, style = texts[0].style)
                        WeatherIcon(weatherCondition(day.weatherCode), Modifier.size(28.dp))
                        Text(texts[1].text, style = texts[1].style)
                        Text(texts[2].text, style = texts[2].style)
                        day.precipitationProbabilityMax?.let {
                            Text(texts[3].text, style = texts[3].style)
                        }
                    }
                }
            }
        }
        if (selected != null) {
            Spacer(Modifier.height(12.dp))
            CenteredSection(contentPadding) {
                Column(
                    Modifier.fillMaxWidth().nimboGlass().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        formatLocalDay(selected.epochSeconds, timezone),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics {
                            heading()
                        }
                    )
                    Text(weatherCondition(selected.weatherCode).label())
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Detail(
                            stringResource(Res.string.detail_feels_like),
                            stringResource(
                                Res.string.temperature_range,
                                units.temperature(selected.apparentTemperatureMinC),
                                units.temperature(selected.apparentTemperatureMaxC)
                            )
                        )
                        selected.precipitationProbabilityMax?.let {
                            Detail(stringResource(Res.string.detail_rain), "$it%")
                        }
                        selected.precipitationMm?.let {
                            Detail(
                                stringResource(Res.string.detail_precipitation),
                                units.precipitationText(it)
                            )
                        }
                        Detail(
                            stringResource(Res.string.detail_wind),
                            "${units.wind(selected.windMaxKph)} ${units.windSymbol}"
                        )
                        selected.gustMaxKph?.let {
                            Detail(
                                stringResource(Res.string.detail_gust),
                                "${units.wind(it)} ${units.windSymbol}"
                            )
                        }
                        selected.uvIndexMax?.let {
                            Detail(stringResource(Res.string.detail_uv), formatWeatherNumber(it))
                        }
                        selected.sunriseEpochSeconds.takeIf {
                            it > 0
                        }?.let {
                            Detail(
                                stringResource(Res.string.detail_sunrise),
                                isolatedLocalHour(it, timezone)
                            )
                        }
                        selected.sunsetEpochSeconds.takeIf {
                            it > 0
                        }?.let {
                            Detail(
                                stringResource(Res.string.detail_sunset),
                                isolatedLocalHour(it, timezone)
                            )
                        }
                    }
                    GlassButton(onClick = {
                        onDay(null)
                    }) { Text(stringResource(Res.string.close_details)) }
                }
            }
        }
    }
}

@Composable
private fun RecentDays(
    days: List<RecentDaySummary>,
    locationId: String,
    units: DisplayUnits,
    contentPadding: Dp
) {
    val recentDaysScroll = rememberLazyListState(initialFirstVisibleItemIndex = days.lastIndex)
    val dayKeys = days.map { weatherDate(it.epochSeconds, it.timezone).toString() }
    val latestDay = dayKeys.last()
    var positionedDay by rememberSaveable(locationId) { mutableStateOf<String?>(null) }
    LaunchedEffect(locationId, latestDay) {
        // Reopen a city or advance to a new day at the end; ordinary refreshes preserve browsing.
        if (positionedDay != latestDay) {
            recentDaysScroll.scrollToItem(days.lastIndex)
            positionedDay = latestDay
        }
    }
    val cardWidth = (156 * LocalDensity.current.fontScale.coerceAtMost(2f)).dp
    val cardText = days.map { day ->
        listOf(
            ForecastCardText(
                formatLocalDay(day.epochSeconds, day.timezone),
                MaterialTheme.typography.labelMedium
            ),
            ForecastCardText(
                stringResource(Res.string.average_label),
                MaterialTheme.typography.labelMedium
            ),
            ForecastCardText(
                "${units.temperature(day.averageC)}°",
                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
            ),
            ForecastCardText(
                stringResource(
                    Res.string.temperature_range,
                    units.temperature(day.lowC),
                    units.temperature(day.highC)
                ),
                MaterialTheme.typography.bodySmall
            )
        )
    }
    val cardHeight = uniformForecastCardHeight(
        cardText,
        cardWidth - 28.dp,
        listOf(14.dp, 14.dp, 6.dp)
    )
    Column {
        CenteredSection(contentPadding) {
            Text(
                stringResource(Res.string.recent_days),
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth().testTag("recent-forecast"),
            state = recentDaysScroll,
            contentPadding = PaddingValues(horizontal = contentPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                count = days.size,
                key = { index -> dayKeys[index] }
            ) { index ->
                val texts = cardText[index]
                Column(
                    modifier = Modifier
                        .width(cardWidth).height(cardHeight)
                        .testTag("recent-day-${dayKeys[index]}")
                        .nimboGlass(shape = RoundedCornerShape(18.dp))
                        .semantics(mergeDescendants = true) { }
                        .padding(14.dp)
                ) {
                    Text(
                        texts[0].text,
                        style = texts[0].style,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        texts[1].text,
                        style = texts[1].style,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        texts[2].text,
                        style = texts[2].style
                    )
                    Text(
                        texts[3].text,
                        color = MaterialTheme.colorScheme.secondary,
                        style = texts[3].style
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitsCard(
    preference: UnitPreference,
    units: DisplayUnits,
    onPreferenceChanged: (UnitPreference) -> Unit
) {
    val direction = LocalLayoutDirection.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nimboGlass(shape = RoundedCornerShape(NimboLayout.CardRadius))
            .padding(18.dp)
    ) {
        Text(stringResource(Res.string.units), fontWeight = FontWeight.SemiBold)
        Text(
            stringResource(
                if (preference ==
                    UnitPreference.Automatic
                ) {
                    Res.string.automatic_units_description
                } else {
                    Res.string.selected_units_description
                },
                isolatedUnitSymbol(units.temperatureSymbol, direction),
                isolatedUnitSymbol(units.windSymbol, direction)
            ),
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitPreference.entries.forEach { option ->
                UnitButton(option, preference, onPreferenceChanged, Modifier.widthIn(min = 100.dp))
            }
        }
    }
}

private fun isolatedUnitSymbol(symbol: String, direction: LayoutDirection): String =
    if (direction == LayoutDirection.Rtl) "\u2068$symbol\u2069" else symbol

@Composable
private fun ThemeCard(preference: ThemePreference, onPreferenceChanged: (ThemePreference) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .nimboGlass(shape = RoundedCornerShape(NimboLayout.CardRadius))
            .padding(18.dp)
    ) {
        Text(stringResource(Res.string.theme), fontWeight = FontWeight.SemiBold)
        Text(
            stringResource(Res.string.theme_description),
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemePreference.entries.forEach { option ->
                ThemeButton(option, preference, onPreferenceChanged, Modifier.widthIn(min = 100.dp))
            }
        }
    }
}

@Composable
private fun ThemeButton(
    option: ThemePreference,
    preference: ThemePreference,
    onPreferenceChanged: (ThemePreference) -> Unit,
    modifier: Modifier
) {
    val selectedOption = option == preference
    val buttonModifier = modifier.semantics {
        selected = selectedOption
        role = Role.RadioButton
    }
    val content: @Composable () -> Unit = {
        Text(
            when (option) {
                ThemePreference.System -> stringResource(Res.string.theme_system)
                ThemePreference.Light -> stringResource(Res.string.theme_light)
                ThemePreference.Dark -> stringResource(Res.string.theme_dark)
            },
            style = MaterialTheme.typography.labelLarge
        )
    }
    if (selectedOption) {
        GlassButton(
            onClick = {},
            selected = true,
            modifier = buttonModifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            content = { content() }
        )
    } else {
        GlassButton(
            onClick = { onPreferenceChanged(option) },
            modifier = buttonModifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            content = { content() }
        )
    }
}

@Composable
private fun UnitButton(
    option: UnitPreference,
    preference: UnitPreference,
    onPreferenceChanged: (UnitPreference) -> Unit,
    modifier: Modifier
) {
    val selectedOption = option == preference
    val buttonModifier = modifier.semantics {
        selected = selectedOption
        role = Role.RadioButton
    }
    val content: @Composable () -> Unit = {
        Text(
            when (option) {
                UnitPreference.Automatic -> stringResource(Res.string.unit_auto)
                UnitPreference.Metric -> "°C · ${stringResource(Res.string.unit_kmh)}"
                UnitPreference.Imperial -> "°F · ${stringResource(Res.string.unit_mph)}"
            },
            style = MaterialTheme.typography.labelLarge.copy(
                textDirection = if (option == UnitPreference.Automatic) {
                    TextDirection.Content
                } else {
                    TextDirection.Ltr
                }
            )
        )
    }
    if (selectedOption) {
        GlassButton(
            onClick = {},
            selected = true,
            modifier = buttonModifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            content = { content() }
        )
    } else {
        GlassButton(
            onClick = { onPreferenceChanged(option) },
            modifier = buttonModifier,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            content = { content() }
        )
    }
}

@Composable
private fun SelectedHour(
    hour: WeatherHour,
    weather: WeatherSnapshot,
    units: DisplayUnits,
    now: Long
) {
    Column(
        modifier = Modifier
            .fillMaxWidth().quietTransition(hour.epochSeconds)
            .nimboGlass(shape = RoundedCornerShape(NimboLayout.CardRadius))
            .padding(18.dp)
    ) {
        Text(
            localDateTime(hour.epochSeconds, weather.location.timezone),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.testTag("selected-hour-time")
        )
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = LocalNimboThemeTokens.current.divider)
        Spacer(Modifier.height(12.dp))
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HourDetails(hour, units)
        }
        clothingAdvice(weather, hour, now)?.let { ClothingHint(it) }
    }
}

@Composable
private fun HourDetails(hour: WeatherHour, units: DisplayUnits) {
    Detail(
        stringResource(Res.string.detail_feels_like),
        "${units.temperature(hour.apparentTemperatureC)}°"
    )
    Detail(
        stringResource(Res.string.detail_rain),
        if (hour.hasField(
                WeatherHour.RAIN_PROBABILITY
            )
        ) {
            "${hour.precipitationProbability}%"
        } else {
            "—"
        }
    )
    Detail(
        stringResource(Res.string.detail_wind),
        stringResource(Res.string.wind_value, units.wind(hour.windKph), units.windSymbol)
    )
}

@Composable
private fun Detail(label: String, value: String) {
    Column {
        Text(
            label,
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.labelMedium
        )
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun comparisonInsight(comparison: TemperatureComparison): String = when (comparison) {
    TemperatureComparison.MuchWarmer -> stringResource(Res.string.comparison_much_warmer)
    TemperatureComparison.Warmer -> stringResource(Res.string.comparison_warmer)
    TemperatureComparison.Similar -> stringResource(Res.string.comparison_similar)
    TemperatureComparison.Cooler -> stringResource(Res.string.comparison_cooler)
    TemperatureComparison.MuchCooler -> stringResource(Res.string.comparison_much_cooler)
    TemperatureComparison.Unavailable -> stringResource(Res.string.comparison_unavailable)
}

@Composable
private fun upcomingInsight(insight: UpcomingInsight, timezone: String): String = when (insight) {
    is UpcomingInsight.RainLikely -> stringResource(
        Res.string.upcoming_rain,
        isolatedLocalHour(insight.epochSeconds, timezone)
    )
    is UpcomingInsight.TurningCooler -> stringResource(
        Res.string.upcoming_cooler,
        isolatedLocalHour(insight.epochSeconds, timezone)
    )
    is UpcomingInsight.TurningWarmer -> stringResource(
        Res.string.upcoming_warmer,
        isolatedLocalHour(insight.epochSeconds, timezone)
    )
}

private fun isolatedLocalHour(epochSeconds: Long, timezone: String): String =
    "\u2066${formatLocalHour(epochSeconds, timezone)}\u2069"

@Composable
private fun UiMessage.localized(): String = stringResource(
    when (this) {
        UiMessage.NoMatchingPlaces -> Res.string.no_matching_places
        UiMessage.CitySearchUnavailable -> Res.string.city_search_unavailable
        UiMessage.LocationPermissionDenied -> Res.string.location_permission_denied
        UiMessage.LocationServicesDisabled -> Res.string.location_services_disabled
        UiMessage.LocationUnavailable -> Res.string.location_unavailable
        UiMessage.SavedLocationLimitReached -> Res.string.saved_location_limit_reached
        UiMessage.ChangesCouldNotBeSaved -> Res.string.changes_could_not_be_saved
        UiMessage.RefreshFailedShowingSaved -> Res.string.refresh_failed_saved
        UiMessage.WeatherUnavailable -> Res.string.weather_unavailable
    }
)

@Composable
internal fun WeatherCondition.label(): String = when (this) {
    WeatherCondition.Clear -> stringResource(Res.string.condition_clear)
    WeatherCondition.MainlyClear -> stringResource(Res.string.condition_mostly_clear)
    WeatherCondition.Cloudy -> stringResource(Res.string.condition_cloudy)
    WeatherCondition.Fog -> stringResource(Res.string.condition_foggy)
    WeatherCondition.Drizzle -> stringResource(Res.string.condition_drizzle)
    WeatherCondition.Rain -> stringResource(Res.string.condition_rain)
    WeatherCondition.Snow -> stringResource(Res.string.condition_snow)
    WeatherCondition.Showers -> stringResource(Res.string.condition_showers)
    WeatherCondition.Thunderstorm -> stringResource(Res.string.condition_thunderstorm)
    WeatherCondition.Unknown -> stringResource(Res.string.condition_unknown)
}

@Composable
internal fun WeatherIcon(
    condition: WeatherCondition,
    modifier: Modifier = Modifier,
    daylight: DaylightPhase = DaylightPhase.Unknown
) {
    val drawable = when (condition) {
        WeatherCondition.Clear -> when (daylight) {
            DaylightPhase.Day -> Res.drawable.ic_weather_clear
            DaylightPhase.Night -> Res.drawable.ic_weather_night
            DaylightPhase.Unknown -> Res.drawable.ic_weather_clear_neutral
        }
        WeatherCondition.MainlyClear -> when (daylight) {
            DaylightPhase.Day -> Res.drawable.ic_weather_mainly_clear
            DaylightPhase.Night -> Res.drawable.ic_weather_mainly_night
            DaylightPhase.Unknown -> Res.drawable.ic_weather_cloudy
        }
        WeatherCondition.Cloudy -> Res.drawable.ic_weather_cloudy
        WeatherCondition.Fog -> Res.drawable.ic_weather_fog
        WeatherCondition.Drizzle -> Res.drawable.ic_weather_drizzle
        WeatherCondition.Rain -> Res.drawable.ic_weather_rain
        WeatherCondition.Snow -> Res.drawable.ic_weather_snow
        WeatherCondition.Showers -> Res.drawable.ic_weather_showers
        WeatherCondition.Thunderstorm -> Res.drawable.ic_weather_storm
        WeatherCondition.Unknown -> Res.drawable.ic_weather_unknown
    }
    Icon(painterResource(drawable), contentDescription = null, modifier = modifier)
}

private fun Location.regionAndCountry(): String =
    listOf(region, country).filter(String::isNotBlank).distinct().joinToString(", ")

private fun localDateTime(epoch: Long, timezone: String): String =
    "${formatLocalDay(epoch, timezone)}, ${isolatedLocalHour(epoch, timezone)}"

@Composable
private fun rememberWeatherNow(): Long {
    val clock = LocalWeatherClock.current
    var now by remember(clock) { mutableStateOf(clock.now().epochSeconds) }
    LaunchedEffect(clock) {
        while (true) {
            now = clock.now().epochSeconds
            kotlinx.coroutines.delay(30_000)
        }
    }
    return now
}

/** A single injectable clock keeps forecasts, selections and visual fixtures in agreement. */
internal val LocalWeatherClock = staticCompositionLocalOf<Clock> { Clock.System }

@Composable
private fun SettingsScreen(
    state: WeatherUiState.Content,
    theme: ThemePreference,
    onUnits: (UnitPreference) -> Unit,
    onTheme: (ThemePreference) -> Unit,
    reviewUrl: String,
    alertSettings: @Composable () -> Unit,
    onBack: () -> Unit,
    onLicenses: () -> Unit
) {
    val uri = LocalUriHandler.current
    val openPage = rememberWebPageOpener()
    val language = Locale.current.language
    val title = stringResource(Res.string.settings)
    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
            .semantics { paneTitle = title }
            .verticalScroll(rememberVerticalScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        GlassButton(onClick = onBack) { Text(stringResource(Res.string.back)) }
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics {
                heading()
            }
        )
        UnitsCard(state.unitPreference, state.displayUnits, onUnits)
        ThemeCard(theme, onTheme)
        alertSettings()
        listOf(
            Res.string.about_nimbo to servicePageUrl(language),
            Res.string.help_and_feedback to servicePageUrl(language, "support"),
            Res.string.privacy_policy to servicePageUrl(language, "privacy"),
            Res.string.rate_nimbo to reviewUrl
        ).forEach { (label, url) ->
            GlassButton(onClick = {
                if (label == Res.string.rate_nimbo) uri.openUri(url) else openPage(url)
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(label)) }
        }
        GlassButton(onClick = onLicenses, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.open_source_licenses))
        }
    }
}
