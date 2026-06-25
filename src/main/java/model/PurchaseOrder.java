package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrder {

    private int id;
    private String supplier;
    private LocalDate orderDate;
    private LocalDate expectedDate;
    private OrderStatus status;
    private List<OrderLine> lines = new ArrayList<>();

    public PurchaseOrder() {
    }

    public void addLine(OrderLine line) {
        lines.add(line);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public LocalDate getExpectedDate() { return expectedDate; }
    public void setExpectedDate(LocalDate expectedDate) { this.expectedDate = expectedDate; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public List<OrderLine> getLines() { return lines; }
    public void setLines(List<OrderLine> lines) { this.lines = lines; }
}
