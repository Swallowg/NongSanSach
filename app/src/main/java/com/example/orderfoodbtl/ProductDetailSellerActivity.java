package com.example.orderfoodbtl;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class ProductDetailSellerActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private ImageView productImg;
    private EditText edtProductName, edtProductPrice, edtProductDescription;
    private Button btnSave, btnDelete;

    ImageButton back;
    Button goBack;
    private String productId;
    private DatabaseReference productRef;
    private StorageReference storageRef;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail_seller);

        productId = getIntent().getStringExtra("productId");
        productRef = FirebaseDatabase.getInstance().getReference("products").child(productId);
        storageRef = FirebaseStorage.getInstance().getReference("product_images");

        back = findViewById(R.id.back);
        productImg = findViewById(R.id.productImage);
        edtProductName = findViewById(R.id.etName);
        edtProductPrice = findViewById(R.id.etPrice);
        edtProductDescription = findViewById(R.id.etDescription);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        Spinner spinnerCategory = findViewById(R.id.spinnerCategory);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.product_categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        loadProductDetails();

        // Quay lại màn hình trước đó
        back.setOnClickListener(v -> finish());
        productImg.setOnClickListener(v -> openFileChooser());

        btnSave.setOnClickListener(v -> saveChanges());

        btnDelete.setOnClickListener(v -> {
            productRef.removeValue();
            Toast.makeText(this, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            productImg.setImageURI(imageUri);
        }
    }

    private void loadProductDetails() {
        productRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child("name").getValue(String.class);
                String description = snapshot.child("description").getValue(String.class);
                String imagePath = snapshot.child("imagePath").getValue(String.class);
                String imageName = snapshot.child("imageName").getValue(String.class);
                Double price = snapshot.child("price").getValue(Double.class);

                if (price != null) {
                    edtProductPrice.setText(formatPrice(price));
                } else {
                    edtProductPrice.setText("0");
                }

                edtProductName.setText(name);
                edtProductDescription.setText(description);

                if (!TextUtils.isEmpty(imagePath)) {
                    File imgFile = new File(imagePath);
                    if (imgFile.exists()) {
                        productImg.setImageURI(Uri.fromFile(imgFile));
                    } else {
                        productImg.setImageResource(R.drawable.img_1);
                    }
                } else if (!TextUtils.isEmpty(imageName)) {
                    int imageResourceId = getResources().getIdentifier(imageName, "drawable", getPackageName());
                    if (imageResourceId != 0) {
                        productImg.setImageResource(imageResourceId);
                    } else {
                        productImg.setImageResource(R.drawable.img_1);
                    }
                } else {
                    productImg.setImageResource(R.drawable.img_1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProductDetailSellerActivity.this, "Lỗi tải sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveChanges() {
        String name = edtProductName.getText().toString().trim();
        String priceStr = edtProductPrice.getText().toString().trim();
        double price;

        try {
            price = parseFormattedPrice(priceStr);
        } catch (Exception e) {
            Toast.makeText(this, "Giá không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        String description = edtProductDescription.getText().toString().trim();
        // Lấy giá trị phân loại từ Spinner
        Spinner spinnerCategory = findViewById(R.id.spinnerCategory);
        String category = spinnerCategory.getSelectedItem().toString();

        // Cập nhật dữ liệu vào Firebase
        productRef.child("name").setValue(name);
        productRef.child("price").setValue(price);
        productRef.child("description").setValue(description);
        productRef.child("category").setValue(category);

        if (imageUri != null) {
            StorageReference fileRef = storageRef.child(productId + ".jpg");
            fileRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                        productRef.child("imageUrl").setValue(uri.toString());
                        Toast.makeText(this, "Cập nhật ảnh thành công", Toast.LENGTH_SHORT).show();
                    }))
                    .addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
        }
    }

    // Hiển thị giá định dạng "15.000"
    private String formatPrice(double price) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,###", symbols);
        return formatter.format(price);
    }

    // Chuyển ngược từ chuỗi "15.000" → 15000.0
    private double parseFormattedPrice(String formatted) throws java.text.ParseException {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,###", symbols);
        formatter.setParseBigDecimal(true);
        return formatter.parse(formatted).doubleValue();
    }
}
