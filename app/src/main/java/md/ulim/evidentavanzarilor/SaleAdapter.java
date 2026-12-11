package md.ulim.evidentavanzarilor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

/** Adaptor RecyclerView pentru istoricul de vanzari. */
public class SaleAdapter extends RecyclerView.Adapter<SaleAdapter.SaleViewHolder> {

    public interface OnSaleClickListener {
        void onSaleClick(Sale sale);
    }

    private List<Sale> sales;
    private final OnSaleClickListener listener;

    public SaleAdapter(List<Sale> sales, OnSaleClickListener listener) {
        this.sales = sales;
        this.listener = listener;
    }

    public void setSales(List<Sale> newSales) {
        this.sales = newSales;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        Sale s = sales.get(position);
        holder.tvProduct.setText(s.getProductName() == null ? "(produs șters)" : s.getProductName());
        String meta = String.format(Locale.US, "%s  •  %d buc.  •  %s",
                s.getCustomerName() == null ? "(cumpărător șters)" : s.getCustomerName(),
                s.getQuantity(),
                s.getSaleDate() == null ? "" : UiUtils.formatDateRo(s.getSaleDate()));
        holder.tvMeta.setText(meta);
        holder.tvTotal.setText(MoneyUtils.format(s.getTotalBani()));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSaleClick(s);
            }
        });
    }

    @Override
    public int getItemCount() {
        return sales.size();
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {
        final TextView tvProduct;
        final TextView tvMeta;
        final TextView tvTotal;

        SaleViewHolder(View itemView) {
            super(itemView);
            tvProduct = itemView.findViewById(R.id.tvSaleProduct);
            tvMeta = itemView.findViewById(R.id.tvSaleMeta);
            tvTotal = itemView.findViewById(R.id.tvSaleTotal);
        }
    }
}
