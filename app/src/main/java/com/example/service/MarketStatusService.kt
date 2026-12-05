package com.example.service

import com.example.data.model.MarketStatusInfo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object MarketStatusService {

    private val qatarTimeZone = TimeZone.getTimeZone("Asia/Qatar")

    fun getMarketStatus(): MarketStatusInfo {
        val calendar = Calendar.getInstance(qatarTimeZone)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        val isWeekend = (dayOfWeek == Calendar.SATURDAY) ||
                (dayOfWeek == Calendar.SUNDAY && hour < 23)

        val sessionName = when {
            isWeekend -> "Weekend (Global Bullion Markets Closed)"
            hour in 1..8 -> "Asian / Tokyo Trading Session"
            hour in 8..16 -> "London / European Session (Active)"
            hour in 16..23 -> "New York / COMEX Session (Active)"
            else -> "Market Roll & Settlement"
        }

        val sdf = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss", Locale.US).apply {
            timeZone = qatarTimeZone
        }
        val qatarFormatted = "${sdf.format(calendar.time)} (GMT+3)"

        val notes = if (isWeekend) {
            "Global spot gold & silver markets are paused for the weekend. Reopens Sunday night."
        } else {
            "Active international trading on London LBMA & New York COMEX. Spot prices updating live."
        }

        return MarketStatusInfo(
            isOpen = !isWeekend,
            currentSessionName = sessionName,
            qatarTimeFormatted = qatarFormatted,
            marketNotes = notes,
            weekendNotice = isWeekend
        )
    }

    fun getCurrentQatarTimeFormatted(): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.US).apply {
            timeZone = qatarTimeZone
        }
        return sdf.format(Calendar.getInstance(qatarTimeZone).time)
    }

    fun getCurrentQatarClock(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.US).apply {
            timeZone = qatarTimeZone
        }
        return sdf.format(Calendar.getInstance(qatarTimeZone).time)
    }
}
