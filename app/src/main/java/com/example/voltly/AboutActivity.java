package com.example.voltly;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Html;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    Button backAboutButton;
    Button howToUseButton;
    TextView githubLinkText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        backAboutButton = findViewById(R.id.backAboutButton);
        howToUseButton = findViewById(R.id.howToUseButton);
        githubLinkText = findViewById(R.id.githubLinkText);

        backAboutButton.setOnClickListener(v -> finish());

        githubLinkText.setText(Html.fromHtml(
                "<u>View GitHub Repository</u>",
                Html.FROM_HTML_MODE_LEGACY
        ));

        githubLinkText.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/jasminehanani/Voltly")
            );
            startActivity(intent);
        });

        howToUseButton.setOnClickListener(v -> showHowToUseDialog());
    }

    private void showHowToUseDialog() {
        String instructions =
                "<b>Dashboard</b><br>" +
                        "View your electricity usage and saved bill summary.<br><br>" +

                        "<b>Calculator</b><br>" +
                        "Select the billing month and year, enter your electricity usage in kWh, choose a rebate percentage, and tap Calculate Bill.<br><br>" +

                        "<b>Bill History</b><br>" +
                        "View your saved bills, filter records by year, and select a bill to see its details. You can also edit or delete saved records.<br><br>" +

                        "<b>Bill Details</b><br>" +
                        "View the electricity usage, total charges, rebate, final cost and record information for a saved bill.<br><br>" +

                        "<b>About</b><br>" +
                        "View the application information, student profile, electricity tariff rates and usage instructions.";

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("How to Use Voltly")
                .setMessage(Html.fromHtml(
                        instructions,
                        Html.FROM_HTML_MODE_LEGACY
                ))
                .setPositiveButton("Got it", (dialogInterface, which) -> dialogInterface.dismiss())
                .create();

        dialog.show();
    }
}