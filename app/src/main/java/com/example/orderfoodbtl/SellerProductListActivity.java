package com.example.orderfoodbtl;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.orderfoodbtl.Model.Product;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class SellerProductListActivity extends AppCompatActivity {

    private ListView lvProducts;
    private Button btnAddProduct;
    ImageButton back;
    Button goBack;
    private ArrayList<Product> productList;
    private ArrayAdapter<String> adapter;
    private DatabaseReference productRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seller_product_list);

        back = findViewById(R.id.back);
        lvProducts = findViewById(R.id.lvProducts);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        productList = new ArrayList<>();

        productRef = FirebaseDatabase.getInstance().getReference("products");

        // Lấy sellerId từ SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentSellerId = prefs.getString("sellerId", null);

        if (currentSellerId == null || currentSellerId.isEmpty()) {
            // Không có sellerId → chuyển về trang đăng nhập
            Intent intent = new Intent(SellerProductListActivity.this, SignInActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        // Quay lại màn hình trước đó
        back.setOnClickListener(v -> finish());

        // Tải dữ liệu từ Firebase và lọc theo sellerId
        productRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                ArrayList<String> productNames = new ArrayList<>();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Product product = data.getValue(Product.class);

                    if (product != null && product.getSellerId() != null &&
                            product.getSellerId().equals(currentSellerId)) {

                        productList.add(product);
                        productNames.add(product.getName());
                    }
                }

                adapter = new ArrayAdapter<>(SellerProductListActivity.this,
                        android.R.layout.simple_list_item_1, productNames);
                lvProducts.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SellerProductListActivity.this, "Lỗi tải sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });

        // Thêm sản phẩm mới
        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SellerProductListActivity.this, AddProductActivity.class));
            }
        });
        lvProducts.setOnItemClickListener((parent, view, position, id) -> {
            Product selectedProduct = productList.get(position);
            String productId = selectedProduct.getId(); // Đảm bảo class Product có getId()

            if (productId != null) {
                Intent intent = new Intent(SellerProductListActivity.this, ProductDetailSellerActivity.class);
                intent.putExtra("productId", productId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Không tìm thấy ID sản phẩm", Toast.LENGTH_SHORT).show();
            }
        });

    }
}
