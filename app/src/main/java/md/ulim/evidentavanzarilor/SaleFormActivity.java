package md.ulim.evidentavanzarilor;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Formularul de inregistrare / modificare a unei vanzari.
 *  - produsul si cumparatorul se aleg cu Spinner;
 *  - cantitatea se introduce cu EditText si se poate regla cu SeekBar (sincronizate);
 *  - data se alege cu DatePickerDialog (DatePicker);
 *  - plata se alege cu RadioGroup;
 *  - discountul de 10% se activeaza cu Switch;
 *  - preturile si totalul se calculeaza dinamic (TextView-uri actualizate la fiecare modificare),
 *    folosind SaleCalculator;
 *  - nu se poate vinde mai mult decat stocul disponibil.
 * Salvararea (inclusiv actualizarea stocului) se face tranzational in DatabaseHelper.
 */
public class SaleFormActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private boolean editMode;
    private long saleId = -1;
    private Sale originalSale;

    private final List<Product> products = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();

    private Spinner spinnerProduct;
    private Spinner spinnerCustomer;
    private EditText etQuantity;
    private SeekBar seekQuantity;
    private TextView tvProductInfo;
    private TextView tvDate;
    private android.widget.RadioGroup rgPayment;
    private Switch switchDiscount;

    private TextView tvCalcUnitPrice;
    private TextView tvCalcSubtotal;
    private TextView tvCalcDiscount;
    private TextView tvCalcTotal;

    private Calendar selectedDate = Calendar.getInstance();
    private boolean syncingSeekBar = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sale_form);

        db = new DatabaseHelper(this);

        spinnerProduct = findViewById(R.id.spinnerSaleProduct);
        spinnerCustomer = findViewById(R.id.spinnerSaleCustomer);
        etQuantity = findViewById(R.id.etSaleQuantity);
        seekQuantity = findViewById(R.id.seekQuantity);
        tvProductInfo = findViewById(R.id.tvSelectedProductInfo);
        tvDate = findViewById(R.id.tvSaleDate);
        rgPayment = findViewById(R.id.rgPayment);
        switchDiscount = findViewById(R.id.switchDiscount);
        tvCalcUnitPrice = findViewById(R.id.tvCalcUnitPrice);
        tvCalcSubtotal = findViewById(R.id.tvCalcSubtotal);
        tvCalcDiscount = findViewById(R.id.tvCalcDiscount);
        tvCalcTotal = findViewById(R.id.tvCalcTotal);
        Button btnPickDate = findViewById(R.id.btnPickDate);
        Button btnSave = findViewById(R.id.btnSaveSale);

        loadProductsAndCustomers();

        String mode = getIntent().getStringExtra("mode");
        editMode = "edit".equals(mode);
        saleId = getIntent().getLongExtra("sale_id", -1);

        if (editMode && saleId > 0) {
            setTitle("Modificare vânzare");
            originalSale = db.getSaleById(saleId);
            if (originalSale != null) {
                selectProductById(originalSale.getProductId());
                selectCustomerById(originalSale.getCustomerId());
                etQuantity.setText(String.valueOf(originalSale.getQuantity()));
                selectedDate = UiUtils.parseIsoDate(originalSale.getSaleDate());
                if (Sale.PAYMENT_CARD.equals(originalSale.getPaymentMethod())) {
                    rgPayment.check(R.id.rbCard);
                }
                long subtotal = SaleCalculator.subtotalBani(
                        originalSale.getQuantity(), originalSale.getUnitPriceBani());
                boolean hadDiscount = originalSale.getDiscountBani() > 0
                        && Math.abs(originalSale.getDiscountBani()
                        - SaleCalculator.discountBani(subtotal, true)) < 2;
                switchDiscount.setChecked(hadDiscount);
            }
        } else {
            setTitle("Înregistrare vânzare");
            editMode = false;
        }

        updateDateText();
        updateCalculation();

        // --- Evenimente ---
        spinnerProduct.setOnItemSelectedListener(new ProductListActivity.SimpleSpinnerListener() {
            @Override public void onItemSelected() { updateCalculation(); }
        });
        spinnerCustomer.setOnItemSelectedListener(new ProductListActivity.SimpleSpinnerListener() {
            @Override public void onItemSelected() { updateCalculation(); }
        });

        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                syncSeekBarFromEditText();
                updateCalculation();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        seekQuantity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (syncingSeekBar) {
                    return;
                }
                int value = Math.max(1, progress);
                etQuantity.setText(String.valueOf(value));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        rgPayment.setOnCheckedChangeListener((group, checkedId) -> updateCalculation());
        switchDiscount.setOnCheckedChangeListener((button, checked) -> updateCalculation());

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveSale());
    }

    private void loadProductsAndCustomers() {
        products.clear();
        products.addAll(db.getAllProducts());
        customers.clear();
        customers.addAll(db.getAllCustomers());

        spinnerProduct.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, products));
        spinnerCustomer.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, customers));
    }

    private Product selectedProduct() {
        Object item = spinnerProduct.getSelectedItem();
        return item instanceof Product ? (Product) item : null;
    }

    private Customer selectedCustomer() {
        Object item = spinnerCustomer.getSelectedItem();
        return item instanceof Customer ? (Customer) item : null;
    }

    /** Stocul care poate fi vandut selectand produsul curent (in editare, stocul vanzarii vechi se restituie). */
    private int availableStock(Product product) {
        if (product == null) {
            return 0;
        }
        int available = product.getStock();
        if (editMode && originalSale != null && originalSale.getProductId() == product.getId()) {
            available += originalSale.getQuantity();
        }
        return available;
    }

    private int parseQuantity() {
        String text = etQuantity.getText().toString().trim();
        if (text.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Recalculeaza si afiseaza toate valorile (apelata la orice modificare a formularului). */
    private void updateCalculation() {
        Product product = selectedProduct();
        if (product == null) {
            tvProductInfo.setText("Nu există produse înregistrate. Adăugați mai întâi un produs.");
            tvCalcUnitPrice.setText("Preț unitar: —");
            tvCalcSubtotal.setText("Subtotal: —");
            tvCalcDiscount.setText("Discount (10%): 0,00 MDL");
            tvCalcTotal.setText("Valoare totală: 0,00 MDL");
            seekQuantity.setMax(1);
            return;
        }
        int available = availableStock(product);
        tvProductInfo.setText("Preț unitar: " + MoneyUtils.format(product.getPriceBani())
                + "  •  Stoc disponibil: " + available + " buc.");
        seekQuantity.setMax(Math.max(1, available));

        int quantity = parseQuantity();
        long unitPrice = product.getPriceBani();
        tvCalcUnitPrice.setText("Preț unitar: " + MoneyUtils.format(unitPrice));
        if (quantity <= 0) {
            tvCalcSubtotal.setText("Subtotal: —");
            tvCalcDiscount.setText("Discount (10%): 0,00 MDL");
            tvCalcTotal.setText("Valoare totală: 0,00 MDL");
            return;
        }
        long subtotal = SaleCalculator.subtotalBani(quantity, unitPrice);
        long discount = SaleCalculator.discountBani(subtotal, switchDiscount.isChecked());
        tvCalcSubtotal.setText("Subtotal: " + MoneyUtils.format(subtotal));
        tvCalcDiscount.setText("Discount (10%): " + MoneyUtils.format(discount));
        tvCalcTotal.setText("Valoare totală: " + MoneyUtils.format(subtotal - discount));
    }

    private void syncSeekBarFromEditText() {
        int qty = parseQuantity();
        syncingSeekBar = true;
        seekQuantity.setProgress(Math.max(0, qty));
        syncingSeekBar = false;
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    updateDateText();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH));
        dialog.setTitle("Alegeți data vânzării");
        dialog.show();
    }

    private void updateDateText() {
        tvDate.setText(UiUtils.formatDateRo(UiUtils.toIsoDate(selectedDate))
                + "  (" + UiUtils.toIsoDate(selectedDate) + ")");
    }

    private String selectedPayment() {
        int checkedId = rgPayment.getCheckedRadioButtonId();
        RadioButton selected = findViewById(checkedId);
        return selected != null && selected.getId() == R.id.rbCard
                ? Sale.PAYMENT_CARD : Sale.PAYMENT_CASH;
    }

    private void selectProductById(long id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == id) {
                spinnerProduct.setSelection(i);
                return;
            }
        }
    }

    private void selectCustomerById(long id) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getId() == id) {
                spinnerCustomer.setSelection(i);
                return;
            }
        }
    }

    private void saveSale() {
        Product product = selectedProduct();
        Customer customer = selectedCustomer();

        if (product == null) {
            Toast.makeText(this, "Selectați un produs. Nu există produse înregistrate.", Toast.LENGTH_LONG).show();
            return;
        }
        if (customer == null) {
            Toast.makeText(this, "Selectați un cumpărător. Nu există cumpărători înregistrați.", Toast.LENGTH_LONG).show();
            return;
        }
        int quantity = parseQuantity();
        if (quantity <= 0) {
            etQuantity.setError("Cantitatea trebuie să fie un număr întreg mai mare decât 0.");
            etQuantity.requestFocus();
            return;
        }
        int available = availableStock(product);
        if (quantity > available) {
            etQuantity.setError("Cantitatea depășește stocul disponibil (" + available + " buc.).");
            etQuantity.requestFocus();
            Toast.makeText(this, "Nu puteți vinde mai mult decât stocul disponibil.", Toast.LENGTH_LONG).show();
            return;
        }

        long unitPrice = product.getPriceBani();
        long subtotal = SaleCalculator.subtotalBani(quantity, unitPrice);
        long discount = SaleCalculator.discountBani(subtotal, switchDiscount.isChecked());

        Sale sale = new Sale();
        sale.setProductId(product.getId());
        sale.setCustomerId(customer.getId());
        sale.setQuantity(quantity);
        sale.setUnitPriceBani(unitPrice);
        sale.setDiscountBani(discount);
        sale.setTotalBani(subtotal - discount);
        sale.setSaleDate(UiUtils.toIsoDate(selectedDate));
        sale.setPaymentMethod(selectedPayment());

        boolean ok;
        if (editMode) {
            sale.setId(saleId);
            ok = db.updateSale(sale);
        } else {
            ok = db.addSale(sale);
        }

        if (ok) {
            Toast.makeText(this, editMode ? "Vânzarea a fost modificată." : "Vânzarea a fost înregistrată.",
                    Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Salvarea nu a reușit. Verificați stocul disponibil.", Toast.LENGTH_LONG).show();
        }
    }
}
