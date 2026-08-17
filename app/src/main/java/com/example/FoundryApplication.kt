package com.example

import android.app.Application
import android.util.Log
import com.onesignal.OneSignal
import com.onesignal.debug.LogLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FoundryApplication : Application() {

    companion object {
        private const val TAG = "FoundryApplication"
        // OneSignal App ID
        const val ONESIGNAL_APP_ID = "a063ac39-042c-445b-adf4-7806f366c1d7"
    }

    override fun onCreate() {
        super.onCreate()

        try {
            // Silence internal OneSignal logging to prevent noise in logcat
            OneSignal.Debug.logLevel = LogLevel.NONE
            OneSignal.Debug.alertLevel = LogLevel.NONE

            // Initialize OneSignal with Application context
            OneSignal.initWithContext(this, ONESIGNAL_APP_ID)
            Log.i(TAG, "OneSignal initialized successfully")

            // Prompt user for push notification permission (Android 13+)
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    OneSignal.Notifications.requestPermission(true)
                } catch (e: Exception) {
                    Log.w(TAG, "Could not prompt for notification permissions: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "OneSignal initialization error", e)
        }
    }
}
