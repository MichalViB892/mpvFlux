package app.marlboroadvance.mpvex.ui.browser.dialogs

import app.marlboroadvance.mpvex.ui.theme.IconSize
import app.marlboroadvance.mpvex.ui.theme.ComponentSize
import app.marlboroadvance.mpvex.ui.theme.spacing
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R

private val INVALID_NAME_CHARS = charArrayOf('/', '\\', ':', '*', '?', '"', '<', '>', '|').toSet()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenameDialog(
  isOpen: Boolean,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
  currentName: String,
  @StringRes titleRes: Int,
  extension: String? = null,
  /** Full file names (with extension) already in the target folder; used for inline duplicate detection. */
  existingNames: Set<String> = emptySet(),
) {
  if (!isOpen) return

  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val density = LocalDensity.current
  val ime = WindowInsets.ime

  val sheetState = rememberModalBottomSheetState(
    skipPartiallyExpanded = true,
    confirmValueChange = { targetValue ->
      if (targetValue == SheetValue.Hidden) {
        val isKeyboardVisible = ime.getBottom(density) > 0
        if (isKeyboardVisible) {
          focusManager.clearFocus()
          keyboardController?.hide()
          false // Veto the dismiss gesture
        } else {
          true // Allow dismiss
        }
      } else {
        true
      }
    }
  )
  
  // Pre-select the whole stem (extension is held separately) so typing replaces it.
  var field by remember(currentName) {
    mutableStateOf(TextFieldValue(currentName, TextRange(0, currentName.length)))
  }
  val baseName = field.text
  val emptyNameError = stringResource(R.string.rename_error_empty)
  val invalidCharsError = stringResource(R.string.rename_error_invalid_chars_full)
  val existsError = stringResource(R.string.rename_error_exists)
  val focusRequester = remember { FocusRequester() }

  // Inline validation, re-derived on every keystroke.
  val errorMessage: String? by remember(currentName, extension, existingNames) {
    derivedStateOf {
      val name = field.text
      when {
        name.isBlank() -> emptyNameError
        name.any { it in INVALID_NAME_CHARS } -> invalidCharsError
        name != currentName &&
          existingNames.any { it.equals(name + (extension ?: ""), ignoreCase = true) } -> existsError
        else -> null
      }
    }
  }
  val isValid = errorMessage == null
  // Don't nag about an untouched/blank field; only show once the user has edited it.
  val showError = errorMessage != null && field.text != currentName

  LaunchedEffect(currentName) { focusRequester.requestFocus() }

  fun validateAndConfirm() {
    if (isValid) {
      onConfirm(baseName + (extension ?: ""))
      onDismiss()
    }
  }

  ModalBottomSheet(
    onDismissRequest = {
      val isKeyboardVisible = ime.getBottom(density) > 0
      if (isKeyboardVisible) {
        focusManager.clearFocus()
        keyboardController?.hide()
      } else {
        onDismiss()
      }
    },
    sheetState = sheetState,
    dragHandle = { BottomSheetDefaults.DragHandle() },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = MaterialTheme.spacing.large)
        .padding(bottom = MaterialTheme.spacing.larger),
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
      // Header with Title and Confirm Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(titleRes),
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.weight(1f)
        )

        IconButton(
          onClick = { validateAndConfirm() },
          enabled = isValid,
          colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          ),
          modifier = Modifier.size(ComponentSize.containerHero)
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = stringResource(R.string.rename_confirm),
            modifier = Modifier.size(IconSize.extraLarge)
          )
        }
      }

      // Input field
      OutlinedTextField(
        value = field,
        onValueChange = { field = it },
        modifier = Modifier
          .fillMaxWidth()
          .focusRequester(focusRequester),
        label = { Text(stringResource(R.string.new_name), fontWeight = FontWeight.Medium) },
        singleLine = false,
        maxLines = 5,
        isError = showError,
        supportingText = if (showError) {
          { Text(errorMessage.orEmpty()) }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          focusedLabelColor = MaterialTheme.colorScheme.primary,
        ),
        keyboardOptions = KeyboardOptions(
          imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
          onDone = { validateAndConfirm() },
        ),
        shape = MaterialTheme.shapes.medium,
      )
    }
  }
}
