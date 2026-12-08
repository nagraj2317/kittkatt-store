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

    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) { sp.edit().putBoolean("onboarded", v).apply() }
}
