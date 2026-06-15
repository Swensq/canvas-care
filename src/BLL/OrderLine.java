package BLL;

public class OrderLine {

    private int id;
    private int purchaseOrderId;
    private int productId;
    private String productSku;     // helper field filled when listing
    private int orderedQty;
    private int shippedQty;
    private int receivedQty;

    public OrderLine() {
    }

    public int inTransitQty() {
        return Math.max(0, shippedQty - receivedQty);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPurchaseOrderId() { return purchaseOrderId; }
    public void setPurchaseOrderId(int purchaseOrderId) { this.purchaseOrderId = purchaseOrderId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public int getOrderedQty() { return orderedQty; }
    public void setOrderedQty(int orderedQty) { this.orderedQty = orderedQty; }

    public int getShippedQty() { return shippedQty; }
    public void setShippedQty(int shippedQty) { this.shippedQty = shippedQty; }

    public int getReceivedQty() { return receivedQty; }
    public void setReceivedQty(int receivedQty) { this.receivedQty = receivedQty; }
}
