package com.example.myapplication;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.List;

public class AlarmAdapter extends ArrayAdapter<AlarmItem> {
    private Context context;
    private List<AlarmItem> alarms;
    private FirebaseFirestore db;
    private MainActivity mainActivity;

    public AlarmAdapter(Context context, List<AlarmItem> alarms, MainActivity mainActivity) {
        super(context, 0, alarms);
        this.context = context;
        this.alarms = alarms;
        this.db = FirebaseFirestore.getInstance();
        this.mainActivity = mainActivity;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        AlarmItem alarm = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_alarm, parent, false);
        }

        TextView alarmText = convertView.findViewById(R.id.alarmText);
        Button deleteBtn = convertView.findViewById(R.id.deleteButton);
        TextView successCheck = convertView.findViewById(R.id.successCheck);

        alarmText.setText(alarm.getFormatted());

        // Show/hide success check based on used status
        successCheck.setVisibility(alarm.isUsed() ? View.VISIBLE : View.GONE);

        deleteBtn.setOnClickListener(v -> {
            // Delete from Firestore
            db.collection("alarms").document(alarm.documentId).delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Alarm deleted!", Toast.LENGTH_SHORT).show();
                        mainActivity.cancelAlarm(alarm.hour, alarm.minute); // cancel real alarm
                    });
        });

        convertView.setOnClickListener(v -> {
            if (alarm.isUsed) {
                new android.app.AlertDialog.Builder(context)
                        .setTitle("Reuse Alarm")
                        .setMessage("Do you want to reuse this alarm? It will be set for " + alarm.duration + " hour(s) from now.")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            try {
                                // Get current time
                                Calendar calendar = Calendar.getInstance();
                                int durationHours = Integer.parseInt(alarm.duration);

                                // Add duration to current time
                                calendar.add(Calendar.HOUR_OF_DAY, durationHours);

                                int newHour = calendar.get(Calendar.HOUR_OF_DAY);
                                int newMinute = calendar.get(Calendar.MINUTE);

                                // Update the alarm item with the new time and reset isUsed
                                alarm.hour = newHour;
                                alarm.minute = newMinute;
                                alarm.setUsed(false);

                                // Save the new time and used status back to Firestore
                                db.collection("alarms").document(alarm.documentId)
                                        .update(
                                                "hour", newHour,
                                                "minute", newMinute,
                                                "used", false
                                        )
                                        .addOnSuccessListener(aVoid -> {
                                            String timeStr = String.format("%02d:%02d", newHour, newMinute);
                                            Toast.makeText(context, "Alarm rescheduled for " + timeStr, Toast.LENGTH_SHORT).show();
                                            // Pass the documentId as the fifth argument
                                            mainActivity.scheduleAlarm(newHour, newMinute, alarm.reason, alarm.duration, alarm.documentId);
                                            showRescheduledAlarmNotification(newHour, newMinute);
                                            notifyDataSetChanged();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(context, "Failed to reschedule alarm", Toast.LENGTH_SHORT).show();
                                        });
                            } catch (NumberFormatException e) {
                                Toast.makeText(context, "Invalid duration format", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            } else {
                Toast.makeText(context, "This alarm hasn't been used yet.", Toast.LENGTH_SHORT).show();
            }
        });
        return convertView;
    }

    private void showRescheduledAlarmNotification(int newHour, int newMinute) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "alarm_channel",
                    "Alarm Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }

        String timeStr = String.format("%02d:%02d", newHour, newMinute);
        Notification notification = new NotificationCompat.Builder(context, "alarm_channel")
                .setContentTitle("Alarm Rescheduled")
                .setContentText("Your alarm has been rescheduled for " + timeStr)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build();

        notificationManager.notify(1001, notification);
    }
}

