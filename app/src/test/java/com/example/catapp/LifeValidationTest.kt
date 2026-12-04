package com.example.catapp

import com.example.catapp.data.BrDate
import com.example.catapp.data.DoseStatus
import com.example.catapp.data.VaccineDoseType
import com.example.catapp.data.VaccineInput
import com.example.catapp.data.VaccineType
import com.example.catapp.validation.DateRule
import com.example.catapp.validation.LifeValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class LifeValidationTest {

    // "Hoje" fixo nos testes: 15/06/2026.
    private val today = BrDate.startOfToday(
        Calendar.getInstance().apply { clear(); set(2026, Calendar.JUNE, 15) }
    )

    @Test
    fun time_isOptionalButMustBeHHmm() {
        assertNull(LifeValidation.validateTime(""))
        assertNull(LifeValidation.validateTime("08:30"))
        assertNull(LifeValidation.validateTime("23:59"))
        assertNotNull(LifeValidation.validateTime("24:00"))
        assertNotNull(LifeValidation.validateTime("08:60"))
        assertNotNull(LifeValidation.validateTime("0830"))
        assertNotNull(LifeValidation.validateTime("08"))
    }

    @Test
    fun date_mustExistAndHaveTheBrazilianFormat() {
        assertNull(LifeValidation.validateDate("15/06/2026", today = today))
        assertNotNull(LifeValidation.validateDate("", today = today))
        assertNotNull(LifeValidation.validateDate("31/02/2026", today = today))
        assertNotNull(LifeValidation.validateDate("1/6/2026", today = today))
        assertNotNull(LifeValidation.validateDate("15-06-2026", today = today))
        assertNotNull(LifeValidation.validateDate("15/06/1800", today = today))
    }

    @Test
    fun date_rulesForPastAndFuture() {
        assertNull(LifeValidation.validateDate("14/06/2026", DateRule.PAST_OR_TODAY, today))
        assertNull(LifeValidation.validateDate("15/06/2026", DateRule.PAST_OR_TODAY, today))
        assertNotNull(LifeValidation.validateDate("16/06/2026", DateRule.PAST_OR_TODAY, today))

        assertNull(LifeValidation.validateDate("15/06/2026", DateRule.TODAY_OR_FUTURE, today))
        assertNull(LifeValidation.validateDate("20/06/2026", DateRule.TODAY_OR_FUTURE, today))
        assertNotNull(LifeValidation.validateDate("14/06/2026", DateRule.TODAY_OR_FUTURE, today))
    }

    @Test
    fun place_rules() {
        assertNull(LifeValidation.validatePlace("Clínica Vet Amigo"))
        assertNotNull(LifeValidation.validatePlace(""))
        assertNotNull(LifeValidation.validatePlace("A"))
        assertNotNull(LifeValidation.validatePlace("123"))
        assertNotNull(LifeValidation.validatePlace("x".repeat(LifeValidation.PLACE_MAX + 1)))
    }

    @Test
    fun specialty_isOptional() {
        assertNull(LifeValidation.validateSpecialty(""))
        assertNull(LifeValidation.validateSpecialty("Dermatologia"))
        assertNotNull(LifeValidation.validateSpecialty("x".repeat(LifeValidation.SPECIALTY_MAX + 1)))
    }

    @Test
    fun vaccine_emptyForm_reportsEveryRequiredField() {
        val errors = LifeValidation.validateVaccine(VaccineInput(), today)
        assertNotNull(errors.mode)
        assertNotNull(errors.vaccine)
        assertNotNull(errors.dose)
        assertNotNull(errors.place)
        assertNotNull(errors.date)
        assertFalse(errors.isValid)
    }

    @Test
    fun vaccine_singleDoseTaken_needsNextDoseDateAfterTheApplication() {
        val base = VaccineInput(
            scheduled = false, vaccine = VaccineType.RABIES, dose = VaccineDoseType.SINGLE,
            place = "Clínica Vet", date = "10/06/2026"
        )
        assertNotNull(LifeValidation.validateVaccine(base, today).nextDate)
        assertNotNull(LifeValidation.validateVaccine(base.copy(nextDate = "01/06/2026"), today).nextDate)
        assertTrue(LifeValidation.validateVaccine(base.copy(nextDate = "10/06/2027"), today).isValid)
    }

    @Test
    fun vaccine_firstDoseTaken_asksAboutTheSecondDose() {
        val base = VaccineInput(
            scheduled = false, vaccine = VaccineType.V4, dose = VaccineDoseType.FIRST,
            place = "Clínica Vet", date = "01/06/2026"
        )
        assertNotNull(LifeValidation.validateVaccine(base, today).secondGiven)

        // Segunda dose já tomada: precisa ser no passado e depois da primeira.
        val given = base.copy(secondGiven = true, secondPlace = "Clínica Vet", secondDate = "10/06/2026")
        assertTrue(LifeValidation.validateVaccine(given, today).isValid)
        assertNotNull(LifeValidation.validateVaccine(given.copy(secondDate = "20/06/2026"), today).secondDate)
        assertNotNull(LifeValidation.validateVaccine(given.copy(secondDate = "20/05/2026"), today).secondDate)

        // Segunda dose ainda não tomada: agenda para hoje ou depois.
        val planned = base.copy(secondGiven = false, secondPlace = "Clínica Vet", secondDate = "20/06/2026")
        assertTrue(LifeValidation.validateVaccine(planned, today).isValid)
        assertNotNull(LifeValidation.validateVaccine(planned.copy(secondDate = "10/06/2026"), today).secondDate)
        assertNotNull(LifeValidation.validateVaccine(planned.copy(secondPlace = ""), today).secondPlace)
    }

    @Test
    fun vaccine_scheduledDose_mustBeTodayOrLater() {
        val scheduled = VaccineInput(
            scheduled = true, vaccine = VaccineType.V5, dose = VaccineDoseType.SECOND,
            place = "Clínica Vet", date = "30/06/2026"
        )
        assertTrue(LifeValidation.validateVaccine(scheduled, today).isValid)
        assertNotNull(LifeValidation.validateVaccine(scheduled.copy(date = "01/06/2026"), today).date)
    }

    @Test
    fun vaccine_takenDoseCannotBeInTheFuture() {
        val taken = VaccineInput(
            scheduled = false, vaccine = VaccineType.V5, dose = VaccineDoseType.SECOND,
            place = "Clínica Vet", date = "30/06/2026"
        )
        assertNotNull(LifeValidation.validateVaccine(taken, today).date)
        assertTrue(LifeValidation.validateVaccine(taken.copy(date = "01/06/2026"), today).isValid)
    }

    @Test
    fun toDoses_singleDoseCreatesAppliedDoseAndScheduledBooster() {
        val doses = VaccineInput(
            scheduled = false, vaccine = VaccineType.RABIES, dose = VaccineDoseType.SINGLE,
            place = " Clínica Vet ", date = "10/06/2026", nextDate = "10/06/2027"
        ).toDoses("pet1")

        assertEquals(2, doses.size)
        assertEquals(VaccineDoseType.SINGLE to DoseStatus.APPLIED, doses[0].doseType to doses[0].status)
        assertEquals("Clínica Vet", doses[0].place)
        assertEquals(VaccineDoseType.BOOSTER to DoseStatus.SCHEDULED, doses[1].doseType to doses[1].status)
        assertEquals("10/06/2027", doses[1].date)
    }

    @Test
    fun toDoses_firstDoseCreatesTheSecondAppliedOrScheduled() {
        val base = VaccineInput(
            scheduled = false, vaccine = VaccineType.V4, dose = VaccineDoseType.FIRST,
            place = "Clínica A", date = "01/06/2026", secondPlace = "Clínica B", secondDate = "20/06/2026"
        )

        val scheduledSecond = base.copy(secondGiven = false).toDoses("pet1")
        assertEquals(DoseStatus.APPLIED, scheduledSecond[0].status)
        assertEquals(VaccineDoseType.SECOND, scheduledSecond[1].doseType)
        assertEquals(DoseStatus.SCHEDULED, scheduledSecond[1].status)
        assertEquals("Clínica B", scheduledSecond[1].place)

        val appliedSecond = base.copy(secondGiven = true).toDoses("pet1")
        assertEquals(DoseStatus.APPLIED, appliedSecond[1].status)
    }

    @Test
    fun toDoses_scheduleOnlyCreatesOneScheduledDose() {
        val doses = VaccineInput(
            scheduled = true, vaccine = VaccineType.V5, dose = VaccineDoseType.FIRST,
            place = "Clínica A", date = "30/06/2026"
        ).toDoses("pet1")
        assertEquals(1, doses.size)
        assertEquals(DoseStatus.SCHEDULED, doses[0].status)
    }
}
