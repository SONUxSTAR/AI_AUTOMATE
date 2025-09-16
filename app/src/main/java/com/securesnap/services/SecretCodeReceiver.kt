package com.securesnap.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.securesnap.ui.main.MainActivity

class SecretCodeReceiver : BroadcastReceiver() {
    private val TAG = "SecretCodeReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.provider.Telephony.SECRET_CODE") {
            Log.d(TAG, "Secret code dialed. Launching SecureSnap.")
            val launchIntent = Intent(context, MainActivity::class.java)
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        }
    }
}
