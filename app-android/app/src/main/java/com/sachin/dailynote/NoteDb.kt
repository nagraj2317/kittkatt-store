package com.sachin.dailynote

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Entry(
    val id: Long, val date: String, val lang: String,
    val main: String, val idea: String, val joke: String,
    val extra: String, val template: Int
)

class NoteDb(ctx: Context) : SQLiteOpenHelper(ctx, "notes.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE entries(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "date TEXT UNIQUE, lang TEXT, main TEXT, idea TEXT," +
                "joke TEXT, extra TEXT, template INTEGER, created INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {}

    fun save(e: Entry): Long {
        val v = ContentValues().apply {
            put("date", e.date); put("lang", e.lang); put("main", e.main)
            put("idea", e.idea); put("joke", e.joke); put("extra", e.extra)
            put("template", e.template); put("created", System.currentTimeMillis())
        }
        return writableDatabase.insertWithOnConflict("entries", null, v, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun byDate(date: String): Entry? {
        readableDatabase.query("entries", null, "date=?", arrayOf(date), null, null, null).use { c ->
            if (c.moveToFirst()) return read(c)
        }
        return null
    }

    fun search(q: String): List<Entry> {
        val out = ArrayList<Entry>()
        val sel: String
        val args: Array<String>
        if (q.isBlank()) { sel = ""; args = arrayOf() } else {
            sel = "(main LIKE ? OR idea LIKE ? OR joke LIKE ? OR extra LIKE ?)"
            val w = "%$q%"; args = arrayOf(w, w, w, w)
        }
        readableDatabase.query("entries", null, sel, args, null, null, "date DESC").use { c ->
            while (c.moveToNext()) out.add(read(c))
        }
        return out
    }

    fun count(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM entries", null).use { c ->
            if (c.moveToFirst()) return c.getInt(0)
        }
        return 0
    }

    private fun read(c: android.database.Cursor) = Entry(
        c.getLong(c.getColumnIndexOrThrow("id")),
        c.getString(c.getColumnIndexOrThrow("date")),
        c.getString(c.getColumnIndexOrThrow("lang")) ?: "gu",
        c.getString(c.getColumnIndexOrThrow("main")) ?: "",
        c.getString(c.getColumnIndexOrThrow("idea")) ?: "",
        c.getString(c.getColumnIndexOrThrow("joke")) ?: "",
        c.getString(c.getColumnIndexOrThrow("extra")) ?: "",
        c.getInt(c.getColumnIndexOrThrow("template"))
    )
}
