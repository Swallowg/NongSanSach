package com.example.orderfoodbtl;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Adapter.InvoiceAdapter;
import com.example.orderfoodbtl.Adapter.InvoiceDetailAdapter;
import com.example.orderfoodbtl.Model.Invoice;
import com.example.orderfoodbtl.Model.InvoiceDetail;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class InvoiceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private InvoiceAdapter adapter;
    private ArrayList<Invoice> invoice;
    private DatabaseReference databaseRef;
    private String invoiceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice_detail);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        invoice = new ArrayList<>();
        adapter = new InvoiceAdapter(this, invoice);
        recyclerView.setAdapter(adapter);

        invoiceId = getIntent().getStringExtra("invoiceId");

        if (invoiceId != null) {
            loadInvoiceDetails(invoiceId);
        } else {
            Toast.makeText(this, "Không tìm thấy hóa đơn!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadInvoiceDetails(String invoiceId) {
        databaseRef = FirebaseDatabase.getInstance().getReference("Invoice").child(invoiceId);
        databaseRef.addValueEventListener(new com.google.firebase.database.ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                invoice.clear();
                for (DataSnapshot detailSnap : snapshot.getChildren()) {
                    Invoice detail = detailSnap.getValue(Invoice.class);
                    invoice.add(detail);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(InvoiceActivity.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
