package md.ulim.evidentavanzarilor;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/** Ecranul "Despre aplicatie": informatii academice + statisticile bazei de date. */
public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        DatabaseHelper db = new DatabaseHelper(this);
        TextView tvInfo = findViewById(R.id.tvAboutDbInfo);
        tvInfo.setText("Baza de date locală SQLite (fișierul " + DatabaseHelper.DATABASE_NAME + ") conține acum: "
                + db.getProductCount() + " produse, "
                + db.getCustomerCount() + " cumpărători și "
                + db.getSaleCount() + " vânzări, "
                + "cu o valoare totală a vânzărilor de "
                + MoneyUtils.format(db.getTotalSalesValueBani()) + ".\n\n"
                + "Aplicația funcționează complet offline; datele se păstrează după repornirea aplicației.");
    }
}
