package com.example.firebase

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.R

/**
 * Singleton manager to play custom notification sound for a controlled duration
 * (e.g. 10 to 15 seconds) or until stopped by user interaction.
 */
object SoundManager {

    private const val TAG = "SoundManager"
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var stopRunnable: Runnable? = null

    /**
     * Starts playing custom sound in loop for specified duration (default 15 seconds).
     */
    @Synchronized
    fun startSound(context: Context, durationMs: Long = 15000L) {
        // Stop any active playback first
        stopSound()

        try {
            mediaPlayer = MediaPlayer.create(
                context.applicationContext,
                R.raw.new_order_received_master
            )?.apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                isLooping = true
                start()
            }

            Log.d(TAG, "Custom sound playback started for max duration: ${durationMs}ms")

            // Schedule auto-stop after durationMs
            stopRunnable = Runnable {
                Log.d(TAG, "Max playback duration reached ($durationMs ms), stopping sound.")
                stopSound()
            }
            stopRunnable?.let { handler.postDelayed(it, durationMs) }

        } catch (e: Exception) {
            Log.e(TAG, "Error starting custom sound playback", e)
        }
    }

    /**
     * Stops sound playback immediately and clears timers.
     */
    @Synchronized
    fun stopSound() {
        stopRunnable?.let { handler.removeCallbacks(it) }
        stopRunnable = null

        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping MediaPlayer", e)
            } finally {
                player.release()
            }
        }
        mediaPlayer = null
        Log.d(TAG, "Sound playback stopped and MediaPlayer released.")
    }
}
