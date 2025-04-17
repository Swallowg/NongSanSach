package com.example.orderfoodbtl.Adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.Model.InvoiceDetail;
import com.example.orderfoodbtl.R;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class InvoiceDetailAdapter extends RecyclerView.Adapter<InvoiceDetailAdapter.InvoiceDetailViewHolder> {
    private Context context;
    private List<InvoiceDetail> invoiceDetailList;
    private String userId;
    private String invoiceId;
    private String invoiceStatus;

    public InvoiceDetailAdapter(Context context,
                                List<InvoiceDetail> invoiceDetailList,
                                String userId,
                                String invoiceId,
                                String invoiceStatus) {
        this.context = context;
        this.invoiceDetailList = invoiceDetailList;
        this.userId = userId;
        this.invoiceId = invoiceId;
        this.invoiceStatus = invoiceStatus;
    }

    @NonNull
    @Override
    public InvoiceDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_invoice_detail, parent, false);
        return new InvoiceDetailViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return invoiceDetailList != null ? invoiceDetailList.size() : 0;
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceDetailViewHolder holder, int position) {
        InvoiceDetail detail = invoiceDetailList.get(position);
        Log.d("InvoiceDetailAdapter", "Binding item: " + detail.getFoodName()); // Log để kiểm tra
        holder.itemName.setText(detail.getFoodName());
        holder.Price.setText(NumberFormat.getInstance(new Locale("vi", "VN"))
                .format(detail.getPrice()) + " đ");
        holder.Quantity.setText("x" + detail.getQuantity());

        if (detail.getImagePath() != null && !detail.getImagePath().isEmpty()) {
            File imgFile = new File(detail.getImagePath());
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                holder.itemImage.setImageBitmap(bitmap);
            } else {
                holder.itemImage.setImageResource(R.drawable.img_1); // fallback nếu file không tồn tại
            }
        } else if (detail.getImageName() != null && !detail.getImageName().isEmpty()) {
            int resId = context.getResources().getIdentifier(
                    detail.getImageName(), "drawable", context.getPackageName()
            );
            if (resId != 0) {
                holder.itemImage.setImageResource(resId);
            } else {
                holder.itemImage.setImageResource(R.drawable.img_1); // fallback nếu không tìm thấy drawable
            }
        } else {
            holder.itemImage.setImageResource(R.drawable.img_1); // fallback cuối cùng
        }

    }

    private void updateStatus(String newStatus, InvoiceDetailViewHolder holder) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Invoices")
                .child(userId)
                .child(invoiceId)
                .child("status");

        ref.setValue(newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Đã cập nhật: " + newStatus, Toast.LENGTH_SHORT).show();
                    holder.btnConfirm.setEnabled(false);
                    holder.btnCancel.setEnabled(false);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Cập nhật thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    static class InvoiceDetailViewHolder extends RecyclerView.ViewHolder {
        ImageView itemImage;
        TextView itemName, Price, Quantity;
        Button btnConfirm, btnCancel; // Đổi TextView thành Button

        public InvoiceDetailViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.itemImage);
            itemName = itemView.findViewById(R.id.itemName);
            Price = itemView.findViewById(R.id.Price);
            Quantity = itemView.findViewById(R.id.Quantity);
            btnConfirm = itemView.findViewById(R.id.btnConfirm); // Cập nhật thành Button
            btnCancel = itemView.findViewById(R.id.btnCancel);   // Cập nhật thành Button
        }
    }
}
