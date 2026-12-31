// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.ui.WithTextSize

/** A sheet from the bottom edge for details and small forms. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideSheet(title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        WithTextSize {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title.asTitle(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                content()
            }
        }
    }
}

/** A sheet to pick something from a long list. [list] gets what was typed into the search field. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickSheet(title: String, hint: String, onClose: () -> Unit, filters: @Composable () -> Unit = {}, list: LazyListScope.(String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        WithTextSize {
            val top = @Composable {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title.asTitle(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                    FilterField(query, { query = it }, hint)
                    filters()
                }
            }
            val isLow = isLowWindow()
            Column(Modifier.fillMaxWidth().fillMaxHeight(0.92f).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isLow) top()
                LazyColumn(Modifier.weight(1f).testTag("pick-list").navigationBarsPadding()) {
                    if (isLow) item("top") { top() }
                    list(query)
                }
            }
        }
    }
}

/** A question before something that cannot be taken back. In a low window the title is smaller and scrolls with the text, so that nobody answers without seeing it. */
@Composable
fun AskDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onClose: () -> Unit) {
    val isLow = isLowWindow()
    AlertDialog(
        onDismissRequest = onClose,
        title = if (isLow) null else ({ WithTextSize { Text(title) } }),
        text = {
            WithTextSize {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (isLow) Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(text)
                }
            }
        },
        confirmButton = {
            WithTextSize {
                TextButton(onClick = {
                    onClose()
                    onConfirm()
                }) { Text(confirm) }
            }
        },
        dismissButton = { WithTextSize { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } } },
    )
}

/** A labelled choice from a short list. Null means "not chosen", which [none] puts into words. [sign] shows what an option looks like. */
@Composable
fun <T : Any> PickField(
    label: String,
    selected: T?,
    options: List<T>,
    name: @Composable (T) -> String,
    none: String,
    onPick: (T?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    note: @Composable (T) -> String? = { null },
    sign: (@Composable (T) -> Unit)? = null,
    isFree: (T) -> Boolean = { true },
) {
    var isOpen by remember { mutableStateOf(false) }
    Box(modifier) {
        Surface(
            onClick = { isOpen = true },
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = if (enabled) 1f else 0.4f)),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.heightIn(min = 56.dp).padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selected != null) sign?.invoke(selected)
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        selected?.let { name(it) } ?: none,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selected == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (enabled) Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
        }
        DropdownMenu(isOpen, onDismissRequest = { isOpen = false }) {
            WithTextSize {
                Column {
                    val pick = { choice: T? ->
                        isOpen = false
                        onPick(choice)
                    }
                    DropdownMenuItem(text = { Text(none) }, onClick = { pick(null) })
                    for (option in options) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(name(option))
                                    note(option)?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                }
                            },
                            onClick = { pick(option) },
                            leadingIcon = sign?.let { sign -> { sign(option) } },
                            enabled = isFree(option),
                        )
                    }
                }
            }
        }
    }
}

/** One of several choices that need a sentence each. The whole line can be tapped. */
@Composable
fun ChoiceRow(title: String, selected: Boolean, onSelect: () -> Unit, modifier: Modifier = Modifier, subtitle: String? = null, enabled: Boolean = true) {
    Row(
        modifier.fillMaxWidth().selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect).heightIn(min = 56.dp).padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected, onClick = null, enabled = enabled)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A setting that is on or off. The whole line can be tapped. */
@Composable
fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier, subtitle: String? = null, icon: String? = null) {
    Row(
        modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange).heightIn(min = 56.dp).padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (icon != null) IconBadge(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onCheckedChange = null)
    }
}
