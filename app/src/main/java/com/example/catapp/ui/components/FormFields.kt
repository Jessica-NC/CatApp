package com.example.catapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/**
 * Máscara para campos numéricos: o campo guarda só os dígitos e a máscara mostra o separador
 * (por exemplo, "0830" aparece como "08:30" e "15062026" como "15/06/2026").
 */
class MaskTransformation(
    private val separator: Char,
    private val breaks: List<Int>
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val shown = StringBuilder()
        digits.forEachIndexed { index, char ->
            if (index in breaks) shown.append(separator)
            shown.append(char)
        }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + breaks.count { offset > it }

            override fun transformedToOriginal(offset: Int): Int =
                (offset - breaks.withIndex().count { (index, position) -> offset > position + index })
                    .coerceIn(0, digits.length)
        }
        return TransformedText(AnnotatedString(shown.toString()), mapping)
    }
}

fun onlyDigits(text: String): String = text.filter { it.isDigit() }

/** "0830" → "08:30" (parcial enquanto o usuário digita). */
fun digitsToTime(digits: String): String =
    if (digits.length <= 2) digits else digits.take(2) + ":" + digits.drop(2)

/** "15062026" → "15/06/2026" (parcial enquanto o usuário digita). */
fun digitsToDate(digits: String): String = buildString {
    digits.forEachIndexed { index, char ->
        if (index == 2 || index == 4) append('/')
        append(char)
    }
}

private val timeMask = MaskTransformation(':', listOf(2))
private val dateMask = MaskTransformation('/', listOf(2, 4))

/** Campo de horário HH:mm (opcional): o usuário digita só os números. */
@Composable
fun TimeField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = digits,
        onValueChange = { onDigitsChange(onlyDigits(it).take(4)) },
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = { Text(error ?: "Opcional. Digite só os números (ex.: 0830).") },
        visualTransformation = remember { timeMask },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth()
    )
}

/** Campo de data dd/mm/aaaa: o usuário digita só os números. */
@Composable
fun DateField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = digits,
        onValueChange = { onDigitsChange(onlyDigits(it).take(8)) },
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = { Text(error ?: "Digite só os números (ex.: 15062026).") },
        visualTransformation = remember { dateMask },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier.fillMaxWidth()
    )
}

/** Título pequeno de um grupo de campos. */
@Composable
fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun FieldError(error: String?) {
    if (error != null) {
        Text(
            text = error,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

/** Lista de opções em que só uma pode ser escolhida (um botão de rádio por linha). */
@Composable
fun <T> RadioOptions(
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column {
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = option == selected,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) }
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option == selected, onClick = null)
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
        }
    }
}

/** Opções curtas lado a lado (por exemplo, 1, 2, 3 ou Dia, Semana, Mês). */
@Composable
fun <T> ChoiceChips(
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label(option), maxLines = 1) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** Confirmação antes de excluir um item. */
@Composable
fun ConfirmDeleteDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Excluir registro?") },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Excluir", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
