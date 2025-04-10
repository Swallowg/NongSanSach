package com.example.orderfoodbtl;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.orderfoodbtl.Model.Cart;
import com.example.orderfoodbtl.Model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;

public class ProductDetailActivity extends AppCompatActivity {

    ImageButton back, minus, plus;
    Button order;
    TextView quantity, price, rating, productName, productDescription;
    FirebaseDatabase db;
    String productId;
    double productPrice;
    String userId;
    ProgressBar progressBar;
    ImageView productImg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_detail);

        // Thiết lập padding cho các thanh hệ thống (nếu có)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseDatabase.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();
        userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;

        // Lấy sản phẩm từ Intent
        Product product = (Product) getIntent().getSerializableExtra("product");
        Log.d("ProductDetailActivity", "Received Product ID: " + (product != null ? product.getId() : "null"));

        // Kiểm tra xem sản phẩm có hợp lệ không
        if (product == null || TextUtils.isEmpty(product.getId())) {
            Toast.makeText(this, "Sản phẩm không hợp lệ!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // Gán productId là chuỗi
        productId = product.getId();

        // Gán các View
        back = findViewById(R.id.back);
        minus = findViewById(R.id.minus);
        plus = findViewById(R.id.plus);
        order = findViewById(R.id.order);
        quantity = findViewById(R.id.quantity);
        price = findViewById(R.id.price);
        rating = findViewById(R.id.rating);
        productName = findViewById(R.id.productName);
        productDescription = findViewById(R.id.productDecription);  // Khởi tạo TextView cho mô tả sản phẩm
        progressBar = findViewById(R.id.progressBar);  // Thêm ProgressBar
        productImg = findViewById(R.id.productImg);  // Khởi tạo ImageView cho ảnh sản phẩm

        // Tải thông tin sản phẩm từ Realtime Database
        loadProductDetails(productId);

        back.setOnClickListener(v -> finish());
        minus.setOnClickListener(v -> decreaseQuantity());
        plus.setOnClickListener(v -> increaseQuantity());
        order.setOnClickListener(v -> addToCart(productId));
    }

    private void loadProductDetails(String productId) {
        // Hiển thị ProgressBar khi tải dữ liệu
        progressBar.setVisibility(View.VISIBLE);

        DatabaseReference productRef = db.getReference("products").child(productId);
        productRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Ẩn ProgressBar khi tải dữ liệu thành công
                progressBar.setVisibility(View.GONE);

                if (dataSnapshot.exists()) {
                    // Lấy thông tin sản phẩm từ Firebase
                    String name = dataSnapshot.child("name").getValue(String.class);
                    Double priceValue = dataSnapshot.child("price").getValue(Double.class);
                    Double ratingValue = dataSnapshot.child("rating").getValue(Double.class);
                    String description = dataSnapshot.child("description").getValue(String.class);
                    String imageName = dataSnapshot.child("imageName").getValue(String.class); // Tên hình ảnh từ Firebase
                    String imageUri = dataSnapshot.child("imageUri").getValue(String.class);   // ảnh URI từ bộ nhớ

                    Log.d("ProductDetail", "Name: " + name + ", Price: " + priceValue + ", Rating: " + ratingValue);

                    if (!TextUtils.isEmpty(name) && priceValue != null && ratingValue != null && description != null) {
                        productName.setText(name);
                        productPrice = priceValue;
                        rating.setText(String.format("%.1f", ratingValue));
                        price.setText(String.format("%,.0f ₫", productPrice));
                        productDescription.setText(description);  // Hiển thị mô tả sản phẩm

                        // Hiển thị ảnh sản phẩm
                        String imagePath = dataSnapshot.child("imagePath").getValue(String.class);

                        if (!TextUtils.isEmpty(imagePath)) {
                            // Ảnh từ bộ nhớ nội bộ
                            File imgFile = new File(imagePath);
                            if (imgFile.exists()) {
                                productImg.setImageURI(Uri.fromFile(imgFile));
                            } else {
                                productImg.setImageResource(R.drawable.img_1); // Ảnh mặc định nếu không tồn tại file
                            }
                        } else if (!TextUtils.isEmpty(imageName)) {
                            // Ảnh từ drawable nếu là sản phẩm mặc định
                            int imageResourceId = getResources().getIdentifier(imageName, "drawable", getPackageName());
                            if (imageResourceId != 0) {
                                productImg.setImageResource(imageResourceId);
                            } else {
                                productImg.setImageResource(R.drawable.img_1); // Ảnh mặc định nếu không tìm thấy
                            }
                        } else {
                            // Không có imagePath và imageName → dùng ảnh mặc định
                            productImg.setImageResource(R.drawable.img_1);
                        }

                    } else {
                        Toast.makeText(ProductDetailActivity.this, "Thông tin sản phẩm không đầy đủ", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Sản phẩm không tồn tại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ProductDetailActivity.this, "Không thể tải thông tin sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void decreaseQuantity() {
        int currentQuantity = Integer.parseInt(quantity.getText().toString());
        if (currentQuantity > 1) {
            quantity.setText(String.valueOf(currentQuantity - 1));
        }
    }

    private void increaseQuantity() {
        int currentQuantity = Integer.parseInt(quantity.getText().toString());
        quantity.setText(String.valueOf(currentQuantity + 1));
    }

    private void addToCart(String productId) {
        int selectedQuantity = Integer.parseInt(quantity.getText().toString());

        // Kiểm tra số lượng hợp lệ
        if (selectedQuantity <= 0) {
            Toast.makeText(this, "Vui lòng chọn số lượng hợp lệ!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userId != null) {
            Product product = (Product) getIntent().getSerializableExtra("product");
            if (product == null) {
                Toast.makeText(this, "Không thể thêm sản phẩm!", Toast.LENGTH_SHORT).show();
                return;
            }
            // Tạo đối tượng Cart từ Product và quantity
            Cart cartItem = new Cart(product, selectedQuantity);


            // Lưu vào giỏ hàng (Realtime Database)
            DatabaseReference cartRef = db.getReference("users").child(userId)
                    .child("cart").child(productId);
            cartRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        // Nếu sản phẩm đã có trong giỏ hàng, lấy quantity cũ và cộng thêm
                        int existingQuantity = snapshot.child("quantity").getValue(Integer.class);
                        int newQuantity = existingQuantity + selectedQuantity;

                        Cart updatedCartItem = new Cart(product, newQuantity);
                        cartRef.setValue(updatedCartItem)
                                .addOnSuccessListener(aVoid ->
                                        Toast.makeText(ProductDetailActivity.this, "Đã cập nhật giỏ hàng!", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e ->
                                        Toast.makeText(ProductDetailActivity.this, "Lỗi khi cập nhật giỏ hàng", Toast.LENGTH_SHORT).show());
                    } else {
                        // Nếu chưa có, thêm mới
                        Cart newCartItem = new Cart(product, selectedQuantity);
                        cartRef.setValue(newCartItem)
                                .addOnSuccessListener(aVoid ->
                                        Toast.makeText(ProductDetailActivity.this, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e ->
                                        Toast.makeText(ProductDetailActivity.this, "Lỗi khi thêm vào giỏ hàng", Toast.LENGTH_SHORT).show());
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    Toast.makeText(ProductDetailActivity.this, "Lỗi khi đọc dữ liệu giỏ hàng", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}