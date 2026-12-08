package com.sachin.dailynote

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class OnboardingActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private var hour = 16
    private var minute = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        prefs = Prefs(this)

        val langs = arrayOf("ગુજરાતી", "हिन्दी", "English")
        val codes = arrayOf("gu", "hi", "en")
        val rg = findViewById<RadioGroup>(R.id.langGroup)
        for (i in langs.indices) {
            val rb = RadioButton(this)
            rb.text = langs[i]
            rb.id = 1000 + i
            rg.addView(rb)
            if (codes[i] == prefs.lang) rb.isChecked = true
        }

        val timeBtn = findViewById<Button>(R.id.btnTime)
        timeBtn.text = String.format("%02d:%02d", hour, minute)
        timeBtn.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                hour = h; minute = m
                timeBtn.text = String.format("%02d:%02d", h, m)
            }, hour, minute, true).show()
        }

        val sp = findViewById<Spinner>(R.id.tplSpinner)
        sp.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            arrayOf("Morning Post", "Grid Notebook", "Ledger")
        )

        findViewById<Button>(R.id.btnStart).setOnClickListener {
            val idx = rg.checkedRadioButtonId - 1000
            prefs.lang = if (idx in codes.indices) codes[idx] else "gu"
            prefs.hour = hour
            prefs.minute = minute
            prefs.template = sp.selectedItemPosition
            prefs.onboarded = true
            AlarmScheduler.schedule(this)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
