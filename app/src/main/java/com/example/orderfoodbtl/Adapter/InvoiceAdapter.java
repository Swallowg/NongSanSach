package com.example.orderfoodbtl.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.orderfoodbtl.InvoiceDetailActivity;
import com.example.orderfoodbtl.Model.Invoice;
import com.example.orderfoodbtl.R;
import com.google.firebase.auth.FirebaseAuth;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.InvoiceViewHolder> {
    private Context context;
    private List<Invoice> listInvoice;

    public InvoiceAdapter(Context context, List<Invoice> listInvoice) {
        this.context = context;
        this.listInvoice = listInvoice;
    }

    @NonNull
    @Override
    public InvoiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.invoice_item, parent, false);
        return new InvoiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InvoiceViewHolder holder, int position) {
        Invoice invoice = listInvoice.get(position);

        holder.Valueinvoice_id.setText(invoice.getId() != null ? invoice.getId() : "N/A");
        holder.Name.setText(invoice.getUserName() != null ? invoice.getUserName() : "Khách hàng");
        holder.Valueinvoice_date.setText(invoice.getDate() != null ? invoice.getDate() : "Không rõ ngày");

        // Format tiền
        String formattedAmount = NumberFormat.getNumberInstance(Locale.US).format(invoice.getTotal_amount()) + " đ";
        holder.Valueinvoice_total_amount.setText(formattedAmount);
        // Hiển thị trạng thái hóa đơn
        holder.Valueinvoice_Status.setText(invoice.getStatus() != null ? invoice.getStatus() : "Chưa xác định");
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, InvoiceDetailActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("invoice_id", invoice.getId());
            intent.putExtra("invoice_status", invoice.getStatus());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listInvoice.size();
    }

    public static class InvoiceViewHolder extends RecyclerView.ViewHolder {
        TextView Valueinvoice_id, Name, Valueinvoice_date, Valueinvoice_total_amount, Valueinvoice_Status;

        public InvoiceViewHolder(@NonNull View itemView) {
            super(itemView);
            Valueinvoice_id = itemView.findViewById(R.id.Valueinvoice_id);
            Name = itemView.findViewById(R.id.Name);
            Valueinvoice_date = itemView.findViewById(R.id.Valueinvoice_date);
            Valueinvoice_total_amount = itemView.findViewById(R.id.Valueinvoice_total_amount);
            Valueinvoice_Status = itemView.findViewById(R.id.Valueinvoice_Status);
        }
    }

}
