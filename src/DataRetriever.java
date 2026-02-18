import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class DataRetriever {
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found. Add the driver JAR to the classpath.");
        }
    }
    private final String url;
    private final String user;
    private final String password;

    public DataRetriever(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public List<InvoiceTotal> findInvoiceTotals() throws SQLException {
        String sql = "SELECT i.id,i.customer_name,ROUND(COALESCE(SUM(l.quantity*l.unit_price),0),2) AS total "
                   + "FROM invoice i LEFT JOIN invoice_line l ON l.invoice_id=i.id "
                   + "GROUP BY i.id,i.customer_name ORDER BY i.id";
        List<InvoiceTotal> out = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(url, user, password);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                out.add(new InvoiceTotal(rs.getInt("id"), rs.getString("customer_name"), rs.getBigDecimal("total")));
            }
        }
        return out;
    }

    public List<InvoiceTotalWithStatus> findConfirmedAndPaidInvoiceTotals() throws SQLException {
        String sql = "SELECT i.id,i.customer_name,i.status,ROUND(COALESCE(SUM(l.quantity*l.unit_price),0),2) AS total "
                   + "FROM invoice i LEFT JOIN invoice_line l ON l.invoice_id=i.id "
                   + "WHERE i.status IN ('CONFIRMED','PAID') "
                   + "GROUP BY i.id,i.customer_name,i.status ORDER BY i.id";
        List<InvoiceTotalWithStatus> out = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(url, user, password);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                out.add(new InvoiceTotalWithStatus(rs.getInt("id"), rs.getString("customer_name"), rs.getString("status"), rs.getBigDecimal("total")));
            }
        }
        return out;
    }

    public InvoiceStatusTotals computeStatusTotals() throws SQLException {
        String sql = "SELECT ROUND(COALESCE(SUM(CASE WHEN i.status = 'PAID' THEN l.quantity * l.unit_price ELSE 0 END),0),2) AS total_paid, "
                   + "ROUND(COALESCE(SUM(CASE WHEN i.status = 'CONFIRMED' THEN l.quantity * l.unit_price ELSE 0 END),0),2) AS total_confirmed, "
                   + "ROUND(COALESCE(SUM(CASE WHEN i.status = 'DRAFT' THEN l.quantity * l.unit_price ELSE 0 END),0),2) AS total_draft "
                   + "FROM invoice i LEFT JOIN invoice_line l ON l.invoice_id=i.id";
        try (Connection c = DriverManager.getConnection(url, user, password);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) {
                return new InvoiceStatusTotals(rs.getBigDecimal("total_paid"), rs.getBigDecimal("total_confirmed"), rs.getBigDecimal("total_draft"));
            }
        }
        return new InvoiceStatusTotals(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public BigDecimal computeWeightedTurnover() throws SQLException {
        String sql = "SELECT ROUND(COALESCE(SUM( l.quantity * l.unit_price * CASE WHEN i.status = 'PAID' THEN 1.0 WHEN i.status = 'CONFIRMED' THEN 0.5 ELSE 0 END),0),2) AS weighted_turnover "
                   + "FROM invoice i LEFT JOIN invoice_line l ON l.invoice_id = i.id";
        try (Connection c = DriverManager.getConnection(url, user, password);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getBigDecimal("weighted_turnover");
            }
        }
        return BigDecimal.ZERO;
    }

    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() throws SQLException {
        String sql = "SELECT i.id, ROUND(COALESCE(SUM(l.quantity * l.unit_price),0),2) AS total_ht, "
                   + "ROUND(COALESCE(SUM(l.quantity * l.unit_price),0) * tc.rate / 100,2) AS total_vat, "
                   + "ROUND(COALESCE(SUM(l.quantity * l.unit_price),0) * (1 + tc.rate / 100),2) AS total_ttc "
                   + "FROM invoice i LEFT JOIN invoice_line l ON l.invoice_id = i.id "
                   + "CROSS JOIN (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) tc "
                   + "GROUP BY i.id, tc.rate ORDER BY i.id";
        List<InvoiceTaxSummary> out = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(url, user, password);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                out.add(new InvoiceTaxSummary(rs.getInt("id"), rs.getBigDecimal("total_ht"), rs.getBigDecimal("total_vat"), rs.getBigDecimal("total_ttc")));
            }
        }
        return out;
    }

    public BigDecimal computeWeightedTurnoverTtc() throws SQLException {
        String sql = "SELECT ROUND(COALESCE(SUM( l.quantity * l.unit_price * (1 + tc.rate / 100) * CASE WHEN i.status = 'PAID' THEN 1.0 WHEN i.status = 'CONFIRMED' THEN 0.5 ELSE 0 END),0),2) AS weighted_turnover_ttc "
                   + "FROM invoice i LEFT JOIN invoice_line l ON l.invoice_id = i.id "
                   + "CROSS JOIN (SELECT rate FROM tax_config WHERE label = 'TVA STANDARD' LIMIT 1) tc";
        try (Connection c = DriverManager.getConnection(url, user, password);
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getBigDecimal("weighted_turnover_ttc");
            }
        }
        return BigDecimal.ZERO;
    }
}
