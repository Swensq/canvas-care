package model;

import java.math.BigDecimal;

public class SalesReportLine {

    private int id;
    private int salesReportId;
    private int productId;
    private int soldQty;
    private BigDecimal revenue;
    private String currency;
    private int returns;

    public SalesReportLine() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSalesReportId() { return salesReportId; }
    public void setSalesReportId(int salesReportId) { this.salesReportId = salesReportId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getSoldQty() { return soldQty; }
    public void setSoldQty(int soldQty) { this.soldQty = soldQty; }

    public BigDecimal getRevenue() { return revenue; }
    public void setRevenue(BigDecimal revenue) { this.revenue = revenue; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getReturns() { return returns; }
    public void setReturns(int returns) { this.returns = returns; }
}
