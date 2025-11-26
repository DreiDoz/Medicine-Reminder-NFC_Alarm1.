package com.example.myapplication;


import static com.example.myapplication.AlarmReceiver.stopAlarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import android.app.AlarmManager;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.CollectionReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;

public class    MainActivity extends AppCompatActivity {

    private TextView clockText;

    private ListView alarmListView;
    private Button setAlarmButton;
    private FirebaseFirestore db;
    private AlarmManager alarmManager;
    private final Handler handler = new Handler();
    private CollectionReference alarmsRef;
    private NfcAdapter nfcAdapter;
    private ArrayList<AlarmItem> alarmList = new ArrayList<>();
    private AlarmAdapter adapter;
    private PendingIntent pendingIntent;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        clockText = findViewById(R.id.clockText);
        setAlarmButton = findViewById(R.id.saveTimeButton);
        alarmListView = findViewById(R.id.alarmListView);
        adapter = new AlarmAdapter(this, alarmList, this);
        alarmListView.setAdapter(adapter);
        Button showHistoryButton = findViewById(R.id.showHistoryButton);
        db = FirebaseFirestore.getInstance();
        alarmsRef = db.collection("alarms");
        alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        nfcAdapter = NfcAdapter.getDefaultAdapter(this);


        pendingIntent = PendingIntent.getActivity(
                this, 0,
                new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_MUTABLE
        );// Use FLAG_IMMUTABLE on older APIs


        updateClock();  // Start updating clock
        listenForAlarms(); // Listen for real-time changes in alarms

        if (nfcAdapter == null) {
            Toast.makeText(this, "NFC is not supported on this device", Toast.LENGTH_LONG).show();
        }
        setAlarmButton.setOnClickListener(v -> showAlarmDialog());

        // Add click listener for Show History button
        showHistoryButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PillHistoryActivity.class);
            startActivity(intent);
        });

        Button helpSupportButton = findViewById(R.id.helpSupportButton);
        helpSupportButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HelpAndSupportActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (NfcAdapter.ACTION_TECH_DISCOVERED.equals(intent.getAction()) ||
                NfcAdapter.ACTION_NDEF_DISCOVERED.equals(intent.getAction()) ||
                NfcAdapter.ACTION_TAG_DISCOVERED.equals(intent.getAction())) {

            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                stopAlarm();
                Toast.makeText(this, "Alarm Stopped via NFC!", Toast.LENGTH_SHORT).show();

                // Find and mark the currently triggered alarm as used
                if (AlarmReceiver.triggeredHour != -1 && AlarmReceiver.triggeredMinute != -1) {
                    for (AlarmItem alarm : alarmList) {
                        if (alarm.hour == AlarmReceiver.triggeredHour &&
                                alarm.minute == AlarmReceiver.triggeredMinute) {
                            // Update Firestore
                            db.collection("alarms")
                                    .document(alarm.documentId)
                                    .update("used", true)
                                    .addOnSuccessListener(aVoid -> {
                                        alarm.setUsed(true);
                                        adapter.notifyDataSetChanged();
                                    });
                            break;
                        }
                    }
                }
            }
        }
    }


    private void showSuccessCheck() {
        for (int i = 0; i < alarmListView.getChildCount(); i++) {
            View itemView = alarmListView.getChildAt(i);
            ImageView successCheck = itemView.findViewById(R.id.successCheck);
            if (successCheck != null) {
                successCheck.setVisibility(View.VISIBLE);
            }
        }
    }

    // Updates the clock every second
    private void updateClock() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a", Locale.getDefault());
                String currentTime = sdf.format(new Date());
                clockText.setText(currentTime);
                handler.postDelayed(this, 1000); // Update every second
            }
        });
    }

    private void showAlarmDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Set an Alarm");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_set_alarm, null);
        builder.setView(dialogView);

        EditText reasonInput = dialogView.findViewById(R.id.etReason);
        EditText durationInput = dialogView.findViewById(R.id.etDuration);
        Button timePickerButton = dialogView.findViewById(R.id.btnPickTime);

        final int[] selectedHour = {0};
        final int[] selectedMinute = {0};

        timePickerButton.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(MainActivity.this,
                    (TimePicker view, int hourOfDay, int minutes) -> {
                        selectedHour[0] = hourOfDay;
                        selectedMinute[0] = minutes;
                        Calendar cal = Calendar.getInstance();
                        cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        cal.set(Calendar.MINUTE, minutes);
                        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                        String formattedTime = timeFormat.format(cal.getTime());
                        timePickerButton.setText(formattedTime);
                    }, hour, minute, false);
            timePickerDialog.show();
        });

        builder.setPositiveButton("Set Alarm", (dialog, which) -> {
            String reason = reasonInput.getText().toString();
            String duration = durationInput.getText().toString();
            if (selectedHour[0] == 0 && selectedMinute[0] == 0) {
                Toast.makeText(MainActivity.this, "Please pick a time!", Toast.LENGTH_SHORT).show();
                return;
            }
            setAlarm(selectedHour[0], selectedMinute[0], reason);
            saveAlarmToFirestore(selectedHour[0], selectedMinute[0], reason, duration);

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                if (!alarmManager.canScheduleExactAlarms()) {
                    Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(intent);
                }
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null) {
            Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this, 0, intent, PendingIntent.FLAG_MUTABLE
            );
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, null, null);
        }
    }

    private void setAlarm(int hour, int minute, String reason) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // Create notification channel for alarms
        createAlarmChannel();

        // Create intent for alarm receiver
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("reason", reason);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(

                this, hour * 100 + minute, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (!nfcAdapter.isEnabled()) {
            Toast.makeText(this, "Please enable NFC in settings", Toast.LENGTH_LONG).show();
            startActivity(new Intent(android.provider.Settings.ACTION_NFC_SETTINGS));
        }

        if (alarmManager != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    Toast.makeText(this, "Enable 'Alarms & Reminders' in App Settings!", Toast.LENGTH_LONG).show();
                }
            }
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String formattedTime = timeFormat.format(cal.getTime());
            Toast.makeText(this, "✅ Alarm Set for " + formattedTime, Toast.LENGTH_SHORT).show();
        }
    }


    private void createAlarmChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "alarm_channel",
                    "Alarms",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Alarm notifications");
            channel.enableLights(true);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{1000, 1000, 1000, 1000});
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .build());

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }


    private void saveAlarmToFirestore(int hour, int minute, String reason, String duration) {
        Map<String, Object> alarmData = new HashMap<>();
        alarmData.put("hour", hour);
        alarmData.put("minute", minute);
        alarmData.put("reason", reason);
        alarmData.put("duration", duration);
        alarmData.put("used", false); // Add used status

        alarmsRef.add(alarmData)
                .addOnSuccessListener(documentReference -> {
                    String docId = documentReference.getId();
                    // Schedule alarm with document ID
                    scheduleAlarm(hour, minute, reason, duration, docId);
                    Toast.makeText(MainActivity.this, "Alarm saved!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(MainActivity.this, "Failed to save alarm.", Toast.LENGTH_SHORT).show());
    }


    // 🔄 Real-time Firestore updates
    private void listenForAlarms() {
        alarmsRef.addSnapshotListener((snapshots, e) -> {
            if (e != null) {
                Toast.makeText(MainActivity.this, "Error loading alarms.", Toast.LENGTH_SHORT).show();
                return;
            }

            alarmList.clear();

            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                int hour = doc.getLong("hour").intValue();
                int minute = doc.getLong("minute").intValue();
                String reason = doc.getString("reason");
                String duration = doc.getString("duration");
                String documentId = doc.getId();
                Boolean used = doc.getBoolean("used");

                AlarmItem alarmItem = new AlarmItem(hour, minute, reason, duration, documentId);
                if (used != null) {
                    alarmItem.setUsed(used);
                }
                alarmList.add(alarmItem);
            }

            adapter.notifyDataSetChanged();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcAdapter != null) {
            nfcAdapter.disableForegroundDispatch(this);
        }
    }

    public void cancelAlarm(int hour, int minute) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, hour * 100 + minute, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }


    public void scheduleAlarm(int hour, int minute, String reason, String duration, String documentId) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("reason", reason);
        intent.putExtra("duration", duration);
        if (documentId != null) {
            intent.putExtra("documentId", documentId);
        }

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                (hour * 60 + minute),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    Intent settingsIntent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(settingsIntent);
                    return;
                }
            }
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
            String timeStr = String.format("%02d:%02d", hour, minute);
            Toast.makeText(this, "✅ Alarm Set for " + timeStr, Toast.LENGTH_SHORT).show();
        }
    }
}

