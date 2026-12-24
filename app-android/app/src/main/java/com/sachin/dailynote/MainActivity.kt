package com.sachin.dailynote

import android.Manifest
import android.app.DatePickerDialog
import android.view.View
import android.widget.LinearLayout
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: Prefs
    private lateinit var db: NoteDb
    private var tts: TextToSpeech? = null
    private lateinit var voice: VoiceInput
    private lateinit var voicePanel: LinearLayout
    private lateinit var micBtn: Button
    private lateinit var bars: Array<View>

    private val keys = arrayOf("q_main", "q_idea", "q_joke", "q_extra")
    private val answers = arrayOf("", "", "", "")
    private var step = 0
    private var editDate: String? = null

    private lateinit var tvDate: TextView
    private lateinit var tvPickDate: TextView
    private lateinit var tvPanchang: TextView
    private lateinit var tvTemplate: TextView
    private var selectedDate: String = ""
    private var photoPath: String = ""
    private var voiceBase: String = ""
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
        Panchang.load(this)
        Festivals.load(this)

        if (!prefs.onboarded) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        tvDate = findViewById(R.id.tvDate)
        tvPickDate = findViewById(R.id.tvPickDate)
        tvPanchang = findViewById(R.id.tvPanchang)
        tvTemplate = findViewById(R.id.tvTemplate)
        tvTemplate.setOnClickListener { startActivity(Intent(this, TemplatePreviewActivity::class.java)) }
        tvStep = findViewById(R.id.tvStep)
        etAnswer = findViewById(R.id.etAnswer)
        tvSummary = findViewById(R.id.tvSummary)
        dots = findViewById(R.id.dots)
        btnNext = findViewById(R.id.btnNext)
        btnBack = findViewById(R.id.btnBack)
        btnSkip = findViewById(R.id.btnSkip)

        editDate = intent.getStringExtra("edit_date")
        val pick = intent.getStringExtra("pick_date")
        if (editDate != null) {
            db.byDate(editDate!!)?.let { e ->
                answers[0] = e.main; answers[1] = e.idea
                answers[2] = e.joke; answers[3] = e.extra
                photoPath = e.photo
            }
        }

        tvDate.text = SimpleDateFormat("d MMMM", Locale.ENGLISH).format(Date())

        selectedDate = editDate ?: pick ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        showDateChip()
        tvPickDate.setOnClickListener { pickDate() }
        findViewById<TextView>(R.id.btnPhoto).setOnClickListener {
            val i = Intent(Intent.ACTION_GET_CONTENT)
            i.type = "image/*"
            startActivityForResult(i, 41)
        }
        findViewById<TextView>(R.id.btnNoDate).setOnClickListener {
            selectedDate = if (selectedDate.isBlank()) todayStr() else ""
            showDateChip()
        }
        findViewById<TextView>(R.id.btnCalendar).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }

        tts = TextToSpeech(this, this)

        voicePanel = findViewById(R.id.voicePanel)
        micBtn = findViewById(R.id.btnMic)
        bars = arrayOf(
            findViewById(R.id.bar1), findViewById(R.id.bar2), findViewById(R.id.bar3),
            findViewById(R.id.bar4), findViewById(R.id.bar5)
        )
        voice = VoiceInput(this).apply {
            onPartial = { t ->
                val sep = if (voiceBase.isBlank()) "" else "\n"
                etAnswer.setText(voiceBase + sep + t)
                etAnswer.setSelection(etAnswer.text.length)
            }
            onFinal = { t ->
                val fixed = VoiceCommands.apply(t)
                val sep = if (voiceBase.isBlank()) "" else "\n"
                etAnswer.setText(voiceBase + sep + fixed)
                etAnswer.setSelection(etAnswer.text.length)
            }
            onLevel = { lv -> bars.forEachIndexed { i, v ->
                val h = (6 + lv * 22 * (0.5f + 0.5f * ((i * 37) % 10) / 10f)).toInt()
                v.layoutParams = v.layoutParams.apply { height = (h * resources.displayMetrics.density).toInt() }
                v.requestLayout()
            } }
            onStopped = { voicePanel.visibility = View.GONE; micBtn.text = "🎤" }
        }

        setupInk()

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
        askUseOldFolder()
        askFindOldFolder()
    }

    private fun showTemplateName() {
        val i = prefs.template.coerceIn(0, Presets.list.size - 1)
        tvTemplate.text = "Template: " + Presets.list[i].name
    }

    private fun todayStr(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun showDateChip() {
        if (selectedDate.isBlank()) {
            tvPickDate.text = "  વગર તારીખ  "
            tvPanchang.text = ""
            showTemplateName()
            return
        }
        val f = try {
            val inF = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outF = SimpleDateFormat("EEE, d MMM", Locale.ENGLISH)
            outF.format(inF.parse(selectedDate) ?: Date())
        } catch (e: Exception) { selectedDate }
        tvPickDate.text = "  " + f + "  "
        val sp = Festivals.nameOrPadvo(selectedDate)
        tvPanchang.text = Panchang.line(selectedDate) + (if (sp != null) "\nખાસ દિવસ: $sp" else "")
        showTemplateName()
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

    private fun askUseOldFolder() {
        if (prefs.folderUri.isBlank()) return
        if (db.count() > 0) return
        if (!Backup.hasBackup(this)) return
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Old notes found")
            .setMessage("Your earlier Daily Note folder is still here. Bring those notes into this app?")
            .setPositiveButton("Yes, use them") { _, _ ->
                val n = Backup.import(this)
                Toast.makeText(this, "$n notes restored", Toast.LENGTH_LONG).show()
                render()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun askFindOldFolder() {
        if (prefs.folderUri.isNotBlank()) return
        if (db.count() > 0) return
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Old notes?")
            .setMessage("If you saved notes before, pick the Daily Note folder once and they will come back.")
            .setPositiveButton("Pick folder") { _, _ ->
                val i = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(i, 51)
            }
            .setNegativeButton("Not now", null)
            .show()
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
                   else "nodate-" + System.currentTimeMillis()
        val e = Entry(0, date, prefs.lang, answers[0], answers[1], answers[2], answers[3], prefs.template, photoPath)
        try {
            if (editDate != null && editDate != date) db.delete(editDate!!)
            db.save(e)
        } catch (ex: Exception) {
            Toast.makeText(this, "Could not save: " + ex.message, Toast.LENGTH_LONG).show()
            return
        }
        val saved = db.byDate(date) ?: e
        try {
            PdfMaker.make(this, saved)
            try { Backup.export(this) } catch (e: Exception) { }
            try { MonthPdf.export(this, date) } catch (e: Exception) { }
            Toast.makeText(this, T.s(prefs.lang, "saved"), Toast.LENGTH_LONG).show()
            if (!date.startsWith("nodate-")) {
                startActivity(Intent(this, PdfViewerActivity::class.java).putExtra("date", date))
            }
        } catch (ex: Exception) {
            Toast.makeText(this, "Saved, PDF failed", Toast.LENGTH_LONG).show()
        }
        editDate = null
        photoPath = ""
        selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        showDateChip()
        step = 0
        answers.fill("")
        render()
    }

    private fun listen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 9)
            return
        }
        if (voice.isListening) { voice.stop(); return }
        voicePanel.visibility = View.VISIBLE
        micBtn.text = "■"
        voiceBase = etAnswer.text.toString()
        voice.start(T.locale(prefs.lang))
    }

    private fun setupInk() {
        val chips = arrayOf(
            R.id.inkBlue to "#1B2A6B",
            R.id.inkRed to "#B91C1C",
            R.id.inkBlack to "#111111"
        )
        fun refresh() {
            val on = prefs.ink.split(",").filter { it.isNotBlank() }
            chips.forEach { (id, hex) ->
                val v = findViewById<TextView>(id)
                v.alpha = if (on.contains(hex)) 1f else 0.35f
            }
        }
        chips.forEach { (id, hex) ->
            findViewById<TextView>(id).setOnClickListener {
                val cur = prefs.ink.split(",").filter { it.isNotBlank() }.toMutableList()
                if (cur.contains(hex)) { if (cur.size > 1) cur.remove(hex) } else cur.add(hex)
                prefs.ink = cur.joinToString(",")
                refresh()
            }
        }
        refresh()
    }

    private fun speak() {
        val text = if (step < 4) etAnswer.text.toString() else tvSummary.text.toString()
        if (text.isBlank()) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "note")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 51 && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri != null) {
                Backup.takePermission(this, uri)
                if (Backup.hasBackup(this)) {
                    val n = Backup.import(this)
                    Toast.makeText(this, if (n > 0) "$n notes restored" else "No notes inside that backup", Toast.LENGTH_LONG).show()
                    render()
                } else {
                    Toast.makeText(this, "No backup found in that folder", Toast.LENGTH_LONG).show()
                }
            }
        }
        if (requestCode == 41 && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri != null) {
                try {
                    val dir = java.io.File(filesDir, "photos")
                    if (!dir.exists()) dir.mkdirs()
                    val f = java.io.File(dir, "photo_" + System.currentTimeMillis() + ".jpg")
                    contentResolver.openInputStream(uri)?.use { inp ->
                        f.outputStream().use { out -> inp.copyTo(out) }
                    }
                    photoPath = f.absolutePath
                    Toast.makeText(this, "Photo added", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Photo failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val tag = T.locale(prefs.lang)
            tts?.language = Locale(tag.substringBefore("-"), tag.substringAfter("-"))
        }
    }

    override fun onResume() {
        super.onResume()
        if (::tvTemplate.isInitialized) showTemplateName()
    }

    override fun onDestroy() {
        try { voice.destroy() } catch (e: Exception) { }
        tts?.shutdown()
        super.onDestroy()
    }
}
