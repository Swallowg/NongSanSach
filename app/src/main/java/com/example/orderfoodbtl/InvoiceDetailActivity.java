package com.example.orderfoodbtl;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Adapter.InvoiceDetailAdapter;
import com.example.orderfoodbtl.Model.InvoiceDetail;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class InvoiceDetailActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private InvoiceDetailAdapter invoiceDetailAdapter;
    private List<InvoiceDetail> invoiceDetailList;
    private DatabaseReference invoiceRef;
    private Button btnConfirm, btnCancel;
    private String userId, invoiceId, invoiceStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice_detail);

        // Khởi tạo RecyclerView và danh sách chi tiết hóa đơn
        recyclerView = findViewById(R.id.RvDetailInvoice);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        invoiceDetailList = new ArrayList<>(); // Khởi tạo danh sách chi tiết hóa đơn

        // Nhận dữ liệu từ Intent
        userId = getIntent().getStringExtra("userId");
        invoiceId = getIntent().getStringExtra("invoice_id");
        invoiceStatus = getIntent().getStringExtra("invoice_status");

        if (TextUtils.isEmpty(invoiceId) || TextUtils.isEmpty(userId)) {
            Toast.makeText(this, "Không tìm thấy thông tin hóa đơn", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Lấy tham chiếu đến bảng InvoiceDetails trong Firebase
        invoiceRef = FirebaseDatabase.getInstance()
                .getReference("InvoiceDetails")
                .child(invoiceId);

        // Khởi tạo Adapter và set vào RecyclerView
        invoiceDetailAdapter = new InvoiceDetailAdapter(this, invoiceDetailList, userId, invoiceId, invoiceStatus);
        recyclerView.setAdapter(invoiceDetailAdapter);

        // Lấy danh sách sản phẩm từ Firebase
        invoiceRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                invoiceDetailList.clear();
                for (DataSnapshot detailSnap : snapshot.getChildren()) {
                    InvoiceDetail detail = detailSnap.getValue(InvoiceDetail.class);
                    if (detail != null) {
                        invoiceDetailList.add(detail);
                    }
                }
                invoiceDetailAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(InvoiceDetailActivity.this, "Lỗi tải dữ liệu: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Khởi tạo các nút
        btnConfirm = findViewById(R.id.btnConfirm);
        btnCancel = findViewById(R.id.btnCancel);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        String currentUserEmail = auth.getCurrentUser().getEmail();

        // Vô hiệu hóa các nút nếu trạng thái hóa đơn đã được xác nhận hoặc hủy
        if (!TextUtils.isEmpty(invoiceStatus)) {
            if (invoiceStatus.equals("Đã xác nhận") || invoiceStatus.equals("Đã hủy")) {
                btnConfirm.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);
            }
            else{
                if(!"seller@gmail.com".equalsIgnoreCase(currentUserEmail)){
                    btnConfirm.setVisibility(View.GONE);
                }
            }
        }

        // Cập nhật trạng thái hóa đơn khi nhấn nút
        btnConfirm.setOnClickListener(v -> updateInvoiceStatus(userId, invoiceId, "Đã xác nhận"));
        btnCancel.setOnClickListener(v -> updateInvoiceStatus(userId, invoiceId, "Đã hủy"));
    }

    private void updateInvoiceStatus(String userId, String invoiceId, String newStatus) {
        Log.d("UPDATE", "Updating: " + invoiceId + " for user " + userId + " to " + newStatus);
        // Cập nhật trạng thái hóa đơn trên Firebase
        DatabaseReference invoiceRef = FirebaseDatabase.getInstance()
                .getReference("Invoices")
                .child(userId)
                .child(invoiceId)
                .child("status");

        invoiceRef.setValue(newStatus).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Cập nhật trạng thái: " + newStatus, Toast.LENGTH_SHORT).show();
                finish(); // Quay lại danh sách hóa đơn
            } else {
                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
