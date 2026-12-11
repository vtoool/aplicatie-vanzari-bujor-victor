package md.ulim.evidentavanzarilor;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Formular de adaugare / modificare a unui produs (acelasi ecran pentru ambele cazuri).
 * In modul "edit" primeste product_id prin Intent si completeaza campurile.
 * La salvarea cu succes: setResult(RESULT_OK) + finish().
 * Validari: nume obligatoriu, pret > 0, stoc intreg >= 0.
 */
public class ProductFormActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private boolean editMode;
    private long productId = -1;

    private EditText etName;
    private Spinner spinnerCategory;
    private EditText etPrice;
    private EditText etStock;
    private EditText etDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_form);

        db = new DatabaseHelper(this);
        etName = findViewById(R.id.etProductName);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etPrice = findViewById(R.id.etProductPrice);
        etStock = findViewById(R.id.etProductStock);
        etDescription = findViewById(R.id.etProductDescription);
        Button btnSave = findViewById(R.id.btnSaveProduct);

        spinnerCategory.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Product.CATEGORIES));

        String mode = getIntent().getStringExtra("mode");
        editMode = "edit".equals(mode);
        productId = getIntent().getLongExtra("product_id", -1);

        if (editMode && productId > 0) {
            setTitle("Modificare produs");
            Product p = db.getProductById(productId);
            if (p != null) {
                etName.setText(p.getName());
                setSpinnerSelection(spinnerCategory, p.getCategory());
                etPrice.setText(MoneyUtils.baniToInputText(p.getPriceBani()));
                etStock.setText(String.valueOf(p.getStock()));
                etDescription.setText(p.getDescription());
            }
        } else {
            setTitle("Adăugare produs");
            editMode = false;
        }

        btnSave.setOnClickListener(v -> saveProduct());
    }

    static void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null || spinner.getAdapter() == null) {
            return;
        }
        for (int i = 0; i < spinner.getAdapter().getCount(); i++) {
            Object item = spinner.getAdapter().getItem(i);
            if (item != null && value.equals(item.toString())) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void saveProduct() {
        String name = etName.getText().toString().trim();
        String category = String.valueOf(spinnerCategory.getSelectedItem());
        long priceBani = MoneyUtils.parseLeiToBani(etPrice.getText().toString());
        String stockText = etStock.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        // Validarea campurilor obligatorii si a intervalelor de valori.
        if (name.isEmpty()) {
            etName.setError("Denumirea produsului este obligatorie.");
            etName.requestFocus();
            return;
        }
        if (priceBani < 0) {
            etPrice.setError("Introduceți un preț valid (ex.: 18,50).");
            etPrice.requestFocus();
            return;
        }
        if (priceBani == 0) {
            etPrice.setError("Prețul trebuie să fie mai mare decât 0.");
            etPrice.requestFocus();
            return;
        }
        int stock;
        try {
            stock = Integer.parseInt(stockText);
        } catch (NumberFormatException e) {
            etStock.setError("Introduceți o cantitate întreagă validă.");
            etStock.requestFocus();
            return;
        }
        if (stock < 0) {
            etStock.setError("Cantitatea nu poate fi negativă.");
            etStock.requestFocus();
            return;
        }

        Product product = new Product(name, category, priceBani, stock, description);
        if (editMode) {
            product.setId(productId);
            if (db.updateProduct(product)) {
                Toast.makeText(this, "Produsul a fost modificat.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Modificarea nu a reușit.", Toast.LENGTH_SHORT).show();
            }
        } else {
            long newId = db.addProduct(product);
            if (newId > 0) {
                Toast.makeText(this, "Produsul a fost adăugat.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Adăugarea nu a reușit.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
