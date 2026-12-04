package com.example.catapp.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Datas no formato brasileiro dd/MM/aaaa (sem dependência do Android, fácil de testar). */
object BrDate {
    const val MIN_YEAR = 1990
    const val MAX_YEAR = 2100

    private val shape = Regex("""\d{2}/\d{2}/\d{4}""")

    private fun formatter() = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }

    /** Meia-noite do dia de hoje (usada para comparar datas sem considerar a hora). */
    fun startOfToday(calendar: Calendar = Calendar.getInstance()): Date =
        (calendar.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

    /** Converte "dd/MM/aaaa" em data; devolve nulo se o texto não for uma data que existe. */
    fun parse(text: String): Date? {
        val value = text.trim()
        if (!shape.matches(value)) return null
        val date = runCatching { formatter().parse(value) }.getOrNull() ?: return null
        val year = Calendar.getInstance().apply { time = date }.get(Calendar.YEAR)
        return if (year in MIN_YEAR..MAX_YEAR) date else null
    }

    fun format(date: Date): String = formatter().format(date)

    fun today(calendar: Calendar = Calendar.getInstance()): String = format(startOfToday(calendar))
}
