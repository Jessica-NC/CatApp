package com.example.catapp.validation

import com.example.catapp.data.BrDate
import com.example.catapp.data.VaccineDoseType
import com.example.catapp.data.VaccineInput
import java.util.Date

/** Regra de data aceita em um campo: qualquer data, só passado/hoje ou só hoje/futuro. */
enum class DateRule { ANY, PAST_OR_TODAY, TODAY_OR_FUTURE }

/** Erros do formulário de vacina; um erro nulo significa que o campo está válido. */
data class VaccineErrors(
    val mode: String? = null,
    val vaccine: String? = null,
    val dose: String? = null,
    val place: String? = null,
    val date: String? = null,
    val nextDate: String? = null,
    val secondGiven: String? = null,
    val secondPlace: String? = null,
    val secondDate: String? = null
) {
    val isValid: Boolean
        get() = listOf(mode, vaccine, dose, place, date, nextDate, secondGiven, secondPlace, secondDate)
            .all { it == null }
}

/** Regras de validação de "Gerenciar vida do pet" (sem dependência do Android, fácil de testar). */
object LifeValidation {
    const val PLACE_MIN = 2
    const val PLACE_MAX = 60
    const val SPECIALTY_MAX = 40

    private val timeShape = Regex("""([01]\d|2[0-3]):[0-5]\d""")

    /** O horário é opcional: vazio é válido; se preenchido, precisa estar no formato HH:mm. */
    fun validateTime(time: String): String? {
        val text = time.trim()
        if (text.isEmpty()) return null
        return if (timeShape.matches(text)) null else "Use o formato HH:mm (por exemplo, 08:30)."
    }

    fun validateDate(
        text: String,
        rule: DateRule = DateRule.ANY,
        today: Date = BrDate.startOfToday()
    ): String? {
        val value = text.trim()
        if (value.isEmpty()) return "Informe a data."
        val date = BrDate.parse(value) ?: return "Digite uma data válida no formato dd/mm/aaaa."
        return when (rule) {
            DateRule.ANY -> null
            DateRule.PAST_OR_TODAY ->
                if (date.after(today)) "A data não pode ser no futuro." else null
            DateRule.TODAY_OR_FUTURE ->
                if (date.before(today)) "A data precisa ser hoje ou uma data futura." else null
        }
    }

    /** Hospital, clínica ou veterinário: obrigatório, de 2 a 60 caracteres, com ao menos uma letra. */
    fun validatePlace(place: String): String? {
        val text = place.trim()
        return when {
            text.isEmpty() -> "Informe o hospital, a clínica ou o veterinário."
            text.length < PLACE_MIN -> "Use pelo menos $PLACE_MIN caracteres."
            text.length > PLACE_MAX -> "Use no máximo $PLACE_MAX caracteres."
            text.none { it.isLetter() } -> "O nome precisa conter letras."
            else -> null
        }
    }

    /** Especialidade é opcional: se preenchida, no máximo 40 caracteres e com letras. */
    fun validateSpecialty(specialty: String): String? {
        val text = specialty.trim()
        return when {
            text.isEmpty() -> null
            text.length > SPECIALTY_MAX -> "Use no máximo $SPECIALTY_MAX caracteres."
            text.none { it.isLetter() } -> "A especialidade precisa conter letras."
            else -> null
        }
    }

    /** Confere se [later] é igual ou posterior a [earlier] (as duas já precisam ser datas válidas). */
    private fun orderError(earlier: String, later: String, message: String): String? {
        val first = BrDate.parse(earlier) ?: return null
        val second = BrDate.parse(later) ?: return null
        return if (second.before(first)) message else null
    }

    fun validateVaccine(input: VaccineInput, today: Date = BrDate.startOfToday()): VaccineErrors {
        val scheduled = input.scheduled
        val dateRule = if (scheduled == true) DateRule.TODAY_OR_FUTURE else DateRule.PAST_OR_TODAY

        var nextDate: String? = null
        var secondGiven: String? = null
        var secondPlace: String? = null
        var secondDate: String? = null

        if (scheduled == false) {
            when (input.dose) {
                VaccineDoseType.SINGLE -> {
                    nextDate = validateDate(input.nextDate, DateRule.TODAY_OR_FUTURE, today)
                        ?: orderError(input.date, input.nextDate, "A próxima dose precisa ser depois da dose aplicada.")
                }

                VaccineDoseType.FIRST -> {
                    if (input.secondGiven == null) {
                        secondGiven = "Informe se a segunda dose já foi administrada."
                    } else {
                        secondPlace = validatePlace(input.secondPlace)
                        val rule = if (input.secondGiven) DateRule.PAST_OR_TODAY else DateRule.TODAY_OR_FUTURE
                        secondDate = validateDate(input.secondDate, rule, today)
                            ?: orderError(input.date, input.secondDate, "A segunda dose precisa ser depois da primeira.")
                    }
                }

                else -> Unit
            }
        }

        return VaccineErrors(
            mode = if (scheduled == null) "Escolha se a dose já foi tomada ou se você quer agendar." else null,
            vaccine = if (input.vaccine == null) "Escolha o tipo de vacina." else null,
            dose = if (input.dose == null) "Escolha qual é a dose." else null,
            place = validatePlace(input.place),
            date = validateDate(input.date, dateRule, today),
            nextDate = nextDate,
            secondGiven = secondGiven,
            secondPlace = secondPlace,
            secondDate = secondDate
        )
    }
}
