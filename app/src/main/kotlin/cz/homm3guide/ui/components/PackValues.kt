// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cz.homm3guide.R
import cz.homm3guide.engine.CardValues
import cz.homm3guide.ui.pictures.Shown
import cz.homm3guide.ui.pictures.SmallPictures

/** Copies the four numbers of a card. The official books do not print the Pack sides, so the guide has to ask. The [card] is shown if there is a picture. */
@Composable
fun CardValuesSheet(title: String, note: String, values: CardValues, onClose: () -> Unit, card: Shown? = null, onSave: (CardValues) -> Unit) {
    var attack by rememberSaveable { mutableStateOf(values.attack?.toString().orEmpty()) }
    var defense by rememberSaveable { mutableStateOf(values.defense?.toString().orEmpty()) }
    var hp by rememberSaveable { mutableStateOf(values.hp?.toString().orEmpty()) }
    var initiative by rememberSaveable { mutableStateOf(values.initiative?.toString().orEmpty()) }
    GuideSheet(title, onClose) {
        Text(note, style = MaterialTheme.typography.bodyMedium)
        SmallPictures(listOfNotNull(card), height = 180.dp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ValueField(attack, "sword", stringResource(R.string.attack), Modifier.weight(1f)) { attack = it }
            ValueField(defense, "shield", stringResource(R.string.defense), Modifier.weight(1f)) { defense = it }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ValueField(hp, "heart", stringResource(R.string.hp), Modifier.weight(1f)) { hp = it }
            ValueField(initiative, "feather", stringResource(R.string.initiative), Modifier.weight(1f)) { initiative = it }
        }
        Button(onClick = {
            // A card without Health Points would be beaten at once.
            onSave(CardValues(attack.toIntOrNull(), defense.toIntOrNull(), hp.toIntOrNull()?.takeIf { it > 0 }, initiative.toIntOrNull()))
            onClose()
        }) { Text(stringResource(R.string.save)) }
    }
}

@Composable
private fun ValueField(value: String, icon: String, label: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { typed -> onChange(typed.filter(Char::isDigit).take(2)) },
        modifier = modifier,
        label = { Text(label, maxLines = 1) },
        leadingIcon = { GuideIcon(icon, size = 18.dp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
