package com.example.callblocker.service

import android.net.Uri
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.annotation.RequiresApi
import com.example.callblocker.data.CallBlockerRepository
import com.example.callblocker.model.BlockedCallLog
import com.example.callblocker.model.RejectionMode

@RequiresApi(Build.VERSION_CODES.Q)
class CallScreeningServiceImpl : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            return
        }

        val rawNumber = extractPhoneNumber(callDetails)
        val repository = CallBlockerRepository(applicationContext)
        val (shouldBlock, reason, label) = repository.shouldBlockCall(rawNumber)

        val responseBuilder = CallResponse.Builder()

        if (shouldBlock) {
            val settings = repository.getSettings()
            if (settings.rejectionMode == RejectionMode.SILENT_MUTE) {
                responseBuilder
                    .setDisallowCall(false)
                    .setRejectCall(false)
                    .setSilenceCall(true)
                    .setSkipNotification(true)
                    .setSkipCallLog(false)
            } else {
                responseBuilder
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSilenceCall(true)
                    .setSkipNotification(true)
                    .setSkipCallLog(false)
            }

            val displayNum = if (rawNumber.isBlank()) "Private / Hidden" else rawNumber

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
                applicationContext,
                displayNum,
                reason
            )
        } else {
            responseBuilder
                .setDisallowCall(false)
                .setRejectCall(false)
                .setSilenceCall(false)
                .setSkipNotification(false)
                .setSkipCallLog(false)
        }

        respondToCall(callDetails, responseBuilder.build())
    }

    private fun extractPhoneNumber(callDetails: Call.Details): String {
        val handle = callDetails.handle
        if (handle != null) {
            val ssp = handle.schemeSpecificPart
            if (!ssp.isNullOrBlank()) {
                return Uri.decode(ssp)
            }
            val str = handle.toString()
            if (str.startsWith("tel:", ignoreCase = true)) {
                return Uri.decode(str.substring(4))
            }
        }

        val gatewayAddress = callDetails.gatewayInfo?.gatewayAddress
        if (gatewayAddress != null) {
            val ssp = gatewayAddress.schemeSpecificPart
            if (!ssp.isNullOrBlank()) {
                return Uri.decode(ssp)
            }
        }

        val extras = callDetails.intentExtras
        if (extras != null) {
            val incomingAddr = extras.getString("android.telecom.extra.INCOMING_CALL_ADDRESS")
                ?: extras.getString("incoming_number")
                ?: extras.getString("android.intent.extra.PHONE_NUMBER")
            if (!incomingAddr.isNullOrBlank()) {
                return Uri.decode(incomingAddr)
            }
        }

        return ""
    }
}
