package com.example.firebase

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * BroadcastReceiver triggered when user swipes away / dismisses the notification.
 */
class NotificationDismissReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("NotificationDismissReceiver", "Notification dismissed by user. Stopping sound.")
        SoundManager.stopSound()
    }
}
