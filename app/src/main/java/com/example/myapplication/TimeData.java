package com.example.myapplication;

public class TimeData {
    private String time; // Format: HH:mm

    // Empty constructor (needed for Firestore)
    public TimeData() {}

    // Constructor to set time
    public TimeData(String time) {
        this.time = time;
    }

    // Getter method
    public String getTime() {
        return time;
    }

    // Setter method (optional)
    public void setTime(String time) {
        this.time = time;
    }
}