package com.example.wattwise;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    TextView detailMonth;
    TextView detailUnits;
    TextView detailTotalCharges;
    TextView detailRebate;
    TextView detailFinalCost;
    TextView detailCreatedAt;
    TextView detailUpdatedAt;
    TextView detailUpdateCount;

    Button editBillButton;
    Button deleteBillButton;
    Button backToHistoryButton;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bills_details);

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

        detailMonth = findViewById(R.id.detailMonth);
        detailUnits = findViewById(R.id.detailUnits);
        detailTotalCharges = findViewById(R.id.detailTotalCharges);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinalCost = findViewById(R.id.detailFinalCost);
        detailCreatedAt = findViewById(R.id.detailCreatedAt);
        detailUpdatedAt = findViewById(R.id.detailUpdatedAt);
        detailUpdateCount = findViewById(R.id.detailUpdateCount);

        editBillButton = findViewById(R.id.editBillButton);
        deleteBillButton = findViewById(R.id.deleteBillButton);
        backToHistoryButton = findViewById(R.id.backToHistoryButton);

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

        backToHistoryButton.setOnClickListener(v -> finish());

        editBillButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("BILL_ID", billId);

            startActivity(intent);
        });

        deleteBillButton.setOnClickListener(v -> confirmDeleteBill());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBillDetails();
    }

    private void confirmDeleteBill() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage(
                        "Are you sure you want to delete the "
                                + detailMonth.getText().toString()
                                + " bill?\n\n"
                                + "This action cannot be undone."
                )
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteBill();
                })
                .show();
    }

    private void deleteBill() {

        int result = databaseHelper.deleteBill(billId);

        if (result > 0) {

            Toast.makeText(
                    this,
                    "Bill deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Unable to delete bill. Please try again.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getBillById(billId);

        if (cursor != null) {

            try {

                if (cursor.moveToFirst()) {

                    // Retrieve bill information
                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow("month")
                    );

                    int year = cursor.getInt(
                            cursor.getColumnIndexOrThrow("year")
                    );

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow("units")
                    );

                    double totalCharges = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("total_charges")
                    );

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow("rebate")
                    );

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow("final_cost")
                    );

                    long createdAt = cursor.getLong(
                            cursor.getColumnIndexOrThrow("created_at")
                    );

                    long updatedAt = cursor.getLong(
                            cursor.getColumnIndexOrThrow("updated_at")
                    );

                    int updateCount = cursor.getInt(
                            cursor.getColumnIndexOrThrow("update_count")
                    );

                    detailMonth.setText(month + " " + year);

                    detailUnits.setText(units + " kWh");

                    detailTotalCharges.setText(
                            String.format(
                                    Locale.US,
                                    "RM %.2f",
                                    totalCharges
                            )
                    );

                    detailRebate.setText(rebate + "%");

                    detailFinalCost.setText(
                            String.format(
                                    Locale.US,
                                    "RM %.2f",
                                    finalCost
                            )
                    );

                    detailCreatedAt.setText(formatDate(createdAt));

                    detailUpdatedAt.setText(formatDate(updatedAt));

                    String countText = updateCount == 1
                            ? "1 time"
                            : updateCount + " times";

                    detailUpdateCount.setText(countText);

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

    private String formatDate(long timestamp) {

        if (timestamp <= 0) {
            return "Not available";
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat(
                "dd MMM yyyy, h:mm a",
                Locale.getDefault()
        );

        return dateFormat.format(new Date(timestamp));
    }
}