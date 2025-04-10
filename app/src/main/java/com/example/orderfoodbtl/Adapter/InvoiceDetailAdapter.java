//package com.example.orderfoodbtl.Adapter;
//
//import android.content.Context;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.bumptech.glide.Glide;
//import com.example.orderfoodbtl.Model.Product;
//import com.example.orderfoodbtl.R;
//import com.google.firebase.database.DatabaseReference;
//import com.google.firebase.database.FirebaseDatabase;
//
//import java.util.List;
//
//public class InvoiceDetailAdapter extends RecyclerView.Adapter<InvoiceDetailAdapter.InvoiceDetailViewHolder> {
//    private Context context;
//    private List<Product> invoiceDetailList;
//    private String invoiceId; // Mã đơn hàng để cập nhật Firebase
//    private String invoiceStatus; // Trạng thái đơn hàng
//
//    public InvoiceDetailAdapter(Context context, List<Product> invoiceDetailList) {
//        this.context = context;
//        this.invoiceDetailList = invoiceDetailList;
//        this.invoiceId = invoiceId;
//        this.invoiceStatus = invoiceStatus;
//    }
//
//    @NonNull
//    @Override
//    public InvoiceDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(context).inflate(R.layout.item_invoice_detail, parent, false);
//        return new InvoiceDetailViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull InvoiceDetailViewHolder holder, int position) {
//        Product product = invoiceDetailList.get(position);
//
//        // Load ảnh sản phẩm
//        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
//            Glide.with(context)
//                    .load(product.getImagePath())
//                    .placeholder(R.drawable.img_1)
//                    .error(R.drawable.img_1)
//                    .into(holder.itemImage);
//        } else {
//            int resId = context.getResources().getIdentifier(
//                    product.getImageName(), "drawable", context.getPackageName());
//            if (resId != 0) {
//                Glide.with(context).load(resId).into(holder.itemImage);
//            } else {
//                holder.itemImage.setImageResource(R.drawable.img_1);
//            }
//        }
//
//        // Set dữ liệu sản phẩm
//        holder.itemName.setText(product.getName());
//        holder.Price.setText(product.getPrice() + " đ");
//        holder.Quantity.setText("x" + product.getQuantity());
//
//        // Kiểm tra trạng thái đơn hàng để ẩn nút
//        if ("Đã xác nhận".equals(invoiceStatus) || "Đã hủy".equals(invoiceStatus)) {
//            holder.btnConfirm.setEnabled(false);
//            holder.btnCancel.setEnabled(false);
//        } else {
//            holder.btnConfirm.setEnabled(true);
//            holder.btnCancel.setEnabled(true);
//        }
//
//        // Xác nhận sản phẩm
//        holder.btnConfirm.setOnClickListener(v -> {
//            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("invoices")
//                    .child(invoiceId)
//                    .child("status");
//
//            ref.setValue("Đã xác nhận").addOnSuccessListener(unused -> {
//                Toast.makeText(context, "Đã xác nhận đơn hàng!", Toast.LENGTH_SHORT).show();
//                holder.btnConfirm.setEnabled(false);
//                holder.btnCancel.setEnabled(false);
//            });
//        });
//
//        // Hủy sản phẩm
//        holder.btnCancel.setOnClickListener(v -> {
//            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("invoices")
//                    .child(invoiceId)
//                    .child("status");
//
//            ref.setValue("Đã hủy").addOnSuccessListener(unused -> {
//                Toast.makeText(context, "Đã hủy đơn hàng!", Toast.LENGTH_SHORT).show();
//                holder.btnConfirm.setEnabled(false);
//                holder.btnCancel.setEnabled(false);
//            });
//        });
//    }
//
//    @Override
//    public int getItemCount() {
//        return invoiceDetailList.size();
//    }
//
//    public static class InvoiceDetailViewHolder extends RecyclerView.ViewHolder {
//        ImageView itemImage;
//        TextView itemName, Price, Quantity;
//        Button btnConfirm, btnCancel;
//
//        public InvoiceDetailViewHolder(@NonNull View itemView) {
//            super(itemView);
//            itemImage = itemView.findViewById(R.id.itemImage);
//            itemName = itemView.findViewById(R.id.itemName);
//            Price = itemView.findViewById(R.id.Price);
//            Quantity = itemView.findViewById(R.id.Quantity);
//            btnConfirm = itemView.findViewById(R.id.btnConfirm);
//            btnCancel = itemView.findViewById(R.id.btnCancel);
//        }
//    }
//}
