import java.math.BigDecimal;

public class InvoiceTotalWithStatus {
    private final int id;
    private final String customerName;
    private final String status;
    private final BigDecimal total;

    public InvoiceTotalWithStatus(int id, String customerName, String status, BigDecimal total) {
        this.id = id;
        this.customerName = customerName;
        this.status = status;
        this.total = total;
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getStatus() { return status; }
    public BigDecimal getTotal() { return total; }

    @Override
    public String toString() {
        return id + " | " + customerName + " | " + status + " | " + total.setScale(2);
    }
}
