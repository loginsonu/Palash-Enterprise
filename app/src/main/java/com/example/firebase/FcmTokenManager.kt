package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.data.repository.SupplierStore
import com.google.firebase.messaging.FirebaseMessaging

object FcmTokenManager {

    private const val TAG = "FCM"

    fun getToken(
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        FirebaseMessaging
            .getInstance()
            .token
            .addOnSuccessListener { token ->

                Log.d(
                    TAG,
                    "FCM Token: $token"
                )

                onSuccess(token)
            }
            .addOnFailureListener { exception ->

                Log.e(
                    TAG,
                    "Failed to get FCM token",
                    exception
                )

                onFailure(exception)
            }
    }

    fun deleteToken(
        onSuccess: () -> Unit = {},
        onFailure: (Exception) -> Unit = {}
    ) {

        FirebaseMessaging
            .getInstance()
            .deleteToken()
            .addOnSuccessListener {

                Log.d(
                    TAG,
                    "FCM token deleted successfully"
                )

                onSuccess()
            }
            .addOnFailureListener { exception ->

                Log.e(
                    TAG,
                    "Failed to delete FCM token",
                    exception
                )

                onFailure(exception)
            }
    }
}