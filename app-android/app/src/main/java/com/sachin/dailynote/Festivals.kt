package com.sachin.dailynote

object Festivals {

    // fixed every year: "MM-DD"
    private val fixed = mapOf(
        "01-01" to "નવું વર્ષ",
        "01-14" to "ઉત્તરાયણ",
        "01-26" to "ગણતંત્ર દિવસ",
        "08-15" to "સ્વતંત્રતા દિવસ",
        "10-02" to "ગાંધી જયંતી",
        "12-25" to "નાતાલ"
    )

    // dates that move every year (approximate; edit if a pandit says otherwise)
    private val moving = mapOf(
        "2026-03-03" to "હોળી",
        "2026-09-04" to "જન્માષ્ટમી",
        "2026-11-08" to "દિવાળી",
        "2026-11-09" to "બેસતું વર્ષ",
        "2027-03-22" to "હોળી",
        "2027-10-29" to "દિવાળી",
        "2027-10-30" to "બેસતું વર્ષ"
    )

    fun nameOrPadvo(date: String): String? = name(date) ?: Panchang.padvo(date)

    fun name(date: String): String? {
        moving[date]?.let { return it }
        return fixed[date.substring(5)]
    }
}
