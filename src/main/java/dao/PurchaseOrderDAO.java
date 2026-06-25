package dao;

import model.OrderLine;
import model.PurchaseOrder;

import java.util.List;

public interface PurchaseOrderDAO {

    void create(PurchaseOrder order);

    PurchaseOrder findById(int id);

    List<PurchaseOrder> findAll();

    void createLine(OrderLine line);

    List<OrderLine> findLinesByOrderId(int orderId);

    void delete(int id);
}
