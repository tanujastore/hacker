package com.example.ui

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log

class SoundSynthesizer {

    private var toneGenerator: ToneGenerator? = null
    var isMuted: Boolean = false

    init {
        try {
            // Using STREAM_MUSIC or STREAM_SYSTEM for synthetic hacking beeps.
            // Volume level set to 70 out of 100
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 75)
        } catch (e: Exception) {
            Log.e("SoundSynthesizer", "Could not initialize ToneGenerator", e)
        }
    }

    /**
     * Plays a very short, high-fidelity keyboard type click sound wave.
     */
    fun playTypeTick() {
        if (isMuted) return
        try {
            // High frequency short duration beep creates a crisp mechanical toggle sounds
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
        } catch (e: Exception) {
            Log.e("SoundSynthesizer", "Error playing click", e)
        }
    }

    /**
     * Plays a short notification chirp sound for popup prompts or progress milestones.
     */
    fun playNotificationBeep() {
        if (isMuted) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 80)
        } catch (e: Exception) {
            Log.e("SoundSynthesizer", "Error playing notification beep", e)
        }
    }

    /**
     * Dual action alerts - ACCESS GRANTED.
     */
    fun playAccessSuccessChime() {
        if (isMuted) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 180)
        } catch (e: Exception) {
            Log.e("SoundSynthesizer", "Error playing success chime", e)
        }
    }

    /**
     * Buzz tone representing warnings, fires, or intrusion alerts.
     */
    fun playWarningAlarm() {
        if (isMuted) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 280)
        } catch (e: Exception) {
            Log.e("SoundSynthesizer", "Error playing warning alarm", e)
        }
    }

    /**
     * Releases system resources.
     */
    fun release() {
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            Log.e("SoundSynthesizer", "Error releasing sound resources", e)
        }
    }
}
