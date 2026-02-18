import java.math.BigDecimal;

public class InvoiceStatusTotals {
    private final BigDecimal totalPaid;
    private final BigDecimal totalConfirmed;
    private final BigDecimal totalDraft;

    public InvoiceStatusTotals(BigDecimal totalPaid, BigDecimal totalConfirmed, BigDecimal totalDraft) {
        this.totalPaid = totalPaid;
        this.totalConfirmed = totalConfirmed;
        this.totalDraft = totalDraft;
    }

    public BigDecimal getTotalPaid() { return totalPaid; }
    public BigDecimal getTotalConfirmed() { return totalConfirmed; }
    public BigDecimal getTotalDraft() { return totalDraft; }

    @Override
    public String toString() {
        return "total_paid = " + totalPaid.setScale(2) + "\n"
             + "total_confirmed = " + totalConfirmed.setScale(2) + "\n"
             + "total_draft = " + totalDraft.setScale(2);
    }
}
