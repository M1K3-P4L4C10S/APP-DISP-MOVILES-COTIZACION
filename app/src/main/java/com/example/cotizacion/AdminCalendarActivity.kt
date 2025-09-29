package com.example.cotizacion

import android.graphics.Color
import android.os.Bundle
import android.text.style.ForegroundColorSpan
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade
import com.prolificinteractive.materialcalendarview.MaterialCalendarView

class AdminCalendarActivity : AppCompatActivity() {

    private lateinit var calendarView: MaterialCalendarView
    private lateinit var dateView: TextView

    private val busyDates = mutableSetOf<CalendarDay>()
    private lateinit var redDecorator: RedDateDecorator

    private val PREFS_NAME = "calendar_data"
    private val BUSY_DATES_KEY = "busy_dates"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_calendar)

        calendarView = findViewById(R.id.calendarView)
        dateView = findViewById(R.id.date_view)

        // Cargar fechas guardadas
        loadBusyDates()

        // Crear y agregar decorador
        redDecorator = RedDateDecorator(busyDates)
        calendarView.addDecorator(redDecorator)

        calendarView.setOnDateChangedListener { _, date, _ ->
            val formatted = "${date.year}-${date.month + 1}-${date.day}"
            dateView.text = formatted

            // Alternar selección/deselección
            if (busyDates.contains(date)) {
                busyDates.remove(date)
            } else {
                busyDates.add(date)
            }

            // Refrescar decoradores
            calendarView.invalidateDecorators()
            saveBusyDates()
        }
    }

    private fun saveBusyDates() {
        val sharedPrefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val editor = sharedPrefs.edit()

        val stringSet = busyDates.map { "${it.year}-${it.month + 1}-${it.day}" }.toSet()
        editor.putStringSet(BUSY_DATES_KEY, stringSet)
        editor.apply()
    }

    private fun loadBusyDates() {
        val sharedPrefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val savedDates = sharedPrefs.getStringSet(BUSY_DATES_KEY, emptySet()) ?: emptySet()
        for (dateStr in savedDates) {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                val year = parts[0].toInt()
                val month = parts[1].toInt() - 1
                val day = parts[2].toInt()
                busyDates.add(CalendarDay.from(year, month, day))
            }
        }
    }

    class RedDateDecorator(private val dates: Collection<CalendarDay>) : DayViewDecorator {
        override fun shouldDecorate(day: CalendarDay): Boolean {
            return dates.contains(day)
        }

        override fun decorate(view: DayViewFacade) {
            view.addSpan(ForegroundColorSpan(Color.RED))
        }
    }
}

