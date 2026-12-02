package com.example.callblocker.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telecom.TelecomManager
import android.telephony.TelephonyManager
import com.example.callblocker.data.CallBlockerRepository
import com.example.callblocker.model.BlockedCallLog

class CallBlockerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                val incomingNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: ""
                val decodedNumber = Uri.decode(incomingNumber)
                val repository = CallBlockerRepository(context)
                val (shouldBlock, reason, label) = repository.shouldBlockCall(decodedNumber)

                if (shouldBlock) {
                    val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                    if (telecomManager != null) {
                        try {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                telecomManager.endCall()
                            }
                        } catch (e: SecurityException) {
                            e.printStackTrace()
                        }
                    }

                    val displayNum = if (decodedNumber.isBlank()) "Private / Hidden" else decodedNumber

                    repository.addBlockedLog(
                        BlockedCallLog(
                            id = System.currentTimeMillis().toString(),
                            number = displayNum,
                            timestamp = System.currentTimeMillis(),
                            reason = reason,
                            label = label
                        )
                    )

                    NotificationHelper.showBlockedCallNotification(
                        context,
                        displayNum,
                        reason
                    )
                }
            }
        }
    }
}
