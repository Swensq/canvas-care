package service;

import dao.PurchaseOrderDAO;

import java.util.List;

import model.OrderLine;
import model.PurchaseOrder;
public class PurchasingService {

    private final PurchaseOrderDAO purchaseOrderDAO;

    public PurchasingService(PurchaseOrderDAO purchaseOrderDAO) {
        this.purchaseOrderDAO = purchaseOrderDAO;
    }

    public List<PurchaseOrder> listOrders() {
        return purchaseOrderDAO.findAll();
    }

    public PurchaseOrder getOrder(int id) {
        PurchaseOrder order = purchaseOrderDAO.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("Purchase order does not exist: id=" + id);
        }
        return order;
    }

    public PurchaseOrder createOrder(PurchaseOrder order) {
        purchaseOrderDAO.create(order);
        for (OrderLine line : order.getLines()) {
            line.setPurchaseOrderId(order.getId());
            purchaseOrderDAO.createLine(line);
        }
        return order;
    }

    public void deleteOrder(int id) {
        getOrder(id);
        purchaseOrderDAO.delete(id);
    }
}
