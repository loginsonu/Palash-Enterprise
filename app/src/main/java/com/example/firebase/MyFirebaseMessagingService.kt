package com.example.firebase

import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log

import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

import com.example.MainActivity
import com.example.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage


class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {

        private const val TAG = "FCM"

        /*
         * ============================================================
         * NOTIFICATION CHANNELS
         * ============================================================
         *
         * NEW_ORDER
         * -> Uses custom sound
         *
         * CHALLAN_GENERATED
         * FINAL_SUBMITTED
         * BILL_GENERATED
         * -> Uses Android default notification sound
         */

        private const val CUSTOM_CHANNEL_ID =
            "orders_custom_v4"

        private const val DEFAULT_CHANNEL_ID =
            "orders_default_v1"

        private const val CUSTOM_CHANNEL_NAME =
            "New Order Notifications"

        private const val DEFAULT_CHANNEL_NAME =
            "Order Updates"
    }


    // ================================================================
    // FCM TOKEN
    // ================================================================

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d(
            TAG,
            "FCM Token: $token"
        )

        /*
         * TODO:
         *
         * Send this new token to your ASP.NET Core backend.
         *
         * This is important because Firebase can generate
         * a new token at any time.
         */
    }


    // ================================================================
    // RECEIVE FCM MESSAGE
    // ================================================================

    override fun onMessageReceived(
        remoteMessage: RemoteMessage
    ) {
        super.onMessageReceived(remoteMessage)

        /*
         * We are using DATA-ONLY FCM messages.
         */

        Log.d(
            TAG,
            "FCM data received: ${remoteMessage.data}"
        )

        val data = remoteMessage.data

        val type = data["type"]
        val orderNo = data["orderNo"]
        val supplierId = data["supplierId"]


        Log.d(
            TAG,
            "FCM type=$type, orderNo=$orderNo, supplierId=$supplierId"
        )


        when (type) {

            // ========================================================
            // NEW ORDER
            // ========================================================

            "NEW_ORDER" -> {

                /*
                 * Notify DashboardViewModel.
                 *
                 * Dashboard can refresh its data when it receives
                 * this event.
                 */

                orderNo?.let {
                    DashboardEventBus.notifyNewOrder(it)
                }


                /*
                 * NEW_ORDER uses custom notification sound.
                 */

                showOrderNotification(
                    type = type,
                    orderNo = orderNo,
                    supplierId = supplierId
                )
            }


            // ========================================================
            // CHALLAN GENERATED
            // ========================================================

            "CHALLAN_GENERATED" -> {

                /*
                 * Uses Android DEFAULT notification sound.
                 */

                showOrderNotification(
                    type = type,
                    orderNo = orderNo,
                    supplierId = supplierId
                )
            }


            // ========================================================
            // FINAL SUBMITTED
            // ========================================================

            "FINAL_SUBMITTED" -> {

                /*
                 * Uses Android DEFAULT notification sound.
                 */

                showOrderNotification(
                    type = type,
                    orderNo = orderNo,
                    supplierId = supplierId
                )
            }


            // ========================================================
            // BILL GENERATED
            // ========================================================

            "BILL_GENERATED" -> {

                /*
                 * Uses Android DEFAULT notification sound.
                 */

                showOrderNotification(
                    type = type,
                    orderNo = orderNo,
                    supplierId = supplierId
                )
            }


            // ========================================================
            // UNKNOWN TYPE
            // ========================================================

            else -> {

                Log.d(
                    TAG,
                    "Unknown FCM type: $type"
                )
            }
        }
    }


    // ================================================================
    // SHOW NOTIFICATION
    // ================================================================

    private fun showOrderNotification(
        type: String?,
        orderNo: String?,
        supplierId: String?
    ) {

        /*
         * Select notification channel based on notification type.
         *
         * NEW_ORDER
         * -> Custom sound
         *
         * Everything else
         * -> Android default sound
         */

        val channelId =
            if (type == "NEW_ORDER") {
                CUSTOM_CHANNEL_ID
            } else {
                DEFAULT_CHANNEL_ID
            }


        /*
         * Make sure both channels exist.
         */

        createNotificationChannels()


        // ============================================================
        // INTENT
        // ============================================================

        val intent =
            Intent(
                this,
                MainActivity::class.java
            ).apply {

                putExtra(
                    "notificationType",
                    type
                )

                putExtra(
                    "orderNo",
                    orderNo
                )

                putExtra(
                    "supplierId",
                    supplierId
                )


                flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
            }


        // ============================================================
        // PENDING INTENT
        // ============================================================

        /*
         * Unique PendingIntent for each order.
         */

        val requestCode =
            orderNo?.hashCode()
                ?: System.currentTimeMillis().toInt()


        val pendingIntent =
            PendingIntent.getActivity(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )


        // ============================================================
        // NOTIFICATION TITLE
        // ============================================================

        val notificationTitle =
            when (type) {

                "NEW_ORDER" ->
                    "New Order Received"

                "CHALLAN_GENERATED" ->
                    "Challan Generated"

                "FINAL_SUBMITTED" ->
                    "Final Submitted"

                "BILL_GENERATED" ->
                    "Bill Generated"

                else ->
                    "Order Update"
            }


        // ============================================================
        // NOTIFICATION MESSAGE
        // ============================================================

        val notificationText =
            when (type) {

                "NEW_ORDER" ->
                    "New order $orderNo has been received."

                "CHALLAN_GENERATED" ->
                    "Challan has been generated for order $orderNo."

                "FINAL_SUBMITTED" ->
                    "Order $orderNo has been finally submitted."

                "BILL_GENERATED" ->
                    "Bill has been generated for order $orderNo."

                else ->
                    "Order $orderNo has been updated."
            }


        /*
         * Start programmatically controlled custom sound for NEW_ORDER.
         * Sound plays up to 15 seconds or until stopped by user action (tap or swipe).
         */
        if (type == "NEW_ORDER") {
            SoundManager.startSound(this, 15000L)
        }


        // ============================================================
        // BUILD NOTIFICATION
        // ============================================================

        /*
         * Delete intent triggered when notification is swiped away / dismissed.
         */
        val deleteIntent = Intent(this, NotificationDismissReceiver::class.java)
        val deletePendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            deleteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder =
            NotificationCompat.Builder(
                this,
                channelId
            )
                .setSmallIcon(
                    R.drawable.palash_notificationpng
                )
                .setContentTitle(
                    notificationTitle
                )
                .setContentText(
                    notificationText
                )
                .setPriority(
                    NotificationCompat.PRIORITY_HIGH
                )
                .setAutoCancel(true)
                .setDeleteIntent(deletePendingIntent)


        /*
         * IMPORTANT:
         *
         * If the app is in the foreground:
         * -> Don't attach PendingIntent.
         *
         * If the app is in background/closed:
         * -> Attach PendingIntent so tapping notification
         *    opens MainActivity.
         */

        if (!isAppInForeground()) {

            notificationBuilder.setContentIntent(
                pendingIntent
            )
        }


        val notification =
            notificationBuilder.build()


        // ============================================================
        // NOTIFICATION ID
        // ============================================================

        /*
         * Same order gets the same notification ID.
         *
         * If you want every event to create a separate notification,
         * we can change this later.
         */

        val notificationId =
            orderNo?.hashCode()
                ?: System.currentTimeMillis().toInt()


        // ============================================================
        // ANDROID 13+ NOTIFICATION PERMISSION
        // ============================================================

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                Log.w(
                    TAG,
                    "POST_NOTIFICATIONS permission not granted"
                )

                return
            }
        }


        // ============================================================
        // SHOW NOTIFICATION
        // ============================================================

        NotificationManagerCompat
            .from(this)
            .notify(
                notificationId,
                notification
            )


        Log.d(
            TAG,
            "Notification shown. type=$type, orderNo=$orderNo"
        )
    }


    // ================================================================
    // CREATE NOTIFICATION CHANNELS
    // ================================================================

    private fun createNotificationChannels() {

        /*
         * Notification channels were introduced in Android 8.0.
         */

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val notificationManager =
                getSystemService(
                    Context.NOTIFICATION_SERVICE
                ) as NotificationManager


            // ========================================================
            // CUSTOM SOUND CHANNEL (Controlled by SoundManager)
            // ========================================================

            val customChannel =
                NotificationChannel(
                    CUSTOM_CHANNEL_ID,
                    CUSTOM_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {

                    description =
                        "Notifications for new orders"


                    /*
                     * Sound is played programmatically via SoundManager (MediaPlayer)
                     * for precise duration control (10-15s) and action-based stopping.
                     */

                    setSound(
                        null,
                        null
                    )
                }


            // ========================================================
            // DEFAULT SOUND CHANNEL
            // ========================================================

            val defaultChannel =
                NotificationChannel(
                    DEFAULT_CHANNEL_ID,
                    DEFAULT_CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {

                    description =
                        "Notifications for order updates"


                    /*
                     * DO NOT call setSound() here.
                     *
                     * Android will use the default notification sound.
                     */
                }


            // ========================================================
            // REGISTER CHANNELS
            // ========================================================

            notificationManager.createNotificationChannel(
                customChannel
            )

            notificationManager.createNotificationChannel(
                defaultChannel
            )


            Log.d(
                TAG,
                "Notification channels created"
            )
        }
    }


    // ================================================================
    // CHECK APP FOREGROUND
    // ================================================================

    private fun isAppInForeground(): Boolean {

        val activityManager =
            getSystemService(
                Context.ACTIVITY_SERVICE
            ) as ActivityManager


        val appProcesses =
            activityManager.runningAppProcesses
                ?: return false


        val packageName =
            applicationContext.packageName


        return appProcesses.any { processInfo ->

            processInfo.processName == packageName &&
                    processInfo.importance ==
                    ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
        }
    }
}