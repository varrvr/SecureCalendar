package com.example.calendar.presentation.editor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.example.calendar.R
import com.example.calendar.presentation.components.AdaptiveFieldRow
import com.example.calendar.presentation.components.DateField
import com.example.calendar.presentation.components.TimeField
import com.example.calendar.presentation.components.russianTextKeyboard
import com.example.calendar.presentation.components.openKeyboardLanguageSettings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.outlined.Keyboard
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorScreen(
    uiState: EventEditorUiState,
    onTitleChange: (String) -> Unit,
    onStartDateChange: (LocalDate) -> Unit,
    onStartTimeChange: (LocalTime) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    onEndTimeChange: (LocalTime) -> Unit,
    onPublicChange: (Boolean) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var deleteConfirmation by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val enabled = !uiState.isSaving
    val duration = Duration.between(uiState.startDate.atTime(uiState.startTime), uiState.endDate.atTime(uiState.endTime))
    Column(modifier.fillMaxSize().imePadding()) {
        TopAppBar(title = { Text(stringResource(if (uiState.isEditing) R.string.editor_title else R.string.editor_new_title)) },
            navigationIcon = { IconButton(onClick = onBackClick, enabled = enabled) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.navigation_back))
            } }, actions = {
                IconButton(onClick = { openKeyboardLanguageSettings(context) }) {
                    Icon(Icons.Outlined.Keyboard, stringResource(R.string.keyboard_settings))
                }
            })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            OutlinedTextField(value = uiState.title, onValueChange = onTitleChange,
                label = { Text(stringResource(R.string.editor_event_title)) }, placeholder = { Text(stringResource(R.string.editor_title_example)) },
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = enabled,
                isError = uiState.titleError != null,
                supportingText = uiState.titleError?.let { error -> { Text(stringResource(error)) } },
                keyboardOptions = russianTextKeyboard.copy(imeAction = ImeAction.Done))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.editor_start), style = MaterialTheme.typography.titleMedium)
                AdaptiveFieldRow(first = {
                    DateField(stringResource(R.string.editor_start_date), uiState.startDate, onStartDateChange, it, enabled)
                }, second = {
                    TimeField(stringResource(R.string.editor_start_time), uiState.startTime, onStartTimeChange, it, enabled)
                })
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.editor_end), style = MaterialTheme.typography.titleMedium)
                AdaptiveFieldRow(first = {
                    DateField(stringResource(R.string.editor_end_date), uiState.endDate, onEndDateChange, it, enabled)
                }, second = {
                    TimeField(stringResource(R.string.editor_end_time), uiState.endTime, onEndTimeChange, it, enabled)
                })
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        30L to pluralStringResource(R.plurals.duration_minutes, 30, 30),
                        60L to pluralStringResource(R.plurals.duration_hours, 1, 1),
                        120L to pluralStringResource(R.plurals.duration_hours, 2, 2)
                    ).forEach { (minutes, label) ->
                        FilterChip(selected = duration == Duration.ofMinutes(minutes), enabled = enabled,
                            onClick = {
                                val end = uiState.startDate.atTime(uiState.startTime).plusMinutes(minutes)
                                onEndDateChange(end.toLocalDate())
                                onEndTimeChange(end.toLocalTime())
                            }, label = { Text(label) })
                    }
                }
                uiState.intervalError?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.editor_include_in_comparison), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.editor_privacy_help),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = uiState.isPublic, onCheckedChange = onPublicChange, enabled = enabled)
            }
            uiState.saveError?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
        }
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (uiState.isEditing) TextButton(onClick = { deleteConfirmation = true }, enabled = enabled,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text(stringResource(R.string.common_delete)) }
                Button(onClick = onSaveClick, enabled = enabled, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                    if (uiState.isSaving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary)
                    else Text(stringResource(R.string.editor_save))
                }
            }
        }
    }
    if (deleteConfirmation) AlertDialog(onDismissRequest = { deleteConfirmation = false },
        title = { Text(stringResource(R.string.editor_delete_title)) }, text = { Text(stringResource(R.string.editor_delete_message)) },
        confirmButton = { TextButton(onClick = { deleteConfirmation = false; onDeleteClick() }) {
            Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error)
        } }, dismissButton = { TextButton(onClick = { deleteConfirmation = false }) { Text(stringResource(R.string.common_cancel)) } })
}
