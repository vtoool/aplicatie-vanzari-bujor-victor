package md.ulim.evidentavanzarilor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Adaptor RecyclerView pentru lista de cumparatori. */
public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {

    public interface OnCustomerClickListener {
        void onCustomerClick(Customer customer);
    }

    private List<Customer> customers;
    private final OnCustomerClickListener listener;

    public CustomerAdapter(List<Customer> customers, OnCustomerClickListener listener) {
        this.customers = customers;
        this.listener = listener;
    }

    public void setCustomers(List<Customer> newCustomers) {
        this.customers = newCustomers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_customer, parent, false);
        return new CustomerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        Customer c = customers.get(position);
        holder.tvName.setText(c.getName());
        String meta = (c.getPhone() == null ? "" : c.getPhone())
                + " • " + (c.getCustomerType() == null ? "" : c.getCustomerType());
        holder.tvMeta.setText(meta);
        holder.tvSalesCount.setText(c.getSalesCount() + " vânzări");
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCustomerClick(c);
            }
        });
    }

    @Override
    public int getItemCount() {
        return customers.size();
    }

    static class CustomerViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvMeta;
        final TextView tvSalesCount;

        CustomerViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCustomerName);
            tvMeta = itemView.findViewById(R.id.tvCustomerMeta);
            tvSalesCount = itemView.findViewById(R.id.tvCustomerSalesCount);
        }
    }
}
