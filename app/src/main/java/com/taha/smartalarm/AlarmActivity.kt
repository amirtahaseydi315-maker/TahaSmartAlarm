package com.taha.smartalarm

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.util.Locale

class AlarmActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var spoken = false
    private lateinit var spokenText: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val person = intent.getStringExtra("person") ?: "دوست من"
        val message = intent.getStringExtra("message") ?: "وقت بیدار شدنه"
        spokenText = "$person! $message"
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(28, 30, 28, 30); setBackgroundColor(0xFF10152B.toInt())
        }
        val title = TextView(this).apply {
            text = "⏰  $person"; textSize = 32f; gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
        }
        val body = TextView(this).apply {
            text = message; textSize = 23f; gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt()); setPadding(0, 28, 0, 28)
        }
        val stop = Button(this).apply { text = "خاموش کردن آلارم"; setOnClickListener { tts?.stop(); finish() } }
        layout.addView(title); layout.addView(body); layout.addView(stop)
        setContentView(layout)
        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS && !spoken) {
            spoken = true
            val result = tts?.setLanguage(Locale("fa", "IR"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.getDefault()
            }
            tts?.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, "taha_alarm_voice")
        }
    }

    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
