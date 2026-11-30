package com.example.individualassignmentfatin;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    private TextView tvDetailMonth;
    private TextView tvDetailUnits;
    private TextView tvDetailTotal;
    private TextView tvDetailRebate;
    private TextView tvDetailFinal;

    private Button btnEditBill;
    private Button btnDeleteBill;
    private Button btnBackHistory;

    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnBackHistory = findViewById(R.id.btnBackHistory);

        // Get selected bill ID
        billId = getIntent().getIntExtra("BILL_ID", -1);

        loadBillDetails();

        // Edit button
        btnEditBill.setOnClickListener(v -> showEditDialog());

        // Delete button
        btnDeleteBill.setOnClickListener(v -> confirmDelete());

        // Back button
        btnBackHistory.setOnClickListener(v -> finish());
    }

    private void loadBillDetails() {

        if (billId == -1) {
            Toast.makeText(this,
                    "Bill record not found!",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_MONTH));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_UNITS));

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_TOTAL));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_REBATE));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_FINAL));

                tvDetailMonth.setText(month);
                tvDetailUnits.setText(units + " kWh");

                tvDetailTotal.setText(String.format(
                        Locale.US, "RM %.2f", total));

                tvDetailRebate.setText(rebate + "%");

                tvDetailFinal.setText(String.format(
                        Locale.US, "RM %.2f", finalCost));

            } else {
                Toast.makeText(this,
                        "Bill record not found!",
                        Toast.LENGTH_SHORT).show();
                finish();
            }

            cursor.close();
        }
    }

    // Display Edit Bill popup
    private void showEditDialog() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) {
                cursor.close();
            }
            Toast.makeText(this, "Bill record not found!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String currentMonth = cursor.getString(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));

        int currentUnits = cursor.getInt(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));

        int currentRebate = cursor.getInt(
                cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));

        cursor.close();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        TextView monthLabel = new TextView(this);
        monthLabel.setText("Select Month");
        layout.addView(monthLabel);

        Spinner monthSpinner = new Spinner(this);

        ArrayAdapter<CharSequence> monthAdapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.months,
                        android.R.layout.simple_spinner_item
                );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        monthSpinner.setAdapter(monthAdapter);

        int selectedPosition = monthAdapter.getPosition(currentMonth);

        if (selectedPosition >= 0) {
            monthSpinner.setSelection(selectedPosition);
        }

        layout.addView(monthSpinner);

        TextView unitsLabel = new TextView(this);
        unitsLabel.setText("Electricity Usage (1 - 1000 kWh)");
        layout.addView(unitsLabel);

        EditText unitsInput = new EditText(this);
        unitsInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        unitsInput.setText(String.valueOf(currentUnits));
        layout.addView(unitsInput);

        TextView rebateLabel = new TextView(this);
        rebateLabel.setText("Rebate: " + currentRebate + "%");
        layout.addView(rebateLabel);

        SeekBar rebateSeekBar = new SeekBar(this);
        rebateSeekBar.setMax(5);
        rebateSeekBar.setProgress(currentRebate);
        layout.addView(rebateSeekBar);

        rebateSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        rebateLabel.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Bill")
                .setView(layout)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String input = unitsInput.getText().toString().trim();

                        if (input.isEmpty()) {
                            unitsInput.setError("Please enter electricity usage");
                            return;
                        }

                        int units;

                        try {
                            units = Integer.parseInt(input);
                        } catch (NumberFormatException e) {
                            unitsInput.setError("Invalid number");
                            return;
                        }

                        if (units < 1 || units > 1000) {
                            unitsInput.setError(
                                    "Usage must be between 1 and 1000 kWh");
                            return;
                        }

                        String month = monthSpinner.getSelectedItem().toString();
                        int rebate = rebateSeekBar.getProgress();

                        double total = calculateCharges(units);

                        double finalCost = total -
                                (total * rebate / 100.0);

                        int result = dbHelper.updateBill(
                                billId,
                                month,
                                units,
                                total,
                                rebate,
                                finalCost
                        );

                        if (result > 0) {
                            Toast.makeText(this,
                                    "Bill updated successfully!",
                                    Toast.LENGTH_SHORT).show();

                            loadBillDetails();
                            dialog.dismiss();

                        } else {
                            Toast.makeText(this,
                                    "Failed to update bill!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    // Confirm before deleting a bill
    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill record?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    int result = dbHelper.deleteBill(billId);

                    if (result > 0) {
                        Toast.makeText(this,
                                "Bill deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {
                        Toast.makeText(this,
                                "Failed to delete bill!",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Block-based electricity calculation
    private double calculateCharges(int units) {

        double total = 0;

        int firstBlock = Math.min(units, 200);
        total += firstBlock * 0.218;

        int secondBlock = Math.min(
                Math.max(units - 200, 0), 100);
        total += secondBlock * 0.334;

        int thirdBlock = Math.min(
                Math.max(units - 300, 0), 300);
        total += thirdBlock * 0.516;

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