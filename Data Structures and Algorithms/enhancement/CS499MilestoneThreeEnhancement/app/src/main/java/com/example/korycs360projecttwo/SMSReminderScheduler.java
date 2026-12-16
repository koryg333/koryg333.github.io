package com.example.korycs360projecttwo;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class SMSReminderScheduler {

    // Schedule reminder function
    public static void scheduleReminder(Context context, Event event) {
        // Check if sending SMS permission is not granted
        if (context.checkSelfPermission(Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Set phone number to provided phone number. Scheduler reads the destination,
	// without it there is no valid recipient
        String phoneNumber = context.getSharedPreferences("sms_preferences", Context.MODE_PRIVATE).getString("phone_number", "");

        // Check if phone number is empty
        if (phoneNumber.isEmpty()) {
            return;
        }

        // Set event's date and time to event's date and time
        LocalDateTime eventDateTime = LocalDateTime.of(event.getDate(), event.getTime());

        // Set reminder time to the event's time
	// AlarmManager API expects an absolute epoch-millisecond trigger time
        LocalDateTime reminderTime = eventDateTime.minusMinutes(1);

        // Set the trigger time to the event's time.
	// AlarmManager expects an absolute epoch-millisecond trigger time
        long triggerTime = reminderTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

        // Ensure that the app does not send reminder after an event has already passed, nor allow
	// creating an alarm for reminder time already passed
        if (triggerTime <= System.currentTimeMillis()) {
            return;
        }

        // Allow reminders to send after the app is closed. AlarmManager owns the scheduled work,
	// so reminder is not dependent on the fragment being opened.
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // Create an intent to trigger the receiver and pass the event details
        Intent intent = new Intent(context, SMSReminderReceiver.class);

        intent.putExtra("phoneNumber", phoneNumber);
        intent.putExtra("eventId",event.getId());
        intent.putExtra("eventName",event.getEventName());
        intent.putExtra("eventDate",TypeConversion.fromLocalDate(event.getDate()));
        intent.putExtra("eventTime",TypeConversion.fromLocalTime(event.getTime()));

	// Use event ID as the request code so each event has its own alarm
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, event.getId(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Create a pending intent to wrap the intent allowing the app to send it later
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
    }

    // Cancel the reminder and ensure the notification is not sent after app is closed
    public static void cancelReminder (Context context, Event event) {
	// Find and cancel event's pending broadcast using the same identity used during scheduling
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, SMSReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, event.getId(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        alarmManager.cancel(pendingIntent);
    }
}
