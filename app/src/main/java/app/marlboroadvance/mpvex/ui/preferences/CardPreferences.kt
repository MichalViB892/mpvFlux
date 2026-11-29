package app.marlboroadvance.mpvex.ui.preferences

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp

/**
 * Plain preference icon (no container). [containerColor] and [iconColor] are kept so existing
 * call sites compile; the icon always uses the neutral on-surface-variant tint.
 */
@Composable
fun PreferenceIcon(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    @Suppress("UNUSED_PARAMETER") containerColor: Color = Color.Unspecified,
    iconColor: Color = Color.Unspecified,
) {
    Box(
        modifier = modifier.size(PreferenceIconSlot),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = if (iconColor.isSpecified) iconColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Fixed square the row icon is centered in, so icons line up in one column. */
private val PreferenceIconSlot = 40.dp

/** Space between the tiles of a [PreferenceCard]. */
private val PreferenceTileGap = 4.dp

/** Corner radius of the outer corners of a [PreferenceCard] (top of first tile, bottom of last). */
private val PreferenceTileOuterRadius = 24.dp

/** Corner radius of the corners where two tiles meet. */
private val PreferenceTileInnerRadius = 4.dp

/** Space the screen background leaves on the left and right of a section card. */
private val PreferenceCardMargin = 16.dp

/** Start inset of section headers above rows with icons: the left edge of the row icons (card margin + row padding + icon slot inset). */
private val PreferenceHeaderStartInset = 40.dp

/** Start inset of section headers above rows without icons: the left edge of the row text (card margin + row padding). */
val PreferenceHeaderStartInsetNoIcon = 32.dp

/**
 * Whether the theme is in AMOLED mode. Provide this from the theme so [PreferenceCard] does not
 * have to guess. When it is not provided (null), the card falls back to checking whether
 * `surface` is pure black.
 */
val LocalPreferenceAmoled = compositionLocalOf<Boolean?> { null }

/** Union of one rounded rectangle per tile, so background and ripple clip follow the tiles. */
private class SegmentedTilesShape(
    private val tiles: List<IntRect>,
    private val outerRadius: Float,
    private val innerRadius: Float,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        tiles.forEachIndexed { index, rect ->
            val top = if (index == 0) outerRadius else innerRadius
            val bottom = if (index == tiles.lastIndex) outerRadius else innerRadius
            path.addRoundRect(
                RoundRect(
                    left = rect.left.toFloat(),
                    top = rect.top.toFloat(),
                    right = rect.right.toFloat(),
                    bottom = rect.bottom.toFloat(),
                    topLeftCornerRadius = CornerRadius(top),
                    topRightCornerRadius = CornerRadius(top),
                    bottomRightCornerRadius = CornerRadius(bottom),
                    bottomLeftCornerRadius = CornerRadius(bottom),
                ),
            )
        }
        return Outline.Generic(path)
    }
}

/** Plain holder for the last reported tile bounds, so the layout pass never reads state. */
private class TileBoundsHolder {
    var last: List<IntRect> = emptyList()
}

/**
 * Section container: every direct child becomes its own rounded `surfaceContainer` tile, inset
 * from the screen edges. Outer corners are large, corners between tiles are small. Rows are
 * clipped to the tiles so ripples follow the corners. In AMOLED mode (see [LocalPreferenceAmoled];
 * the theme sets `surface` to pure black) the tiles are pure black, with no outline.
 *
 * The tile bounds are measured in the layout pass and read only in the graphics layer, so a
 * change in the rows never triggers a recomposition and the corners are right on the first frame.
 */
@Composable
fun PreferenceCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val amoled = LocalPreferenceAmoled.current ?: (colors.surface == Color.Black)
    val fillColor = if (amoled) Color.Black else colors.surfaceContainer
    val boundsState = remember { mutableStateOf<List<IntRect>>(emptyList()) }
    val holder = remember { TileBoundsHolder() }
    val measurePolicy = remember {
        object : MeasurePolicy {
            override fun MeasureScope.measure(
                measurables: List<Measurable>,
                constraints: Constraints,
            ): MeasureResult {
                val width = constraints.maxWidth
                val childConstraints = Constraints(
                    minWidth = width,
                    maxWidth = width,
                    minHeight = 0,
                    maxHeight = constraints.maxHeight,
                )
                // Zero-height children (for example a dialog emitted inside the card) get no tile.
                val placeables = measurables.map { it.measure(childConstraints) }.filter { it.height > 0 }
                val gap = PreferenceTileGap.roundToPx()
                val rects = ArrayList<IntRect>(placeables.size)
                var y = 0
                placeables.forEach { placeable ->
                    rects.add(IntRect(0, y, width, y + placeable.height))
                    y += placeable.height + gap
                }
                val totalHeight = if (placeables.isEmpty()) 0 else y - gap
                return layout(width, totalHeight.coerceIn(constraints.minHeight, constraints.maxHeight)) {
                    placeables.forEachIndexed { index, placeable -> placeable.place(0, rects[index].top) }
                    // Write only; the layer block reads it. Compare against a plain holder so the
                    // layout pass never reads (and re-triggers on) the state.
                    if (holder.last != rects) {
                        holder.last = rects
                        boundsState.value = rects
                    }
                }
            }

            override fun IntrinsicMeasureScope.minIntrinsicWidth(
                measurables: List<IntrinsicMeasurable>,
                height: Int,
            ): Int = measurables.maxOfOrNull { it.minIntrinsicWidth(height) } ?: 0

            override fun IntrinsicMeasureScope.maxIntrinsicWidth(
                measurables: List<IntrinsicMeasurable>,
                height: Int,
            ): Int = measurables.maxOfOrNull { it.maxIntrinsicWidth(height) } ?: 0

            override fun IntrinsicMeasureScope.minIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int,
            ): Int = stackedHeight(measurables.map { it.minIntrinsicHeight(width) })

            override fun IntrinsicMeasureScope.maxIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int,
            ): Int = stackedHeight(measurables.map { it.maxIntrinsicHeight(width) })

            private fun IntrinsicMeasureScope.stackedHeight(heights: List<Int>): Int {
                val visible = heights.filter { it > 0 }
                return if (visible.isEmpty()) 0 else visible.sum() + (visible.size - 1) * PreferenceTileGap.roundToPx()
            }
        }
    }

    Layout(
        content = content,
        measurePolicy = measurePolicy,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PreferenceCardMargin)
            .graphicsLayer {
                val tiles = boundsState.value
                shape = if (tiles.isEmpty()) {
                    RoundedCornerShape(PreferenceTileOuterRadius)
                } else {
                    SegmentedTilesShape(
                        tiles = tiles,
                        outerRadius = PreferenceTileOuterRadius.toPx(),
                        innerRadius = PreferenceTileInnerRadius.toPx(),
                    )
                }
                clip = true
            }
            .background(fillColor),
    )
}

/**
 * Title slot style shared by every preference row, so call sites can pass a plain `Text`.
 * An explicit `style` on the Text still wins.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PreferenceTitle(content: @Composable () -> Unit) {
    ProvideTextStyle(MaterialTheme.typography.titleMediumEmphasized, content)
}

/**
 * Flat preference row built on the same M3 [ListItem] as the switch and dropdown rows, so every
 * row shares one geometry. The summary uses the ListItem default (bodyMedium, onSurfaceVariant).
 */
@Composable
fun Preference(
    title: @Composable () -> Unit,
    summary: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    ListItem(
        headlineContent = { PreferenceTitle(title) },
        supportingContent = summary,
        leadingContent = icon,
        trailingContent = trailingContent,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = modifier
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(enabled = enabled, onClick = onClick),
    )
}

/**
 * Compatibility wrapper for the redesigned UI.
 */
@Composable
fun PreferenceItem(
    title: String,
    summary: String? = null,
    icon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showChevron: Boolean = false,
) {
    Preference(
        title = { Text(text = title) },
        summary = summary?.let { { Text(text = it) } },
        icon = icon,
        enabled = enabled,
        onClick = onClick,
        modifier = modifier,
        trailingContent = if (showChevron) {
            {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            null
        },
    )
}

/**
 * Section header. [startInset] defaults to the icon column; pass [PreferenceHeaderStartInsetNoIcon]
 * for sections whose rows have no leading icons so the header lines up with the row text.
 */
@Composable
fun PreferenceSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    startInset: Dp = PreferenceHeaderStartInset,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium,
        modifier = modifier.padding(start = startInset, top = 24.dp, bottom = 8.dp),
    )
}

/**
 * Background color shared by preference screens: the theme surface, same as the library.
 * Pure black comes from the AMOLED option (which sets surface to black), so Settings no
 * longer jumps to black when the user picked the tinted dark theme.
 */
@Composable
fun rememberPreferenceBackgroundColor(): Color = MaterialTheme.colorScheme.surface

/**
 * Shared Material 3 top app bar for preference screens.
 *
 * The bar is opaque at rest ([containerColor] defaults to the screen background) so the
 * scrolling list cannot ghost through it during the scrolled-color crossfade — the root
 * cause of the top-bar flicker. [scrolledContainerColor] keeps the elevation cue on scroll.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferenceTopBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
    containerColor: Color = rememberPreferenceBackgroundColor(),
    scrolledContainerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    actions: @Composable RowScope.() -> Unit = {},
    large: Boolean = false,
) {
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = containerColor,
        scrolledContainerColor = scrolledContainerColor,
        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
        titleContentColor = MaterialTheme.colorScheme.primary,
    )
    // Large collapsing bar for the main settings screen, medium one for the sub-screens.
    if (large) {
        LargeTopAppBar(
            title = { ProvideLargeTitleStyle(scrollBehavior) { title() } },
            expandedHeight = LargeTitleBarExpandedHeight,
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
            colors = colors,
        )
    } else {
        MediumTopAppBar(
            title = title,
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
            colors = colors,
        )
    }
}

/** Expanded height of the large settings bar; shorter than the M3 default to keep the title close to the back button. */
val LargeTitleBarExpandedHeight = 96.dp

private val LargeTitleExpandedSize = 36.sp
private val LargeTitleCollapsedSize = 22.sp

/**
 * Scales the large-bar title between its expanded and collapsed size with the scroll, so every
 * large-title screen (settings and sub-screens) uses the same title size. The scroll fraction is
 * read here, inside the title, so only the title recomposes while scrolling.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProvideLargeTitleStyle(
    scrollBehavior: TopAppBarScrollBehavior?,
    content: @Composable () -> Unit,
) {
    val fraction = scrollBehavior?.state?.collapsedFraction ?: 0f
    val size = lerp(LargeTitleExpandedSize, LargeTitleCollapsedSize, fraction)
    ProvideTextStyle(
        value = LocalTextStyle.current.copy(fontSize = size, lineHeight = size * 1.2f),
        content = content,
    )
}
