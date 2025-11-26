package com.example.myapplication;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AlarmReceiver extends BroadcastReceiver {

    public static MediaPlayer mediaPlayer;
    public static int triggeredHour = -1;
    public static int triggeredMinute = -1;

    @Override
    public void onReceive(Context context, Intent intent) {
        String reason = intent.getStringExtra("reason");
        String duration = intent.getStringExtra("duration");
        String documentId = intent.getStringExtra("documentId");

        // Save pill details to Firestore
        savePillToFirestore(reason, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

        Toast.makeText(context, "⏰ Alarm! " + reason, Toast.LENGTH_LONG).show();

        // Save the exact alarm time that was triggered
        Calendar calendar = Calendar.getInstance();
        triggeredHour = calendar.get(Calendar.HOUR_OF_DAY);
        triggeredMinute = calendar.get(Calendar.MINUTE);

        // Mark as used in Firestore if we have the document ID
        if (documentId != null) {
            FirebaseFirestore.getInstance()
                    .collection("alarms")
                    .document(documentId)
                    .update("used", true)
                    .addOnSuccessListener(aVoid -> {
                        // Successfully marked as used
                    })
                    .addOnFailureListener(e -> {
                        // Log the error but don't interrupt alarm functionality
                    });
        }

        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(context, R.raw.alarm_sound);
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        }

        String channelId = "alarm_channel_id";
        String channelName = "Alarm Channel";

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    channelName,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for Alarm Notifications");
            notificationManager.createNotificationChannel(channel);
        }

        String currentTime = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("⏰ Alarm: " + reason)
                .setContentText("Time: " + currentTime)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify(1, builder.build());
    }

    public static void savePillToFirestore(String pillName, String dateTaken) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> pillData = new HashMap<>();
        pillData.put("pillName", pillName);
        pillData.put("dateTaken", dateTaken);

        db.collection("pillHistory")
                .add(pillData)
                .addOnSuccessListener(documentReference -> {
                    // Successfully saved pill history
                })
                .addOnFailureListener(e -> {
                    // Handle the error
                });
    }

    public static void stopAlarm() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
