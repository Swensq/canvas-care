package BLL;

import java.time.LocalDateTime;

public class Alert {

    private int id;
    private int productId;
    private String productSku;       // helper field filled when listing
    private LocalDateTime alertDate;
    private String reason;
    private int consolidatedStock;
    private boolean addressed;

    public Alert() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public LocalDateTime getAlertDate() { return alertDate; }
    public void setAlertDate(LocalDateTime alertDate) { this.alertDate = alertDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public int getConsolidatedStock() { return consolidatedStock; }
    public void setConsolidatedStock(int consolidatedStock) { this.consolidatedStock = consolidatedStock; }

    public boolean isAddressed() { return addressed; }
    public void setAddressed(boolean addressed) { this.addressed = addressed; }
}
