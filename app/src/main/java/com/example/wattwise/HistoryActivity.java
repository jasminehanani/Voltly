package com.example.wattwise;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    DatabaseHelper databaseHelper;

    ListView billListView;
    TextView emptyHistoryText;
    Button backButton;
    Spinner historyYearSpinner;

    ArrayList<Integer> billIds;
    ArrayList<String> billInformationList;

    ArrayAdapter<String> adapter;

    int selectedYear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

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

        billListView = findViewById(R.id.billListView);
        emptyHistoryText = findViewById(R.id.emptyHistoryText);
        backButton = findViewById(R.id.backButton);
        historyYearSpinner = findViewById(R.id.historyYearSpinner);

        billIds = new ArrayList<>();
        billInformationList = new ArrayList<>();

        selectedYear = Calendar.getInstance().get(Calendar.YEAR);

        ArrayList<String> years = new ArrayList<>();

        for (int year = 2020; year <= 2035; year++) {
            years.add(String.valueOf(year));
        }

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                years
        );

        yearAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        historyYearSpinner.setAdapter(yearAdapter);

        historyYearSpinner.setSelection(selectedYear - 2020);

        historyYearSpinner.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        selectedYear = Integer.parseInt(
                                parent.getItemAtPosition(position).toString()
                        );

                        loadBills();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent) {
                    }
                }
        );

        adapter = new ArrayAdapter<String>(
                this,
                R.layout.list_item_bill,
                R.id.billMonthText,
                billInformationList
        ) {
            @Override
            public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent) {

                View row = super.getView(
                        position, convertView, parent
                );

                String[] billDetails = getItem(position).split("\\|");

                TextView monthText = row.findViewById(
                        R.id.billMonthText
                );

                TextView costText = row.findViewById(
                        R.id.billCostText
                );

                TextView viewDetailsText = row.findViewById(
                        R.id.viewDetailsText
                );

                monthText.setText(billDetails[0]);
                costText.setText(billDetails[1]);

                viewDetailsText.setOnClickListener(v -> {

                    int selectedBillId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            BillDetailsActivity.class
                    );

                    intent.putExtra("BILL_ID", selectedBillId);

                    startActivity(intent);
                });

                return row;
            }
        };

        billListView.setAdapter(adapter);

        backButton.setOnClickListener(v -> finish());
    }

    private void loadBills() {

        adapter.clear();
        billIds.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            try {

                int idColumn = cursor.getColumnIndexOrThrow("id");
                int monthColumn = cursor.getColumnIndexOrThrow("month");
                int yearColumn = cursor.getColumnIndexOrThrow("year");
                int costColumn = cursor.getColumnIndexOrThrow("final_cost");

                while (cursor.moveToNext()) {

                    int billId = cursor.getInt(idColumn);
                    String month = cursor.getString(monthColumn);
                    int year = cursor.getInt(yearColumn);
                    double finalCost = cursor.getDouble(costColumn);

                    // Only display bills from the selected year
                    if (year == selectedYear) {

                        billIds.add(billId);

                        String billInformation =
                                month + " " + year
                                        + "|Final Cost: RM "
                                        + String.format(
                                        Locale.US,
                                        "%.2f",
                                        finalCost
                                );

                        adapter.add(billInformation);
                    }
                }

            } finally {
                cursor.close();
            }
        }

        if (adapter.isEmpty()) {

            billListView.setVisibility(View.GONE);
            emptyHistoryText.setVisibility(View.VISIBLE);

            emptyHistoryText.setText(
                    "No bills saved for " + selectedYear + "."
            );

        } else {

            billListView.setVisibility(View.VISIBLE);
            emptyHistoryText.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && adapter != null) {
            loadBills();
        }
    }
}