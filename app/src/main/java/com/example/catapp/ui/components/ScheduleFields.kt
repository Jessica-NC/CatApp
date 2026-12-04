package com.example.catapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.catapp.data.Period
import com.example.catapp.data.Schedule
import com.example.catapp.data.ScheduleRules
import com.example.catapp.data.frequencyLabel
import com.example.catapp.validation.LifeValidation

/**
 * Campos da periodicidade, iguais na alimentação e na caixa de areia: quantas vezes (1, 2 ou 3),
 * por dia, semana ou mês, e o horário opcional de cada vez.
 */
@Composable
fun ScheduleFields(
    timesLabel: String,
    timeItemLabel: String,
    times: Int,
    onTimesChange: (Int) -> Unit,
    period: Period,
    onPeriodChange: (Period) -> Unit,
    timeDigits: List<String>,
    onTimeDigitsChange: (Int, String) -> Unit,
    timeErrors: List<String?>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel("Periodicidade")

        Text(timesLabel, style = MaterialTheme.typography.bodyMedium)
        ChoiceChips(
            options = (1..ScheduleRules.MAX_TIMES).toList(),
            selected = times,
            label = { it.toString() },
            onSelect = onTimesChange
        )

        Text("Por", style = MaterialTheme.typography.bodyMedium)
        ChoiceChips(
            options = Period.entries,
            selected = period,
            label = { it.label },
            onSelect = onPeriodChange
        )

        Text(
            text = "Meta: ${frequencyLabel(times, period)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        FieldLabel("Horários (opcional)")
        repeat(times) { index ->
            TimeField(
                digits = timeDigits[index],
                onDigitsChange = { onTimeDigitsChange(index, it) },
                label = "$timeItemLabel ${index + 1}",
                error = timeErrors[index]
            )
        }
    }
}

/** Erros dos horários que aparecem na tela (um por vez; os que estão vazios são válidos). */
fun scheduleTimeErrors(times: Int, timeDigits: List<String>): List<String?> =
    List(ScheduleRules.MAX_TIMES) { index ->
        if (index < times) LifeValidation.validateTime(digitsToTime(timeDigits[index])) else null
    }

fun buildSchedule(times: Int, period: Period, timeDigits: List<String>): Schedule =
    Schedule(
        timesPerPeriod = times,
        period = period,
        times = List(times) { digitsToTime(timeDigits[it]) }
    )
