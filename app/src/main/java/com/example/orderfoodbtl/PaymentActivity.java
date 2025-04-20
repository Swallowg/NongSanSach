package com.example.orderfoodbtl;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.orderfoodbtl.Model.Account;
import com.example.orderfoodbtl.Model.Cart;
import com.example.orderfoodbtl.Model.Invoice;
import com.example.orderfoodbtl.Model.InvoiceDetail;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class PaymentActivity extends AppCompatActivity {

    private static final double STORE_LAT = 21.0476;
    private static final double STORE_LON = 105.7820;
    private static final double DELIVERY_RATE = 3000;

    TextView subtotalValue, totalValue, totalValue2, deliveryValue, submit;
    ImageButton back;

    FirebaseAuth auth;
    DatabaseReference database;
    FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        subtotalValue = findViewById(R.id.subtotalValue);
        totalValue = findViewById(R.id.totalValue);
        totalValue2 = findViewById(R.id.totalValue2);
        deliveryValue = findViewById(R.id.deliveryValue);
        back = findViewById(R.id.back);
        submit = findViewById(R.id.button_submit);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        String subtotal = getIntent().getStringExtra("subtotalValue");
        subtotalValue.setText(subtotal);

        getCurrentLocation();

        back.setOnClickListener(v -> finish());

        submit.setOnClickListener(v -> processPayment());
    }

    @SuppressLint("MissingPermission")
    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                double distance = calculateDistance(location.getLatitude(), location.getLongitude(), STORE_LAT, STORE_LON);
                double deliveryFee = distance * DELIVERY_RATE;

                String subtotalStr = getIntent().getStringExtra("subtotalValue").replaceAll("[^\\d]", "");
                double subtotal = Double.parseDouble(subtotalStr);
                double total = subtotal + deliveryFee;

                deliveryValue.setText(String.format("%,.0f ₫", deliveryFee));
                totalValue.setText(String.format("%,.0f ₫", total));
                totalValue2.setText(String.format("%,.0f ₫", total));
            }
        });
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        float[] results = new float[1];
        Location.distanceBetween(lat1, lon1, lat2, lon2, results);
        return results[0] / 1000;
    }

    private void processPayment() {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        // Lấy tên người dùng từ User
        database.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Account user = snapshot.getValue(Account.class);
                String userName = (user != null) ? user.getName() : "Unknown";

                // Lấy giỏ hàng
                database.child("users").child(userId).child("cart").addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<InvoiceDetail> invoiceDetails = new ArrayList<>();
                        double totalAmount = 0;

                        for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                            Cart cart = itemSnapshot.getValue(Cart.class);
                            if (cart != null) {
                                double itemTotal = cart.getPrice() * cart.getQuantity();
                                totalAmount += itemTotal;

                                InvoiceDetail detail = new InvoiceDetail(
                                        cart.getName(),
                                        cart.getQuantity(),
                                        cart.getPrice(),
                                        cart.getImagePath(),
                                        cart.getImageName()
                                );
                                invoiceDetails.add(detail);
                            }
                        }

                        if (!invoiceDetails.isEmpty()) {
                            // Tạo hóa đơn
                            String invoiceId = database.child("Invoices").push().getKey();
                            String date = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                            Invoice invoice = new Invoice(invoiceId,userId, userName, date, "Đang chờ xử lý", totalAmount);

                            // 1. Lưu hóa đơn chính
                            database.child("Invoices").child(userId).child(invoiceId).setValue(invoice);

                            // 2. Lưu chi tiết hóa đơn
                            Map<String, Object> invoiceDetailsMap = new HashMap<>();
                            for (InvoiceDetail detail : invoiceDetails) {
                                invoiceDetailsMap.put("InvoiceDetails/" + invoiceId + "/" + detail.getFoodName(), detail);
                            }
                            database.updateChildren(invoiceDetailsMap);

                            // 3. Xóa giỏ hàng
                            database.child("users").child(userId).child("cart").removeValue();

                            showSuccessDialog();
                        } else {
                            Toast.makeText(PaymentActivity.this, "Giỏ hàng trống!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(PaymentActivity.this, "Lỗi xử lý giỏ hàng!", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PaymentActivity.this, "Lỗi truy xuất thông tin người dùng!", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void showSuccessDialog() {
        Dialog dialog = new Dialog(PaymentActivity.this);
        dialog.setContentView(R.layout.dialog_sucess);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(R.drawable.border_dialog);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.show();

        dialog.findViewById(R.id.goBack).setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(PaymentActivity.this, HomeActivity.class));
            finishAffinity();
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            Toast.makeText(this, "Cần quyền vị trí để tính phí giao hàng!", Toast.LENGTH_SHORT).show();
        }
    }
}
