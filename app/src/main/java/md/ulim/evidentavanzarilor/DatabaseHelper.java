package md.ulim.evidentavanzarilor;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Baza de date SQLite locala (trei tabele legate prin chei straine).
 *
 * Regulile domeniului implementate aici:
 *  - o vanzare se adauga / modifica / sterge INTR-O TRANZACTIE, impreuna cu
 *    actualizarea stocului produsului, ca datele sa nu ramana neconcordante;
 *  - nu se poate vinde mai mult decat stocul disponibil;
 *  - un produs sau un cumparator care are vanzari inregistrate nu poate fi
 *    sters (returnam false, iar interfata afiseaza un mesaj explicativ).
 *
 * Tabele:
 *  products (id, name, category, price_bani, stock, description)
 *  customers(id, name, phone, email, customer_type)
 *  sales    (id, product_id, customer_id, quantity, unit_price_bani,
 *            discount_bani, total_bani, sale_date, payment_method)
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "evidenta_vanzari.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_CUSTOMERS = "customers";
    public static final String TABLE_SALES = "sales";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "category TEXT, " +
                "price_bani INTEGER NOT NULL, " +
                "stock INTEGER NOT NULL DEFAULT 0, " +
                "description TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_CUSTOMERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "phone TEXT, " +
                "email TEXT, " +
                "customer_type TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_SALES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER NOT NULL, " +
                "customer_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "unit_price_bani INTEGER NOT NULL, " +
                "discount_bani INTEGER NOT NULL DEFAULT 0, " +
                "total_bani INTEGER NOT NULL, " +
                "sale_date TEXT, " +
                "payment_method TEXT, " +
                "FOREIGN KEY(product_id) REFERENCES products(id), " +
                "FOREIGN KEY(customer_id) REFERENCES customers(id))");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Pentru aceasta versiune initiala, la schimbarea schemei recreem tabelele.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SALES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CUSTOMERS);
        onCreate(db);
    }

    // ------------------------------------------------------------------
    // Date de demonstratie (inserate o singura data, la crearea bazei)
    // ------------------------------------------------------------------
    private void seedInitialData(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            long laptop = insertProductInternal(db,
                    new Product("Laptop ASUS Vivobook 15", "Tehnică", 1299900, 8, "Procesor Intel Core i5, 16 GB RAM, 512 GB SSD"));
            long telefon = insertProductInternal(db,
                    new Product("Telefon Samsung Galaxy A55", "Tehnică", 749900, 3, "Ecran 6,6\", 128 GB stocare"));
            insertProductInternal(db,
                    new Product("Lapte integral 1 l", "Alimente", 2150, 40, "Proaspat, 3,5% grasime"));
            insertProductInternal(db,
                    new Product("Pâine integrală 500 g", "Alimente", 990, 4, "Proaspata, cu seminte"));
            insertProductInternal(db,
                    new Product("Tricou bărbați, mărimea M", "Îmbrăcăminte", 19900, 25, "Bumbac 100%"));
            insertProductInternal(db,
                    new Product("Scaun de birou", "Mobilă", 159900, 6, "Reglabil pe inaltime"));
            long caiet = insertProductInternal(db,
                    new Product("Caiet A5, 96 de foi", "Papetărie", 1800, 120, "Coperta moale"));
            insertProductInternal(db,
                    new Product("Aspirator Philips", "Electrocasnice", 249900, 2, "2500 W, sac de praf inclus"));

            long ana = insertCustomerInternal(db,
                    new Customer("Ana Popescu", "060123456", "ana.popescu@exemplu.md", Customer.TYPE_PHYSICAL));
            long mihai = insertCustomerInternal(db,
                    new Customer("Mihai Rusu", "069987654", "", Customer.TYPE_PHYSICAL));
            long firma = insertCustomerInternal(db,
                    new Customer("SRL Birotica Plus", "022123456", "contact@biroticaplus.md", Customer.TYPE_LEGAL));
            insertCustomerInternal(db,
                    new Customer("Elena Munteanu", "068555014", "elena.m@exemplu.md", Customer.TYPE_PHYSICAL));

            // Vanzari de exemplu — stocul este actualizat odata cu inserarea.
            insertSeedSale(db, laptop, firma, 1, false, "2026-11-02", Sale.PAYMENT_CARD);
            insertSeedSale(db, productIdByName(db, "Lapte integral 1 l"), ana, 10, false, "2026-11-10", Sale.PAYMENT_CASH);
            insertSeedSale(db, productIdByName(db, "Tricou bărbați, mărimea M"), mihai, 2, true, "2026-11-15", Sale.PAYMENT_CARD);
            insertSeedSale(db, telefon, productIdByNameCustomer(db, "Elena Munteanu"), 1, false, "2026-11-20", Sale.PAYMENT_CARD);
            insertSeedSale(db, caiet, firma, 5, true, "2026-11-25", Sale.PAYMENT_CASH);
            insertSeedSale(db, productIdByName(db, "Pâine integrală 500 g"), ana, 3, false, "2026-12-01", Sale.PAYMENT_CASH);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private long productIdByName(SQLiteDatabase db, String name) {
        Cursor c = db.query(TABLE_PRODUCTS, new String[]{"id"}, "name=?",
                new String[]{name}, null, null, null);
        long id = -1;
        if (c.moveToFirst()) {
            id = c.getLong(0);
        }
        c.close();
        return id;
    }

    private long productIdByNameCustomer(SQLiteDatabase db, String name) {
        Cursor c = db.query(TABLE_CUSTOMERS, new String[]{"id"}, "name=?",
                new String[]{name}, null, null, null);
        long id = -1;
        if (c.moveToFirst()) {
            id = c.getLong(0);
        }
        c.close();
        return id;
    }

    private void insertSeedSale(SQLiteDatabase db, long productId, long customerId,
                                int quantity, boolean discount, String date, String payment) {
        Product p = getProductByIdInternal(db, productId);
        if (p == null) {
            return;
        }
        long subtotal = SaleCalculator.subtotalBani(quantity, p.getPriceBani());
        long discountBani = SaleCalculator.discountBani(subtotal, discount);
        ContentValues v = new ContentValues();
        v.put("product_id", productId);
        v.put("customer_id", customerId);
        v.put("quantity", quantity);
        v.put("unit_price_bani", p.getPriceBani());
        v.put("discount_bani", discountBani);
        v.put("total_bani", subtotal - discountBani);
        v.put("sale_date", date);
        v.put("payment_method", payment);
        db.insert(TABLE_SALES, null, v);
        db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET stock = stock - ? WHERE id = ?",
                new Object[]{quantity, productId});
    }

    // ------------------------------------------------------------------
    // Produse — CRUD
    // ------------------------------------------------------------------
    public long addProduct(Product product) {
        SQLiteDatabase db = getWritableDatabase();
        return insertProductInternal(db, product);
    }

    private long insertProductInternal(SQLiteDatabase db, Product p) {
        ContentValues v = new ContentValues();
        v.put("name", p.getName());
        v.put("category", p.getCategory());
        v.put("price_bani", p.getPriceBani());
        v.put("stock", p.getStock());
        v.put("description", p.getDescription() == null ? "" : p.getDescription());
        return db.insert(TABLE_PRODUCTS, null, v);
    }

    public boolean updateProduct(Product product) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", product.getName());
        v.put("category", product.getCategory());
        v.put("price_bani", product.getPriceBani());
        v.put("stock", product.getStock());
        v.put("description", product.getDescription() == null ? "" : product.getDescription());
        return db.update(TABLE_PRODUCTS, v, "id=?",
                new String[]{String.valueOf(product.getId())}) > 0;
    }

    /** Returneaza false daca produsul are vanzari inregistrate (nu se sterge). */
    public boolean deleteProduct(long productId) {
        if (countSalesForProduct(productId) > 0) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_PRODUCTS, "id=?",
                new String[]{String.valueOf(productId)}) > 0;
    }

    public Product getProductById(long id) {
        return getProductByIdInternal(getReadableDatabase(), id);
    }

    private Product getProductByIdInternal(SQLiteDatabase db, long id) {
        Cursor c = db.query(TABLE_PRODUCTS, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Product p = null;
        if (c.moveToFirst()) {
            p = cursorToProduct(c);
        }
        c.close();
        return p;
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_PRODUCTS, null, null, null,
                null, null, "name ASC");
        while (c.moveToNext()) {
            list.add(cursorToProduct(c));
        }
        c.close();
        return list;
    }

    public List<Product> getLowStockProducts() {
        List<Product> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE_PRODUCTS, null,
                "stock<=?", new String[]{String.valueOf(Product.LOW_STOCK_THRESHOLD)},
                null, null, "stock ASC");
        while (c.moveToNext()) {
            list.add(cursorToProduct(c));
        }
        c.close();
        return list;
    }

    private Product cursorToProduct(Cursor c) {
        Product p = new Product();
        p.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        p.setName(c.getString(c.getColumnIndexOrThrow("name")));
        p.setCategory(c.getString(c.getColumnIndexOrThrow("category")));
        p.setPriceBani(c.getLong(c.getColumnIndexOrThrow("price_bani")));
        p.setStock(c.getInt(c.getColumnIndexOrThrow("stock")));
        p.setDescription(c.getString(c.getColumnIndexOrThrow("description")));
        return p;
    }

    // ------------------------------------------------------------------
    // Cumparatori — CRUD
    // ------------------------------------------------------------------
    public long addCustomer(Customer customer) {
        SQLiteDatabase db = getWritableDatabase();
        return insertCustomerInternal(db, customer);
    }

    private long insertCustomerInternal(SQLiteDatabase db, Customer cu) {
        ContentValues v = new ContentValues();
        v.put("name", cu.getName());
        v.put("phone", cu.getPhone());
        v.put("email", cu.getEmail() == null ? "" : cu.getEmail());
        v.put("customer_type", cu.getCustomerType());
        return db.insert(TABLE_CUSTOMERS, null, v);
    }

    public boolean updateCustomer(Customer customer) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", customer.getName());
        v.put("phone", customer.getPhone());
        v.put("email", customer.getEmail() == null ? "" : customer.getEmail());
        v.put("customer_type", customer.getCustomerType());
        return db.update(TABLE_CUSTOMERS, v, "id=?",
                new String[]{String.valueOf(customer.getId())}) > 0;
    }

    /** Returneaza false daca cumparatorul are vanzari inregistrate (nu se sterge). */
    public boolean deleteCustomer(long customerId) {
        if (countSalesForCustomer(customerId) > 0) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_CUSTOMERS, "id=?",
                new String[]{String.valueOf(customerId)}) > 0;
    }

    public Customer getCustomerById(long id) {
        Cursor c = getReadableDatabase().query(TABLE_CUSTOMERS, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Customer cu = null;
        if (c.moveToFirst()) {
            cu = cursorToCustomer(c);
        }
        c.close();
        return cu;
    }

    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT c.*, COUNT(s.id) AS sales_count FROM " + TABLE_CUSTOMERS + " c " +
                "LEFT JOIN " + TABLE_SALES + " s ON s.customer_id = c.id " +
                "GROUP BY c.id ORDER BY c.name ASC";
        Cursor c = getReadableDatabase().rawQuery(sql, null);
        while (c.moveToNext()) {
            Customer cu = cursorToCustomer(c);
            int idx = c.getColumnIndex("sales_count");
            cu.setSalesCount(idx >= 0 ? c.getInt(idx) : 0);
            list.add(cu);
        }
        c.close();
        return list;
    }

    private Customer cursorToCustomer(Cursor c) {
        Customer cu = new Customer();
        cu.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        cu.setName(c.getString(c.getColumnIndexOrThrow("name")));
        cu.setPhone(c.getString(c.getColumnIndexOrThrow("phone")));
        cu.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        cu.setCustomerType(c.getString(c.getColumnIndexOrThrow("customer_type")));
        return cu;
    }

    // ------------------------------------------------------------------
    // Vanzari — CRUD + reconcilierea stocului (tranzactii)
    // ------------------------------------------------------------------
    public boolean addSale(Sale sale) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Product p = getProductByIdInternal(db, sale.getProductId());
            if (p == null || sale.getQuantity() <= 0 || p.getStock() < sale.getQuantity()) {
                return false;
            }
            db.insert(TABLE_SALES, null, saleToValues(sale));
            db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET stock = stock - ? WHERE id = ?",
                    new Object[]{sale.getQuantity(), sale.getProductId()});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean updateSale(Sale newSale) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Sale old = getSaleByIdInternal(db, newSale.getId());
            if (old == null || newSale.getQuantity() <= 0) {
                return false;
            }
            if (old.getProductId() == newSale.getProductId()) {
                Product p = getProductByIdInternal(db, newSale.getProductId());
                if (p == null) {
                    return false;
                }
                int available = p.getStock() + old.getQuantity();
                if (newSale.getQuantity() > available) {
                    return false;
                }
                int delta = newSale.getQuantity() - old.getQuantity();
                db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET stock = stock - ? WHERE id = ?",
                        new Object[]{delta, newSale.getProductId()});
            } else {
                Product newProduct = getProductByIdInternal(db, newSale.getProductId());
                if (newProduct == null || newProduct.getStock() < newSale.getQuantity()) {
                    return false;
                }
                // Restituim cantitatea veche produsului vechi si scadem din cel nou.
                db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET stock = stock + ? WHERE id = ?",
                        new Object[]{old.getQuantity(), old.getProductId()});
                db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET stock = stock - ? WHERE id = ?",
                        new Object[]{newSale.getQuantity(), newSale.getProductId()});
            }
            db.update(TABLE_SALES, saleToValues(newSale), "id=?",
                    new String[]{String.valueOf(newSale.getId())});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public boolean deleteSale(long saleId) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            Sale old = getSaleByIdInternal(db, saleId);
            if (old == null) {
                return false;
            }
            db.delete(TABLE_SALES, "id=?", new String[]{String.valueOf(saleId)});
            db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET stock = stock + ? WHERE id = ?",
                    new Object[]{old.getQuantity(), old.getProductId()});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    private ContentValues saleToValues(Sale s) {
        ContentValues v = new ContentValues();
        v.put("product_id", s.getProductId());
        v.put("customer_id", s.getCustomerId());
        v.put("quantity", s.getQuantity());
        v.put("unit_price_bani", s.getUnitPriceBani());
        v.put("discount_bani", s.getDiscountBani());
        v.put("total_bani", s.getTotalBani());
        v.put("sale_date", s.getSaleDate());
        v.put("payment_method", s.getPaymentMethod());
        return v;
    }

    public Sale getSaleById(long id) {
        return getSaleByIdInternal(getReadableDatabase(), id);
    }

    private Sale getSaleByIdInternal(SQLiteDatabase db, long id) {
        String sql = "SELECT s.*, p.name AS product_name, c.name AS customer_name FROM " +
                TABLE_SALES + " s " +
                "LEFT JOIN " + TABLE_PRODUCTS + " p ON p.id = s.product_id " +
                "LEFT JOIN " + TABLE_CUSTOMERS + " c ON c.id = s.customer_id " +
                "WHERE s.id = ?";
        Cursor cur = db.rawQuery(sql, new String[]{String.valueOf(id)});
        Sale sale = null;
        if (cur.moveToFirst()) {
            sale = cursorToSale(cur);
        }
        cur.close();
        return sale;
    }

    public List<Sale> getAllSales() {
        List<Sale> list = new ArrayList<>();
        String sql = "SELECT s.*, p.name AS product_name, c.name AS customer_name FROM " +
                TABLE_SALES + " s " +
                "LEFT JOIN " + TABLE_PRODUCTS + " p ON p.id = s.product_id " +
                "LEFT JOIN " + TABLE_CUSTOMERS + " c ON c.id = s.customer_id " +
                "ORDER BY s.sale_date DESC, s.id DESC";
        Cursor cur = getReadableDatabase().rawQuery(sql, null);
        while (cur.moveToNext()) {
            list.add(cursorToSale(cur));
        }
        cur.close();
        return list;
    }

    private Sale cursorToSale(Cursor c) {
        Sale s = new Sale();
        s.setId(c.getLong(c.getColumnIndexOrThrow("id")));
        s.setProductId(c.getLong(c.getColumnIndexOrThrow("product_id")));
        s.setCustomerId(c.getLong(c.getColumnIndexOrThrow("customer_id")));
        s.setQuantity(c.getInt(c.getColumnIndexOrThrow("quantity")));
        s.setUnitPriceBani(c.getLong(c.getColumnIndexOrThrow("unit_price_bani")));
        s.setDiscountBani(c.getLong(c.getColumnIndexOrThrow("discount_bani")));
        s.setTotalBani(c.getLong(c.getColumnIndexOrThrow("total_bani")));
        s.setSaleDate(c.getString(c.getColumnIndexOrThrow("sale_date")));
        s.setPaymentMethod(c.getString(c.getColumnIndexOrThrow("payment_method")));
        int pIdx = c.getColumnIndex("product_name");
        int cIdx = c.getColumnIndex("customer_name");
        s.setProductName(pIdx >= 0 ? c.getString(pIdx) : null);
        s.setCustomerName(cIdx >= 0 ? c.getString(cIdx) : null);
        return s;
    }

    // ------------------------------------------------------------------
    // Statistici pentru ecranul principal
    // ------------------------------------------------------------------
    public int getProductCount() {
        return countRows(TABLE_PRODUCTS);
    }

    public int getCustomerCount() {
        return countRows(TABLE_CUSTOMERS);
    }

    public int getSaleCount() {
        return countRows(TABLE_SALES);
    }

    public long getTotalSalesValueBani() {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(total_bani),0) FROM " + TABLE_SALES, null);
        long total = 0;
        if (c.moveToFirst()) {
            total = c.getLong(0);
        }
        c.close();
        return total;
    }

    private int countRows(String table) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + table, null);
        int n = 0;
        if (c.moveToFirst()) {
            n = c.getInt(0);
        }
        c.close();
        return n;
    }

    private int countSalesForProduct(long productId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_SALES + " WHERE product_id=?",
                new String[]{String.valueOf(productId)});
        int n = 0;
        if (c.moveToFirst()) {
            n = c.getInt(0);
        }
        c.close();
        return n;
    }

    private int countSalesForCustomer(long customerId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_SALES + " WHERE customer_id=?",
                new String[]{String.valueOf(customerId)});
        int n = 0;
        if (c.moveToFirst()) {
            n = c.getInt(0);
        }
        c.close();
        return n;
    }
}
