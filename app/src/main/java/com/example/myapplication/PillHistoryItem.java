package com.example.myapplication;


public class PillHistoryItem {
    private String pillName;
    private String dateTaken;

    public PillHistoryItem(String pillName, String dateTaken) {
        this.pillName = pillName;
        this.dateTaken = dateTaken;
    }

    public String getPillName() {
        return pillName;
    }

    public String getDateTaken() {
        return dateTaken;
    }
}
