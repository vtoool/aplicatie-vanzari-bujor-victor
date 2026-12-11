package md.ulim.evidentavanzarilor;

/**
 * Modelul unui produs din baza de date.
 * Pretul este pastrat in bani (ex.: 1850 = 18,50 MDL), ca sa evitam erorile de rotunjire.
 */
public class Product {

    public static final String[] CATEGORIES = {
            "Alimente", "Electrocasnice", "Îmbrăcăminte", "Mobilă",
            "Papetărie", "Tehnică", "Altele"
    };

    /** Pragul sub care stocul este considerat scazut. */
    public static final int LOW_STOCK_THRESHOLD = 5;

    private long id;
    private String name;
    private String category;
    private long priceBani;
    private int stock;
    private String description;

    public Product() {
    }

    public Product(String name, String category, long priceBani, int stock, String description) {
        this.name = name;
        this.category = category;
        this.priceBani = priceBani;
        this.stock = stock;
        this.description = description;
    }

    public boolean isLowStock() {
        return stock <= LOW_STOCK_THRESHOLD;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getPriceBani() { return priceBani; }
    public void setPriceBani(long priceBani) { this.priceBani = priceBani; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return name;
    }
}
