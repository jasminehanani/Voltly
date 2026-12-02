package com.example.voltly;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.view.View;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Locale;
import java.util.TreeSet;

public class DashboardActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private TextView latestBillMonth;
    private TextView latestBillCost;
    private TextView latestBillUnits;
    private TextView overviewUnits;
    private TextView overviewSavings;
    private TextView overviewPeriod;
    private TextView overviewCharges;
    private TextView breakdownBillLabel;
    private TextView tierOneCost;
    private TextView tierTwoCost;
    private TextView tierThreeCost;
    private TextView tierFourCost;
    private TextView breakdownTotalCharges;
    private TextView breakdownRebate;
    private TextView breakdownFinalCost;

    private ProgressBar tierOneProgress;
    private ProgressBar tierTwoProgress;
    private ProgressBar tierThreeProgress;
    private ProgressBar tierFourProgress;

    private Spinner dashboardYearSpinner;
    private ArrayList<Integer> availableYears = new ArrayList<>();
    private ArrayList<BillRecord> savedBills = new ArrayList<>();
    private int selectedYear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        databaseHelper = new DatabaseHelper(this);

        latestBillMonth = findViewById(R.id.latestBillMonth);
        latestBillCost = findViewById(R.id.latestBillCost);
        latestBillUnits = findViewById(R.id.latestBillUnits);

        overviewUnits = findViewById(R.id.overviewUnits);
        overviewSavings = findViewById(R.id.overviewSavings);
        overviewPeriod = findViewById(R.id.overviewPeriod);
        overviewCharges = findViewById(R.id.overviewCharges);

        breakdownBillLabel = findViewById(R.id.breakdownBillLabel);

        tierOneCost = findViewById(R.id.tierOneCost);
        tierTwoCost = findViewById(R.id.tierTwoCost);
        tierThreeCost = findViewById(R.id.tierThreeCost);
        tierFourCost = findViewById(R.id.tierFourCost);

        tierOneProgress = findViewById(R.id.tierOneProgress);
        tierTwoProgress = findViewById(R.id.tierTwoProgress);
        tierThreeProgress = findViewById(R.id.tierThreeProgress);
        tierFourProgress = findViewById(R.id.tierFourProgress);

        breakdownTotalCharges = findViewById(R.id.breakdownTotalCharges);
        breakdownRebate = findViewById(R.id.breakdownRebate);
        breakdownFinalCost = findViewById(R.id.breakdownFinalCost);

        dashboardYearSpinner = findViewById(R.id.dashboardYearSpinner);

        dashboardYearSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < availableYears.size()) {
                    int year = availableYears.get(position);

                    if (year != selectedYear) {
                        selectedYear = year;
                        displayDashboardData();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        Button calculateButton = findViewById(R.id.dashboardCalculateButton);
        Button historyButton = findViewById(R.id.dashboardHistoryButton);
        Button aboutButton = findViewById(R.id.dashboardAboutButton);

        calculateButton.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        historyButton.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        aboutButton.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void loadDashboardData() {
        savedBills.clear();

        TreeSet<Integer> years = new TreeSet<>(Collections.reverseOrder());

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {
            try {
                int monthIndex = cursor.getColumnIndexOrThrow("month");
                int yearIndex = cursor.getColumnIndexOrThrow("year");
                int unitsIndex = cursor.getColumnIndexOrThrow("units");
                int chargesIndex = cursor.getColumnIndexOrThrow("total_charges");
                int finalIndex = cursor.getColumnIndexOrThrow("final_cost");
                int updatedIndex = cursor.getColumnIndexOrThrow("updated_at");

                while (cursor.moveToNext()) {
                    String month = cursor.getString(monthIndex);
                    int year = cursor.getInt(yearIndex);
                    int units = cursor.getInt(unitsIndex);
                    double charges = cursor.getDouble(chargesIndex);
                    double finalCost = cursor.getDouble(finalIndex);
                    long updatedAt = cursor.getLong(updatedIndex);

                    savedBills.add(new BillRecord(
                            month,
                            year,
                            units,
                            charges,
                            finalCost,
                            updatedAt
                    ));

                    years.add(year);
                }
            } finally {
                cursor.close();
            }
        }

        if (years.isEmpty()) {
            years.add(Calendar.getInstance().get(Calendar.YEAR));
        }

        availableYears.clear();
        availableYears.addAll(years);

        ArrayList<String> yearLabels = new ArrayList<>();

        for (int year : availableYears) {
            yearLabels.add(String.valueOf(year));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                yearLabels
        ) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                ((TextView) view).setTextColor(getResources().getColor(R.color.voltly_white));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                ((TextView) view).setTextColor(getResources().getColor(R.color.voltly_text));
                return view;
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        selectedYear = availableYears.get(0);

        dashboardYearSpinner.setAdapter(adapter);
        dashboardYearSpinner.setSelection(0);

        displayDashboardData();
    }

    private void displayDashboardData() {
        int totalUnits = 0;
        double totalCharges = 0;
        double totalSavings = 0;
        int billingPeriods = 0;

        BillRecord latestBill = null;

        for (BillRecord bill : savedBills) {
            if (bill.year == selectedYear) {
                totalUnits += bill.units;
                totalCharges += bill.totalCharges;
                totalSavings += bill.totalCharges - bill.finalCost;
                billingPeriods++;

                if (latestBill == null || bill.updatedAt > latestBill.updatedAt) {
                    latestBill = bill;
                }
            }
        }

        overviewUnits.setText(String.format(
                Locale.getDefault(),
                "%,d kWh",
                totalUnits
        ));

        overviewSavings.setText(formatRM(totalSavings));

        overviewPeriod.setText(String.format(
                Locale.getDefault(),
                "%d periods",
                billingPeriods
        ));

        overviewCharges.setText(formatRM(totalCharges));

        if (latestBill == null) {
            latestBillMonth.setText("No bills saved for " + selectedYear);
            latestBillCost.setText("RM 0.00");
            latestBillUnits.setText("0 kWh");
            breakdownBillLabel.setText("No saved bill available for " + selectedYear);

            updateTier(tierOneCost, tierOneProgress, 0, 200, 0.218);
            updateTier(tierTwoCost, tierTwoProgress, 0, 100, 0.334);
            updateTier(tierThreeCost, tierThreeProgress, 0, 300, 0.516);
            updateTier(tierFourCost, tierFourProgress, 0, 300, 0.546);

            breakdownTotalCharges.setText("Total Charges: RM 0.00");
            breakdownRebate.setText("Rebate Savings: RM 0.00");
            breakdownFinalCost.setText("Final Cost: RM 0.00");

        } else {
            latestBillMonth.setText(latestBill.month + " " + latestBill.year);
            latestBillCost.setText(formatRM(latestBill.finalCost));
            latestBillUnits.setText(latestBill.units + " kWh used");

            breakdownBillLabel.setText(
                    "Tariff charges for " + latestBill.month + " " + latestBill.year
            );

            updateTier(tierOneCost, tierOneProgress, latestBill.units, 200, 0.218);
            updateTier(tierTwoCost, tierTwoProgress, latestBill.units - 200, 100, 0.334);
            updateTier(tierThreeCost, tierThreeProgress, latestBill.units - 300, 300, 0.516);
            updateTier(tierFourCost, tierFourProgress, latestBill.units - 600, 300, 0.546);

            double rebateSavings = latestBill.totalCharges - latestBill.finalCost;

            breakdownTotalCharges.setText(
                    "Total Charges: " + formatRM(latestBill.totalCharges)
            );

            breakdownRebate.setText(
                    "Rebate Savings: " + formatRM(rebateSavings)
            );

            breakdownFinalCost.setText(
                    "Final Cost: " + formatRM(latestBill.finalCost)
            );
        }
    }

    private void updateTier(
            TextView costView,
            ProgressBar progressBar,
            int unitsInTier,
            int tierLimit,
            double rate) {

        int usedUnits = Math.max(0, Math.min(unitsInTier, tierLimit));
        double cost = usedUnits * rate;
        int progress = Math.round((usedUnits * 100f) / tierLimit);

        costView.setText(String.format(
                Locale.getDefault(),
                "%d kWh used  •  %s",
                usedUnits,
                formatRM(cost)
        ));

        progressBar.setProgress(progress);
    }

    private String formatRM(double amount) {
        return String.format(Locale.getDefault(), "RM %.2f", amount);
    }

    private static class BillRecord {
        String month;
        int year;
        int units;
        double totalCharges;
        double finalCost;
        long updatedAt;

        BillRecord(
                String month,
                int year,
                int units,
                double totalCharges,
                double finalCost,
                long updatedAt) {

            this.month = month;
            this.year = year;
            this.units = units;
            this.totalCharges = totalCharges;
            this.finalCost = finalCost;
            this.updatedAt = updatedAt;
        }
    }
}