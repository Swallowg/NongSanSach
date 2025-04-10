package com.example.orderfoodbtl;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class PaymentActivity extends AppCompatActivity {

    private static final double STORE_LAT = 21.0285;
    private static final double STORE_LON = 105.8048;
    private static final double DELIVERY_RATE = 3000; // 10.000 đ per km

    TextView subtotalValue, totalValue, totalValue2, deliveryValue, submit;
    ImageButton back;
    Button goBack;
    FirebaseAuth auth;
    FirebaseFirestore db;
    FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Ánh xạ View
        subtotalValue = findViewById(R.id.subtotalValue);
        totalValue = findViewById(R.id.totalValue);
        totalValue2 = findViewById(R.id.totalValue2);
        deliveryValue = findViewById(R.id.deliveryValue);
        back = findViewById(R.id.back);
        submit = findViewById(R.id.button_submit);

        // Khởi tạo Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Lấy dữ liệu từ Intent
        Intent intent = getIntent();
        String subtotal = intent.getStringExtra("subtotalValue");
        subtotalValue.setText(subtotal);

        // Lấy vị trí hiện tại và tính phí giao hàng
        getCurrentLocation();

        // Quay lại màn hình trước đó
        back.setOnClickListener(v -> finish());

        // Xử lý sự kiện thanh toán
        submit.setOnClickListener(v -> processPayment());
    }

    @SuppressLint("MissingPermission")
    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                double distance = calculateDistance(location.getLatitude(), location.getLongitude(), STORE_LAT, STORE_LON);
                double deliveryFee = distance * DELIVERY_RATE;

                // 👉 Lấy subtotal từ Intent
                Intent intent = getIntent();
                String subtotalStr = intent.getStringExtra("subtotalValue").replaceAll("[^\\d]", "");
                double subtotal = 0;
                try {
                    subtotal = Double.parseDouble(subtotalStr);
                } catch (NumberFormatException e) {
                    subtotal = 0;
                }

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
        return results[0] / 1000; // Convert to km
    }

    private void processPayment() {
        if (auth.getCurrentUser() != null) {
            String userId = auth.getCurrentUser().getUid();

            db.collection("users").document(userId).collection("cart")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        queryDocumentSnapshots.getDocuments().forEach(document -> document.getReference().delete());
                        showSuccessDialog();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi khi xử lý thanh toán!", Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(this, "Bạn cần đăng nhập để thanh toán!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog() {
        Dialog dialog = new Dialog(PaymentActivity.this);
        dialog.setContentView(R.layout.dialog_sucess);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(R.drawable.border_dialog);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.show();

        goBack = dialog.findViewById(R.id.goBack);
        goBack.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(PaymentActivity.this, HomeActivity.class);
            startActivity(intent);
            finishAffinity();
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            Toast.makeText(this, "Cần cấp quyền truy cập vị trí để tính phí giao hàng!", Toast.LENGTH_SHORT).show();
        }
    }
}
