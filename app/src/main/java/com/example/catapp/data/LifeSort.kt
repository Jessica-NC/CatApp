package com.example.catapp.data

/** Data "dd/MM/aaaa" em milissegundos (0 se o texto não for uma data válida), para ordenar listas. */
fun dateMillis(date: String): Long = BrDate.parse(date)?.time ?: 0L

/** Verdadeiro quando a data ainda não chegou (depois de hoje). */
fun isUpcoming(date: String): Boolean =
    BrDate.parse(date)?.after(BrDate.startOfToday()) == true

/** Consultas na ordem em que aparecem: primeiro as próximas (da mais perto à mais longe), depois as realizadas. */
@JvmName("consultationsInDisplayOrder")
fun List<Consultation>.inDisplayOrder(): List<Consultation> =
    filter { isUpcoming(it.date) }.sortedBy { dateMillis(it.date) } +
        filterNot { isUpcoming(it.date) }.sortedByDescending { dateMillis(it.date) }

/** Vacinas na ordem em que aparecem: primeiro as agendadas (da mais perto à mais longe), depois as aplicadas. */
@JvmName("vaccinesInDisplayOrder")
fun List<VaccineDose>.inDisplayOrder(): List<VaccineDose> =
    filter { it.status == DoseStatus.SCHEDULED }.sortedBy { dateMillis(it.date) } +
        filter { it.status == DoseStatus.APPLIED }.sortedByDescending { dateMillis(it.date) }
