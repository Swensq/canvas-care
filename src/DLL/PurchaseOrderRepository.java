package DLL;

import BLL.OrderLine;
import BLL.PurchaseOrder;

import java.util.List;

public interface PurchaseOrderRepository {

    void save(PurchaseOrder order);

    PurchaseOrder findById(int id);

    List<PurchaseOrder> findAll();

    void saveLine(OrderLine line);

    List<OrderLine> findLinesByOrderId(int orderId);

    void delete(int id);
}
