package com.sachin.dailynote

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class VoiceInput(private val ctx: Context) {

    private var recognizer: SpeechRecognizer? = null
    private var wantListening = false
    private var langTag = "gu-IN"

    var onPartial: ((String) -> Unit)? = null
    var onFinal: ((String) -> Unit)? = null
    var onLevel: ((Float) -> Unit)? = null
    var onStopped: (() -> Unit)? = null

    val isListening: Boolean get() = wantListening

    private fun build(): SpeechRecognizer {
        val r = SpeechRecognizer.createSpeechRecognizer(ctx)
        r.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                onLevel?.invoke(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) { restart() }
            override fun onResults(results: Bundle?) {
                val t = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!t.isNullOrBlank()) onFinal?.invoke(t)
                restart()
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val t = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!t.isNullOrBlank()) onPartial?.invoke(t)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        return r
    }

    /** keeps the microphone open until stop() is called */
    private fun restart() {
        if (!wantListening) { onStopped?.invoke(); return }
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = build()
        recognizer?.startListening(intent())
    }

    private fun intent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 10000)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 10000)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 20000)
    }

    fun start(lang: String) {
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) return
        langTag = lang
        wantListening = true
        recognizer?.destroy()
        recognizer = build()
        recognizer?.startListening(intent())
    }

    fun stop() {
        wantListening = false
        recognizer?.stopListening()
        onStopped?.invoke()
    }

    fun destroy() {
        wantListening = false
        recognizer?.destroy()
        recognizer = null
    }
}
