package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class PillHistoryAdapter extends ArrayAdapter<PillHistoryItem> {
    private Context context;
    private List<PillHistoryItem> pillHistoryList;

    public PillHistoryAdapter(Context context, List<PillHistoryItem> pillHistoryList) {
        super(context, 0, pillHistoryList);
        this.context = context;
        this.pillHistoryList = pillHistoryList;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        PillHistoryItem pillHistoryItem = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_pill_history, parent, false);
        }

        TextView pillNameTextView = convertView.findViewById(R.id.pillNameTextView);
        TextView dateTakenTextView = convertView.findViewById(R.id.dateTakenTextView);

        pillNameTextView.setText(pillHistoryItem.getPillName());
        dateTakenTextView.setText(pillHistoryItem.getDateTaken());

        return convertView;
    }
}