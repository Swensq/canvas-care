package dao;

import model.OrderLine;
import model.OrderStatus;
import model.PurchaseOrder;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import db.DatabaseConnection;
public class PurchaseOrderDAOImpl implements PurchaseOrderDAO {

    private final DatabaseConnection db;

    public PurchaseOrderDAOImpl(DatabaseConnection db) {
        this.db = db;
    }

    @Override
    public void create(PurchaseOrder order) {
        String sql = "INSERT INTO purchase_orders(supplier, order_date, expected_date, status) " +
                     "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = db.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getSupplier());
            ps.setDate(2, Date.valueOf(order.getOrderDate()));
            ps.setDate(3, order.getExpectedDate() == null ? null : Date.valueOf(order.getExpectedDate()));
            ps.setString(4, order.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving purchase order: " + e.getMessage(), e);
        }
    }

    @Override
    public PurchaseOrder findById(int id) {
        String sql = "SELECT * FROM purchase_orders WHERE id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                PurchaseOrder order = mapOrder(rs);
                order.setLines(findLinesByOrderId(order.getId()));
                return order;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding purchase order: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PurchaseOrder> findAll() {
        String sql = "SELECT * FROM purchase_orders ORDER BY id";
        List<PurchaseOrder> list = new ArrayList<>();
        try (PreparedStatement ps = db.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing purchase orders: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void createLine(OrderLine line) {
        String sql = "INSERT INTO order_lines(purchase_order_id, product_id, ordered_qty, " +
                     "shipped_qty, received_qty) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, line.getPurchaseOrderId());
            ps.setInt(2, line.getProductId());
            ps.setInt(3, line.getOrderedQty());
            ps.setInt(4, line.getShippedQty());
            ps.setInt(5, line.getReceivedQty());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    line.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving order line: " + e.getMessage(), e);
        }
    }

    @Override
    public List<OrderLine> findLinesByOrderId(int orderId) {
        String sql = "SELECT l.*, p.sku AS product_sku FROM order_lines l " +
                     "JOIN products p ON p.id = l.product_id " +
                     "WHERE l.purchase_order_id = ? ORDER BY l.id";
        List<OrderLine> list = new ArrayList<>();
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderLine line = new OrderLine();
                    line.setId(rs.getInt("id"));
                    line.setPurchaseOrderId(rs.getInt("purchase_order_id"));
                    line.setProductId(rs.getInt("product_id"));
                    line.setProductSku(rs.getString("product_sku"));
                    line.setOrderedQty(rs.getInt("ordered_qty"));
                    line.setShippedQty(rs.getInt("shipped_qty"));
                    line.setReceivedQty(rs.getInt("received_qty"));
                    list.add(line);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing order lines: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM purchase_orders WHERE id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting purchase order: " + e.getMessage(), e);
        }
    }

    private PurchaseOrder mapOrder(ResultSet rs) throws SQLException {
        PurchaseOrder o = new PurchaseOrder();
        o.setId(rs.getInt("id"));
        o.setSupplier(rs.getString("supplier"));
        o.setOrderDate(rs.getDate("order_date").toLocalDate());
        Date expected = rs.getDate("expected_date");
        o.setExpectedDate(expected == null ? null : expected.toLocalDate());
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        return o;
    }
}
