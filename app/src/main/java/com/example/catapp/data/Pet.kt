package com.example.catapp.data

import java.util.UUID

/** Sexo do pet, escolhido no formulário de registro. */
enum class PetSex(val label: String) {
    MALE("Macho"),
    FEMALE("Fêmea")
}

/** Unidade da idade: filhotes costumam ser medidos em meses, adultos em anos. */
enum class AgeUnit(val label: String) {
    MONTHS("Meses"),
    YEARS("Anos");

    /** Texto da idade já no singular ou plural ("1 ano", "5 meses"). */
    fun format(value: Int): String = when (this) {
        YEARS -> if (value == 1) "1 ano" else "$value anos"
        MONTHS -> if (value == 1) "1 mês" else "$value meses"
    }
}

/** Raças sugeridas no formulário (o usuário também pode digitar outra). */
object CatBreeds {
    val suggestions = listOf(
        "SRD", "Siamês", "Persa", "Maine Coon", "Angorá", "Ragdoll", "Bengal", "Sphynx"
    )
}

/**
 * Um pet registrado (é o dado que o app salva e recupera).
 * O pet mostra a foto escolhida pelo usuário ou, se não houver foto, o avatar de gato [avatarId].
 */
data class Pet(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val sex: PetSex = PetSex.MALE,
    val ageValue: Int = 1,
    val ageUnit: AgeUnit = AgeUnit.YEARS,
    val breed: String = "",
    val photoUri: String = "",
    val avatarId: Int = 0,
    val updatedAt: String = ""
) {
    val hasPhoto: Boolean
        get() = photoUri.isNotBlank()

    val ageLabel: String
        get() = ageUnit.format(ageValue)
}
