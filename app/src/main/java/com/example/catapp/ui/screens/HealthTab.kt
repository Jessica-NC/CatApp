package com.example.catapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.catapp.data.BrDate
import com.example.catapp.data.Consultation
import com.example.catapp.data.DoseStatus
import com.example.catapp.data.VaccineDose
import com.example.catapp.data.inDisplayOrder
import com.example.catapp.data.isUpcoming
import com.example.catapp.ui.components.ConfirmDeleteDialog
import com.example.catapp.ui.components.ConsultationCard
import com.example.catapp.ui.components.VaccineCard

private const val NEW_ITEM = "new"
private const val MODE_CONSULTATION = "consultation"
private const val MODE_VACCINE = "vaccine"

/**
 * Aba Saúde: consultas (realizadas e futuras) e vacinas (aplicadas e agendadas), com uma visão
 * geral do que já aconteceu e do que ainda vem pela frente.
 */
@Composable
fun HealthTab(
    petId: String,
    petName: String,
    consultations: List<Consultation>,
    vaccines: List<VaccineDose>,
    onChange: (List<Consultation>, List<VaccineDose>) -> Unit,
    onMessage: (String) -> Unit
) {
    // Qual formulário está aberto (nenhum, consulta ou vacina) e qual consulta está sendo alterada.
    var mode by rememberSaveable { mutableStateOf<String?>(null) }
    var editingConsultationId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingConsultationId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingVaccineId by rememberSaveable { mutableStateOf<String?>(null) }

    pendingConsultationId?.let { id ->
        consultations.firstOrNull { it.id == id }?.let { consultation ->
            ConfirmDeleteDialog(
                message = "A consulta em ${consultation.place} (${consultation.date}) será removida. " +
                    "Essa ação não pode ser desfeita.",
                onConfirm = {
                    onChange(consultations.filterNot { it.id == id }, vaccines)
                    onMessage("Consulta excluída.")
                    pendingConsultationId = null
                },
                onDismiss = { pendingConsultationId = null }
            )
        }
    }

    pendingVaccineId?.let { id ->
        vaccines.firstOrNull { it.id == id }?.let { dose ->
            ConfirmDeleteDialog(
                message = "O registro da vacina ${dose.vaccine.label} (${dose.doseType.label}) " +
                    "será removido. Essa ação não pode ser desfeita.",
                onConfirm = {
                    onChange(consultations, vaccines.filterNot { it.id == id })
                    onMessage("Vacina excluída.")
                    pendingVaccineId = null
                },
                onDismiss = { pendingVaccineId = null }
            )
        }
    }

    when (mode) {
        MODE_CONSULTATION -> {
            ConsultationForm(
                petId = petId,
                initial = consultations.firstOrNull { it.id == editingConsultationId },
                onSave = { saved ->
                    val isEdit = consultations.any { it.id == saved.id }
                    onChange(
                        if (isEdit) consultations.map { if (it.id == saved.id) saved else it }
                        else listOf(saved) + consultations,
                        vaccines
                    )
                    onMessage(if (isEdit) "Consulta atualizada!" else "Consulta cadastrada para $petName!")
                    mode = null
                    editingConsultationId = null
                },
                onCancel = {
                    mode = null
                    editingConsultationId = null
                }
            )
            return
        }

        MODE_VACCINE -> {
            VaccineForm(
                petId = petId,
                onSave = { doses ->
                    onChange(consultations, doses + vaccines)
                    onMessage(
                        if (doses.size == 1) "Vacina cadastrada para $petName!"
                        else "${doses.size} doses de vacina cadastradas para $petName!"
                    )
                    mode = null
                },
                onCancel = { mode = null }
            )
            return
        }
    }

    val upcomingConsultations = consultations.filter { isUpcoming(it.date) }.inDisplayOrder()
    val pastConsultations = consultations.filterNot { isUpcoming(it.date) }.inDisplayOrder()
    val scheduledVaccines = vaccines.filter { it.status == DoseStatus.SCHEDULED }.inDisplayOrder()
    val appliedVaccines = vaccines.filter { it.status == DoseStatus.APPLIED }.inDisplayOrder()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    editingConsultationId = null
                    mode = MODE_CONSULTATION
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Cadastrar Consulta")
            }
            Button(
                onClick = { mode = MODE_VACCINE },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Cadastrar Vacina")
            }
        }

        SectionTitle("Consultas")
        if (consultations.isEmpty()) {
            EmptyNote("Nenhuma consulta cadastrada ainda.")
        }
        if (upcomingConsultations.isNotEmpty()) {
            SubTitle("Próximas consultas")
            upcomingConsultations.forEach { consultation ->
                ConsultationCard(
                    consultation = consultation,
                    onEdit = {
                        editingConsultationId = consultation.id
                        mode = MODE_CONSULTATION
                    },
                    onDelete = { pendingConsultationId = consultation.id }
                )
            }
        }
        if (pastConsultations.isNotEmpty()) {
            SubTitle("Consultas realizadas")
            pastConsultations.forEach { consultation ->
                ConsultationCard(
                    consultation = consultation,
                    onEdit = {
                        editingConsultationId = consultation.id
                        mode = MODE_CONSULTATION
                    },
                    onDelete = { pendingConsultationId = consultation.id }
                )
            }
        }

        SectionTitle("Vacinas")
        if (vaccines.isEmpty()) {
            EmptyNote("Nenhuma vacina cadastrada ainda.")
        }
        if (scheduledVaccines.isNotEmpty()) {
            SubTitle("Doses agendadas")
            scheduledVaccines.forEach { dose ->
                VaccineCard(
                    dose = dose,
                    onMarkApplied = {
                        // Uma dose marcada como aplicada não pode ficar com data futura.
                        val appliedDate = if (isUpcoming(dose.date)) BrDate.today() else dose.date
                        onChange(
                            consultations,
                            vaccines.map {
                                if (it.id == dose.id) it.copy(status = DoseStatus.APPLIED, date = appliedDate) else it
                            }
                        )
                        onMessage("Dose marcada como aplicada!")
                    },
                    onDelete = { pendingVaccineId = dose.id }
                )
            }
        }
        if (appliedVaccines.isNotEmpty()) {
            SubTitle("Vacinas aplicadas")
            appliedVaccines.forEach { dose ->
                VaccineCard(
                    dose = dose,
                    onMarkApplied = {},
                    onDelete = { pendingVaccineId = dose.id }
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SubTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun EmptyNote(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium)
}
