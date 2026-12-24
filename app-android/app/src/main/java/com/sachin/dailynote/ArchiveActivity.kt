package com.sachin.dailynote

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider

class ArchiveActivity : AppCompatActivity() {

    private lateinit var db: NoteDb
    private lateinit var prefs: Prefs
    private lateinit var list: ListView
    private lateinit var empty: TextView
    private var items: List<Entry> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_archive)
        db = NoteDb(this)
        prefs = Prefs(this)
        list = findViewById(R.id.list)
        empty = findViewById(R.id.empty)

        val search = findViewById<EditText>(R.id.search)
        search.hint = T.s(prefs.lang, "search")
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { load(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })

        load("")

        list.setOnItemClickListener { _, _, pos, _ ->
            val e = items[pos]
            if (e.date.startsWith("nodate-")) {
                startActivity(Intent(this, MainActivity::class.java).putExtra("edit_date", e.date))
            } else {
                startActivity(Intent(this, PdfViewerActivity::class.java).putExtra("date", e.date))
            }
        }

        list.setOnItemLongClickListener { _, _, pos, _ ->
            share(items[pos])
            true
        }
    }

    private fun share(e: Entry) {
        try {
            val f = PdfMaker.make(this, e)
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", f)
            val i = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(i, T.s(prefs.lang, "share")))
        } catch (ex: Exception) {
            // ignore
        }
    }

    private fun load(q: String) {
        items = db.search(q)
        empty.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        list.adapter = Adapter()
    }

    private inner class Adapter : BaseAdapter() {
        override fun getCount(): Int = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int): Long = items[position].id
        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val v = convertView ?: layoutInflater.inflate(R.layout.item_note, parent, false)
            val e = items[position]
            v.findViewById<TextView>(R.id.rowDate).text = e.date
            v.findViewById<TextView>(R.id.rowText).text = if (e.main.isBlank()) "—" else e.main
            return v
        }
    }
}
