package com.example.orderfoodbtl.Adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.orderfoodbtl.Model.Cart;
import com.example.orderfoodbtl.Model.Product;
import com.example.orderfoodbtl.ProductDetailActivity;
import com.example.orderfoodbtl.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.text.DecimalFormat;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {
    private Context context;
    private List<Product> productList;
    private FirebaseAuth auth;
    private FirebaseDatabase database;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
        this.auth = FirebaseAuth.getInstance();
        this.database = FirebaseDatabase.getInstance();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        Log.d("ProductAdapter", "Product ID: " + product.getId());

        // Hiển thị thông tin sản phẩm
        holder.tvProductName.setText(product.getName());
        holder.tvProductCategory.setText(product.getCategory());
        holder.tvRating.setText(String.valueOf(product.getRating()));

        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            File imgFile = new File(product.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                holder.imgProduct.setImageBitmap(bitmap);
            } else {
                holder.imgProduct.setImageResource(R.drawable.img_1);
            }
        } else {
            // fallback to drawable nếu không có imagePath
            int resId = context.getResources().getIdentifier(
                    product.getImageName(), "drawable", context.getPackageName()
            );
            if (resId != 0) {
                holder.imgProduct.setImageResource(resId);
            } else {
                holder.imgProduct.setImageResource(R.drawable.img_1);
            }
        }



        // Hiển thị giá theo định dạng Việt Nam đồng
        DecimalFormat decimalFormat = new DecimalFormat("#,###");
        String priceFormatted = decimalFormat.format(product.getPrice()) + " đ";
        holder.tvPrice.setText(priceFormatted);

        String userId = getCurrentUserId();
        if (userId != null) {
            DatabaseReference userRef = database.getReference("users").child(userId);

            // Kiểm tra trạng thái yêu thích
            DatabaseReference favoritesRef = userRef.child("favorites").child(product.getId());
            updateFavoriteIcon(favoritesRef, holder.ivFavorite);

            // Xử lý sự kiện yêu thích
            holder.ivFavorite.setOnClickListener(v -> toggleFavorite(favoritesRef, holder.ivFavorite, product));

            // Xử lý sự kiện thêm vào giỏ hàng
            DatabaseReference cartRef = userRef.child("cart").child(product.getId());
            holder.add.setOnClickListener(v -> addToCart(cartRef, product));
        }

        // Mở chi tiết sản phẩm khi click vào item
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product", product);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // Lấy ID của người dùng hiện tại
    private String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    // Cập nhật trạng thái icon yêu thích
    private void updateFavoriteIcon(DatabaseReference favoritesRef, ImageView ivFavorite) {
        favoritesRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                ivFavorite.setImageResource(R.drawable.baseline_favorite_25);
            } else {
                ivFavorite.setImageResource(R.drawable.baseline_favorite_border_24);
            }
        });
    }

    // Thêm/Xóa sản phẩm khỏi danh sách yêu thích
    private void toggleFavorite(DatabaseReference favoritesRef, ImageView ivFavorite, Product product) {
        favoritesRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                favoritesRef.removeValue()
                        .addOnSuccessListener(aVoid -> {
                            ivFavorite.setImageResource(R.drawable.baseline_favorite_border_24);
                            Toast.makeText(context, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Lỗi khi xóa yêu thích", Toast.LENGTH_SHORT).show());
            } else {
                favoritesRef.setValue(product)
                        .addOnSuccessListener(aVoid -> {
                            ivFavorite.setImageResource(R.drawable.baseline_favorite_25);
                            Toast.makeText(context, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> Toast.makeText(context, "Lỗi khi thêm vào yêu thích", Toast.LENGTH_SHORT).show());
            }
        });
    }

    // Thêm sản phẩm vào giỏ hàng
    private void addToCart(DatabaseReference cartRef, Product product) {
        String userId = getCurrentUserId();
        if (userId == null) {
            Toast.makeText(context, "Người dùng chưa đăng nhập", Toast.LENGTH_SHORT).show();
            return;
        }
        int availableStock = product.getQuantity();

        cartRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (task.getResult().exists()) {
                    // Đã tồn tại → lấy số lượng hiện tại và tăng lên
                    Integer currentQuantity = task.getResult().child("quantity").getValue(Integer.class);
                    int newQuantity = (currentQuantity != null ? currentQuantity : 1) + 1;
                    if (newQuantity > availableStock) {
                        Toast.makeText(context, "Số lượng sản phẩm vượt quá số lượng còn trong kho", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Cart updatedCart = new Cart(product, newQuantity);
                    cartRef.setValue(updatedCart)
                            .addOnSuccessListener(aVoid -> Toast.makeText(context, "Đã cập nhật số lượng trong giỏ hàng", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(context, "Lỗi khi cập nhật giỏ hàng", Toast.LENGTH_SHORT).show());
                } else {
                    // Chưa có → thêm mới
                    Cart newCart = new Cart(product, 1);
                    cartRef.setValue(newCart)
                            .addOnSuccessListener(aVoid -> Toast.makeText(context, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(context, "Lỗi khi thêm vào giỏ hàng", Toast.LENGTH_SHORT).show());
                }
            } else {
                Toast.makeText(context, "Lỗi khi truy vấn giỏ hàng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct, ivFavorite, add;
        TextView tvProductName, tvProductCategory, tvRating, tvPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            ivFavorite = itemView.findViewById(R.id.tvFavorite);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductCategory = itemView.findViewById(R.id.tvProductCategory);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            add = itemView.findViewById(R.id.add);
        }
    }
}
