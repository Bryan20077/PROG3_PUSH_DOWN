import java.math.BigDecimal;

public class InvoiceTaxSummary {
    private final int id;
    private final BigDecimal totalHt;
    private final BigDecimal totalVat;
    private final BigDecimal totalTtc;

    public InvoiceTaxSummary(int id, BigDecimal totalHt, BigDecimal totalVat, BigDecimal totalTtc) {
        this.id = id;
        this.totalHt = totalHt;
        this.totalVat = totalVat;
        this.totalTtc = totalTtc;
    }

    public int getId() { return id; }
    public BigDecimal getTotalHt() { return totalHt; }
    public BigDecimal getTotalVat() { return totalVat; }
    public BigDecimal getTotalTtc() { return totalTtc; }

    @Override
    public String toString() {
        return id + " | HT " + totalHt.setScale(2) + " | TVA " + totalVat.setScale(2) + " | TTC " + totalTtc.setScale(2);
    }
}
