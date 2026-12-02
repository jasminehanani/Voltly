package com.example.wattwise;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditBillActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    TextView editMonthText;
    EditText editUnitsInput;
    SeekBar editRebateSeekBar;
    TextView editRebateValue;

    Button saveChangesButton;
    Button cancelEditButton;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_bill);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        databaseHelper = new DatabaseHelper(this);

        editMonthText = findViewById(R.id.editMonthText);
        editUnitsInput = findViewById(R.id.editUnitsInput);
        editRebateSeekBar = findViewById(R.id.editRebateSeekBar);
        editRebateValue = findViewById(R.id.editRebateValue);

        saveChangesButton = findViewById(R.id.saveChangesButton);
        cancelEditButton = findViewById(R.id.cancelEditButton);

        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {

            Toast.makeText(
                    this,
                    "Unable to find the selected bill.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        editRebateSeekBar.setMax(5);

        editRebateSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        editRebateValue.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        loadBillForEditing();

        saveChangesButton.setOnClickListener(v -> saveChanges());

        cancelEditButton.setOnClickListener(v -> finish());
    }

    private void loadBillForEditing() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            try {

                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    int year = cursor.getInt(
                            cursor.getColumnIndexOrThrow("year")
                    );

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow("units")
                    );

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow("rebate")
                    );

                    editMonthText.setText(month + " " + year);

                    editUnitsInput.setText(String.valueOf(units));

                    editRebateSeekBar.setProgress(rebate);

                    editRebateValue.setText(rebate + "%");

                } else {

                    Toast.makeText(
                            this,
                            "Bill record not found.",
                            Toast.LENGTH_LONG
                    ).show();

                    finish();
                }

            } finally {
                cursor.close();
            }

        } else {

            Toast.makeText(
                    this,
                    "Unable to retrieve bill information.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
        }
    }

    private double calculateCharges(int units) {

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

        return totalCharges;
    }

    private void saveChanges() {

        String unitsText = editUnitsInput.getText().toString().trim();

        if (unitsText.isEmpty()) {

            editUnitsInput.setError(
                    "Please enter electricity usage"
            );

            editUnitsInput.requestFocus();
            return;
        }

        int units;

        try {

            units = Integer.parseInt(unitsText);

        } catch (NumberFormatException e) {

            editUnitsInput.setError(
                    "Please enter a valid number"
            );

            editUnitsInput.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {

            editUnitsInput.setError(
                    "Usage must be between 1 and 1000 kWh"
            );

            editUnitsInput.requestFocus();
            return;
        }

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor == null) {

            Toast.makeText(
                    this,
                    "Unable to retrieve bill information.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String month;
        int year;

        try {

            if (!cursor.moveToFirst()) {

                Toast.makeText(
                        this,
                        "Bill record not found.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month")
            );

            year = cursor.getInt(
                    cursor.getColumnIndexOrThrow("year")
            );

        } finally {
            cursor.close();
        }

        int rebate = editRebateSeekBar.getProgress();

        double totalCharges = calculateCharges(units);

        double finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        int result = databaseHelper.updateBill(
                billId,
                month,
                year,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        if (result > 0) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to update bill. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}