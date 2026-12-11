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
 * Lista cumparatorilor (RecyclerView + cautare dupa nume/telefon).
 * Apasarea unui cumparator deschide formularul de modificare,
 * cu ID-ul transmis prin Intent (putExtra).
 */
public class CustomerListActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private CustomerAdapter adapter;
    private final List<Customer> allCustomers = new ArrayList<>();

    private EditText etSearch;
    private TextView tvCount;
    private TextView tvEmpty;

    private final ActivityResultLauncher<Intent> formLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadCustomers();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_list);

        db = new DatabaseHelper(this);
        etSearch = findViewById(R.id.etSearchCustomer);
        tvCount = findViewById(R.id.tvCustomerCount);
        tvEmpty = findViewById(R.id.tvEmptyCustomers);
        Button btnAdd = findViewById(R.id.btnAddCustomer);

        RecyclerView recycler = findViewById(R.id.recyclerCustomers);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CustomerAdapter(new ArrayList<>(), customer -> {
            Intent intent = new Intent(CustomerListActivity.this, CustomerFormActivity.class);
            intent.putExtra("mode", "edit");
            intent.putExtra("customer_id", customer.getId());
            intent.putExtra("customer_name", customer.getName());
            formLauncher.launch(intent);
        });
        recycler.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int count, int after) {
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerListActivity.this, CustomerFormActivity.class);
            intent.putExtra("mode", "add");
            formLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }

    private void loadCustomers() {
        allCustomers.clear();
        allCustomers.addAll(db.getAllCustomers());
        applyFilter();
    }

    private void applyFilter() {
        String query = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Customer> filtered = new ArrayList<>();
        for (Customer c : allCustomers) {
            boolean matches = query.isEmpty()
                    || (c.getName() != null && c.getName().toLowerCase(Locale.ROOT).contains(query))
                    || (c.getPhone() != null && c.getPhone().contains(query));
            if (matches) {
                filtered.add(c);
            }
        }
        adapter.setCustomers(filtered);
        tvCount.setText(filtered.size() + " cumpărători afișați (din " + allCustomers.size() + ")");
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
            Intent intent = new Intent(this, CustomerFormActivity.class);
            intent.putExtra("mode", "add");
            formLauncher.launch(intent);
            Toast.makeText(this, "Completați datele cumpărătorului.", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
