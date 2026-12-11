package md.ulim.evidentavanzarilor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Detaliile unei vanzari. Primeste sale_id prin Intent si afiseaza
 * produsul, cumparatorul, cantitatea, preturile, data si plata.
 * Modificarea se face cu SaleFormActivity; stergerea cere confirmare
 * si restituie automat cantitatea in stocul produsului (in baza de date).
 */
public class SaleDetailActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long saleId;
    private Sale sale;

    private TextView tvProduct;
    private TextView tvCustomer;
    private TextView tvQty;
    private TextView tvUnitPrice;
    private TextView tvDiscount;
    private TextView tvTotal;
    private TextView tvDate;
    private TextView tvPayment;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    setResult(RESULT_OK);
                    loadSale();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sale_detail);

        db = new DatabaseHelper(this);
        saleId = getIntent().getLongExtra("sale_id", -1);

        tvProduct = findViewById(R.id.tvSaleDetailProduct);
        tvCustomer = findViewById(R.id.tvSaleDetailCustomer);
        tvQty = findViewById(R.id.tvSaleDetailQty);
        tvUnitPrice = findViewById(R.id.tvSaleDetailUnitPrice);
        tvDiscount = findViewById(R.id.tvSaleDetailDiscount);
        tvTotal = findViewById(R.id.tvSaleDetailTotal);
        tvDate = findViewById(R.id.tvSaleDetailDate);
        tvPayment = findViewById(R.id.tvSaleDetailPayment);

        String transmittedProduct = getIntent().getStringExtra("product_name");
        if (transmittedProduct != null) {
            tvProduct.setText(transmittedProduct);
        }

        Button btnEdit = findViewById(R.id.btnEditSale);
        Button btnDelete = findViewById(R.id.btnDeleteSale);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(SaleDetailActivity.this, SaleFormActivity.class);
            intent.putExtra("mode", "edit");
            intent.putExtra("sale_id", saleId);
            editLauncher.launch(intent);
        });

        btnDelete.setOnClickListener(v ->
                UiUtils.showConfirmDialog(this, "Ștergere vânzare",
                        "Sigur doriți să ștergeți această vânzare? Cantitatea va fi restituită în stoc.",
                        this::deleteSale));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSale();
    }

    private void loadSale() {
        sale = db.getSaleById(saleId);
        if (sale == null) {
            tvProduct.setText("Vânzarea nu a fost găsită.");
            return;
        }
        tvProduct.setText(sale.getProductName() == null ? "(produs șters)" : sale.getProductName());
        tvCustomer.setText(sale.getCustomerName() == null ? "(cumpărător șters)" : sale.getCustomerName());
        tvQty.setText("Cantitate: " + sale.getQuantity() + " buc.");
        tvUnitPrice.setText("Preț unitar: " + MoneyUtils.format(sale.getUnitPriceBani()));
        tvDiscount.setText("Discount: " + MoneyUtils.format(sale.getDiscountBani()));
        tvTotal.setText("Valoare totală: " + MoneyUtils.format(sale.getTotalBani()));
        tvDate.setText("Data: " + UiUtils.formatDateRo(sale.getSaleDate()));
        tvPayment.setText("Plată: " + (sale.getPaymentMethod() == null ? "—" : sale.getPaymentMethod()));
    }

    private void deleteSale() {
        if (db.deleteSale(saleId)) {
            Toast.makeText(this, "Vânzarea a fost ștearsă, stocul a fost actualizat.", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Ștergerea nu a reușit.", Toast.LENGTH_SHORT).show();
        }
    }
}
