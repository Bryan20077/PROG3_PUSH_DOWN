import java.math.BigDecimal;

public class InvoiceTotal {
    private final int id;
    private final String customerName;
    private final BigDecimal total;

    public InvoiceTotal(int id, String customerName, BigDecimal total) {
        this.id = id;
        this.customerName = customerName;
        this.total = total;
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public BigDecimal getTotal() { return total; }

    @Override
    public String toString() {
        return id + " | " + customerName + " | " + total.setScale(2);
    }
}
