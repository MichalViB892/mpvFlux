package app.marlboroadvance.mpvex.ui.preferences

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.BrowserPreferences
import app.marlboroadvance.mpvex.preferences.GesturePreferences
import app.marlboroadvance.mpvex.preferences.ThumbnailPosition
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.presentation.Screen
import app.marlboroadvance.mpvex.ui.preferences.components.ListPreference
import app.marlboroadvance.mpvex.ui.preferences.components.SwitchPreference
import app.marlboroadvance.mpvex.ui.preferences.components.ThemePicker
import app.marlboroadvance.mpvex.ui.theme.DarkMode
import app.marlboroadvance.mpvex.ui.utils.LocalBackStack
import app.marlboroadvance.mpvex.ui.utils.readableContentWidth
import kotlinx.serialization.Serializable
import me.zhanghai.compose.preference.ProvidePreferenceLocals
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@Serializable
object AppearancePreferencesScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val preferences = koinInject<AppearancePreferences>()
        val browserPreferences = koinInject<BrowserPreferences>()
        val gesturePreferences = koinInject<GesturePreferences>()
        val backstack = LocalBackStack.current
        val systemDarkTheme = isSystemInDarkTheme()

        val darkMode by preferences.darkMode.collectAsState()
        val appTheme by preferences.appTheme.collectAsState()

        val isDarkMode = when (darkMode) {
            DarkMode.Dark -> true
            DarkMode.Light -> false
            DarkMode.System -> systemDarkTheme
        }
        val backgroundColor = MaterialTheme.colorScheme.surface
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

        // The Scaffold owns the background; no extra Surface layer. Title color comes from
        // PreferenceTopBar and the back icon uses the default M3 on-surface tint.
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = backgroundColor,
            topBar = {
                PreferenceTopBar(
                    title = { Text(text = stringResource(R.string.pref_appearance_title)) },
                    navigationIcon = {
                        IconButton(onClick = backstack::removeLastOrNull) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    containerColor = backgroundColor,
                )
            },
        ) { padding ->
            ProvidePreferenceLocals {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().readableContentWidth(),
                    contentPadding = PaddingValues(
                        top = padding.calculateTopPadding(),
                        bottom = padding.calculateBottomPadding() + 24.dp,
                    ),
                ) {
                    // Theme: mode, palette, AMOLED.
                    item {
                        PreferenceSectionHeader(
                            title = stringResource(R.string.pref_appearance_category_theme),
                            startInset = PreferenceHeaderStartInsetNoIcon,
                        )
                    }
                    item {
                        PreferenceCard {
                            DarkModeSegmentedRow(
                                selected = darkMode,
                                onSelect = { preferences.darkMode.set(it) },
                            )

                            ThemePicker(
                                currentTheme = appTheme,
                                isDarkMode = isDarkMode,
                                onThemeSelected = { preferences.appTheme.set(it) },
                                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                            )

                            val amoledMode by preferences.amoledMode.collectAsState()
                            SwitchPreference(
                                value = amoledMode,
                                onValueChange = { preferences.amoledMode.set(it) },
                                title = { Text(text = stringResource(R.string.pref_appearance_amoled_mode_title)) },
                                summary = { Text(text = stringResource(R.string.pref_appearance_amoled_mode_summary)) },
                                enabled = darkMode != DarkMode.Light,
                            )
                        }
                    }

                    // Display: how text and names are shown across the app.
                    item {
                        PreferenceSectionHeader(
                            title = stringResource(R.string.pref_appearance_section_display),
                            startInset = PreferenceHeaderStartInsetNoIcon,
                        )
                    }
                    item {
                        PreferenceCard {
                            val useSystemFont by preferences.useSystemFont.collectAsState()
                            SwitchPreference(
                                value = useSystemFont,
                                onValueChange = { preferences.useSystemFont.set(it) },
                                title = { Text(text = stringResource(R.string.pref_appearance_system_font_title)) },
                                summary = { Text(text = stringResource(R.string.pref_appearance_system_font_summary)) },
                            )

                            val unlimitedNameLines by preferences.unlimitedNameLines.collectAsState()
                            SwitchPreference(
                                value = unlimitedNameLines,
                                onValueChange = { preferences.unlimitedNameLines.set(it) },
                                title = { Text(text = stringResource(R.string.pref_appearance_unlimited_name_lines_title)) },
                                summary = { Text(text = stringResource(R.string.pref_appearance_unlimited_name_lines_summary)) },
                            )
                        }
                    }

                    // Video list: behavior and tabs of the library list (audio tab merged in).
                    item {
                        PreferenceSectionHeader(
                            title = stringResource(R.string.pref_appearance_section_video_list),
                            startInset = PreferenceHeaderStartInsetNoIcon,
                        )
                    }
                    item {
                        PreferenceCard {
                            val autoScrollToLastPlayed by browserPreferences.autoScrollToLastPlayed.collectAsState()
                            SwitchPreference(
                                value = autoScrollToLastPlayed,
                                onValueChange = { browserPreferences.autoScrollToLastPlayed.set(it) },
                                title = { Text(text = stringResource(R.string.pref_appearance_auto_scroll_title)) },
                                summary = { Text(text = stringResource(R.string.pref_appearance_auto_scroll_summary)) },
                            )

                            val tapThumbnailToSelect by gesturePreferences.tapThumbnailToSelect.collectAsState()
                            SwitchPreference(
                                value = tapThumbnailToSelect,
                                onValueChange = { gesturePreferences.tapThumbnailToSelect.set(it) },
                                title = { Text(text = stringResource(R.string.pref_gesture_tap_thumbnail_to_select_title)) },
                                summary = { Text(text = stringResource(R.string.pref_gesture_tap_thumbnail_to_select_summary)) },
                            )

                            val showAudioTab by browserPreferences.showAudioTab.collectAsState()
                            SwitchPreference(
                                value = showAudioTab,
                                onValueChange = { browserPreferences.showAudioTab.set(it) },
                                title = { Text(text = stringResource(R.string.pref_audio_show_tab_title)) },
                                summary = { Text(text = stringResource(R.string.pref_audio_show_tab_summary)) },
                            )
                        }
                    }

                    // Watch status.
                    item {
                        PreferenceSectionHeader(
                            title = stringResource(R.string.pref_appearance_section_watch_status),
                            startInset = PreferenceHeaderStartInsetNoIcon,
                        )
                    }
                    item {
                        PreferenceCard {
                            val showUnplayedOldVideoLabel by preferences.showUnplayedOldVideoLabel.collectAsState()
                            SwitchPreference(
                                value = showUnplayedOldVideoLabel,
                                onValueChange = { preferences.showUnplayedOldVideoLabel.set(it) },
                                title = { Text(text = stringResource(R.string.pref_appearance_show_unplayed_old_video_label_title)) },
                                summary = { Text(text = stringResource(R.string.pref_appearance_show_unplayed_old_video_label_summary)) },
                            )

                            val unplayedOldVideoDays by preferences.unplayedOldVideoDays.collectAsState()
                            PreferenceStepSlider(
                                value = unplayedOldVideoDays,
                                onValueChangeFinished = { preferences.unplayedOldVideoDays.set(it) },
                                min = 1,
                                max = 30,
                                step = 1,
                                title = { Text(text = stringResource(R.string.pref_appearance_unplayed_old_video_days_title)) },
                                valueLabel = {
                                    stringResource(R.string.pref_appearance_unplayed_old_video_days_summary, it)
                                },
                                enabled = showUnplayedOldVideoLabel,
                            )

                            val watchedThreshold by browserPreferences.watchedThreshold.collectAsState()
                            PreferenceStepSlider(
                                value = watchedThreshold,
                                onValueChangeFinished = { browserPreferences.watchedThreshold.set(it) },
                                min = 50,
                                max = 100,
                                step = 5,
                                title = { Text(text = stringResource(R.string.pref_appearance_watched_threshold_title)) },
                                valueLabel = {
                                    stringResource(R.string.pref_appearance_watched_threshold_summary, it)
                                },
                            )
                        }
                    }

                    // Thumbnails.
                    item {
                        PreferenceSectionHeader(
                            title = stringResource(R.string.pref_appearance_section_thumbnails),
                            startInset = PreferenceHeaderStartInsetNoIcon,
                        )
                    }
                    item {
                        PreferenceCard {
                            val showNetworkThumbnails by preferences.showNetworkThumbnails.collectAsState()
                            SwitchPreference(
                                value = showNetworkThumbnails,
                                onValueChange = { preferences.showNetworkThumbnails.set(it) },
                                title = { Text(text = stringResource(R.string.pref_appearance_show_network_thumbnails_title)) },
                                summary = { Text(text = stringResource(R.string.pref_appearance_show_network_thumbnails_summary)) },
                            )

                            val thumbnailPosition by preferences.thumbnailPosition.collectAsState()
                            val thumbnailPositionNames =
                                ThumbnailPosition.entries.associateWith { stringResource(it.titleRes) }
                            ListPreference(
                                value = thumbnailPosition,
                                onValueChange = { preferences.thumbnailPosition.set(it) },
                                values = ThumbnailPosition.entries,
                                valueToText = { AnnotatedString(thumbnailPositionNames[it] ?: "") },
                                title = { Text(text = stringResource(R.string.pref_appearance_thumbnail_position_title)) },
                                summary = {
                                    Text(
                                        text = stringResource(
                                            R.string.pref_appearance_thumbnail_position_summary,
                                            stringResource(thumbnailPosition.titleRes),
                                        ),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Dark mode picker as an M3 single-choice segmented button row (System / Light / Dark). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DarkModeSegmentedRow(
    selected: DarkMode,
    onSelect: (DarkMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val modes = DarkMode.entries
    SingleChoiceSegmentedButtonRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                label = { Text(text = stringResource(mode.titleRes)) },
            )
        }
    }
}

/**
 * Stepped slider row on the shared preference [ListItem] geometry: title, a live value label that
 * follows the thumb while dragging, and an M3 [Slider] with tick marks for every step. The value
 * is committed only when the drag finishes.
 */
@Composable
private fun PreferenceStepSlider(
    value: Int,
    onValueChangeFinished: (Int) -> Unit,
    min: Int,
    max: Int,
    step: Int,
    title: @Composable () -> Unit,
    valueLabel: @Composable (Int) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var dragValue by remember(value) { mutableStateOf(value.toFloat()) }

    ListItem(
        headlineContent = { PreferenceTitle(title) },
        supportingContent = {
            Column {
                Text(text = valueLabel(dragValue.roundToInt()))
                Slider(
                    value = dragValue,
                    onValueChange = { dragValue = it },
                    onValueChangeFinished = { onValueChangeFinished(dragValue.roundToInt()) },
                    valueRange = min.toFloat()..max.toFloat(),
                    steps = ((max - min) / step - 1).coerceAtLeast(0),
                    enabled = enabled,
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = modifier.alpha(if (enabled) 1f else 0.38f),
    )
}
