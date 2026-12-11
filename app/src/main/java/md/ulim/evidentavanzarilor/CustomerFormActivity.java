package md.ulim.evidentavanzarilor;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Formular de adaugare / modificare a unui cumparator.
 * Tipul (persoana fizica / juridica) se alege cu RadioGroup.
 * In modul "edit" butonul de stergere devine vizibil; stergerea cere
 * confirmare si este blocata daca cumparatorul are vanzari.
 * Validari: nume si telefon obligatorii; e-mailul este optional, dar
 * daca este completat trebuie sa aiba un format plauzibil.
 */
public class CustomerFormActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private boolean editMode;
    private long customerId = -1;

    private EditText etName;
    private EditText etPhone;
    private EditText etEmail;
    private RadioGroup rgType;
    private Button btnDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_form);

        db = new DatabaseHelper(this);
        etName = findViewById(R.id.etCustomerName);
        etPhone = findViewById(R.id.etCustomerPhone);
        etEmail = findViewById(R.id.etCustomerEmail);
        rgType = findViewById(R.id.rgCustomerType);
        Button btnSave = findViewById(R.id.btnSaveCustomer);
        btnDelete = findViewById(R.id.btnDeleteCustomer);

        String mode = getIntent().getStringExtra("mode");
        editMode = "edit".equals(mode);
        customerId = getIntent().getLongExtra("customer_id", -1);

        if (editMode && customerId > 0) {
            setTitle("Modificare cumpărător");
            Customer c = db.getCustomerById(customerId);
            if (c != null) {
                etName.setText(c.getName());
                etPhone.setText(c.getPhone());
                etEmail.setText(c.getEmail());
                if (Customer.TYPE_LEGAL.equals(c.getCustomerType())) {
                    rgType.check(R.id.rbLegal);
                } else {
                    rgType.check(R.id.rbPhysical);
                }
            }
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            setTitle("Adăugare cumpărător");
            editMode = false;
        }

        btnSave.setOnClickListener(v -> saveCustomer());
        btnDelete.setOnClickListener(v ->
                UiUtils.showConfirmDialog(this, "Ștergere cumpărător",
                        "Sigur doriți să ștergeți acest cumpărător?", this::deleteCustomer));
    }

    private String selectedType() {
        int checkedId = rgType.getCheckedRadioButtonId();
        RadioButton selected = findViewById(checkedId);
        return selected != null && selected.getId() == R.id.rbLegal
                ? Customer.TYPE_LEGAL : Customer.TYPE_PHYSICAL;
    }

    private void saveCustomer() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Numele și prenumele sunt obligatorii.");
            etName.requestFocus();
            return;
        }
        if (phone.isEmpty()) {
            etPhone.setError("Numărul de telefon este obligatoriu.");
            etPhone.requestFocus();
            return;
        }
        if (phone.replace(" ", "").length() < 6) {
            etPhone.setError("Numărul de telefon pare prea scurt.");
            etPhone.requestFocus();
            return;
        }
        if (!UiUtils.isValidOptionalEmail(email)) {
            etEmail.setError("Adresa de e-mail nu are un format valid.");
            etEmail.requestFocus();
            return;
        }

        Customer customer = new Customer(name, phone, email, selectedType());
        if (editMode) {
            customer.setId(customerId);
            if (db.updateCustomer(customer)) {
                Toast.makeText(this, "Cumpărătorul a fost modificat.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Modificarea nu a reușit.", Toast.LENGTH_SHORT).show();
            }
        } else {
            long newId = db.addCustomer(customer);
            if (newId > 0) {
                Toast.makeText(this, "Cumpărătorul a fost adăugat.", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Adăugarea nu a reușit.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteCustomer() {
        if (db.deleteCustomer(customerId)) {
            Toast.makeText(this, "Cumpărătorul a fost șters.", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            UiUtils.showInfoDialog(this, "Ștergere imposibilă",
                    "Cumpărătorul nu poate fi șters deoarece există vânzări înregistrate pentru el.");
        }
    }
}
