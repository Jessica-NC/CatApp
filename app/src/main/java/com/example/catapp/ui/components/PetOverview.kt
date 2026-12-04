package com.example.catapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catapp.data.BrDate
import com.example.catapp.data.Consultation
import com.example.catapp.data.DoseStatus
import com.example.catapp.data.FeedingPlan
import com.example.catapp.data.LitterPlan
import com.example.catapp.data.Schedule
import com.example.catapp.data.VaccineDose
import com.example.catapp.data.inDisplayOrder
import com.example.catapp.data.isUpcoming
import com.example.catapp.ui.theme.StatusDone
import com.example.catapp.ui.theme.StatusPending

// Resumo de tudo o que foi cadastrado para um pet, em cartões iguais e com as linhas alinhadas.
// É só para ver: para cadastrar, alterar ou excluir, o cartão leva à aba certa de "Gerenciar vida do pet".

/** Cartão de uma seção do resumo (Alimentação, Caixa de Areia ou Saúde). Tocar no título abre a aba dela. */
@Composable
private fun OverviewCard(
    title: String,
    onOpen: () -> Unit,
    icon: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClickLabel = "Abrir $title", onClick = onOpen),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(modifier = Modifier.size(width = 52.dp, height = 40.dp), contentAlignment = Alignment.Center) {
                    icon()
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Abrir ›",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content()
        }
    }
}

/** Uma linha "nome: valor" com o nome sempre na mesma coluna, para tudo ficar alinhado. */
@Composable
private fun InfoRow(label: String, value: String, valueColor: Color = Color.Unspecified, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.38f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            color = valueColor,
            modifier = Modifier.weight(0.62f)
        )
    }
}

/** Título de um item do resumo, com a etiqueta de estado (Agendada, Aplicada...) à direita quando houver. */
@Composable
private fun ItemTitle(text: String, tag: String? = null, tagColor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (tag != null) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = tagColor,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
private fun SubHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun EmptyLine(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium)
}

private fun timesText(schedule: Schedule): String =
    schedule.times.filter { it.isNotBlank() }.joinToString(", ").ifEmpty { "Sem horário definido" }

/** Cuida de pôr uma linha de divisão entre os itens de uma lista, mas não antes do primeiro. */
@Composable
private fun <T> ItemList(items: List<T>, item: @Composable (T) -> Unit) {
    items.forEachIndexed { index, value ->
        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            modifier = Modifier.padding(top = if (index > 0) 10.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item(value)
        }
    }
}

@Composable
fun FeedingOverview(plans: List<FeedingPlan>, onOpen: () -> Unit) {
    OverviewCard(
        title = "Alimentação",
        onOpen = onOpen,
        icon = { CatFoodCareArt(modifier = Modifier.size(40.dp)) }
    ) {
        if (plans.isEmpty()) {
            EmptyLine("Nada cadastrado ainda. Toque em Abrir para cadastrar a alimentação.")
        }
        ItemList(plans) { plan ->
            val done = plan.progress.countDone(plan.schedule)
            val total = plan.schedule.timesPerPeriod
            ItemTitle(plan.foodType.label)
            InfoRow("Periodicidade", plan.schedule.frequencyLabel)
            InfoRow("Horários", timesText(plan.schedule))
            InfoRow(
                label = plan.schedule.period.currentLabel,
                value = "$done de $total ${if (total == 1) "dose dada" else "doses dadas"}",
                valueColor = if (done >= total) StatusDone else StatusPending,
                bold = true
            )
        }
    }
}

@Composable
fun LitterOverview(plans: List<LitterPlan>, onOpen: () -> Unit) {
    OverviewCard(
        title = "Caixa de Areia",
        onOpen = onOpen,
        icon = { DynamicSandBoxArt(fillFraction = 0.6f, modifier = Modifier.size(width = 48.dp, height = 34.dp)) }
    ) {
        if (plans.isEmpty()) {
            EmptyLine("Nada cadastrado ainda. Toque em Abrir para cadastrar a caixa de areia.")
        }
        ItemList(plans) { plan ->
            val done = plan.progress.countDone(plan.schedule)
            val total = plan.schedule.timesPerPeriod
            val overdue = BrDate.parse(plan.nextChange)?.before(BrDate.startOfToday()) == true
            ItemTitle("Caixa de Areia")
            InfoRow("Nível atual", "${plan.levelPercent}%")
            InfoRow(
                label = "Próxima troca",
                value = plan.nextChange + if (overdue) " (atrasada)" else "",
                valueColor = if (overdue) MaterialTheme.colorScheme.error else Color.Unspecified
            )
            InfoRow("Limpeza", plan.schedule.frequencyLabel)
            InfoRow("Horários", timesText(plan.schedule))
            InfoRow(
                label = plan.schedule.period.currentLabel,
                value = "$done de $total ${if (total == 1) "limpeza feita" else "limpezas feitas"}",
                valueColor = if (done >= total) StatusDone else StatusPending,
                bold = true
            )
        }
    }
}

@Composable
fun HealthOverview(
    consultations: List<Consultation>,
    vaccines: List<VaccineDose>,
    onOpen: () -> Unit
) {
    OverviewCard(
        title = "Saúde",
        onOpen = onOpen,
        icon = { CatHealthCareArt(modifier = Modifier.size(38.dp)) }
    ) {
        SubHeading("Consultas")
        if (consultations.isEmpty()) {
            EmptyLine("Nenhuma consulta cadastrada.")
        }
        ItemList(consultations.inDisplayOrder()) { consultation ->
            val upcoming = isUpcoming(consultation.date)
            ItemTitle(
                text = consultation.place,
                tag = if (upcoming) "Agendada" else "Realizada",
                tagColor = if (upcoming) StatusPending else StatusDone
            )
            InfoRow("Data", consultation.date)
            if (consultation.specialty.isNotBlank()) {
                InfoRow("Especialidade", consultation.specialty)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        SubHeading("Vacinas")
        if (vaccines.isEmpty()) {
            EmptyLine("Nenhuma vacina cadastrada.")
        }
        ItemList(vaccines.inDisplayOrder()) { dose ->
            val scheduled = dose.status == DoseStatus.SCHEDULED
            ItemTitle(
                text = "${dose.vaccine.label} • ${dose.doseType.label}",
                tag = dose.status.label,
                tagColor = if (scheduled) StatusPending else StatusDone
            )
            InfoRow(if (scheduled) "Prevista para" else "Aplicada em", dose.date)
            InfoRow("Local", dose.place)
        }
    }
}
