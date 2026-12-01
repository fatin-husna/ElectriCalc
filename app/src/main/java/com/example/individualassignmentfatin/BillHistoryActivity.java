package com.example.individualassignmentfatin;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import android.widget.Button;

public class BillHistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView listViewBills;
    private TextView tvEmptyHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_history);
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);

        listViewBills = findViewById(R.id.listViewBills);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);

        // Open selected bill details
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            HashMap<String, String> selectedBill =
                    (HashMap<String, String>) parent.getItemAtPosition(position);

            int billId = Integer.parseInt(selectedBill.get("id"));

            Intent intent = new Intent(
                    BillHistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("BILL_ID", billId);
            startActivity(intent);
        });
    }

    // Refresh history whenever this screen becomes visible
    @Override
    protected void onResume() {
        super.onResume();
        loadBillHistory();
    }

    // Load bill records from SQLite
    private void loadBillHistory() {

        ArrayList<HashMap<String, String>> billList =
                new ArrayList<>();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                do {
                    int billId = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_ID));

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH));

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_FINAL));

                    HashMap<String, String> bill = new HashMap<>();

                    bill.put("id", String.valueOf(billId));
                    bill.put("month", month);

                    bill.put("finalCost", String.format(
                            Locale.US,
                            "RM %.2f",
                            finalCost
                    ));

                    billList.add(bill);

                } while (cursor.moveToNext());
            }

            cursor.close();
        }

        // Show empty message if there are no records
        if (billList.isEmpty()) {

            tvEmptyHistory.setVisibility(TextView.VISIBLE);
            listViewBills.setVisibility(ListView.GONE);

        } else {

            tvEmptyHistory.setVisibility(TextView.GONE);
            listViewBills.setVisibility(ListView.VISIBLE);

            SimpleAdapter adapter = new SimpleAdapter(
                    this,
                    billList,
                    android.R.layout.simple_list_item_2,
                    new String[]{"month", "finalCost"},
                    new int[]{
                            android.R.id.text1,
                            android.R.id.text2
                    }
            );

            listViewBills.setAdapter(adapter);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}