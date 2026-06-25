package model;

import java.time.LocalDate;

public class Receipt {

    private int id;
    private int orderLineId;
    private Integer userId;
    private LocalDate receiptDate;
    private int qty;

    public Receipt() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderLineId() { return orderLineId; }
    public void setOrderLineId(int orderLineId) { this.orderLineId = orderLineId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public LocalDate getReceiptDate() { return receiptDate; }
    public void setReceiptDate(LocalDate receiptDate) { this.receiptDate = receiptDate; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }
}
