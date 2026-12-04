package com.example.catapp

import com.example.catapp.data.BrDate
import com.example.catapp.data.Consultation
import com.example.catapp.data.DoseStatus
import com.example.catapp.data.VaccineDose
import com.example.catapp.data.inDisplayOrder
import com.example.catapp.data.isUpcoming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class LifeSortTest {

    /** Data de hoje mais [days] dias, no formato dd/MM/aaaa (negativo = passado). */
    private fun daysFromToday(days: Int): String {
        val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, days) }
        return BrDate.format(BrDate.startOfToday(calendar))
    }

    @Test
    fun isUpcoming_onlyForDatesAfterToday() {
        assertTrue(isUpcoming(daysFromToday(1)))
        assertTrue(isUpcoming(daysFromToday(30)))
        assertFalse(isUpcoming(daysFromToday(0)))
        assertFalse(isUpcoming(daysFromToday(-3)))
        assertFalse(isUpcoming("data inválida"))
    }

    @Test
    fun consultations_upcomingFirstNearestToFarthest_thenPastNewestFirst() {
        val list = listOf(
            Consultation(place = "passada antiga", date = daysFromToday(-40)),
            Consultation(place = "futura longe", date = daysFromToday(20)),
            Consultation(place = "passada recente", date = daysFromToday(-2)),
            Consultation(place = "futura perto", date = daysFromToday(3))
        )
        assertEquals(
            listOf("futura perto", "futura longe", "passada recente", "passada antiga"),
            list.inDisplayOrder().map { it.place }
        )
    }

    @Test
    fun vaccines_scheduledFirstNearestToFarthest_thenAppliedNewestFirst() {
        val list = listOf(
            VaccineDose(place = "aplicada antiga", status = DoseStatus.APPLIED, date = daysFromToday(-90)),
            VaccineDose(place = "agendada longe", status = DoseStatus.SCHEDULED, date = daysFromToday(60)),
            VaccineDose(place = "aplicada recente", status = DoseStatus.APPLIED, date = daysFromToday(-5)),
            VaccineDose(place = "agendada perto", status = DoseStatus.SCHEDULED, date = daysFromToday(7))
        )
        assertEquals(
            listOf("agendada perto", "agendada longe", "aplicada recente", "aplicada antiga"),
            list.inDisplayOrder().map { it.place }
        )
    }
}
