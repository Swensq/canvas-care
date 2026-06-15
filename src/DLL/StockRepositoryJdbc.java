package DLL;

import BLL.AmazonStock;
import BLL.PrepStock;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class StockRepositoryJdbc implements StockRepository {

    private final DatabaseConnection db;

    public StockRepositoryJdbc(DatabaseConnection db) {
        this.db = db;
    }

    @Override
    public PrepStock findPrepByProductId(int productId) {
        String sql = "SELECT * FROM prep_stock WHERE product_id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                PrepStock s = new PrepStock();
                s.setProductId(rs.getInt("product_id"));
                s.setQuantity(rs.getInt("quantity"));
                Timestamp ts = rs.getTimestamp("last_updated");
                if (ts != null) {
                    s.setLastUpdated(ts.toLocalDateTime());
                }
                return s;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error reading prep stock: " + e.getMessage(), e);
        }
    }

    @Override
    public AmazonStock findAmazonByProductId(int productId) {
        String sql = "SELECT * FROM amazon_stock WHERE product_id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                AmazonStock s = new AmazonStock();
                s.setProductId(rs.getInt("product_id"));
                s.setFbaQty(rs.getInt("fba_qty"));
                s.setFbmQty(rs.getInt("fbm_qty"));
                Timestamp ts = rs.getTimestamp("last_updated");
                if (ts != null) {
                    s.setLastUpdated(ts.toLocalDateTime());
                }
                return s;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error reading amazon stock: " + e.getMessage(), e);
        }
    }

    @Override
    public void upsertPrep(PrepStock stock) {
        // "INSERT ... ON DUPLICATE KEY UPDATE" is MySQL syntax for upsert
        String sql = "INSERT INTO prep_stock(product_id, quantity, last_updated) " +
                     "VALUES (?, ?, NOW()) " +
                     "ON DUPLICATE KEY UPDATE quantity = VALUES(quantity), last_updated = NOW()";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, stock.getProductId());
            ps.setInt(2, stock.getQuantity());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving prep stock: " + e.getMessage(), e);
        }
    }

    @Override
    public void upsertAmazon(AmazonStock stock) {
        String sql = "INSERT INTO amazon_stock(product_id, fba_qty, fbm_qty, last_updated) " +
                     "VALUES (?, ?, ?, NOW()) " +
                     "ON DUPLICATE KEY UPDATE fba_qty = VALUES(fba_qty), " +
                     "fbm_qty = VALUES(fbm_qty), last_updated = NOW()";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, stock.getProductId());
            ps.setInt(2, stock.getFbaQty());
            ps.setInt(3, stock.getFbmQty());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error saving amazon stock: " + e.getMessage(), e);
        }
    }
}
