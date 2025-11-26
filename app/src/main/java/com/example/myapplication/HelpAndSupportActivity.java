package com.example.myapplication;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.view.ViewGroup.LayoutParams;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.content.Context;

public class HelpAndSupportActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        int paddingPx = dpToPx(this, 16);
        linearLayout.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
        linearLayout.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Add sections
        addSection(linearLayout, "Help & Support – NFCine App", true, 24);
        addParagraph(linearLayout, "Welcome to the NFCine Help Center! This section will guide you through setting up and using your NFCine app and pillbox to stay on top of your medication schedule.");

        addSection(linearLayout, "Getting Started", true, 20);
        addSection(linearLayout, "What is NFCine?", true, 18);
        addParagraph(linearLayout, "NFCine is a smart medication reminder system. Using NFC (Near-Field Communication), it links your phone with the NFCine pillbox to help you acknowledge your medication intake when alarms go off.");

        addSection(linearLayout, "How to Enable NFC on Your Phone", true, 20);
        addSection(linearLayout, "Quick Settings", true, 18);
        addParagraph(linearLayout, "Swipe down from the top of your screen.\n\nLook for the NFC icon (looks like \"N\" or \"NFC\").\n\nTap to turn it ON.");

        addSection(linearLayout, "Phone Settings", true, 18);
        addParagraph(linearLayout, "Open Settings.\n\nSearch for “NFC.”\n\nTap and enable it.\n\nTip: NFC setting locations may vary by phone model.");

        addSection(linearLayout, "Installing the NFCine App", true, 20);
        addParagraph(linearLayout, "Open the Google Play Store.\n\nSearch for “NFCine.”\n\nTap Install.\n\nAfter installation, tap Open or find the app on your home screen.");

        addSection(linearLayout, "Setting Medication Alarms", true, 20);
        addParagraph(linearLayout, "Launch the NFCine app.\n\nGrant any permissions (e.g., notifications).\n\nGo to the “Set Alarms” section.\n\nTap Add Alarm (+).\n\nEnter the medication name and alarm time.\n\nTap Save.");

        addSection(linearLayout, "Using the NFC Pillbox", true, 20);
        addParagraph(linearLayout, "When the alarm rings:\nUnlock your phone.\n\nTap the back of your phone to the center of the NFCine pillbox (logo area).\n\nWait for confirmation (vibration/message).\n\nThe alarm should stop, and your medication is marked as taken.");

        addSection(linearLayout, "Troubleshooting", true, 20);
        addSection(linearLayout, "NFC Not Working?", true, 18);
        addParagraph(linearLayout, "Make sure NFC is ON.\n\nTap the center of the pillbox.\n\nRemove thick phone cases.\n\nRestart your phone if needed.");

        addSection(linearLayout, "Alarm Not Ringing?", true, 18);
        addParagraph(linearLayout, "Ensure notifications & sound are on.\n\nAvoid Do Not Disturb mode unless configured.");

        addSection(linearLayout, "App Glitching?", true, 18);
        addParagraph(linearLayout, "Update to the latest version.\n\nTry closing or reinstalling the app.");

        addSection(linearLayout, "Important Notes", true, 20);
        addParagraph(linearLayout, "NFCine does not dispense medication—only confirms interaction.\n\nAlways double-check your dosage and timing.\n\nKeep devices clean and undamaged.\n\nContact customer support for further help.");

        scrollView.addView(linearLayout);
        setContentView(scrollView);
    }

    private void addSection(LinearLayout parent, String text, boolean bold, int textSizeSp) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        tv.setTypeface(null, bold ? Typeface.BOLD : Typeface.NORMAL);
        tv.setPadding(0, dpToPx(this, 12), 0, dpToPx(this, 4));
        parent.addView(tv);
    }

    private void addParagraph(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setTypeface(null, Typeface.NORMAL);
        tv.setPadding(0, 0, 0, dpToPx(this, 12));
        parent.addView(tv);
    }

    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
}
