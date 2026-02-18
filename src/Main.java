import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        // Configure JDBC connection here
        String url = "jdbc:postgresql://localhost:5432/invoices_db";
        String user = "invoice_user";
        String pass = "invoice_pwd";

        DataRetriever dr = new DataRetriever(url, user, pass);

        System.out.println("--- Q1: Total par facture ---");
        List<InvoiceTotal> totals = dr.findInvoiceTotals();
        totals.forEach(System.out::println);

        System.out.println("\n--- Q2: Confirmed & Paid ---");
        List<InvoiceTotalWithStatus> cpaid = dr.findConfirmedAndPaidInvoiceTotals();
        cpaid.forEach(System.out::println);

        System.out.println("\n--- Q3: Totaux cumulés par statut ---");
        System.out.println(dr.computeStatusTotals());

        System.out.println("\n--- Q4: Chiffre d'affaires pondéré (HT) ---");
        System.out.println(dr.computeWeightedTurnover());

        System.out.println("\n--- Q5-A: Totaux HT/TVA/TTC par facture ---");
        List<InvoiceTaxSummary> taxSums = dr.findInvoiceTaxSummaries();
        taxSums.forEach(System.out::println);

        System.out.println("\n--- Q5-B: Chiffre d'affaires TTC pondéré ---");
        System.out.println(dr.computeWeightedTurnoverTtc());
    }
}
