package com.example.orderfoodbtl;

import android.os.Bundle;
import android.widget.Toast;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Adapter.FavoriteAdapter;
import com.example.orderfoodbtl.Model.Product;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link FavoriteFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FavoriteFragment extends Fragment {
    private RecyclerView recyclerView;
    private FavoriteAdapter favoriteAdapter;
    private List<Product> favoriteProducts;
    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private DatabaseReference favoritesRef;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public FavoriteFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment FavoriteFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static FavoriteFragment newInstance(String param1, String param2) {
        FavoriteFragment fragment = new FavoriteFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorite, container, false);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        favoriteProducts = new ArrayList<>();

        favoriteAdapter = new FavoriteAdapter(getContext(), favoriteProducts);
        recyclerView.setAdapter( favoriteAdapter);

        // lấy user ID
        String userId = getCurrentUserId();
        if (userId != null) {
            favoritesRef = database.getReference("users").child(userId).child("favorites");
            loadFavoriteProducts();
        } else {
            Toast.makeText(getContext(), "Please log in", Toast.LENGTH_SHORT).show();
        }
        return view;
    }
    private String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    // Load favorite products từ Firebase
    private void loadFavoriteProducts() {
        favoritesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                favoriteProducts.clear();  // Clear list
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        favoriteProducts.add(product);  // Add product vào list
                    }
                }
                favoriteAdapter.notifyDataSetChanged();  // Notify adapter to update the UI
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(getContext(), "Failed to load favorites.", Toast.LENGTH_SHORT).show();
            }
        });
    }

//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container,
//                             Bundle savedInstanceState) {
//        // Inflate the layout for this fragment
//        View view = inflater.inflate(R.layout.fragment_favorite, container, false);
//        recyclerView = view.findViewById(R.id.recyclerView);
//        productList = new ArrayList<>();
//        // Khởi tạo DatabaseReference của Firebase
//        databaseReference = FirebaseDatabase.getInstance().getReference("favorites");

//        favoriteAdapter = new FavoriteAdapter(getContext(),productList);
//        recyclerView.setAdapter(favoriteAdapter);
//        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

//        // Lấy dữ liệu từ Firebase
//        fetchFavoriteProductsFromFirebase();
//        return view;
//    }

}