package md.ulim.evidentavanzarilor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Detaliile unui produs.
 * Primeste product_id si product_name prin Intent (putExtra / getExtra),
 * apoi citeste informatia completa, actuala, din baza de date dupa ID.
 * Modificarea se face cu ProductFormActivity; la RESULT_OK reincarcam datele.
 * Stergerea cere confirmare (AlertDialog) si este blocata daca exista vanzari.
 */
public class ProductDetailActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long productId;
    private Product product;

    private TextView tvName;
    private TextView tvCategory;
    private TextView tvPrice;
    private TextView tvStock;
    private TextView tvStockLevel;
    private TextView tvDescription;
    private ProgressBar progressStock;
    private ImageView imgProduct;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    setResult(RESULT_OK);
                    loadProduct();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        db = new DatabaseHelper(this);

        // Receptia datelor transmise prin Intent.
        productId = getIntent().getLongExtra("product_id", -1);
        String transmittedName = getIntent().getStringExtra("product_name");

        tvName = findViewById(R.id.tvDetailName);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvPrice = findViewById(R.id.tvDetailPrice);
        tvStock = findViewById(R.id.tvDetailStock);
        tvStockLevel = findViewById(R.id.tvStockLevel);
        tvDescription = findViewById(R.id.tvDetailDescription);
        progressStock = findViewById(R.id.progressStock);
        imgProduct = findViewById(R.id.imgProductDetail);

        if (transmittedName != null) {
            tvName.setText(transmittedName); // afisat imediat, apoi inlocuit cu datele din BD
        }

        Button btnEdit = findViewById(R.id.btnEditProduct);
        Button btnDelete = findViewById(R.id.btnDeleteProduct);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ProductDetailActivity.this, ProductFormActivity.class);
            intent.putExtra("mode", "edit");
            intent.putExtra("product_id", productId);
            editLauncher.launch(intent);
        });

        btnDelete.setOnClickListener(v ->
                UiUtils.showConfirmDialog(this, "Ștergere produs",
                        "Sigur doriți să ștergeți produsul \"" + (product != null ? product.getName() : "") + "\"?",
                        this::deleteProduct));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProduct();
    }

    private void loadProduct() {
        product = db.getProductById(productId);
        if (product == null) {
            tvName.setText("Produsul nu a fost găsit.");
            return;
        }
        tvName.setText(product.getName());
        tvCategory.setText(product.getCategory() == null ? "" : product.getCategory());
        tvPrice.setText("Preț unitar: " + MoneyUtils.format(product.getPriceBani()));
        tvStock.setText("Stoc disponibil: " + product.getStock() + " buc.");
        tvDescription.setText("Descriere: " +
                (product.getDescription() == null || product.getDescription().isEmpty()
                        ? "—" : product.getDescription()));
        imgProduct.setImageResource(R.drawable.ic_product);

        // ProgressBar: nivelul stocului fata de un reper de 50 de bucati.
        int level = Math.min(100, Math.round(product.getStock() * 100f / 50f));
        progressStock.setProgress(level);
        tvStockLevel.setText(product.getStock() <= 0 ? "Produs epuizat."
                : product.isLowStock() ? "Stoc scăzut — recomandăm reaprovizionarea."
                : "Nivelul stocului este suficient.");
    }

    private void deleteProduct() {
        if (db.deleteProduct(productId)) {
            Toast.makeText(this, "Produsul a fost șters.", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            UiUtils.showInfoDialog(this, "Ștergere imposibilă",
                    "Produsul nu poate fi șters deoarece există vânzări înregistrate pentru el. "
                            + "Ștergeți mai întâi vânzările respective.");
        }
    }
}
