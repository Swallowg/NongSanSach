//package com.example.orderfoodbtl;
//
//import android.annotation.SuppressLint;
//import android.content.Intent;
//import android.os.Bundle;
//import android.text.TextUtils;
//import android.widget.Button;
//import android.widget.Toast;
//
//import androidx.activity.EdgeToEdge;
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.graphics.Insets;
//import androidx.core.view.ViewCompat;
//import androidx.core.view.WindowInsetsCompat;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.orderfoodbtl.Adapter.InvoiceDetailAdapter;
//import com.example.orderfoodbtl.Model.Product;
//import com.google.firebase.database.DataSnapshot;
//import com.google.firebase.database.DatabaseError;
//import com.google.firebase.database.DatabaseReference;
//import com.google.firebase.database.FirebaseDatabase;
//import com.google.firebase.database.ValueEventListener;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class InvoiceDetailActivity extends AppCompatActivity {
//
//    private RecyclerView recyclerView;
//    private InvoiceDetailAdapter invoiceDetailAdapter;
//    private List<Product> invoiceDetailList;
//    private DatabaseReference invoiceRef;
//    private Button btnConfirm, btnCancel;
//
//    @SuppressLint("MissingInflatedId")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
//        setContentView(R.layout.activity_invoice_detail);
//
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//
//        recyclerView = findViewById(R.id.RvDetailInvoice);
//        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//        invoiceDetailList = new ArrayList<>();
//        invoiceDetailAdapter = new InvoiceDetailAdapter(this, invoiceDetailList);
//        recyclerView.setAdapter(invoiceDetailAdapter);
//
//        btnConfirm = findViewById(R.id.btnConfirm);
//        btnCancel = findViewById(R.id.btnCancel);
//
//        Intent intent = getIntent();
//        String invoiceId = intent.getStringExtra("invoice_id");
//        String invoiceStatus = intent.getStringExtra("invoice_status");
//
//        if (!TextUtils.isEmpty(invoiceId)) {
//            // Load danh sách sản phẩm
//            invoiceRef = FirebaseDatabase.getInstance().getReference("invoices").child(invoiceId).child("products");
//
//            invoiceRef.addValueEventListener(new ValueEventListener() {
//                @Override
//                public void onDataChange(@NonNull DataSnapshot snapshot) {
//                    invoiceDetailList.clear();
//                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
//                        Product product = dataSnapshot.getValue(Product.class);
//                        if (product != null) {
//                            invoiceDetailList.add(product);
//                        }
//                    }
//                    invoiceDetailAdapter.notifyDataSetChanged();
//                }
//
//                @Override
//                public void onCancelled(@NonNull DatabaseError error) {
//                    Toast.makeText(InvoiceDetailActivity.this, "Lỗi tải dữ liệu: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                }
//            });
//
//            // Xử lý 2 nút xác nhận / hủy
//            if (!TextUtils.isEmpty(invoiceStatus)) {
//                if (invoiceStatus.equals("Đã xác nhận") || invoiceStatus.equals("Đã hủy")) {
//                    btnConfirm.setEnabled(false);
//                    btnCancel.setEnabled(false);
//                }
//            }
//
//            btnConfirm.setOnClickListener(v -> updateInvoiceStatus(invoiceId, "Đã xác nhận"));
//            btnCancel.setOnClickListener(v -> updateInvoiceStatus(invoiceId, "Đã hủy"));
//
//        } else {
//            Toast.makeText(this, "Không tìm thấy hóa đơn", Toast.LENGTH_SHORT).show();
//        }
//    }
//
//    private void updateInvoiceStatus(String invoiceId, String newStatus) {
//        DatabaseReference statusRef = FirebaseDatabase.getInstance()
//                .getReference("invoices")
//                .child(invoiceId)
//                .child("status");
//
//        statusRef.setValue(newStatus).addOnCompleteListener(task -> {
//            if (task.isSuccessful()) {
//                Toast.makeText(this, "Cập nhật trạng thái: " + newStatus, Toast.LENGTH_SHORT).show();
//                finish(); // Đóng lại Activity để quay về danh sách
//            } else {
//                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
//            }
//        });
//    }
//}
