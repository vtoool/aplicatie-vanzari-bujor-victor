package md.ulim.evidentavanzarilor;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Istoricul vanzarilor (RecyclerView).
 * Cautarea se face dupa produs, cumparator sau data.
 * Apasarea unei vanzari deschide SaleDetailActivity cu sale_id prin Intent.
 */
public class SaleListActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private SaleAdapter adapter;
    private final List<Sale> allSales = new ArrayList<>();

    private EditText etSearch;
    private TextView tvStats;
    private TextView tvEmpty;

    private final ActivityResultLauncher<Intent> saleLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadSales();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sale_list);

        db = new DatabaseHelper(this);
        etSearch = findViewById(R.id.etSearchSale);
        tvStats = findViewById(R.id.tvSaleStats);
        tvEmpty = findViewById(R.id.tvEmptySales);
        Button btnNew = findViewById(R.id.btnNewSaleFromList);

        RecyclerView recycler = findViewById(R.id.recyclerSales);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SaleAdapter(new ArrayList<>(), sale -> {
            Intent intent = new Intent(SaleListActivity.this, SaleDetailActivity.class);
            intent.putExtra("sale_id", sale.getId());
            intent.putExtra("product_name", sale.getProductName());
            saleLauncher.launch(intent);
        });
        recycler.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int s2, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int s2, int c, int a) {
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        btnNew.setOnClickListener(v -> {
            Intent intent = new Intent(SaleListActivity.this, SaleFormActivity.class);
            intent.putExtra("mode", "add");
            saleLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSales();
    }

    private void loadSales() {
        allSales.clear();
        allSales.addAll(db.getAllSales());
        applyFilter();
    }

    private void applyFilter() {
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Sale> filtered = new ArrayList<>();
        long total = 0;
        for (Sale s : allSales) {
            String haystack = ((s.getProductName() == null ? "" : s.getProductName()) + " "
                    + (s.getCustomerName() == null ? "" : s.getCustomerName()) + " "
                    + (s.getSaleDate() == null ? "" : s.getSaleDate())).toLowerCase(Locale.ROOT);
            if (query.isEmpty() || haystack.contains(query)) {
                filtered.add(s);
                total += s.getTotalBani();
            }
        }
        adapter.setSales(filtered);
        tvStats.setText(filtered.size() + " vânzări  •  Total: " + MoneyUtils.format(total));
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.add_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_add) {
            Intent intent = new Intent(this, SaleFormActivity.class);
            intent.putExtra("mode", "add");
            saleLauncher.launch(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
