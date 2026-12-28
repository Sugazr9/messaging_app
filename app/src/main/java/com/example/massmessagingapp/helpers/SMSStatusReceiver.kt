package com.example.massmessagingapp.helpers

import android.app.Activity
import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.telephony.SmsManager
import android.util.Log
import androidx.localbroadcastmanager.content.LocalBroadcastManager

class SMSStatusReceiver : BroadcastReceiver() {

    companion object {
        const val SMS_STATUS_ACTION = "com.example.massmessagingapp.SMS_STATUS"
        const val LOCAL_BROADCAST_MESSAGE = "message"
        const val LOCAL_BROADCAST_TYPE = "type"
    }

    override fun onReceive(context: Context, intent: Intent) {

        val action = intent?.action ?: return
        Log.d("SMSStatusReceiver", "Action: $action, Result: $resultCode")

        val splitAction = action.split("_")
        val contactId = splitAction.last().toIntOrNull() ?: return
        val messageId = splitAction[splitAction.size - 2]
        val errorMessage: String
        val type: String

        // Determine if this is a sent or delivery action
        if (action.startsWith(SMSHandler.SENT_ACTION)) {
            type = "sent"
            errorMessage = when (resultCode) {
                Activity.RESULT_OK -> "Sending: Message sent successfully."
                SmsManager.RESULT_ERROR_GENERIC_FAILURE -> "Sending SMS Error: Generic failure."
                SmsManager.RESULT_ERROR_NO_SERVICE -> "Sending SMS Error: No service."
                SmsManager.RESULT_ERROR_NULL_PDU -> "Sending SMS Error: Null PDU."
                SmsManager.RESULT_ERROR_RADIO_OFF -> "Sending SMS Error: Radio off."
                else -> "Sending SMS Error: Unknown error."
            }
//            if (contactId == "0" || contactId == "1") {
//                errorMessage = "SMS Error: Just testing sent errors"
//            }
            //errorMessage = "SMS Error: testing, testing, testing"
            //Log.d("SMSStatusReceiver", "SMS Sent new message: $errorMessage")
        } else if (action.startsWith(SMSHandler.DELIVERY_ACTION)){
            Log.d("SMSStatusReceiver", "SMS $messageId Delivered - Handling Delivery Action")
            type = "delivered"
            errorMessage = if (resultCode == Activity.RESULT_OK) {
                "Delivery: Message delivered successfully."
            } else {
                "Delivery SMS Error: Delivery failed."
            }
//            if (contactId == "2" || contactId == "1") {
//                errorMessage = "SMS Error: Just testing delivery errors"
//            }
//              errorMessage = "SMS Error: testing, testing"
//            Log.d("SMSStatusReceiver", "SMS Delivery new message: $errorMessage")
        } else {
            type = "unknown"
            errorMessage = "Unknown SMS Error: Unknown action received."
        }

        // Broadcast the result to the activity
        val broadcastIntent = Intent(SMS_STATUS_ACTION + "_${messageId}_${contactId}")
        broadcastIntent.putExtra(LOCAL_BROADCAST_MESSAGE, errorMessage)
        broadcastIntent.putExtra(LOCAL_BROADCAST_TYPE, type)
        LocalBroadcastManager.getInstance(context).sendBroadcast(broadcastIntent)

    }
}
