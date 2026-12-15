package com.sachin.dailynote

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: Prefs
    private lateinit var db: NoteDb
    private var tts: TextToSpeech? = null

    private val keys = arrayOf("q_main", "q_idea", "q_joke", "q_extra")
    private val answers = arrayOf("", "", "", "")
    private var step = 0
    private var editDate: String? = null

    private lateinit var tvDate: TextView
    private lateinit var tvPickDate: TextView
    private var selectedDate: String = ""
    private lateinit var tvStep: TextView
    private lateinit var etAnswer: EditText
    private lateinit var tvSummary: TextView
    private lateinit var dots: LinearLayout
    private lateinit var btnNext: Button
    private lateinit var btnBack: Button
    private lateinit var btnSkip: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = Prefs(this)
        db = NoteDb(this)

        if (!prefs.onboarded) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        tvDate = findViewById(R.id.tvDate)
        tvPickDate = findViewById(R.id.tvPickDate)
        tvStep = findViewById(R.id.tvStep)
        etAnswer = findViewById(R.id.etAnswer)
        tvSummary = findViewById(R.id.tvSummary)
        dots = findViewById(R.id.dots)
        btnNext = findViewById(R.id.btnNext)
        btnBack = findViewById(R.id.btnBack)
        btnSkip = findViewById(R.id.btnSkip)

        editDate = intent.getStringExtra("edit_date")
        if (editDate != null) {
            db.byDate(editDate!!)?.let { e ->
                answers[0] = e.main; answers[1] = e.idea
                answers[2] = e.joke; answers[3] = e.extra
            }
        }

        tvDate.text = SimpleDateFormat("d MMMM", Locale.ENGLISH).format(Date())

        selectedDate = editDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        showDateChip()
        tvPickDate.setOnClickListener { pickDate() }

        tts = TextToSpeech(this, this)

        findViewById<Button>(R.id.btnMic).setOnClickListener { listen() }
        findViewById<Button>(R.id.btnSpeak).setOnClickListener { speak() }
        findViewById<TextView>(R.id.navNotes).setOnClickListener {
            startActivity(Intent(this, ArchiveActivity::class.java))
        }
        findViewById<TextView>(R.id.navSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnNext.setOnClickListener { next() }
        btnBack.setOnClickListener { if (step > 0) { step--; render() } }
        btnSkip.setOnClickListener {
            if (step < 4) { answers[step] = ""; step++; render() }
        }

        askNotificationPermission()
        AlarmScheduler.schedule(this)
        buildDots()
        render()
    }

    private fun showDateChip() {
        val f = try {
            val inF = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outF = SimpleDateFormat("EEE, d MMM", Locale.ENGLISH)
            outF.format(inF.parse(selectedDate) ?: Date())
        } catch (e: Exception) { selectedDate }
        tvPickDate.text = "  " + f + "  "
    }

    private fun pickDate() {
        val c = Calendar.getInstance()
        try {
            c.time = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(selectedDate) ?: Date()
        } catch (e: Exception) { }
        DatePickerDialog(this, { _, y, m, d ->
            val cal = Calendar.getInstance()
            cal.set(y, m, d)
            selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
            showDateChip()
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun buildDots() {
        dots.removeAllViews()
        for (i in 0 until 5) {
            val v = View(this)
            val size = (8 * resources.displayMetrics.density).toInt()
            val lp = LinearLayout.LayoutParams(size, size)
            lp.marginEnd = (6 * resources.displayMetrics.density).toInt()
            v.layoutParams = lp
            v.setBackgroundResource(if (i <= step) R.drawable.bg_dot_on else R.drawable.bg_dot_off)
            dots.addView(v)
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
    }

    private fun render() {
        buildDots()
        val lang = prefs.lang
        if (step < 4) {
            tvStep.text = T.s(lang, keys[step])
            etAnswer.visibility = EditText.VISIBLE
            etAnswer.setText(answers[step])
            tvSummary.visibility = TextView.GONE
            btnSkip.visibility = if (step == 0) Button.INVISIBLE else Button.VISIBLE
            btnBack.visibility = if (step == 0) Button.INVISIBLE else Button.VISIBLE
            btnNext.text = T.s(lang, "next")
        } else {
            tvStep.text = T.s(lang, "review")
            etAnswer.visibility = EditText.GONE
            tvSummary.visibility = TextView.VISIBLE
            btnSkip.visibility = Button.INVISIBLE
            btnBack.visibility = Button.VISIBLE
            btnNext.text = T.s(lang, "save")

            val sb = StringBuilder()
            for (i in 0 until 4) {
                sb.append(T.s(lang, keys[i])).append("\n")
                sb.append(if (answers[i].isBlank()) "—" else answers[i]).append("\n\n")
            }
            tvSummary.text = sb.toString()
        }
    }

    private fun next() {
        if (step < 4) {
            answers[step] = etAnswer.text.toString().trim()
            step++
            render()
            return
        }
        saveEntry()
    }

    private fun saveEntry() {
        val date = if (selectedDate.isNotBlank()) selectedDate
                   else SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val e = Entry(0, date, prefs.lang, answers[0], answers[1], answers[2], answers[3], prefs.template)
        db.save(e)
        val saved = db.byDate(date) ?: e
        try {
            PdfMaker.make(this, saved)
            Toast.makeText(this, T.s(prefs.lang, "saved"), Toast.LENGTH_LONG).show()
        } catch (ex: Exception) {
            Toast.makeText(this, "Saved, PDF failed", Toast.LENGTH_LONG).show()
        }
        editDate = null
        selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        showDateChip()
        step = 0
        answers.fill("")
        render()
    }

    private fun listen() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, T.locale(prefs.lang))
            putExtra(RecognizerIntent.EXTRA_PROMPT, tvStep.text)
        }
        try {
            startActivityForResult(i, 11)
        } catch (ex: Exception) {
            Toast.makeText(this, "No speech service on this phone", Toast.LENGTH_SHORT).show()
        }
    }

    private fun speak() {
        val text = if (step < 4) etAnswer.text.toString() else tvSummary.text.toString()
        if (text.isBlank()) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "note")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 11 && resultCode == RESULT_OK) {
            val said = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: ""
            val cur = etAnswer.text.toString()
            etAnswer.setText(if (cur.isBlank()) said else "$cur $said")
            etAnswer.setSelection(etAnswer.text.length)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val tag = T.locale(prefs.lang)
            tts?.language = Locale(tag.substringBefore("-"), tag.substringAfter("-"))
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
