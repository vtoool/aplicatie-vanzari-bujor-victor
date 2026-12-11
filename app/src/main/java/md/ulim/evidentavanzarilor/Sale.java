package md.ulim.evidentavanzarilor;

/**
 * Modelul unei vanzari.
 * unitPriceBani este pretul produsului la momentul vanzarii (nu se schimba
 * daca ulterior este modificat pretul produsului).
 * productName / customerName sunt campuri pentru afisare, completate prin JOIN.
 */
public class Sale {

    public static final String PAYMENT_CASH = "Numerar";
    public static final String PAYMENT_CARD = "Card bancar";

    private long id;
    private long productId;
    private long customerId;
    private int quantity;
    private long unitPriceBani;
    private long discountBani;
    private long totalBani;
    private String saleDate;       // formatul "yyyy-MM-dd"
    private String paymentMethod;
    private String productName;    // pentru afisare (JOIN)
    private String customerName;   // pentru afisare (JOIN)

    public Sale() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }

    public long getCustomerId() { return customerId; }
    public void setCustomerId(long customerId) { this.customerId = customerId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public long getUnitPriceBani() { return unitPriceBani; }
    public void setUnitPriceBani(long unitPriceBani) { this.unitPriceBani = unitPriceBani; }

    public long getDiscountBani() { return discountBani; }
    public void setDiscountBani(long discountBani) { this.discountBani = discountBani; }

    public long getTotalBani() { return totalBani; }
    public void setTotalBani(long totalBani) { this.totalBani = totalBani; }

    public String getSaleDate() { return saleDate; }
    public void setSaleDate(String saleDate) { this.saleDate = saleDate; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
}
