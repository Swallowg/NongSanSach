package com.example.orderfoodbtl;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Adapter.CartAdapter;
import com.example.orderfoodbtl.Model.Cart;
import com.example.orderfoodbtl.Model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

public class CartFragment extends Fragment {
    private RecyclerView recyclerView;
    private CartAdapter cartAdapter;
    private TextView subtotalValue, totalValue, deliveryValue;
    private Button checkoutButton;
    private FirebaseDatabase db;
    private FirebaseAuth mAuth;
    private List<Cart> cartList;


    public CartFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        subtotalValue = view.findViewById(R.id.subtotalValue);
        totalValue = view.findViewById(R.id.totalValue);
        deliveryValue = view.findViewById(R.id.deliveryValue);
        checkoutButton = view.findViewById(R.id.checkoutButton);
        recyclerView = view.findViewById(R.id.itemsRecyclerView);

        cartAdapter = new CartAdapter(getContext(), cartList, deliveryValue, subtotalValue, totalValue);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(cartAdapter);

        db = FirebaseDatabase.getInstance();
        mAuth = FirebaseAuth.getInstance();
        cartList = new ArrayList<>();

        loadCartItems();

        checkoutButton.setOnClickListener(v -> {
            if (cartList.isEmpty()) {
                Toast.makeText(requireContext(), "Nothing to buy", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(getContext(), PaymentActivity.class);
                intent.putExtra("subtotalValue", subtotalValue.getText());
                intent.putExtra("totalValue", totalValue.getText());
                startActivity(intent);
            }
        });
        return view;
    }

    private void loadCartItems() {
        String userId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;
        if (userId != null) {
            DatabaseReference cartRef = db.getReference("users").child(userId).child("cart");

            cartRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    cartList.clear();
                    double subtotal = 0;
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        Cart product = dataSnapshot.getValue(Cart.class);
                        if (product != null) {
                            cartList.add(product);
                            subtotal += product.getTotalPrice();
                        }
                    }

                    double total = subtotal; // Có thể + phí giao hàng nếu bạn dùng deliveryValue

                    subtotalValue.setText(String.format("%,.0f đ", subtotal));
                    totalValue.setText(String.format("%,.0f đ", total));
                    cartAdapter.updateCartItems(cartList);
                    cartAdapter.notifyDataSetChanged();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(getContext(), "Failed to load cart!", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}