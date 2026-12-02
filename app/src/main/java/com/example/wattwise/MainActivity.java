package com.example.wattwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner monthSpinner;
    Spinner yearSpinner;

    EditText unitsInput;

    SeekBar rebateSeekBar;

    TextView rebateValue;
    TextView totalChargesText;
    TextView finalCostText;

    Button calculateButton;
    Button historyButton;
    Button aboutButton;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    int bottomPadding = (int) (48 * getResources()
                            .getDisplayMetrics().density);

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom + bottomPadding
                    );

                    return insets;
                }
        );


        databaseHelper = new DatabaseHelper(this);

        monthSpinner = findViewById(R.id.monthSpinner);
        yearSpinner = findViewById(R.id.yearSpinner);

        unitsInput = findViewById(R.id.unitsInput);

        rebateSeekBar = findViewById(R.id.rebateSeekBar);
        rebateValue = findViewById(R.id.rebateValue);

        totalChargesText = findViewById(R.id.totalChargesText);
        finalCostText = findViewById(R.id.finalCostText);

        calculateButton = findViewById(R.id.calculateButton);
        historyButton = findViewById(R.id.historyButton);
        aboutButton = findViewById(R.id.aboutButton);

        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                months
        ) {
            @Override
            public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent) {

                TextView textView = (TextView) super.getView(
                        position, convertView, parent
                );

                textView.setTextColor(0xFFFFFFFF);
                textView.setTextSize(16);

                return textView;
            }

            @Override
            public View getDropDownView(
                    int position,
                    View convertView,
                    ViewGroup parent) {

                TextView textView = (TextView) super.getDropDownView(
                        position, convertView, parent
                );

                textView.setTextColor(0xFF1E293B);

                return textView;
            }
        };

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        monthSpinner.setAdapter(monthAdapter);

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);

        String[] years = new String[16];

        for (int i = 0; i < years.length; i++) {
            years[i] = String.valueOf(2020 + i);
        }

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                years
        ) {
            @Override
            public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent) {

                TextView textView = (TextView) super.getView(
                        position, convertView, parent
                );

                textView.setTextColor(0xFFFFFFFF);
                textView.setTextSize(16);

                return textView;
            }

            @Override
            public View getDropDownView(
                    int position,
                    View convertView,
                    ViewGroup parent) {

                TextView textView = (TextView) super.getDropDownView(
                        position, convertView, parent
                );

                textView.setTextColor(0xFF1E293B);

                return textView;
            }
        };

        yearAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        yearSpinner.setAdapter(yearAdapter);

        int currentYearPosition = currentYear - 2020;

        if (currentYearPosition >= 0 && currentYearPosition < years.length) {
            yearSpinner.setSelection(currentYearPosition);
        }

        rebateSeekBar.setMax(5);

        rebateSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebateValue.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        calculateButton.setOnClickListener(v -> calculateBill());

        historyButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        aboutButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }

    private void calculateBill() {

        String unitsText = unitsInput.getText().toString().trim();

        if (unitsText.isEmpty()) {

            unitsInput.setError("Please enter electricity usage");
            unitsInput.requestFocus();
            return;
        }

        int units;

        try {

            units = Integer.parseInt(unitsText);

        } catch (NumberFormatException e) {

            unitsInput.setError("Please enter a valid number");
            unitsInput.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {

            unitsInput.setError(
                    "Usage must be between 1 and 1000 kWh"
            );

            unitsInput.requestFocus();
            return;
        }

        String month = monthSpinner.getSelectedItem().toString();

        int year = Integer.parseInt(
                yearSpinner.getSelectedItem().toString()
        );

        if (databaseHelper.billExists(month, year)) {

            new AlertDialog.Builder(this)
                    .setTitle("Bill Already Exists")
                    .setMessage(
                            "A bill for " + month + " " + year
                                    + " has already been saved.\n\n"
                                    + "To change the existing bill, please go to "
                                    + "Bill History and select "
                                    + month + " " + year
                                    + " to edit its information."
                    )
                    .setPositiveButton("Go to Bill History", (dialog, which) -> {

                        Intent intent = new Intent(
                                MainActivity.this,
                                HistoryActivity.class
                        );

                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", (dialog, which) ->
                            dialog.dismiss()
                    )
                    .show();

            return;
        }

        double totalCharges;

        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        int rebate = rebateSeekBar.getProgress();

        double finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        saveAndDisplayBill(
                month,
                year,
                units,
                totalCharges,
                rebate,
                finalCost
        );
    }

    private void saveAndDisplayBill(
            String month,
            int year,
            int units,
            double totalCharges,
            int rebate,
            double finalCost) {

        long result = databaseHelper.saveBill(
                month,
                year,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (result != -1) {

            totalChargesText.setText(
                    String.format(Locale.US, "RM %.2f", totalCharges)
            );

            finalCostText.setText(
                    String.format(Locale.US, "RM %.2f", finalCost)
            );

            Toast.makeText(
                    this,
                    month + " " + year + " bill saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Unable to save bill. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}