package com.sachin.dailynote

object Charsets {
    val english = (
        "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
        "abcdefghijklmnopqrstuvwxyz" +
        "0123456789"
    ).toList().map { it.toString() }

    val gujarati = (
        "અઆઇઈઉઊએઐઓઔઅંઅઃ" +
        "કખગઘઙચછજઝઞટઠડઢણતથદધનપફબભમયરલવશષસહળ" +
        "ાિીુૂેૈોૌ્ંઃ" +
        "૦૧૨૩૪૫૬૭૮૯"
    ).toList().map { it.toString() }

    val hindi = (
        "अआइईउऊएऐओऔअंअः" +
        "कखगघङचछजझञटठडढणतथदधनपफबभमयरलवशषसह" +
        "ािीुूेैोौ्ंः" +
        "०१२३४५६७८९"
    ).toList().map { it.toString() }

    fun forLang(lang: String): List<String> = when (lang) {
        "gu" -> gujarati
        "hi" -> hindi
        else -> english
    }

    fun name(lang: String): String = when (lang) {
        "gu" -> "ગુજરાતી"
        "hi" -> "हिन्दी"
        else -> "English"
    }
}
