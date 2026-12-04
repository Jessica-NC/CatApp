package com.example.catapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catapp.data.DoseProgress
import com.example.catapp.data.LitterPlan
import com.example.catapp.data.Period
import com.example.catapp.data.timeNow
import com.example.catapp.ui.components.ConfirmDeleteDialog
import com.example.catapp.ui.components.DateField
import com.example.catapp.ui.components.DynamicSandBoxArt
import com.example.catapp.ui.components.FieldLabel
import com.example.catapp.ui.components.LitterCard
import com.example.catapp.ui.components.ScheduleFields
import com.example.catapp.ui.components.buildSchedule
import com.example.catapp.ui.components.digitsToDate
import com.example.catapp.ui.components.onlyDigits
import com.example.catapp.ui.components.scheduleTimeErrors
import com.example.catapp.validation.DateRule
import com.example.catapp.validation.LifeValidation
import kotlin.math.roundToInt

private const val NEW_ITEM = "new"

/**
 * Aba Caixa de Areia: segue a lógica da alimentação. Cada cadastro vira um cartão com o nível,
 * a próxima troca de areia e as limpezas do período para marcar.
 */
@Composable
fun LitterTab(
    petId: String,
    petName: String,
    plans: List<LitterPlan>,
    onChange: (List<LitterPlan>) -> Unit,
    onMessage: (String) -> Unit
) {
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    pendingDeleteId?.let { id ->
        plans.firstOrNull { it.id == id }?.let { plan ->
            ConfirmDeleteDialog(
                message = "O controle da caixa de areia (limpeza ${plan.schedule.frequencyLabel}) " +
                    "de $petName será removido. Essa ação não pode ser desfeita.",
                onConfirm = {
                    onChange(plans.filterNot { it.id == id })
                    onMessage("Caixa de areia excluída.")
                    pendingDeleteId = null
                },
                onDismiss = { pendingDeleteId = null }
            )
        }
    }

    if (editingId != null) {
        LitterForm(
            petId = petId,
            initial = plans.firstOrNull { it.id == editingId },
            onSave = { saved ->
                val isEdit = plans.any { it.id == saved.id }
                onChange(if (isEdit) plans.map { if (it.id == saved.id) saved else it } else listOf(saved) + plans)
                onMessage(if (isEdit) "Caixa de areia atualizada!" else "Caixa de areia cadastrada para $petName!")
                editingId = null
            },
            onCancel = { editingId = null }
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = { editingId = NEW_ITEM },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Cadastrar Caixa de Areia")
        }

        if (plans.isEmpty()) {
            Text(
                text = "Nenhuma caixa de areia cadastrada ainda. Cadastre o nível, a próxima troca " +
                    "de areia e as limpezas para acompanhar a caixa de $petName.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        plans.forEach { plan ->
            LitterCard(
                plan = plan,
                onToggleCleaning = { index ->
                    onChange(
                        plans.map {
                            if (it.id == plan.id) {
                                it.copy(progress = it.progress.toggled(index, it.schedule.period, timeNow()))
                            } else {
                                it
                            }
                        }
                    )
                },
                onEdit = { editingId = plan.id },
                onDelete = { pendingDeleteId = plan.id }
            )
        }
    }
}

@Composable
private fun LitterForm(
    petId: String,
    initial: LitterPlan?,
    onSave: (LitterPlan) -> Unit,
    onCancel: () -> Unit
) {
    val key = initial?.id
    var level by rememberSaveable(key) { mutableFloatStateOf((initial?.levelPercent ?: 75) / 100f) }
    var nextDigits by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.nextChange ?: "")) }
    var times by rememberSaveable(key) { mutableStateOf(initial?.schedule?.timesPerPeriod ?: 1) }
    var period by rememberSaveable(key) { mutableStateOf((initial?.schedule?.period ?: Period.DAY).name) }
    var time1 by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.schedule?.timeOf(0) ?: "")) }
    var time2 by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.schedule?.timeOf(1) ?: "")) }
    var time3 by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.schedule?.timeOf(2) ?: "")) }

    var dateError by remember { mutableStateOf<String?>(null) }
    var timeErrors by remember { mutableStateOf<List<String?>>(List(3) { null }) }

    fun submit() {
        val digits = listOf(time1, time2, time3)
        val errors = scheduleTimeErrors(times, digits)
        val nextChange = digitsToDate(nextDigits)
        dateError = LifeValidation.validateDate(nextChange, DateRule.TODAY_OR_FUTURE)
        timeErrors = errors
        if (dateError != null || errors.any { it != null }) return

        val schedule = buildSchedule(times, Period.valueOf(period), digits)
        val sameSchedule = initial != null && initial.schedule.timesPerPeriod == schedule.timesPerPeriod &&
            initial.schedule.period == schedule.period
        onSave(
            LitterPlan(
                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                petId = petId,
                levelPercent = (level * 100).roundToInt(),
                nextChange = nextChange,
                schedule = schedule,
                progress = if (sameSchedule) initial!!.progress else DoseProgress()
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (initial == null) "Cadastrar Caixa de Areia" else "Alterar Caixa de Areia",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        FieldLabel("Nível atual da caixa de areia: ${(level * 100).roundToInt()}%")
        DynamicSandBoxArt(
            fillFraction = level,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        )
        Slider(value = level, onValueChange = { level = it })

        DateField(
            digits = nextDigits,
            onDigitsChange = {
                nextDigits = it
                dateError = null
            },
            label = "Data da próxima troca de areia",
            error = dateError
        )

        ScheduleFields(
            timesLabel = "Quantas limpezas?",
            timeItemLabel = "Horário da limpeza",
            times = times,
            onTimesChange = { times = it },
            period = Period.valueOf(period),
            onPeriodChange = { period = it.name },
            timeDigits = listOf(time1, time2, time3),
            onTimeDigitsChange = { index, value ->
                when (index) {
                    0 -> time1 = value
                    1 -> time2 = value
                    else -> time3 = value
                }
                timeErrors = List(3) { null }
            },
            timeErrors = timeErrors
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Cancelar")
            }
            Button(
                onClick = { submit() },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Salvar")
            }
        }
    }
}
