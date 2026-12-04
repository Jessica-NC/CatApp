package com.example.catapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catapp.data.BrDate
import com.example.catapp.data.Consultation
import com.example.catapp.data.DoseProgress
import com.example.catapp.data.DoseStatus
import com.example.catapp.data.FeedingPlan
import com.example.catapp.data.LitterPlan
import com.example.catapp.data.Schedule
import com.example.catapp.data.VaccineDose
import com.example.catapp.ui.theme.StatusDone
import com.example.catapp.ui.theme.StatusPending
import java.util.Date

private val DoneColor = StatusDone
private val PendingColor = StatusPending

/**
 * Meta do período com uma caixinha de seleção por dose: marcar uma caixinha registra a dose
 * (com o horário) e as outras aparecem como pendentes.
 *
 * [singular] e [plural] completam a frase do resumo ("1 de 2 doses dadas");
 * [itemLabel] nomeia cada caixinha ("Dose 1") e [doneLabel] o estado marcado ("Dada").
 */
@Composable
fun DoseChecklist(
    schedule: Schedule,
    progress: DoseProgress,
    itemLabel: String,
    doneLabel: String,
    singular: String,
    plural: String,
    onToggle: (Int) -> Unit
) {
    val done = progress.current(schedule.period)
    val total = schedule.timesPerPeriod
    val count = done.keys.count { it < total }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "${schedule.period.currentLabel}: $count de $total ${if (total == 1) singular else plural}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        LinearProgressIndicator(
            progress = { count.toFloat() / total },
            modifier = Modifier.fillMaxWidth()
        )

        repeat(total) { index ->
            val time = schedule.timeOf(index)
            val doneAt = done[index]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Checkbox) { onToggle(index) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = doneAt != null, onCheckedChange = null)
                Column(modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp)) {
                    Text(
                        text = "$itemLabel ${index + 1}" + if (time.isNotEmpty()) " • prevista às $time" else "",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = if (doneAt != null) "$doneLabel às $doneAt" else "Pendente",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (doneAt != null) DoneColor else PendingColor
                    )
                }
            }
        }
    }
}

@Composable
private fun CardActions(onEdit: (() -> Unit)?, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        if (onEdit != null) {
            TextButton(onClick = onEdit) { Text("Editar") }
        }
        TextButton(onClick = onDelete) {
            Text("Excluir", color = MaterialTheme.colorScheme.error)
        }
    }
}

/** Componente de uma meta de alimentação, com as doses do período e os botões Editar/Excluir. */
@Composable
fun FeedingCard(
    plan: FeedingPlan,
    onToggleDose: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CatFoodCareArt(modifier = Modifier.size(48.dp))
                Column {
                    Text(
                        text = plan.foodType.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = plan.schedule.frequencyLabel,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            DoseChecklist(
                schedule = plan.schedule,
                progress = plan.progress,
                itemLabel = "Dose",
                doneLabel = "Dada",
                singular = "dose dada",
                plural = "doses dadas",
                onToggle = onToggleDose
            )

            CardActions(onEdit = onEdit, onDelete = onDelete)
        }
    }
}

/** Componente da caixa de areia: nível, próxima troca, limpezas do período e Editar/Excluir. */
@Composable
fun LitterCard(
    plan: LitterPlan,
    onToggleCleaning: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val overdue = BrDate.parse(plan.nextChange)?.before(BrDate.startOfToday()) == true

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DynamicSandBoxArt(
                    fillFraction = plan.levelPercent / 100f,
                    modifier = Modifier.size(width = 88.dp, height = 60.dp)
                )
                Column {
                    Text(
                        text = "Caixa de Areia",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Nível atual: ${plan.levelPercent}%",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Próxima troca de areia: ${plan.nextChange}" +
                            if (overdue) " (atrasada)" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (overdue) MaterialTheme.colorScheme.error else Color.Unspecified,
                        fontWeight = if (overdue) FontWeight.SemiBold else FontWeight.Normal
                    )
                    Text(
                        text = "Limpeza: ${plan.schedule.frequencyLabel}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            DoseChecklist(
                schedule = plan.schedule,
                progress = plan.progress,
                itemLabel = "Limpeza",
                doneLabel = "Feita",
                singular = "limpeza feita",
                plural = "limpezas feitas",
                onToggle = onToggleCleaning
            )

            CardActions(onEdit = onEdit, onDelete = onDelete)
        }
    }
}

private fun isFuture(date: String): Boolean {
    val parsed: Date = BrDate.parse(date) ?: return false
    return parsed.after(BrDate.startOfToday())
}

/** Consulta: aparece como "Agendada" quando a data ainda não chegou e "Realizada" nos outros casos. */
@Composable
fun ConsultationCard(
    consultation: Consultation,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val upcoming = isFuture(consultation.date)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = consultation.place,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusTag(text = if (upcoming) "Agendada" else "Realizada", highlighted = upcoming)
            }
            Text(
                text = "Data: ${consultation.date}",
                style = MaterialTheme.typography.bodyMedium
            )
            if (consultation.specialty.isNotBlank()) {
                Text(
                    text = "Especialidade: ${consultation.specialty}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            CardActions(onEdit = onEdit, onDelete = onDelete)
        }
    }
}

/** Dose de vacina aplicada ou agendada; as agendadas podem ser marcadas como aplicadas. */
@Composable
fun VaccineCard(
    dose: VaccineDose,
    onMarkApplied: () -> Unit,
    onDelete: () -> Unit
) {
    val scheduled = dose.status == DoseStatus.SCHEDULED
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${dose.vaccine.label} • ${dose.doseType.label}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusTag(text = dose.status.label, highlighted = scheduled)
            }
            Text(
                text = (if (scheduled) "Data prevista: " else "Aplicada em: ") + dose.date,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Local: ${dose.place}",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (scheduled) {
                    TextButton(onClick = onMarkApplied) { Text("Marcar como aplicada") }
                }
                TextButton(onClick = onDelete) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun StatusTag(text: String, highlighted: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = if (highlighted) PendingColor else DoneColor,
        modifier = Modifier.padding(start = 8.dp)
    )
}
