package com.example.orderfoodbtl;

import static android.app.PendingIntent.getActivity;

import static androidx.core.content.ContextCompat.startActivity;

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

import com.example.orderfoodbtl.Model.Invoice;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SellerHomeFragment extends Fragment {

    private TextView tvRevenue;

    public SellerHomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_seller_home, container, false);

        tvRevenue = view.findViewById(R.id.tvRevenue);
        TextView tvOrders = view.findViewById(R.id.tvOrders);
        TextView tvProductList = view.findViewById(R.id.tvProductList);

        tvOrders.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), InvoiceActivity.class);
            startActivity(intent);
        });

        tvProductList.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SellerProductListActivity.class);
            startActivity(intent);
        });

        // Gọi tính doanh thu khi tạo view
        calculateTodayRevenue();

        return view;
    }

    private void calculateTodayRevenue() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference invoiceRef = FirebaseDatabase.getInstance().getReference("Invoices").child(userId);

        String today = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        invoiceRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                double totalRevenue = 0.0;

                for (DataSnapshot invoiceSnap : snapshot.getChildren()) {
                    Invoice invoice = invoiceSnap.getValue(Invoice.class);
                    if (invoice != null
                            && "Đã xác nhận".equals(invoice.getStatus())
                            && today.equals(invoice.getDate())) {

                        totalRevenue += invoice.getTotal_amount();
                    }
                }

                String formattedRevenue = String.format(Locale.getDefault(), "%,.0f VND", totalRevenue);
                tvRevenue.setText("Doanh thu hôm nay: " + formattedRevenue);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Lỗi khi tính doanh thu", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
