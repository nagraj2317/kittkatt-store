package com.sachin.dailynote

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

    private val guMonths = arrayOf(
        "કારતક", "માગશર", "પોષ", "મહા", "ફાગણ", "ચૈત્ર",
        "વૈશાખ", "જેઠ", "અષાઢ", "શ્રાવણ", "ભાદરવો", "આસો"
    )
    // day of Gregorian month on which each Gujarati month begins (approximate)
    private val guStartDay = intArrayOf(15, 15, 14, 13, 15, 14, 15, 15, 16, 17, 17, 17)
    // Gregorian month index for each Gujarati month start
    private val guStartMonth = intArrayOf(10, 11, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9)

    fun parse(date: String): Date? = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
    } catch (e: Exception) { null }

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

    /** mean-synodic approximation; can be a day off near a boundary */
    fun tithi(date: String): String {
        val d = parse(date) ?: return ""
        val jd = (d.time / 86400000.0) + 2440587.5
        val age = ((jd - 2451550.1) % 29.530588853 + 29.530588853) % 29.530588853
        val idx = ((age / 29.530588853) * 30).toInt().coerceIn(0, 29) + 1
        val paksha = if (idx <= 15) "સુદ" else "વદ"
        val n = if (idx <= 15) idx else idx - 15
        return if (n == 15) {
            if (idx <= 15) "પૂનમ" else "અમાસ"
        } else "$paksha ${tithiGu[n - 1]}"
    }

    fun gujaratiDate(date: String): String {
        val d = parse(date) ?: return ""
        val c = Calendar.getInstance().apply { time = d }
        val day = c.get(Calendar.DAY_OF_MONTH)
        val month = c.get(Calendar.MONTH)

        var mIdx = -1
        for (i in guMonths.indices) {
            if (guStartMonth[i] == month) {
                mIdx = if (day >= guStartDay[i]) i else (i - 1 + 12) % 12
                break
            }
        }
        if (mIdx < 0) mIdx = 0
        val guDay = if (day >= guStartDay[if (guStartMonth[mIdx] == month) mIdx else mIdx]) {
            day - guStartDay[mIdx] + 1
        } else {
            val prevMonth = (mIdx - 1 + 12) % 12
            val prevLen = 31
            day + prevLen - guStartDay[prevMonth] + 1
        }
        val samvat = if (mIdx >= 0) c.get(Calendar.YEAR) + 56 else c.get(Calendar.YEAR) + 55
        return "${guMonths[mIdx]} ${guDay.coerceAtLeast(1)}, વિક્રમ સંવત $samvat"
    }

    fun line(date: String): String {
        val gu = weekdayGu(date)
        val en = weekdayEn(date)
        val t = tithi(date)
        val g = gujaratiDate(date)
        return "વાર: $gu ($en)\nતિથિ: $t\nગુજરાતી માસ: $g"
    }
}
