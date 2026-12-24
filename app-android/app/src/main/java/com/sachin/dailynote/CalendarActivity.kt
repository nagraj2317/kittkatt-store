package com.sachin.dailynote

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarActivity : AppCompatActivity() {

    private lateinit var db: NoteDb
    private lateinit var prefs: Prefs
    private lateinit var grid: GridLayout
    private lateinit var monthLabel: TextView

    private val cal = Calendar.getInstance()
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)
        db = NoteDb(this)
        prefs = Prefs(this)
        Panchang.load(this)
        Festivals.load(this)
        grid = findViewById(R.id.calGrid)
        monthLabel = findViewById(R.id.calMonth)

        findViewById<Button>(R.id.calPrev).setOnClickListener {
            cal.add(Calendar.MONTH, -1); draw()
        }
        findViewById<Button>(R.id.calNext).setOnClickListener {
            cal.add(Calendar.MONTH, 1); draw()
        }
        draw()
    }

    private fun draw() {
        grid.removeAllViews()
        monthLabel.text = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(cal.time)

        val d = cal.clone() as Calendar
        d.set(Calendar.DAY_OF_MONTH, 1)
        val firstDay = d.get(Calendar.DAY_OF_WEEK) - 1   // 0 = Sunday
        val days = d.getActualMaximum(Calendar.DAY_OF_MONTH)

        val dp = resources.displayMetrics.density
        val cellSize = ((resources.displayMetrics.widthPixels - 32 * dp) / 7).toInt()

        for (i in 0 until firstDay) {
            val v = TextView(this)
            v.layoutParams = GridLayout.LayoutParams().apply {
                width = cellSize; height = cellSize
            }
            grid.addView(v)
        }

        for (day in 1..days) {
            d.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = dateFmt.format(d.time)
            val entry = db.byDate(dateStr)
            val fest = Festivals.nameOrPadvo(dateStr)

            val cell = LinearLayout(this)
            cell.orientation = LinearLayout.VERTICAL
            cell.gravity = Gravity.CENTER
            cell.layoutParams = GridLayout.LayoutParams().apply {
                width = cellSize; height = cellSize
            }
            cell.setPadding(2, 2, 2, 2)

            val num = TextView(this)
            num.text = day.toString()
            num.textSize = 15f
            num.gravity = Gravity.CENTER
            num.setTextColor(Color.parseColor(if (fest != null) "#B45309" else "#241B22"))
            if (entry != null) {
                cell.setBackgroundColor(Color.parseColor("#FFE3EA"))
            }
            cell.addView(num)

            val mark = TextView(this)
            mark.text = when {
                fest != null -> "★"
                entry != null -> "●"
                else -> ""
            }
            mark.textSize = 11f
            mark.gravity = Gravity.CENTER
            mark.setTextColor(Color.parseColor(if (fest != null) "#D97706" else "#E2557B"))
            cell.addView(mark)

            cell.setOnClickListener { showDay(dateStr, fest, entry) }
            grid.addView(cell)
        }
    }

    private fun showDay(dateStr: String, fest: String?, entry: Entry?) {
        val sb = StringBuilder()
        sb.append(Panchang.line(dateStr)).append("\n\n")
        if (fest != null) sb.append("ખાસ દિવસ: ").append(fest).append("\n\n")
        if (entry == null) {
            sb.append("આ દિવસની કોઈ નોંધ નથી.")
        } else {
            sb.append(entry.main.ifBlank { "—" })
            if (entry.idea.isNotBlank()) sb.append("\n\nઆઇડિયા: ").append(entry.idea)
            if (entry.joke.isNotBlank()) sb.append("\n\nજોક: ").append(entry.joke)
        }

        val b = AlertDialog.Builder(this)
            .setTitle(dateStr)
            .setMessage(sb.toString())
            .setPositiveButton("બંધ કરો", null)
        if (entry == null) {
            b.setNeutralButton("આ દિવસની નોંધ લખો") { _, _ ->
                startActivity(Intent(this, MainActivity::class.java).putExtra("pick_date", dateStr))
            }
        } else {
            b.setNeutralButton("એડિટ કરો") { _, _ ->
                startActivity(Intent(this, MainActivity::class.java).putExtra("edit_date", dateStr))
            }
        }
        b.show()
    }
}
