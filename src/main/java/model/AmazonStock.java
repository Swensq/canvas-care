package model;

import java.time.LocalDateTime;

public class AmazonStock {

    private int productId;
    private int fbaQty;
    private int fbmQty;
    private LocalDateTime lastUpdated;

    public AmazonStock() {
    }

    public int total() {
        return fbaQty + fbmQty;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getFbaQty() { return fbaQty; }
    public void setFbaQty(int fbaQty) { this.fbaQty = fbaQty; }

    public int getFbmQty() { return fbmQty; }
    public void setFbmQty(int fbmQty) { this.fbmQty = fbmQty; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
