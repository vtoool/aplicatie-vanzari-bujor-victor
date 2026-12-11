package md.ulim.evidentavanzarilor;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

/**
 * Ecranul principal (dashboard).
 * Afiseaza statistici calculate la fiecare revenire pe ecran (onResume),
 * astfel lista se actualizeaza automat dupa adaugarea/modificarea datelor.
 * Navigarea se face prin Intent-uri explicite catre celelalte Activity-uri.
 */
public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvProductsCount;
    private TextView tvCustomersCount;
    private TextView tvSalesCount;
    private TextView tvTotalSales;
    private TextView tvLowStock;
    private TextView tvLowStockPercent;
    private ProgressBar progressLowStock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        tvProductsCount = findViewById(R.id.tvProductsCount);
        tvCustomersCount = findViewById(R.id.tvCustomersCount);
        tvSalesCount = findViewById(R.id.tvSalesCount);
        tvTotalSales = findViewById(R.id.tvTotalSales);
        tvLowStock = findViewById(R.id.tvLowStock);
        tvLowStockPercent = findViewById(R.id.tvLowStockPercent);
        progressLowStock = findViewById(R.id.progressLowStock);

        Button btnProducts = findViewById(R.id.btnProducts);
        Button btnCustomers = findViewById(R.id.btnCustomers);
        Button btnSales = findViewById(R.id.btnSales);
        Button btnNewSale = findViewById(R.id.btnNewSale);
        Button btnAbout = findViewById(R.id.btnAbout);

        // Intent explicit + startActivity: trecem la Activity-ul indicat.
        btnProducts.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProductListActivity.class)));
        btnCustomers.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CustomerListActivity.class)));
        btnSales.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SaleListActivity.class)));
        btnNewSale.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SaleFormActivity.class)));
        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    /** Recalculeaza toate cifrele afisate pe dashboard. */
    private void refreshDashboard() {
        int products = db.getProductCount();
        int customers = db.getCustomerCount();
        int sales = db.getSaleCount();
        long total = db.getTotalSalesValueBani();

        tvProductsCount.setText("Număr de produse: " + products);
        tvCustomersCount.setText("Număr de cumpărători: " + customers);
        tvSalesCount.setText("Număr de vânzări: " + sales);
        tvTotalSales.setText("Valoarea totală a vânzărilor: " + MoneyUtils.format(total));

        List<Product> lowStock = db.getLowStockProducts();
        if (lowStock.isEmpty()) {
            tvLowStock.setText("Stoc scăzut: niciun produs.");
            tvLowStockPercent.setText("Toate produsele au stoc suficient.");
            progressLowStock.setProgress(0);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Stoc scăzut (≤ ").append(Product.LOW_STOCK_THRESHOLD).append(" buc.): ");
            for (int i = 0; i < lowStock.size(); i++) {
                Product p = lowStock.get(i);
                if (i > 0) {
                    sb.append("; ");
                }
                sb.append(p.getName()).append(" (").append(p.getStock()).append(" buc.)");
            }
            tvLowStock.setText(sb.toString());
            int percent = products == 0 ? 0 : Math.round(lowStock.size() * 100f / products);
            progressLowStock.setProgress(percent);
            tvLowStockPercent.setText(lowStock.size() + " din " + products
                    + " produse au stoc scăzut (" + percent + "%).");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.action_refresh) {
            refreshDashboard();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
