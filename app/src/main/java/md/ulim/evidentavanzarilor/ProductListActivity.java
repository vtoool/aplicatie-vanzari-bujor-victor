package md.ulim.evidentavanzarilor;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lista produselor (RecyclerView).
 * Cautarea dupa nume, filtrarea dupa categorie (Spinner) si dupa
 * disponibilitate / stoc scazut (CheckBox-uri) se fac in memorie,
 * pornind de la lista completa citita din baza de date.
 * La apasarea unui produs se deschide ProductDetailActivity cu putExtra("product_id", ...).
 * Adapugarea/modificarea se face cu ProductFormActivity, prin ActivityResultLauncher.
 */
public class ProductListActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ProductAdapter adapter;
    private final List<Product> allProducts = new ArrayList<>();

    private EditText etSearch;
    private Spinner spinnerCategory;
    private CheckBox cbAvailableOnly;
    private CheckBox cbLowStockOnly;
    private TextView tvCount;
    private TextView tvEmpty;

    /** Primeste RESULT_OK de la formular/detalii si reincarca lista. */
    private final ActivityResultLauncher<Intent> formLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadProducts();
                    Toast.makeText(this, "Lista de produse a fost actualizată.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        db = new DatabaseHelper(this);
        etSearch = findViewById(R.id.etSearchProduct);
        spinnerCategory = findViewById(R.id.spinnerCategoryFilter);
        cbAvailableOnly = findViewById(R.id.cbAvailableOnly);
        cbLowStockOnly = findViewById(R.id.cbLowStockOnly);
        tvCount = findViewById(R.id.tvProductCount);
        tvEmpty = findViewById(R.id.tvEmptyProducts);
        Button btnAdd = findViewById(R.id.btnAddProduct);

        RecyclerView recycler = findViewById(R.id.recyclerProducts);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(new ArrayList<>(), product -> {
            // Transmiterea datelor prin Intent: trimitem ID-ul si denumirea produsului.
            Intent intent = new Intent(ProductListActivity.this, ProductDetailActivity.class);
            intent.putExtra("product_id", product.getId());
            intent.putExtra("product_name", product.getName());
            formLauncher.launch(intent);
        });
        recycler.setAdapter(adapter);

        // Spinner de filtrare: "Toate categoriile" + categoriile cunoscute (+ cele din BD).
        List<String> categories = new ArrayList<>();
        categories.add("Toate categoriile");
        for (String c : Product.CATEGORIES) {
            categories.add(c);
        }
        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int count, int after) {
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        spinnerCategory.setOnItemSelectedListener(new SimpleSpinnerListener() {
            @Override public void onItemSelected() { applyFilters(); }
        });
        cbAvailableOnly.setOnCheckedChangeListener((b, checked) -> applyFilters());
        cbLowStockOnly.setOnCheckedChangeListener((b, checked) -> applyFilters());

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(ProductListActivity.this, ProductFormActivity.class);
            intent.putExtra("mode", "add");
            formLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        allProducts.clear();
        allProducts.addAll(db.getAllProducts());
        applyFilters();
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        Object selectedCategory = spinnerCategory.getSelectedItem();
        String category = selectedCategory == null ? null : selectedCategory.toString();
        boolean availableOnly = cbAvailableOnly.isChecked();
        boolean lowStockOnly = cbLowStockOnly.isChecked();

        List<Product> filtered = new ArrayList<>();
        for (Product p : allProducts) {
            if (!query.isEmpty() && (p.getName() == null
                    || !p.getName().toLowerCase(Locale.ROOT).contains(query))) {
                continue;
            }
            if (category != null && !"Toate categoriile".equals(category)
                    && !category.equals(p.getCategory())) {
                continue;
            }
            if (availableOnly && p.getStock() <= 0) {
                continue;
            }
            if (lowStockOnly && !p.isLowStock()) {
                continue;
            }
            filtered.add(p);
        }
        adapter.setProducts(filtered);
        tvCount.setText(filtered.size() + " produse afișate (din " + allProducts.size() + ")");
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
            Intent intent = new Intent(this, ProductFormActivity.class);
            intent.putExtra("mode", "add");
            formLauncher.launch(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Ascultator simplu pentru Spinner (evita repetarea codului in fiecare ecran). */
    public abstract static class SimpleSpinnerListener implements android.widget.AdapterView.OnItemSelectedListener {
        @Override
        public final void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
            onItemSelected();
        }

        @Override
        public final void onNothingSelected(android.widget.AdapterView<?> parent) {
        }

        public abstract void onItemSelected();
    }
}
