package com.sachin.dailynote

object T {
    private val en = mapOf(
        "next" to "Next", "back" to "Back", "save" to "Save & make PDF",
        "skip" to "Skip", "mic" to "Speak", "listen" to "Listen",
        "q_main" to "What was today's main thing?",
        "q_idea" to "Any product idea today?",
        "q_joke" to "Anything funny today?",
        "q_extra" to "Anything else?",
        "review" to "Ready to save", "saved" to "Saved. PDF made.",
        "no_idea" to "No idea today", "no_joke" to "Nothing funny",
        "archive" to "My notes", "settings" to "Settings", "search" to "Search",
        "lang" to "Language", "time" to "Daily time", "template" to "Pamphlet",
        "done" to "Done", "onboard_title" to "Three small steps",
        "onboard_lang" to "Pick your language", "onboard_time" to "When should I ask?",
        "onboard_tpl" to "Pick a pamphlet", "start" to "Start",
        "share" to "Share PDF", "empty" to "Nothing here yet.",
        "reminder_body" to "One question, ninety seconds. Your day is worth a page.",
        "write_now" to "Write now", "later_30" to "30 min", "stop_today" to "Stop today"
    )
    private val hi = mapOf(
        "next" to "आगे", "back" to "पीछे", "save" to "सेव करें, PDF बनाएँ",
        "skip" to "छोड़ें", "mic" to "बोलिए", "listen" to "सुनिए",
        "q_main" to "आज का मुख्य क्या था?",
        "q_idea" to "आज कोई प्रोडक्ट आइडिया है?",
        "q_joke" to "आज कुछ मजेदार हुआ?",
        "q_extra" to "कुछ और?",
        "review" to "सेव करने के लिए तैयार", "saved" to "सेव हो गया। PDF बन गया।",
        "no_idea" to "आज कोई आइडिया नहीं", "no_joke" to "कुछ मजेदार नहीं",
        "archive" to "मेरी नोट्स", "settings" to "सेटिंग्स", "search" to "खोजें",
        "lang" to "भाषा", "time" to "रोज़ का समय", "template" to "पैम्फलेट",
        "done" to "हो गया", "onboard_title" to "तीन छोटे कदम",
        "onboard_lang" to "अपनी भाषा चुनिए", "onboard_time" to "कब पूछूँ?",
        "onboard_tpl" to "पैम्फलेट चुनिए", "start" to "शुरू करें",
        "share" to "PDF शेयर करें", "empty" to "अभी कुछ नहीं है।",
        "reminder_body" to "एक सवाल, नब्बे सेकंड। आपका दिन एक पेज का हकदार है।",
        "write_now" to "अभी लिखें", "later_30" to "30 मिनट", "stop_today" to "आज बंद"
    )
    private val gu = mapOf(
        "next" to "આગળ", "back" to "પાછળ", "save" to "સેવ કરો, PDF બનાવો",
        "skip" to "છોડો", "mic" to "બોલો", "listen" to "સાંભળો",
        "q_main" to "આજનું મુખ્ય શું હતું?",
        "q_idea" to "આજે કોઈ પ્રોડક્ટ આઇડિયા છે?",
        "q_joke" to "આજે કંઈ મજેદાર થયું?",
        "q_extra" to "બીજું કંઈ?",
        "review" to "સેવ કરવા તૈયાર", "saved" to "સેવ થયું. PDF બન્યું.",
        "no_idea" to "આજે કોઈ આઇડિયા નહીં", "no_joke" to "કંઈ મજેદાર નહીં",
        "archive" to "મારી નોંધ", "settings" to "સેટિંગ્સ", "search" to "શોધો",
        "lang" to "ભાષા", "time" to "રોજનો સમય", "template" to "પેમ્પલેટ",
        "done" to "થઈ ગયું", "onboard_title" to "ત્રણ નાના પગલાં",
        "onboard_lang" to "તમારી ભાષા પસંદ કરો", "onboard_time" to "ક્યારે પૂછું?",
        "onboard_tpl" to "પેમ્પલેટ પસંદ કરો", "start" to "શરૂ કરો",
        "share" to "PDF શેર કરો", "empty" to "અત્યારે કંઈ નથી.",
        "reminder_body" to "એક પ્રશ્ન, નેવું સેકન્ડ. તમારો દિવસ એક પાનાનો હકદાર છે.",
        "write_now" to "હમણાં લખું", "later_30" to "30 મિનિટ", "stop_today" to "આજ બંધ"
    )
    fun s(lang: String, key: String): String {
        val m = when (lang) { "hi" -> hi; "gu" -> gu; else -> en }
        return m[key] ?: en[key] ?: key
    }
    fun locale(lang: String): String = when (lang) {
        "hi" -> "hi-IN"; "gu" -> "gu-IN"; else -> "en-IN"
    }
}
