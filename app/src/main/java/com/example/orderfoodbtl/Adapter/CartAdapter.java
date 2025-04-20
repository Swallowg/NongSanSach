package com.example.orderfoodbtl.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Model.Cart;
import com.example.orderfoodbtl.Model.Product;
import com.example.orderfoodbtl.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private Context context;
    private List<Cart> cartList;
    private TextView subtotalValue, totalValue, deliveryValue;
    private FirebaseDatabase db;
    private FirebaseAuth mAuth;

    public CartAdapter(Context context, List<Cart> cartList, TextView deliveryValue, TextView subtotalValue, TextView totalValue) {
        this.cartList = cartList;
        this.context = context;
        this.deliveryValue = deliveryValue;
        this.subtotalValue = subtotalValue;
        this.totalValue = totalValue;
        db = FirebaseDatabase.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    public void updateCartItems(List<Cart> newcartList) {
        this.cartList = newcartList;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        Cart cartItem = cartList.get(position);
        holder.itemName.setText(cartItem.getName());
        holder.itemDetails.setText(cartItem.getCategory());

        DecimalFormat formatter = new DecimalFormat("#,###");
        holder.itemPrice.setText(formatter.format(cartItem.getPrice()) + " đ");

        // Lấy Context từ itemView
        Context context = holder.itemView.getContext();

        if (cartItem.getImagePath() != null && !cartItem.getImagePath().isEmpty()) {
            File imgFile = new File(cartItem.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                holder.itemImage.setImageBitmap(bitmap);
            } else {
                holder.itemImage.setImageResource(R.drawable.img_1);
            }
        } else {
            // fallback to drawable nếu không có imagePath
            int resId = context.getResources().getIdentifier(
                    cartItem.getImageName(), "drawable", context.getPackageName()
            );
            if (resId != 0) {
                holder.itemImage.setImageResource(resId);
            } else {
                holder.itemImage.setImageResource(R.drawable.img_1);
            }
        }

        holder.itemQuantity.setText(String.valueOf(cartItem.getQuantity()));

        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        // Remove item from cart
        holder.deleteButton.setOnClickListener(v -> {
            if (userId != null) {
                // Remove item from Firestore
                DatabaseReference cartRef = db.getReference("users").child(userId)
                        .child("cart").child(String.valueOf(cartItem.getProductId()));
                cartRef.removeValue().addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Removed from cart!", Toast.LENGTH_SHORT).show();
                    refreshCart();
                }).addOnFailureListener(e -> Toast.makeText(context, "Failed to remove item!", Toast.LENGTH_SHORT).show());
            } else {
                Toast.makeText(context, "User not logged in!", Toast.LENGTH_SHORT).show();
            }
        });

        // Increase quantity
        holder.increaseQuantity.setOnClickListener(v -> {
            if (userId != null) {
                DatabaseReference cartRef = db.getReference("users").child(userId)
                        .child("cart").child(String.valueOf(cartItem.getProductId()));
                DatabaseReference productRef = db.getReference("products").child(String.valueOf(cartItem.getProductId()));

                productRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Integer stockQuantity = snapshot.child("quantity").getValue(Integer.class);

                        if (stockQuantity == null) {
                            Toast.makeText(context, "Không lấy được số lượng trong kho!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int currentQuantity = cartItem.getQuantity();
                        int newQuantity = currentQuantity + 1;

                        if (newQuantity > stockQuantity) {
                            Toast.makeText(context, "Số lượng vượt quá số lượng trong kho!", Toast.LENGTH_SHORT).show();
                        } else {
                            cartRef.child("quantity").setValue(newQuantity)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(context, "Đã tăng số lượng!", Toast.LENGTH_SHORT).show();
                                        refreshCart();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(context, "Lỗi khi tăng số lượng!", Toast.LENGTH_SHORT).show()
                                    );
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(context, "Lỗi truy vấn dữ liệu sản phẩm!", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(context, "User not logged in!", Toast.LENGTH_SHORT).show();
            }
        });


        // Decrease quantity
        holder.decreaseQuantity.setOnClickListener(v -> {
            if (cartItem.getQuantity() > 1) {
                if (userId != null) {
                    DatabaseReference cartRef = db.getReference("users").child(userId)
                            .child("cart").child(String.valueOf(cartItem.getProductId()));
                    cartRef.child("quantity").setValue(cartItem.getQuantity() - 1)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(context, "Decreased quantity!", Toast.LENGTH_SHORT).show();
                                refreshCart();
                            }).addOnFailureListener(e -> Toast.makeText(context, "Failed to decrease quantity!", Toast.LENGTH_SHORT).show());
                } else {
                    Toast.makeText(context, "User not logged in!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void refreshCart() {
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        if (userId != null) {
            DatabaseReference cartRef = db.getReference("users").child(userId).child("cart");
            cartRef.get().addOnSuccessListener(dataSnapshot -> {
                List<Cart> updatedCartList = new ArrayList<>();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Cart product = snapshot.getValue(Cart.class);
                    if (product != null) {
                        updatedCartList.add(product);
                    }
                }
                updateCartItems(updatedCartList);
                notifyDataSetChanged();

                double subtotal = 0;
                for (Cart product : updatedCartList) {
                    subtotal += product.getTotalPrice();
                }

                subtotalValue.setText(String.format("%,.0f đ", subtotal));
                totalValue.setText(String.format("%,.0f đ", subtotal));
            }).addOnFailureListener(e -> {
                Toast.makeText(context, "Failed to refresh cart!", Toast.LENGTH_SHORT).show();
            });
        }
    }

    @Override
    public int getItemCount() {
        return (cartList != null) ? cartList.size() : 0;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView itemName, itemDetails, itemPrice, itemQuantity;
        ImageButton decreaseQuantity, increaseQuantity, deleteButton;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.itemImage);
            itemName = itemView.findViewById(R.id.itemName);
            itemDetails = itemView.findViewById(R.id.itemDetails);
            itemPrice = itemView.findViewById(R.id.itemPrice);
            itemQuantity = itemView.findViewById(R.id.itemQuantity);
            decreaseQuantity = itemView.findViewById(R.id.decreaseQuantity);
            increaseQuantity = itemView.findViewById(R.id.increaseQuantity);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
