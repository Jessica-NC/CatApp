package com.example.catapp.data

import java.util.Calendar
import java.util.Locale

/** Unidade de tempo da periodicidade: a meta vale por dia, por semana ou por mês. */
enum class Period(val label: String, val perLabel: String, val currentLabel: String) {
    DAY("Dia", "dia", "Hoje"),
    WEEK("Semana", "semana", "Esta semana"),
    MONTH("Mês", "mês", "Este mês")
}

/** Tipos de alimentação que o usuário pode cadastrar. */
enum class FoodType(val label: String) {
    WET("Ração úmida"),
    DRY("Ração sólida"),
    NATURAL("Alimentação natural")
}

/** Limites da periodicidade (1, 2 ou 3 vezes por dia, semana ou mês). */
object ScheduleRules {
    const val MAX_TIMES = 3
}

/**
 * Periodicidade de uma rotina (alimentação ou limpeza da caixa de areia):
 * quantas vezes por período e, opcionalmente, o horário de cada vez (texto "HH:mm" ou vazio).
 */
data class Schedule(
    val timesPerPeriod: Int = 1,
    val period: Period = Period.DAY,
    val times: List<String> = listOf("")
) {
    val frequencyLabel: String
        get() = frequencyLabel(timesPerPeriod, period)

    fun timeOf(index: Int): String = times.getOrElse(index) { "" }
}

fun frequencyLabel(times: Int, period: Period): String =
    (if (times == 1) "1 vez" else "$times vezes") + " por ${period.perLabel}"

/** Identifica o período atual (o dia, a semana ou o mês de [calendar]); muda quando o período vira. */
fun periodKey(period: Period, calendar: Calendar = Calendar.getInstance()): String {
    val year = calendar.get(Calendar.YEAR)
    return when (period) {
        Period.DAY -> String.format(
            Locale.US, "%04d-%02d-%02d",
            year, calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH)
        )

        Period.WEEK -> {
            val weekYear = runCatching { calendar.weekYear }.getOrDefault(year)
            String.format(Locale.US, "%04d-W%02d", weekYear, calendar.get(Calendar.WEEK_OF_YEAR))
        }

        Period.MONTH -> String.format(Locale.US, "%04d-%02d", year, calendar.get(Calendar.MONTH) + 1)
    }
}

/** Horário atual no formato "HH:mm". */
fun timeNow(calendar: Calendar = Calendar.getInstance()): String =
    String.format(
        Locale.US, "%02d:%02d",
        calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE)
    )

/**
 * Quais doses (0, 1, 2...) já foram dadas no período [key], com o horário em que foram marcadas.
 * Quando o período vira (outro dia, semana ou mês), as marcações antigas deixam de valer.
 */
data class DoseProgress(
    val key: String = "",
    val done: Map<Int, String> = emptyMap()
) {
    fun current(period: Period, calendar: Calendar = Calendar.getInstance()): Map<Int, String> =
        if (key == periodKey(period, calendar)) done else emptyMap()

    /** Quantas doses da meta de [schedule] já foram marcadas no período atual. */
    fun countDone(schedule: Schedule, calendar: Calendar = Calendar.getInstance()): Int =
        current(schedule.period, calendar).keys.count { it < schedule.timesPerPeriod }

    /** Marca a dose [index] como dada (guardando o horário) ou, se já estava marcada, desmarca. */
    fun toggled(
        index: Int,
        period: Period,
        nowTime: String,
        calendar: Calendar = Calendar.getInstance()
    ): DoseProgress {
        val now = current(period, calendar)
        val next = if (index in now) now - index else now + (index to nowTime)
        return DoseProgress(periodKey(period, calendar), next)
    }
}
