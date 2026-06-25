package dao;

import model.Alert;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import db.DatabaseConnection;
public class AlertDAOImpl implements AlertDAO {

    private final DatabaseConnection db;

    public AlertDAOImpl(DatabaseConnection db) {
        this.db = db;
    }

    @Override
    public void create(Alert alert) {
        String sql = "INSERT INTO alerts(product_id, reason, consolidated_stock, addressed) " +
                     "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = db.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, alert.getProductId());
            ps.setString(2, alert.getReason());
            ps.setInt(3, alert.getConsolidatedStock());
            ps.setBoolean(4, alert.isAddressed());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    alert.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving alert: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Alert> findOpen() {
        String sql = "SELECT a.*, p.sku AS product_sku FROM alerts a " +
                     "JOIN products p ON p.id = a.product_id " +
                     "WHERE a.addressed = FALSE ORDER BY a.alert_date DESC";
        List<Alert> list = new ArrayList<>();
        try (PreparedStatement ps = db.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Alert a = new Alert();
                a.setId(rs.getInt("id"));
                a.setProductId(rs.getInt("product_id"));
                a.setProductSku(rs.getString("product_sku"));
                Timestamp ts = rs.getTimestamp("alert_date");
                if (ts != null) {
                    a.setAlertDate(ts.toLocalDateTime());
                }
                a.setReason(rs.getString("reason"));
                a.setConsolidatedStock(rs.getInt("consolidated_stock"));
                a.setAddressed(rs.getBoolean("addressed"));
                list.add(a);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing alerts: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void markAddressed(int alertId) {
        String sql = "UPDATE alerts SET addressed = TRUE WHERE id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, alertId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating alert: " + e.getMessage(), e);
        }
    }
}
