package com.sachin.dailynote

object VoiceCommands {

    /** turns spoken words into formatting */
    fun apply(raw: String): String {
        var t = raw
        val pairs = listOf(
            "double hashtag" to "\n## ",
            "ડબલ હેશટેગ" to "\n## ",
            "ડબલ હેશટેક" to "\n## ",
            "hashtag" to "\n# ",
            "હેશટેગ" to "\n# ",
            "હેશટેક" to "\n# ",
            "new line" to "\n",
            "નવી લાઇન" to "\n",
            "નવી લાઈન" to "\n",
            "નવી લાઈન" to "\n",
            "ન્યૂ લાઇન" to "\n",
            "ન્યુ લાઇન" to "\n",
            "heading" to "\n# ",
            "હેડિંગ" to "\n# ",
            "topic" to "\n- ",
            "ટોપિક" to "\n- "
        )
        for ((k, v) in pairs) {
            t = t.replace(k, v, ignoreCase = true)
        }
        t = t.replace(Regex("\\n{3,}"), "\n\n")
        return t.trim()
    }
}
