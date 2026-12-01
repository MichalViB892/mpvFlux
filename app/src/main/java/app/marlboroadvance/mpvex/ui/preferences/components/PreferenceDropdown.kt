package app.marlboroadvance.mpvex.ui.preferences.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.DpOffset
import app.marlboroadvance.mpvex.ui.preferences.PreferenceTitle
import app.marlboroadvance.mpvex.ui.theme.Alpha
import app.marlboroadvance.mpvex.ui.theme.ComponentSize
import app.marlboroadvance.mpvex.ui.theme.spacing

/**
 * Drop-in replacement for me.zhanghai's `ListPreference` (same parameters used by the settings
 * screens) that opens an anchored dropdown menu instead of a dialog. Intended for simple
 * single-choice settings with a short list of options.
 */
@Composable
fun <T> ListPreference(
    value: T,
    onValueChange: (T) -> Unit,
    values: List<T>,
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    summary: (@Composable () -> Unit)? = null,
    valueToText: (T) -> AnnotatedString = { AnnotatedString(it.toString()) },
) {
    var expanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "preference_dropdown_arrow",
    )

    Box(modifier = modifier) {
        ListItem(
            headlineContent = { PreferenceTitle(title) },
            supportingContent = summary,
            leadingContent = icon,
            trailingContent = {
                Icon(
                    imageVector = Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(arrowRotation),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier
                .alpha(if (enabled) 1f else Alpha.disabled)
                .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true },
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = ComponentSize.menuMinWidth),
            offset = DpOffset(x = MaterialTheme.spacing.medium, y = 0.dp),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            values.forEachIndexed { index, option ->
                SelectableDropdownMenuItem(
                    selected = option == value,
                    onClick = {
                        expanded = false
                        onValueChange(option)
                    },
                    text = {
                        Text(
                            text = valueToText(option),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    },
                    shapes = MenuDefaults.itemShape(index, values.size),
                    selectedLeadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                        )
                    },
                )
            }
        }
    }
}
