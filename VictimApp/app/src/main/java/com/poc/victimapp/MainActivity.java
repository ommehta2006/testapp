package com.poc.victimapp;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView textView = new TextView(this);
        textView.setText("Victim App - Used for testing archival vulnerability\n\n" +
                "This app will be:\n" +
                "1. Installed with InstallerApp as installer\n" +
                "2. Archived\n" +
                "3. Unarchived via AttackerApp\n\n" +
                "If vulnerability exists, unarchival will succeed\n" +
                "even after InstallerApp's permissions are revoked.");
        textView.setPadding(50, 50, 50, 50);
        textView.setTextSize(16);

        setContentView(textView);
    }
}
