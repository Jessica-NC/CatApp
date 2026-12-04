package com.example.catapp

import com.example.catapp.data.BrDate
import com.example.catapp.data.DoseProgress
import com.example.catapp.data.Period
import com.example.catapp.data.Schedule
import com.example.catapp.data.frequencyLabel
import com.example.catapp.data.periodKey
import com.example.catapp.data.timeNow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ScheduleTest {

    private fun day(year: Int, month: Int, dayOfMonth: Int, hour: Int = 9, minute: Int = 5): Calendar =
        Calendar.getInstance().apply { clear(); set(year, month, dayOfMonth, hour, minute) }

    @Test
    fun frequencyLabel_usesSingularAndPlural() {
        assertEquals("1 vez por dia", frequencyLabel(1, Period.DAY))
        assertEquals("2 vezes por dia", frequencyLabel(2, Period.DAY))
        assertEquals("3 vezes por semana", frequencyLabel(3, Period.WEEK))
        assertEquals("1 vez por mês", frequencyLabel(1, Period.MONTH))
    }

    @Test
    fun periodKey_changesWhenThePeriodChanges() {
        val monday = day(2026, Calendar.JUNE, 15)
        val nextDay = day(2026, Calendar.JUNE, 16)
        assertNotEquals(periodKey(Period.DAY, monday), periodKey(Period.DAY, nextDay))
        assertEquals(periodKey(Period.MONTH, monday), periodKey(Period.MONTH, nextDay))

        val nextMonth = day(2026, Calendar.JULY, 1)
        assertNotEquals(periodKey(Period.MONTH, monday), periodKey(Period.MONTH, nextMonth))
    }

    @Test
    fun timeNow_isFormattedAsHHmm() {
        assertEquals("09:05", timeNow(day(2026, Calendar.JUNE, 15, 9, 5)))
        assertEquals("18:30", timeNow(day(2026, Calendar.JUNE, 15, 18, 30)))
    }

    @Test
    fun progress_marksAndUnmarksDoses() {
        val calendar = day(2026, Calendar.JUNE, 15)
        var progress = DoseProgress()
        assertTrue(progress.current(Period.DAY, calendar).isEmpty())

        progress = progress.toggled(0, Period.DAY, "08:12", calendar)
        assertEquals(mapOf(0 to "08:12"), progress.current(Period.DAY, calendar))

        progress = progress.toggled(1, Period.DAY, "18:00", calendar)
        assertEquals(setOf(0, 1), progress.current(Period.DAY, calendar).keys)

        progress = progress.toggled(0, Period.DAY, "09:00", calendar)
        assertEquals(mapOf(1 to "18:00"), progress.current(Period.DAY, calendar))
    }

    @Test
    fun progress_countsOnlyDosesOfTheCurrentPeriodAndOfTheGoal() {
        val today = day(2026, Calendar.JUNE, 15)
        val tomorrow = day(2026, Calendar.JUNE, 16)
        val twiceADay = Schedule(timesPerPeriod = 2, period = Period.DAY, times = listOf("", ""))

        var progress = DoseProgress()
        assertEquals(0, progress.countDone(twiceADay, today))

        progress = progress.toggled(0, Period.DAY, "08:00", today).toggled(1, Period.DAY, "18:00", today)
        assertEquals(2, progress.countDone(twiceADay, today))
        assertEquals(0, progress.countDone(twiceADay, tomorrow))

        // Se a meta diminuir (de 2 para 1 vez), a dose de número maior não conta mais.
        val onceADay = Schedule(timesPerPeriod = 1, period = Period.DAY, times = listOf(""))
        assertEquals(1, progress.countDone(onceADay, today))
    }

    @Test
    fun progress_resetsWhenTheDayChanges() {
        val today = day(2026, Calendar.JUNE, 15)
        val tomorrow = day(2026, Calendar.JUNE, 16)
        val progress = DoseProgress().toggled(0, Period.DAY, "08:12", today)

        assertEquals(1, progress.current(Period.DAY, today).size)
        assertTrue(progress.current(Period.DAY, tomorrow).isEmpty())

        // Marcar no dia seguinte começa um período novo, sem herdar a marcação de ontem.
        val next = progress.toggled(1, Period.DAY, "19:00", tomorrow)
        assertEquals(setOf(1), next.current(Period.DAY, tomorrow).keys)
    }

    @Test
    fun brDate_parsesOnlyRealDatesInTheExpectedShape() {
        assertNotNull(BrDate.parse("15/06/2026"))
        assertNull(BrDate.parse("32/01/2026"))
        assertNull(BrDate.parse("15/13/2026"))
        assertNull(BrDate.parse("2026-06-15"))
        assertEquals("15/06/2026", BrDate.format(BrDate.parse("15/06/2026")!!))
    }
}
