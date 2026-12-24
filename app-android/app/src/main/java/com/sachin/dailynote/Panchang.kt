package com.sachin.dailynote

import android.content.Context
import android.util.Base64
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Panchang {

    private val weekGu = arrayOf("રવિવાર", "સોમવાર", "મંગળવાર", "બુધવાર", "ગુરુવાર", "શુક્રવાર", "શનિવાર")
    private val weekEn = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    private val tithiGu = arrayOf(
        "એકમ", "બીજ", "ત્રીજ", "ચોથ", "પાંચમ", "છઠ", "સાતમ", "આઠમ",
        "નોમ", "દશમ", "અગિયારસ", "બારસ", "તેરસ", "ચૌદસ", "પૂનમ"
    )

    private var table: ByteArray? = null

    private const val START_YEAR = 2026
    private const val END_YEAR = 2030

    /** call once with any context; loads the pre-computed table from res/raw */
    fun load(ctx: Context) {
        if (table != null) return
        try {
            val txt = ctx.resources.openRawResource(R.raw.tithi_table).bufferedReader().use { it.readText() }.trim()
            table = Base64.decode(txt, Base64.DEFAULT)
        } catch (e: Exception) { table = null }
    }

    private fun parse(date: String): Date? = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
    } catch (e: Exception) { null }

    private fun index(date: String): Int? {
        val t = table ?: return null
        val d = parse(date) ?: return null
        val c0 = Calendar.getInstance().apply { set(START_YEAR, 0, 1, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
        val c1 = Calendar.getInstance().apply { time = d; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
        val days = ((c1.timeInMillis - c0.timeInMillis) / 86400000L).toInt()
        if (days < 0 || days >= t.size) return null
        return t[days].toInt() and 0xFF
    }

    fun tithiIndex(date: String): Int? = index(date)

    fun weekdayGu(date: String): String {
        val d = parse(date) ?: return ""
        val c = Calendar.getInstance().apply { time = d }
        return weekGu[c.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun weekdayEn(date: String): String {
        val d = parse(date) ?: return ""
        val c = Calendar.getInstance().apply { time = d }
        return weekEn[c.get(Calendar.DAY_OF_WEEK) - 1]
    }

    fun tithi(date: String): String {
        val i = index(date) ?: return ""
        val paksha = if (i <= 14) "સુદ" else "વદ"
        val n = if (i <= 14) i else i - 15
        return if (n == 14) {
            if (i <= 14) "પૂનમ" else "અમાસ"
        } else "$paksha ${tithiGu[n]}"
    }

    fun line(date: String): String {
        val t = tithi(date)
        val gu = weekdayGu(date)
        val en = weekdayEn(date)
        val sb = StringBuilder()
        sb.append("વાર: ").append(gu).append(" (").append(en).append(")")
        if (t.isNotBlank()) sb.append("\nતિથિ: ").append(t)
        return sb.toString()
    }

    fun padvo(date: String): String? = null
}
