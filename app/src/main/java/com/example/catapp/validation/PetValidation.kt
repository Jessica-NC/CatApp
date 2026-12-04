package com.example.catapp.validation

import com.example.catapp.data.AgeUnit
import com.example.catapp.data.PetSex

/** Resultado da validação do formulário; um erro nulo significa que o campo está válido. */
data class ValidationResult(
    val nameError: String? = null,
    val sexError: String? = null,
    val ageError: String? = null,
    val breedError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null && sexError == null && ageError == null && breedError == null
}

/** Regras de validação do registro do pet (sem dependência do Android, fácil de testar). */
object PetValidation {
    const val NAME_MIN = 2
    const val NAME_MAX = 30
    const val BREED_MIN = 2
    const val BREED_MAX = 30
    const val MAX_YEARS = 30
    const val MAX_MONTHS = 11

    fun validateName(name: String): String? {
        val text = name.trim()
        return when {
            text.isEmpty() -> "Digite o nome do pet antes de salvar."
            text.length < NAME_MIN -> "O nome precisa ter pelo menos $NAME_MIN caracteres."
            text.length > NAME_MAX -> "O nome pode ter no máximo $NAME_MAX caracteres."
            text.none { it.isLetter() } -> "O nome precisa conter letras."
            else -> null
        }
    }

    fun validateSex(sex: PetSex?): String? =
        if (sex == null) "Escolha o sexo do pet." else null

    fun validateAge(ageText: String, unit: AgeUnit): String? {
        val text = ageText.trim()
        if (text.isEmpty()) return "Informe a idade do pet."
        val value = text.toIntOrNull() ?: return "A idade precisa ser um número."
        return when {
            value < 1 -> "A idade precisa ser de pelo menos 1."
            unit == AgeUnit.YEARS && value > MAX_YEARS -> "Em anos, use de 1 a $MAX_YEARS."
            unit == AgeUnit.MONTHS && value > MAX_MONTHS ->
                "Em meses, use de 1 a $MAX_MONTHS. Para 1 ano ou mais, escolha Anos."
            else -> null
        }
    }

    fun validateBreed(breed: String): String? {
        val text = breed.trim()
        return when {
            text.isEmpty() -> "Informe a raça (ou SRD, se não tiver raça definida)."
            text.length < BREED_MIN -> "A raça precisa ter pelo menos $BREED_MIN caracteres."
            text.length > BREED_MAX -> "A raça pode ter no máximo $BREED_MAX caracteres."
            text.none { it.isLetter() } -> "A raça precisa conter letras."
            else -> null
        }
    }

    fun validate(
        name: String,
        sex: PetSex?,
        ageText: String,
        ageUnit: AgeUnit,
        breed: String
    ) = ValidationResult(
        nameError = validateName(name),
        sexError = validateSex(sex),
        ageError = validateAge(ageText, ageUnit),
        breedError = validateBreed(breed)
    )
}
