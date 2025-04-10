package com.example.orderfoodbtl.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Model.Product;
import com.example.orderfoodbtl.ProductDetailActivity;
import com.example.orderfoodbtl.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {
    private Context context;
    private List<Product> productList;
    private FirebaseAuth auth;
    private FirebaseDatabase database;

    public FavoriteAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
        this.auth = FirebaseAuth.getInstance();
        this.database = FirebaseDatabase.getInstance();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_favorite, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        Product product = productList.get(position);
        Log.d("FavoriteAdapter", "Product ID: " + product.getId());
        // Hiển thị thông tin sản phẩm
        holder.nameProduct.setText(product.getName());
        holder.nameCategory.setText(product.getCategory());
        holder.rateProduct.setText(String.valueOf(product.getRating()));

        // Lấy ID tài nguyên ảnh từ tên ảnh
        int imageResId = product.getImageResId(context);
        holder.imgProduct.setImageResource(imageResId);

        // Điều hướng khi nhấn vào ImageView 'next'
        holder.next.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product", product);
            // Bắt đầu activity
            context.startActivity(intent);
        });
    }
    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class FavoriteViewHolder extends RecyclerView.ViewHolder{

        ImageView imgProduct;
        TextView nameProduct, nameCategory,rateProduct;
        ImageView next;

        public FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            nameProduct = itemView.findViewById(R.id.nameProduct);
            nameCategory = itemView.findViewById(R.id.nameCategory);
            rateProduct = itemView.findViewById(R.id.rateProduct);
            next = itemView.findViewById(R.id.next);

        }
    }
}
