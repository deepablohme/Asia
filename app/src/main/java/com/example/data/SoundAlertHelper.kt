package com.example.data

import android.content.Context
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SoundAlertHelper {
    private const val TAG = "SoundAlert"

    suspend fun playChatAlert(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
                kotlinx.coroutines.delay(260L)
                tone.release()
            } catch (e: Exception) {
                Log.w(TAG, "ToneGenerator fallback: ${e.message}")
                try {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    if (uri != null) {
                        val ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)
                        ringtone?.play()
                    }
                } catch (inner: Exception) {
                    Log.w(TAG, "Notification sound unavailable: ${inner.message}")
                }
            }
        }
    }
}
