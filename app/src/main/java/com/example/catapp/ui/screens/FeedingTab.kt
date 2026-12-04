package com.example.catapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catapp.data.DoseProgress
import com.example.catapp.data.FeedingPlan
import com.example.catapp.data.FoodType
import com.example.catapp.data.Period
import com.example.catapp.data.timeNow
import com.example.catapp.ui.components.ConfirmDeleteDialog
import com.example.catapp.ui.components.FeedingCard
import com.example.catapp.ui.components.FieldError
import com.example.catapp.ui.components.FieldLabel
import com.example.catapp.ui.components.RadioOptions
import com.example.catapp.ui.components.ScheduleFields
import com.example.catapp.ui.components.buildSchedule
import com.example.catapp.ui.components.onlyDigits
import com.example.catapp.ui.components.scheduleTimeErrors

private const val NEW_ITEM = "new"

/**
 * Aba Alimentação: controle da alimentação diária. Mostra um cartão por meta cadastrada
 * (com as doses do período para marcar) e o botão "Cadastrar Alimentação", que abre o formulário
 * na própria tela.
 */
@Composable
fun FeedingTab(
    petId: String,
    petName: String,
    plans: List<FeedingPlan>,
    onChange: (List<FeedingPlan>) -> Unit,
    onMessage: (String) -> Unit
) {
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }

    pendingDeleteId?.let { id ->
        plans.firstOrNull { it.id == id }?.let { plan ->
            ConfirmDeleteDialog(
                message = "A alimentação \"${plan.foodType.label}\" (${plan.schedule.frequencyLabel}) " +
                    "de $petName será removida. Essa ação não pode ser desfeita.",
                onConfirm = {
                    onChange(plans.filterNot { it.id == id })
                    onMessage("Alimentação excluída.")
                    pendingDeleteId = null
                },
                onDismiss = { pendingDeleteId = null }
            )
        }
    }

    if (editingId != null) {
        FeedingForm(
            petId = petId,
            initial = plans.firstOrNull { it.id == editingId },
            onSave = { saved ->
                val isEdit = plans.any { it.id == saved.id }
                onChange(if (isEdit) plans.map { if (it.id == saved.id) saved else it } else listOf(saved) + plans)
                onMessage(if (isEdit) "Alimentação atualizada!" else "Alimentação cadastrada para $petName!")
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
            Text("Cadastrar Alimentação")
        }

        if (plans.isEmpty()) {
            Text(
                text = "Nenhuma alimentação cadastrada ainda. Cadastre o tipo de alimentação e a " +
                    "periodicidade para acompanhar as doses de $petName.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        plans.forEach { plan ->
            FeedingCard(
                plan = plan,
                onToggleDose = { index ->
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
private fun FeedingForm(
    petId: String,
    initial: FeedingPlan?,
    onSave: (FeedingPlan) -> Unit,
    onCancel: () -> Unit
) {
    val key = initial?.id
    var foodType by rememberSaveable(key) { mutableStateOf(initial?.foodType?.name) }
    var times by rememberSaveable(key) { mutableStateOf(initial?.schedule?.timesPerPeriod ?: 1) }
    var period by rememberSaveable(key) { mutableStateOf((initial?.schedule?.period ?: Period.DAY).name) }
    var time1 by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.schedule?.timeOf(0) ?: "")) }
    var time2 by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.schedule?.timeOf(1) ?: "")) }
    var time3 by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.schedule?.timeOf(2) ?: "")) }

    var typeError by remember { mutableStateOf<String?>(null) }
    var timeErrors by remember { mutableStateOf<List<String?>>(List(3) { null }) }

    fun submit() {
        val chosen = foodType?.let { FoodType.valueOf(it) }
        val digits = listOf(time1, time2, time3)
        val errors = scheduleTimeErrors(times, digits)
        typeError = if (chosen == null) "Escolha o tipo de alimentação." else null
        timeErrors = errors
        if (chosen == null || errors.any { it != null }) return

        val schedule = buildSchedule(times, Period.valueOf(period), digits)
        // Se a periodicidade mudou, as doses marcadas no período anterior deixam de valer.
        val sameSchedule = initial != null && initial.schedule.timesPerPeriod == schedule.timesPerPeriod &&
            initial.schedule.period == schedule.period
        onSave(
            FeedingPlan(
                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                petId = petId,
                foodType = chosen,
                schedule = schedule,
                progress = if (sameSchedule) initial!!.progress else DoseProgress()
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (initial == null) "Cadastrar Alimentação" else "Alterar Alimentação",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        FieldLabel("Tipo de alimentação")
        RadioOptions(
            options = FoodType.entries,
            selected = foodType?.let { FoodType.valueOf(it) },
            label = { it.label },
            onSelect = {
                foodType = it.name
                typeError = null
            }
        )
        FieldError(typeError)

        ScheduleFields(
            timesLabel = "Quantas vezes?",
            timeItemLabel = "Horário da dose",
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
