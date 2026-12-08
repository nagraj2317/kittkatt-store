package com.sachin.dailynote

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var prefs: Prefs
    private lateinit var db: NoteDb
    private var tts: TextToSpeech? = null

    private val keys = arrayOf("q_main", "q_idea", "q_joke", "q_extra")
    private val answers = arrayOf("", "", "", "")
    private var step = 0

    private lateinit var stepTitle: TextView
    private lateinit var answer: EditText
    private lateinit var summary: TextView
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

        stepTitle = findViewById(R.id.stepTitle)
        answer = findViewById(R.id.answer)
        summary = findViewById(R.id.summary)
        btnNext = findViewById(R.id.btnNext)
        btnBack = findViewById(R.id.btnBack)
        btnSkip = findViewById(R.id.btnSkip)

        tts = TextToSpeech(this, this)

        findViewById<Button>(R.id.btnMic).setOnClickListener { listen() }
        findViewById<Button>(R.id.btnSpeak).setOnClickListener { speak() }
        findViewById<Button>(R.id.btnArchive).setOnClickListener {
            startActivity(Intent(this, ArchiveActivity::class.java))
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnNext.setOnClickListener { next() }
        btnBack.setOnClickListener { if (step > 0) { step--; render() } }
        btnSkip.setOnClickListener {
            if (step < 4) { answers[step] = ""; step++; render() }
        }

        askNotificationPermission()
        AlarmScheduler.schedule(this)
        render()
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }
    }

    private fun render() {
        val lang = prefs.lang
        if (step < 4) {
            stepTitle.text = T.s(lang, keys[step])
            answer.visibility = EditText.VISIBLE
            answer.setText(answers[step])
            summary.visibility = TextView.GONE
            btnSkip.visibility = if (step == 0) Button.INVISIBLE else Button.VISIBLE
            btnNext.text = T.s(lang, "next")
            btnBack.visibility = if (step == 0) Button.INVISIBLE else Button.VISIBLE
        } else {
            stepTitle.text = T.s(lang, "review")
            answer.visibility = EditText.GONE
            summary.visibility = TextView.VISIBLE
            btnSkip.visibility = Button.INVISIBLE
            btnBack.visibility = Button.VISIBLE
            btnNext.text = T.s(lang, "save")

            val sb = StringBuilder()
            for (i in 0 until 4) {
                sb.append(T.s(lang, keys[i])).append("\n")
                sb.append(if (answers[i].isBlank()) "-" else answers[i]).append("\n\n")
            }
            summary.text = sb.toString()
        }
    }

    private fun next() {
        if (step < 4) {
            answers[step] = answer.text.toString().trim()
            step++
            render()
            return
        }
        saveEntry()
    }

    private fun saveEntry() {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val e = Entry(
            0, date, prefs.lang,
            answers[0], answers[1], answers[2], answers[3],
            prefs.template
        )
        db.save(e)
        val saved = db.byDate(date) ?: e
        try {
            val f = PdfMaker.make(this, saved)
            Toast.makeText(this, T.s(prefs.lang, "saved") + "\n" + f.name, Toast.LENGTH_LONG).show()
        } catch (ex: Exception) {
            Toast.makeText(this, "Saved. PDF failed: " + ex.message, Toast.LENGTH_LONG).show()
        }
        step = 0
        answers.fill("")
        render()
    }

    private fun listen() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, T.locale(prefs.lang))
            putExtra(RecognizerIntent.EXTRA_PROMPT, stepTitle.text)
        }
        try {
            startActivityForResult(i, 11)
        } catch (ex: Exception) {
            Toast.makeText(this, "No speech service on this phone", Toast.LENGTH_SHORT).show()
        }
    }

    private fun speak() {
        val text = if (step < 4) answer.text.toString() else summary.text.toString()
        if (text.isBlank()) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "note")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 11 && resultCode == RESULT_OK) {
            val list = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val said = list?.firstOrNull() ?: ""
            val cur = answer.text.toString()
            answer.setText(if (cur.isBlank()) said else "$cur $said")
            answer.setSelection(answer.text.length)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale(T.locale(prefs.lang).substringBefore("-"), T.locale(prefs.lang).substringAfter("-"))
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
