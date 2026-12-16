package com.example.korycs360projecttwo;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;

public class SMSReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Check if sending SMS reminders is not granted. Permission
	// may have been revoked after alarm was created, so check again
	// at delivery time.
        if (context.checkSelfPermission(Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Create an intent to pass the event details. The scheduler places the values in
	// the intent so the receiver can use the reminder without querying the database or UI
        String eventName = intent.getStringExtra("eventName");
        String eventDate = intent.getStringExtra("eventDate");
        String eventTime = intent.getStringExtra("eventTime");
        String phoneNumber = intent.getStringExtra("phoneNumber");

        // Ensure that SMS are not sent if phone number is not provided
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return;
        }

        // Send text message about the event reminder
        String message = "Event Reminder:" + eventName + " is scheduled for" + eventDate + " at " + eventTime + ".";
        SmsManager smsManager = SmsManager.getDefault();
        smsManager.sendTextMessage(phoneNumber, null, message, null, null);
    }
}
