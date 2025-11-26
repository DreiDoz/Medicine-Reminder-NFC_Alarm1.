package com.example.myapplication;
public class AlarmItem {
    public int hour;
    public int minute;
    public String reason;
    public String duration;
    public String documentId;
    public boolean isUsed;

    public AlarmItem(int hour, int minute, String reason, String duration, String documentId) {
        this.hour = hour;
        this.minute = minute;
        this.reason = reason;
        this.duration = duration;
        this.documentId = documentId;
        this.isUsed = false;
    }

    // Getters and setters
    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }

    public String getFormatted() {
        String usedStatus = isUsed ? " ✅ Used" : "";
        return String.format("⏰ %02d:%02d - %s (Duration: %s hr)%s",
                hour, minute, reason, duration, usedStatus);
    }

    public String getFormattedTime() {
        return String.format("%02d:%02d", hour, minute);
    }
}
