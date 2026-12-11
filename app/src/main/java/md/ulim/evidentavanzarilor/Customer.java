package md.ulim.evidentavanzarilor;

/**
 * Modelul unui cumparator.
 * salesCount este un camp calculat la citire (numarul de vanzari), folosit in lista.
 */
public class Customer {

    public static final String TYPE_PHYSICAL = "Persoană fizică";
    public static final String TYPE_LEGAL = "Persoană juridică";

    private long id;
    private String name;
    private String phone;
    private String email;
    private String customerType;
    private int salesCount;

    public Customer() {
    }

    public Customer(String name, String phone, String email, String customerType) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.customerType = customerType;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCustomerType() { return customerType; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }

    public int getSalesCount() { return salesCount; }
    public void setSalesCount(int salesCount) { this.salesCount = salesCount; }

    @Override
    public String toString() {
        return name;
    }
}
