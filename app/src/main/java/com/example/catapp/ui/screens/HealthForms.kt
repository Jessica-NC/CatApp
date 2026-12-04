package com.example.catapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.catapp.data.Consultation
import com.example.catapp.data.VaccineDose
import com.example.catapp.data.VaccineDoseType
import com.example.catapp.data.VaccineInput
import com.example.catapp.data.VaccineType
import com.example.catapp.ui.components.ChoiceChips
import com.example.catapp.ui.components.DateField
import com.example.catapp.ui.components.FieldError
import com.example.catapp.ui.components.FieldLabel
import com.example.catapp.ui.components.RadioOptions
import com.example.catapp.ui.components.digitsToDate
import com.example.catapp.ui.components.onlyDigits
import com.example.catapp.validation.DateRule
import com.example.catapp.validation.LifeValidation
import com.example.catapp.validation.VaccineErrors
import java.util.UUID

@Composable
private fun FormButtons(onCancel: () -> Unit, onSave: () -> Unit) {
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
            onClick = onSave,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text("Salvar")
        }
    }
}

@Composable
private fun PlaceField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = { Text(error ?: "${value.trim().length}/${LifeValidation.PLACE_MAX}") },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Cadastro de consulta, já realizada ou futura: hospital ou clínica, data e, se houver,
 * a especialidade do veterinário.
 */
@Composable
fun ConsultationForm(
    petId: String,
    initial: Consultation?,
    onSave: (Consultation) -> Unit,
    onCancel: () -> Unit
) {
    val key = initial?.id
    var place by rememberSaveable(key) { mutableStateOf(initial?.place ?: "") }
    var dateDigits by rememberSaveable(key) { mutableStateOf(onlyDigits(initial?.date ?: "")) }
    var specialty by rememberSaveable(key) { mutableStateOf(initial?.specialty ?: "") }

    var placeError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var specialtyError by remember { mutableStateOf<String?>(null) }

    fun submit() {
        val date = digitsToDate(dateDigits)
        placeError = LifeValidation.validatePlace(place)
        dateError = LifeValidation.validateDate(date, DateRule.ANY)
        specialtyError = LifeValidation.validateSpecialty(specialty)
        if (placeError != null || dateError != null || specialtyError != null) return

        onSave(
            Consultation(
                id = initial?.id ?: UUID.randomUUID().toString(),
                petId = petId,
                place = place.trim(),
                date = date,
                specialty = specialty.trim()
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (initial == null) "Cadastrar Consulta" else "Alterar Consulta",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Pode ser uma consulta que já foi realizada ou uma consulta futura.",
            style = MaterialTheme.typography.bodyMedium
        )

        PlaceField(
            value = place,
            onValueChange = {
                place = it
                placeError = null
            },
            label = "Hospital ou clínica",
            error = placeError
        )

        DateField(
            digits = dateDigits,
            onDigitsChange = {
                dateDigits = it
                dateError = null
            },
            label = "Data da consulta",
            error = dateError
        )

        OutlinedTextField(
            value = specialty,
            onValueChange = {
                specialty = it
                specialtyError = null
            },
            label = { Text("Especialidade do veterinário (opcional)") },
            singleLine = true,
            isError = specialtyError != null,
            supportingText = { Text(specialtyError ?: "Por exemplo: dermatologia, clínico geral.") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )

        FormButtons(onCancel = onCancel, onSave = { submit() })
    }
}

/**
 * Cadastro de vacina em etapas na mesma tela: primeiro se a dose já foi tomada ou será agendada,
 * depois o tipo de vacina e a dose; os campos seguintes mudam conforme as respostas.
 */
@Composable
fun VaccineForm(
    petId: String,
    onSave: (List<VaccineDose>) -> Unit,
    onCancel: () -> Unit
) {
    var scheduled by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var vaccine by rememberSaveable { mutableStateOf<String?>(null) }
    var dose by rememberSaveable { mutableStateOf<String?>(null) }
    var place by rememberSaveable { mutableStateOf("") }
    var dateDigits by rememberSaveable { mutableStateOf("") }
    var nextDigits by rememberSaveable { mutableStateOf("") }
    var secondGiven by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var secondPlace by rememberSaveable { mutableStateOf("") }
    var secondDigits by rememberSaveable { mutableStateOf("") }

    var errors by remember { mutableStateOf(VaccineErrors()) }

    val doseType = dose?.let { VaccineDoseType.valueOf(it) }

    fun submit() {
        val input = VaccineInput(
            scheduled = scheduled,
            vaccine = vaccine?.let { VaccineType.valueOf(it) },
            dose = doseType,
            place = place,
            date = digitsToDate(dateDigits),
            nextDate = digitsToDate(nextDigits),
            secondGiven = secondGiven,
            secondPlace = secondPlace,
            secondDate = digitsToDate(secondDigits)
        )
        errors = LifeValidation.validateVaccine(input)
        if (errors.isValid) onSave(input.toDoses(petId))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Cadastrar Vacina",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        FieldLabel("Esta dose...")
        RadioOptions(
            options = listOf(false, true),
            selected = scheduled,
            label = { if (it) "Quero agendar uma dose" else "Já foi tomada" },
            onSelect = {
                scheduled = it
                errors = errors.copy(mode = null, date = null)
            }
        )
        FieldError(errors.mode)

        FieldLabel("Tipo de vacina")
        RadioOptions(
            options = VaccineType.entries,
            selected = vaccine?.let { VaccineType.valueOf(it) },
            label = { it.label },
            onSelect = {
                vaccine = it.name
                errors = errors.copy(vaccine = null)
            }
        )
        FieldError(errors.vaccine)

        FieldLabel("Qual é a dose?")
        RadioOptions(
            options = listOf(VaccineDoseType.FIRST, VaccineDoseType.SINGLE, VaccineDoseType.SECOND),
            selected = doseType,
            label = { it.label },
            onSelect = {
                dose = it.name
                errors = errors.copy(dose = null)
            }
        )
        FieldError(errors.dose)

        PlaceField(
            value = place,
            onValueChange = {
                place = it
                errors = errors.copy(place = null)
            },
            label = if (scheduled == true) {
                "Local, clínica ou veterinário da dose"
            } else {
                "Local, clínica ou veterinário que aplicou a dose"
            },
            error = errors.place
        )

        DateField(
            digits = dateDigits,
            onDigitsChange = {
                dateDigits = it
                errors = errors.copy(date = null)
            },
            label = if (scheduled == true) "Data agendada da dose" else "Data em que a dose foi aplicada",
            error = errors.date
        )

        if (scheduled == false) {
            when (doseType) {
                VaccineDoseType.SINGLE -> {
                    DateField(
                        digits = nextDigits,
                        onDigitsChange = {
                            nextDigits = it
                            errors = errors.copy(nextDate = null)
                        },
                        label = "Data da próxima dose única (reforço)",
                        error = errors.nextDate
                    )
                }

                VaccineDoseType.FIRST -> {
                    FieldLabel("A segunda dose já foi administrada?")
                    ChoiceChips(
                        options = listOf(true, false),
                        selected = secondGiven,
                        label = { if (it) "Sim" else "Não" },
                        onSelect = {
                            secondGiven = it
                            errors = errors.copy(secondGiven = null, secondDate = null)
                        }
                    )
                    FieldError(errors.secondGiven)

                    if (secondGiven != null) {
                        Text(
                            text = if (secondGiven == true) {
                                "Dados da segunda dose (já administrada)"
                            } else {
                                "Agendar a segunda dose"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        PlaceField(
                            value = secondPlace,
                            onValueChange = {
                                secondPlace = it
                                errors = errors.copy(secondPlace = null)
                            },
                            label = "Local, clínica ou veterinário da segunda dose",
                            error = errors.secondPlace
                        )
                        DateField(
                            digits = secondDigits,
                            onDigitsChange = {
                                secondDigits = it
                                errors = errors.copy(secondDate = null)
                            },
                            label = if (secondGiven == true) {
                                "Data em que a segunda dose foi aplicada"
                            } else {
                                "Data agendada da segunda dose"
                            },
                            error = errors.secondDate
                        )
                    }
                }

                else -> Unit
            }
        }

        FormButtons(onCancel = onCancel, onSave = { submit() })
    }
}
