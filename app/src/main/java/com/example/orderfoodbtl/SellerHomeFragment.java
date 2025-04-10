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

import androidx.fragment.app.Fragment;

public class SellerHomeFragment extends Fragment {

    private Button btnGoToProductList;

    public SellerHomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_seller_home, container, false);

        TextView tvOrders = view.findViewById(R.id.tvOrders);
        TextView tvProductList = view.findViewById(R.id.tvProductList);

//        tvOrders.setOnClickListener(v -> {
//            Intent intent = new Intent(getActivity(), OrderListActivity.class);
//            startActivity(intent);
//        });

        tvProductList.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SellerProductListActivity.class);
            startActivity(intent);
        });


        return view;
    }
}
