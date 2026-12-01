
package com.example.individualassignmentfatin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebate;
    TextView tvTotalCharges;
    TextView tvFinalCost;
    TextView tvCalculationNotice;
    LinearLayout layoutResult;

    Button btnCalculate;
    Button btnHistory;
    Button btnAbout;
    Button btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvCalculationNotice = findViewById(R.id.tvCalculationNotice);
        layoutResult = findViewById(R.id.layoutResult);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);
        btnReset = findViewById(R.id.btnReset);

        // Rebate SeekBar
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        tvRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // Reset button
        btnReset.setOnClickListener(v -> resetForm());

        // View Bill History button
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    BillHistoryActivity.class
            );
            startActivity(intent);
        });

        // About Voltie button
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
    }

    // Reset input fields and calculation result
    private void resetForm() {

        etUnits.setText("");
        etUnits.setError(null);

        spinnerMonth.setSelection(0);

        seekBarRebate.setProgress(0);
        tvRebate.setText("0%");

        layoutResult.setVisibility(View.GONE);

        etUnits.clearFocus();

        Toast.makeText(
                this,
                "All fields have been reset!",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void calculateBill() {

        String unitInput = etUnits.getText().toString().trim();

        // Validate empty input
        if (unitInput.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitInput);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            etUnits.requestFocus();
            return;
        }

        // Validate electricity usage
        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            etUnits.requestFocus();

            Toast.makeText(
                    this,
                    "Please enter electricity usage from 1 to 1000 kWh",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // Get selected month and rebate
        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekBarRebate.getProgress();

        // Calculate total electricity charges
        double totalCharges = calculateCharges(units);

        // Calculate final cost after rebate
        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        // Display formatted results
        tvTotalCharges.setText(String.format(
                Locale.US,
                "Total Charges: RM %.2f",
                totalCharges
        ));

        tvFinalCost.setText(String.format(
                Locale.US,
                "Final Cost: RM %.2f",
                finalCost
        ));

        tvCalculationNotice.setText(
                "Month: " + month +
                        "\nElectricity Usage: " + units + " kWh" +
                        "\nRebate Applied: " + rebate + "%"
        );

        // Show calculation result
        layoutResult.setVisibility(View.VISIBLE);

        // Save calculation into SQLite database
        long result = dbHelper.insertBill(
                month,
                units,
                totalCharges,
                rebate,
                finalCost
        );

        // Check whether data is saved successfully
        if (result != -1) {

            Toast.makeText(
                    this,
                    "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Failed to save bill!",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Block-based electricity calculation
    private double calculateCharges(int units) {

        double total = 0;

        // First 200 kWh: RM 0.218 per kWh
        int firstBlock = Math.min(units, 200);
        total += firstBlock * 0.218;

        // Next 100 kWh: RM 0.334 per kWh
        int secondBlock = Math.min(
                Math.max(units - 200, 0), 100);
        total += secondBlock * 0.334;

        // Next 300 kWh: RM 0.516 per kWh
        int thirdBlock = Math.min(
                Math.max(units - 300, 0), 300);
        total += thirdBlock * 0.516;

        // Remaining 601-1000 kWh: RM 0.546 per kWh
        int fourthBlock = Math.max(units - 600, 0);
        total += fourthBlock * 0.546;

        return total;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
