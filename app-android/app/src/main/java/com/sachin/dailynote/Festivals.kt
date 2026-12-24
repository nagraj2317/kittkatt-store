package com.sachin.dailynote

import android.content.Context

object Festivals {

    private val fixed = mapOf(
        "01-01" to "નવું વર્ષ",
        "01-14" to "ઉત્તરાયણ",
        "01-26" to "ગણતંત્ર દિવસ",
        "08-15" to "સ્વતંત્રતા દિવસ",
        "10-02" to "ગાંધી જયંતી",
        "12-25" to "નાતાલ"
    )

    private val table = HashMap<String, String>()

    fun load(ctx: Context) {
        if (table.isNotEmpty()) return
        try {
            ctx.resources.openRawResource(R.raw.festivals).bufferedReader().useLines { lines ->
                lines.forEach { ln ->
                    val p = ln.split("=", limit = 2)
                    if (p.size == 2 && p[0].isNotBlank()) table[p[0].trim()] = p[1].trim()
                }
            }
        } catch (e: Exception) { }
    }

    fun name(date: String): String? {
        table[date]?.let { return it }
        return fixed[date.substring(5)]
    }

    /** festivals, plus the tithi days people mark: teras, chaudas, purnima, amavas */
    fun nameOrPadvo(date: String): String? {
        name(date)?.let { return it }
        val i = Panchang.tithiIndex(date) ?: return null
        return when (i) {
            12, 27 -> "તેરસ"
            13, 28 -> "ચૌદસ"
            14 -> "પૂનમ"
            29 -> "અમાસ"
            else -> null
        }
    }
}
