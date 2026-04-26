package com.build.nutriai.util

import android.content.Context
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * A utility to handle audio feedback using system sounds.
 * This avoids build errors when raw resource files are not yet present.
 */
object SoundManager {

    fun playClick(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK)
    }

    fun playSuccess(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        // Use a distinct system sound for success if possible, or multiple clicks
        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
    }

    fun playAiDone(context: Context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_SPACEBAR)
    }
}
