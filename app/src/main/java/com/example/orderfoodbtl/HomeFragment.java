package com.example.orderfoodbtl;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Adapter.ProductAdapter;
import com.example.orderfoodbtl.Model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private DatabaseReference mDatabase;
    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private List<Product> productList;
    private List<Product> filteredList;
    private EditText searchEditText;
    private String currentCategory = "All";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        mDatabase = FirebaseDatabase.getInstance("https://appnongsansach-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("products");

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        productList = new ArrayList<>();
        filteredList = new ArrayList<>();
        productAdapter = new ProductAdapter(getContext(), filteredList);
        recyclerView.setAdapter(productAdapter);

        searchEditText = view.findViewById(R.id.txtSearch);
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                filterProducts(charSequence.toString());
            }
            @Override
            public void afterTextChanged(Editable editable) {}
        });
        view.findViewById(R.id.all).setOnClickListener(v -> filterByCategory("Tất cả"));
        view.findViewById(R.id.rau_cu).setOnClickListener(v -> filterByCategory("Rau củ quả"));
        view.findViewById(R.id.ngucoc_hat).setOnClickListener(v -> filterByCategory("Ngũ cốc và hạt"));
        view.findViewById(R.id.thit_ca).setOnClickListener(v -> filterByCategory("Thịt cá"));
        view.findViewById(R.id.che_bien_san).setOnClickListener(v -> filterByCategory("Chế biến sẵn"));
        view.findViewById(R.id.hoa_caycanh).setOnClickListener(v -> filterByCategory("Hoa-Cây cảnh"));
        view.findViewById(R.id.khac).setOnClickListener(v -> filterByCategory("Khác"));

        filterByCategory("Tất cả");
        mDatabase.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (!dataSnapshot.exists()) {
                    Log.d("Firebase", "⚠️ Firebase rỗng! Đang thêm dữ liệu mặc định...");
                    addDefaultProducts();
                } else {
                    Log.d("Firebase", "✅ Đã có dữ liệu, tải danh sách sản phẩm...");
                    loadProductsFromFirebase();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Firebase", "❌ Lỗi Firebase: " + databaseError.getMessage());
            }
        });

        return view;
    }

    private void filterProducts(String query) {
        filteredList.clear();
        for (Product product : productList) {
            if (product.getName().toLowerCase().contains(query.toLowerCase()) ||
                    product.getCategory().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(product);
            }
        }
        productAdapter.notifyDataSetChanged();
    }

    private void filterByCategory(String category) {
        currentCategory = category;
        filteredList.clear();
        for (Product product : productList) {
            if ("Tất cả".equals(category) || product.getCategory().equals(category)) {
                filteredList.add(product);
            }
        }
        productAdapter.notifyDataSetChanged();
    }

    private void addDefaultProducts() {
        List<Product> defaultProducts = new ArrayList<>();
        defaultProducts.add(new Product("Thịt cá", "thit_ga", "Thịt gà", "Thịt gà tươi sạch, giàu protein", 4.9, 140000, 22,""));
        defaultProducts.add(new Product("Ngũ cốc và hạt", "hat_dieu", "Hạt điều", "Hạt điều rang muối, thơm ngon", 4.8, 110000, 20,""));
        defaultProducts.add(new Product("Chế biến sẵn", "mut_dua", "Mứt dừa thơm ngon", "Mứt dừa ngọt thanh, thơm ngon", 4.6, 35000, 10,""));
        defaultProducts.add(new Product("Ngũ cốc và hạt", "granola", "Granola mix hạt", "Granola thơm ngon, ăn sáng tiện lợi", 4.7, 55000, 15,""));
        defaultProducts.add(new Product("Rau củ quả", "ca_rot", "Cà rốt", "Cà rốt tươi sạch, giàu vitamin A", 4.8, 12000, 28,""));
        defaultProducts.add(new Product("Ngũ cốc và hạt", "hat_oc_cho", "Hạt óc chó loại 1", "Hạt óc chó sạch, tốt cho tim mạch", 5.0, 150000, 8,""));
        defaultProducts.add(new Product("Chế biến sẵn", "xoai_say", "Xoài sấy dẻo", "Xoài sấy dẻo tự nhiên, ngọt mát", 4.8, 45000, 20,""));
        defaultProducts.add(new Product("Thịt cá", "ca_tram", "Cá trắm đen tươi ngon", "Cá trắm đen tươi sạch", 4.8, 120000, 22,""));
        defaultProducts.add(new Product("Rau củ quả", "bap_cai_tim", "Bắp cải tím", "Bắp cải tím tươi ngon, giàu chất xơ", 4.7, 10000, 20,""));
        defaultProducts.add(new Product("Ngũ cốc và hạt", "vung", "Vừng", "Vừng trắng, nguyên chất, giàu canxi", 4.9, 28000, 30,""));
        defaultProducts.add(new Product("Chế biến sẵn", "mat_ong", "Mật ong hữu cơ", "Mật ong nguyên chất, ngọt tự nhiên", 4.9, 120000, 18,""));
        defaultProducts.add(new Product("Thịt cá", "thit_bo", "Thịt bò", "Thịt bò tươi ngon, giàu sắt", 4.9, 150000, 15,""));
        defaultProducts.add(new Product("Ngũ cốc và hạt", "hat_sen", "Hạt sen", "Hạt sen hữu cơ, giàu dinh dưỡng", 4.6, 25000, 10,""));
        defaultProducts.add(new Product("Rau củ quả", "xa_lach", "Rau xà lách", "Rau xà lách tươi sạch, giàu vitamin", 4.8, 15000, 25,""));
        defaultProducts.add(new Product("Thịt cá", "thit_lon", "Thịt lợn", "Thịt lợn sạch, tươi ngon", 4.7, 120000, 25,""));
        defaultProducts.add(new Product("Hoa-Cây cảnh", "sen_bap_cai", "Sen bắp cải", "Hoa sen bắp cải, đẹp trang trí", 4.9, 80000, 12,""));
        defaultProducts.add(new Product("Ngũ cốc và hạt", "dau_nanh", "Đậu nành", "Đậu nành sạch, tốt cho sức khỏe", 4.8, 30000, 20,""));
        defaultProducts.add(new Product("Chế biến sẵn", "bot_san_day", "Bột sắn dây", "Bột sắn dây nguyên chất, dễ pha", 4.7, 45000, 10,""));
        defaultProducts.add(new Product("Ngũ cốc và hạt", "ngu_coc", "Bột ngũ cốc", "Bột ngũ cốc dinh dưỡng, dễ dàng pha chế", 4.5, 35000, 25,""));
        defaultProducts.add(new Product("Khác", "trung", "Trứng gà", "Trứng gà sạch, giàu dinh dưỡng", 4.6, 25000, 30,""));
        defaultProducts.add(new Product("Thịt cá", "ca_hoi_tuoi", "Cá hồi", "Cà hồi tươi", 4.7, 202000, 20,""));
        defaultProducts.add(new Product("Chế biến sẵn", "dau_dieu", "Dầu hạt điều phi", "Dầu hạt điều nguyên chất, tốt cho sức khỏe", 4.7, 75000, 30,""));
        DatabaseReference database = FirebaseDatabase.getInstance().getReference("products");

        for (Product product : defaultProducts) {
            String id = database.push().getKey();
            product.setId(id);
            database.child(id).setValue(product);
        }

        Log.d("Firebase", "✅ Đã thêm sản phẩm mặc định vào Firebase.");

        database.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                loadProductsFromFirebase();
            }
        });
    }
    private void loadProductsFromFirebase() {
        String userId = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
        if (userId == null) return;

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                productList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    productList.add(product);
                }
                filterByCategory(currentCategory);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Firebase", "❌ Lỗi Firebase: " + databaseError.getMessage());
            }
        });

        // Lắng nghe thay đổi danh sách yêu thích của người dùng
        DatabaseReference favoritesRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("favorites");
        favoritesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                // Khi danh sách yêu thích thay đổi, cập nhật lại RecyclerView
                productAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e("Firebase", "❌ Lỗi cập nhật yêu thích: " + error.getMessage());
            }
        });
    }

}
