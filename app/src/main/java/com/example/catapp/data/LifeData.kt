package com.example.catapp.data

import java.util.UUID

/** Vacinas que podem ser cadastradas na aba Saúde. */
enum class VaccineType(val label: String) {
    RABIES("Antirrábica"),
    V4("Múltipla V4"),
    V5("Múltipla V5")
}

/** Qual dose da vacina o registro representa. BOOSTER é a próxima dose única (reforço) agendada. */
enum class VaccineDoseType(val label: String) {
    FIRST("Primeira dose"),
    SECOND("Segunda dose"),
    SINGLE("Dose única"),
    BOOSTER("Reforço (dose única)")
}

enum class DoseStatus(val label: String) {
    APPLIED("Aplicada"),
    SCHEDULED("Agendada")
}

/** Meta de alimentação de um pet (ex.: ração úmida 2 vezes por dia) e o que já foi dado no período. */
data class FeedingPlan(
    val id: String = UUID.randomUUID().toString(),
    val petId: String = "",
    val foodType: FoodType = FoodType.WET,
    val schedule: Schedule = Schedule(),
    val progress: DoseProgress = DoseProgress()
)

/** Controle da caixa de areia: nível, próxima troca da areia e limpezas já feitas no período. */
data class LitterPlan(
    val id: String = UUID.randomUUID().toString(),
    val petId: String = "",
    val levelPercent: Int = 75,
    val nextChange: String = "",
    val schedule: Schedule = Schedule(),
    val progress: DoseProgress = DoseProgress()
)

/** Consulta veterinária (já realizada ou futura, conforme a data). */
data class Consultation(
    val id: String = UUID.randomUUID().toString(),
    val petId: String = "",
    val place: String = "",
    val date: String = "",
    val specialty: String = ""
)

/** Uma dose de vacina, já aplicada ou agendada. */
data class VaccineDose(
    val id: String = UUID.randomUUID().toString(),
    val petId: String = "",
    val vaccine: VaccineType = VaccineType.RABIES,
    val doseType: VaccineDoseType = VaccineDoseType.SINGLE,
    val status: DoseStatus = DoseStatus.APPLIED,
    val place: String = "",
    val date: String = ""
)

/** Tudo o que foi cadastrado em "Gerenciar vida do pet", de todos os pets. */
data class LifeData(
    val feeding: List<FeedingPlan> = emptyList(),
    val litter: List<LitterPlan> = emptyList(),
    val consultations: List<Consultation> = emptyList(),
    val vaccines: List<VaccineDose> = emptyList()
) {
    fun withoutPet(petId: String) = LifeData(
        feeding = feeding.filterNot { it.petId == petId },
        litter = litter.filterNot { it.petId == petId },
        consultations = consultations.filterNot { it.petId == petId },
        vaccines = vaccines.filterNot { it.petId == petId }
    )

    fun feedingOf(petId: String) = feeding.filter { it.petId == petId }
    fun litterOf(petId: String) = litter.filter { it.petId == petId }
    fun consultationsOf(petId: String) = consultations.filter { it.petId == petId }
    fun vaccinesOf(petId: String) = vaccines.filter { it.petId == petId }

    fun withFeeding(petId: String, list: List<FeedingPlan>) =
        copy(feeding = feeding.filterNot { it.petId == petId } + list)

    fun withLitter(petId: String, list: List<LitterPlan>) =
        copy(litter = litter.filterNot { it.petId == petId } + list)

    fun withConsultations(petId: String, list: List<Consultation>) =
        copy(consultations = consultations.filterNot { it.petId == petId } + list)

    fun withVaccines(petId: String, list: List<VaccineDose>) =
        copy(vaccines = vaccines.filterNot { it.petId == petId } + list)
}

/**
 * Respostas do formulário de vacina. [scheduled] é "quero agendar" (verdadeiro) ou "dose já tomada"
 * (falso); nulo significa que o usuário ainda não escolheu.
 */
data class VaccineInput(
    val scheduled: Boolean? = null,
    val vaccine: VaccineType? = null,
    val dose: VaccineDoseType? = null,
    val place: String = "",
    val date: String = "",
    val nextDate: String = "",
    val secondGiven: Boolean? = null,
    val secondPlace: String = "",
    val secondDate: String = ""
) {
    /**
     * Transforma as respostas (já validadas) nas doses a salvar:
     * - agendar: uma dose agendada;
     * - dose única tomada: a dose aplicada + o reforço agendado na data da próxima dose;
     * - primeira dose tomada: a primeira + a segunda (aplicada, se já foi dada, ou agendada);
     * - segunda dose tomada: só a segunda.
     */
    fun toDoses(petId: String): List<VaccineDose> {
        val type = requireNotNull(vaccine)
        val doseType = requireNotNull(dose)
        val where = place.trim()

        if (scheduled == true) {
            return listOf(VaccineDose(petId = petId, vaccine = type, doseType = doseType,
                status = DoseStatus.SCHEDULED, place = where, date = date))
        }

        val main = VaccineDose(petId = petId, vaccine = type, doseType = doseType,
            status = DoseStatus.APPLIED, place = where, date = date)

        return when (doseType) {
            VaccineDoseType.SINGLE -> listOf(
                main,
                VaccineDose(petId = petId, vaccine = type, doseType = VaccineDoseType.BOOSTER,
                    status = DoseStatus.SCHEDULED, place = where, date = nextDate)
            )

            VaccineDoseType.FIRST -> listOf(
                main,
                VaccineDose(
                    petId = petId, vaccine = type, doseType = VaccineDoseType.SECOND,
                    status = if (secondGiven == true) DoseStatus.APPLIED else DoseStatus.SCHEDULED,
                    place = secondPlace.trim(), date = secondDate
                )
            )

            else -> listOf(main)
        }
    }
}
