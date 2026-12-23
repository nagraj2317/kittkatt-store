package com.sachin.dailynote

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("daily_note", Context.MODE_PRIVATE)

    var lang: String
        get() = sp.getString("lang", "gu") ?: "gu"
        set(v) { sp.edit().putString("lang", v).apply() }

    var hour: Int
        get() = sp.getInt("hour", 16)
        set(v) { sp.edit().putInt("hour", v).apply() }

    var minute: Int
        get() = sp.getInt("minute", 0)
        set(v) { sp.edit().putInt("minute", v).apply() }

    var template: Int
        get() = sp.getInt("template", 0)
        set(v) { sp.edit().putInt("template", v).apply() }

    fun nagCount(date: String): Int = sp.getInt("nag_$date", 0)

    fun setNag(date: String, n: Int) { sp.edit().putInt("nag_$date", n).apply() }

    var stopDate: String
        get() = sp.getString("stop_date", "") ?: ""
        set(v) { sp.edit().putString("stop_date", v).apply() }

    var ink: String
        get() = sp.getString("ink", "#1B2A6B,#B91C1C,#111111") ?: "#1B2A6B,#B91C1C,#111111"
        set(v) { sp.edit().putString("ink", v).apply() }

    var folderUri: String
        get() = sp.getString("folder_uri", "") ?: ""
        set(v) { sp.edit().putString("folder_uri", v).apply() }

    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) { sp.edit().putBoolean("onboarded", v).apply() }
}
