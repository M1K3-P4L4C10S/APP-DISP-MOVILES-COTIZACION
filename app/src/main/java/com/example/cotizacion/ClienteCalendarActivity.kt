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
import com.prolificinteractive.materialcalendarview.MaterialCalendarView.SELECTION_MODE_NONE

class ClienteCalendarActivity : AppCompatActivity() {

    private lateinit var calendarView: MaterialCalendarView
    private lateinit var dateView: TextView

    private val busyDates = mutableSetOf<CalendarDay>()

    private val PREFS_NAME = "calendar_data"
    private val BUSY_DATES_KEY = "busy_dates"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_calendar)

        calendarView = findViewById(R.id.calendarView)
        dateView = findViewById(R.id.date_view)

        // Solo lectura
        calendarView.setSelectionMode(SELECTION_MODE_NONE)
        calendarView.isClickable = false
        calendarView.isLongClickable = false
        calendarView.isFocusable = false

        // Cargar fechas guardadas
        loadBusyDates()

        if (busyDates.isNotEmpty()) {
            calendarView.addDecorator(RedDateDecorator(busyDates))
        }
    }

    private fun loadBusyDates() {
        val sharedPrefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val savedDates = sharedPrefs.getStringSet(BUSY_DATES_KEY, emptySet()) ?: emptySet()
        for (dateStr in savedDates) {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                val year = parts[0].toIntOrNull() ?: continue
                val month = (parts[1].toIntOrNull() ?: continue) - 1
                val day = parts[2].toIntOrNull() ?: continue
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

