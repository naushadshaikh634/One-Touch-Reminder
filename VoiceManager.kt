package com.onetouchreminder.app.services

import android.content.Context
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.*

class VoiceManager(context: Context) {
    private val context = context
    private val tts = TextToSpeech(context) { status ->
        if (status == TextToSpeech.SUCCESS) {
            isTextToSpeechReady = true
        }
    }

    private var isTextToSpeechReady = false
    private val _voiceState = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val voiceState: StateFlow<VoiceState> = _voiceState

    private val languageMap = mapOf(
        "hi" to Locale("hi", "IN"),
        "mr" to Locale("mr", "IN"),
        "en" to Locale.ENGLISH,
        "ta" to Locale("ta", "IN"),
        "te" to Locale("te", "IN"),
        "kn" to Locale("kn", "IN"),
        "ml" to Locale("ml", "IN"),
        "bn" to Locale("bn", "IN"),
        "gu" to Locale("gu", "IN"),
        "pa" to Locale("pa", "IN")
    )

    init {
        setupTextToSpeech()
    }

    private fun setupTextToSpeech() {
        tts.setOnUtteranceProgressListener(object : TextToSpeech.OnUtteranceProgressListener() {
            override fun onStart(utteranceId: String) {
                _voiceState.value = VoiceState.Speaking
            }

            override fun onDone(utteranceId: String) {
                _voiceState.value = VoiceState.Idle
            }

            override fun onError(utteranceId: String) {
                _voiceState.value = VoiceState.Error("Text-to-Speech error")
            }
        })
    }

    fun speakReminder(text: String, language: String = "hi") {
        if (!isTextToSpeechReady) return

        val locale = languageMap[language] ?: Locale("hi", "IN")
        tts.language = locale

        // Set voice parameters
        tts.setPitch(1.0f)
        tts.setSpeechRate(0.9f) // Slightly slower for clarity

        val utteranceId = "reminder_${System.currentTimeMillis()}"
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        if (tts.isSpeaking) {
            tts.stop()
        }
        _voiceState.value = VoiceState.Idle
    }

    fun pauseSpeaking() {
        if (tts.isSpeaking) {
            tts.playSilentUtterance(1000, TextToSpeech.QUEUE_ADD, "pause")
        }
    }

    fun resumeSpeaking(text: String, language: String = "hi") {
        speakReminder(text, language)
    }

    fun shutdown() {
        if (tts.isSpeaking) {
            tts.stop()
        }
        tts.shutdown()
    }
}

sealed class VoiceState {
    object Idle : VoiceState()
    object Speaking : VoiceState()
    data class Error(val message: String) : VoiceState()
}

// Date/Time Parsing for Indian Languages
class DateTimeParser {
    fun parseIndianLanguageDateTime(input: String, language: String): Long? {
        val normalizedInput = normalizeIndianInput(input, language)
        return parseDateTimeFromNormalizedText(normalizedInput)
    }

    private fun normalizeIndianInput(input: String, language: String): String {
        return when (language) {
            "hi" -> parseHindi(input)
            "mr" -> parseMarathi(input)
            "ta" -> parseTamil(input)
            "te" -> parseTelugu(input)
            else -> parseEnglish(input)
        }
    }

    private fun parseHindi(text: String): String {
        // Convert Hindi numerals and time references
        var result = text
            .replace("कल", "tomorrow")
            .replace("आज", "today")
            .replace("अगले हफ्ते", "next week")
            .replace("बजे", "")
            .replace("सुबह", "morning")
            .replace("दोपहर", "afternoon")
            .replace("शाम", "evening")
            .replace("रात", "night")
            .replace("एक", "1")
            .replace("दो", "2")
            .replace("तीन", "3")
            .replace("चार", "4")
            .replace("पाँच", "5")
            .replace("छह", "6")
            .replace("सात", "7")
            .replace("आठ", "8")
            .replace("नौ", "9")
            .replace("दस", "10")
        return result
    }

    private fun parseMarathi(text: String): String {
        var result = text
            .replace("उद्या", "tomorrow")
            .replace("आज", "today")
            .replace("पुढच्या आठवड्यात", "next week")
            .replace("वाजता", "")
            .replace("सकाळ", "morning")
            .replace("दुपार", "afternoon")
            .replace("संध्या", "evening")
            .replace("रात्र", "night")
        return result
    }

    private fun parseTamil(text: String): String {
        var result = text
            .replace("நாளை", "tomorrow")
            .replace("இன்று", "today")
            .replace("அடுத்த வாரம்", "next week")
            .replace("மணிக்கு", "")
        return result
    }

    private fun parseTelugu(text: String): String {
        var result = text
            .replace("రేపు", "tomorrow")
            .replace("ఈ రోజు", "today")
            .replace("తర్వాత", "after")
        return result
    }

    private fun parseEnglish(text: String): String {
        return text.lowercase()
    }

    private fun parseDateTimeFromNormalizedText(text: String): Long? {
        val calendar = Calendar.getInstance()

        // Parse relative times
        when {
            text.contains("tomorrow") -> calendar.add(Calendar.DAY_OF_MONTH, 1)
            text.contains("today") -> {} // No change
            text.contains("next week") -> calendar.add(Calendar.DAY_OF_MONTH, 7)
            text.contains("next month") -> calendar.add(Calendar.MONTH, 1)
        }

        // Parse specific times (simplified pattern matching)
        val timePattern = Regex("""(\d{1,2})\s*(?:am|pm)?""")
        val match = timePattern.find(text)
        if (match != null) {
            val hour = match.groupValues[1].toIntOrNull() ?: return null
            
            if (text.contains("pm") && hour != 12) {
                calendar.set(Calendar.HOUR_OF_DAY, hour + 12)
            } else if (text.contains("am") && hour == 12) {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
            } else {
                calendar.set(Calendar.HOUR_OF_DAY, hour)
            }
            
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            
            return calendar.timeInMillis
        }

        return null
    }
}
