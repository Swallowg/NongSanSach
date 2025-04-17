package com.example.orderfoodbtl;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Adapter.InvoiceAdapter;
import com.example.orderfoodbtl.Model.Invoice;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class InvoiceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private InvoiceAdapter invoiceAdapter;
    private ArrayList<Invoice> allInvoices = new ArrayList<>(); // chứa tất cả hóa đơn
    private ArrayList<Invoice> filteredInvoices = new ArrayList<>(); // chứa hóa đơn được lọc
    private Spinner spinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice);

        recyclerView = findViewById(R.id.RecycleViewInvoice);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        invoiceAdapter = new InvoiceAdapter(this, filteredInvoices); // gắn danh sách đã lọc
        recyclerView.setAdapter(invoiceAdapter);

        spinner = findViewById(R.id.spinnerStatusFilter);
        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.status_array,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);

        // Lắng nghe chọn spinner
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                String selectedStatus = parent.getItemAtPosition(pos).toString();
                filterInvoices(selectedStatus);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Gọi tải dữ liệu Firebase duy nhất một lần
        loadInvoicesFromFirebase();
    }

    private void loadInvoicesFromFirebase() {
        DatabaseReference databaseRef = FirebaseDatabase.getInstance()
                .getReference("Invoices");

        // Sử dụng ValueEventListener để lắng nghe thay đổi liên tục
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                allInvoices.clear();

                // Duyệt qua tất cả người dùng trong "Invoices"
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    // Duyệt qua tất cả hóa đơn của người dùng
                    for (DataSnapshot invoiceSnapshot : userSnapshot.getChildren()) {
                        Invoice invoice = invoiceSnapshot.getValue(Invoice.class);
                        if (invoice != null) {
                            allInvoices.add(invoice); // Thêm hóa đơn vào danh sách chung
                        }
                    }
                }
                String currentFilter = spinner.getSelectedItem().toString();
                filterInvoices(currentFilter); // Lọc hóa đơn theo trạng thái đã chọn
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(InvoiceActivity.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void filterInvoices(String filterStatus) {
        filteredInvoices.clear();
        for (Invoice invoice : allInvoices) {
            if (filterStatus.equalsIgnoreCase("Tất cả") ||
                    invoice.getStatus().trim().equalsIgnoreCase(filterStatus.trim())) {
                filteredInvoices.add(invoice);
            }
        }
        invoiceAdapter.notifyDataSetChanged();
    }
}
