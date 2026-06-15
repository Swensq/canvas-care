package BLL;

import DLL.PurchaseOrderRepository;

import java.util.List;

public class PurchasingService {

    private final PurchaseOrderRepository purchaseOrderRepository;

    public PurchasingService(PurchaseOrderRepository purchaseOrderRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    public List<PurchaseOrder> listOrders() {
        return purchaseOrderRepository.findAll();
    }

    public PurchaseOrder getOrder(int id) {
        PurchaseOrder order = purchaseOrderRepository.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("Purchase order does not exist: id=" + id);
        }
        return order;
    }

    public PurchaseOrder createOrder(PurchaseOrder order) {
        purchaseOrderRepository.save(order);
        for (OrderLine line : order.getLines()) {
            line.setPurchaseOrderId(order.getId());
            purchaseOrderRepository.saveLine(line);
        }
        return order;
    }

    public void deleteOrder(int id) {
        getOrder(id); // verifies existence
        purchaseOrderRepository.delete(id);
    }
}
