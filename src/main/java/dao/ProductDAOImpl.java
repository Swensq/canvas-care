package dao;

import model.Product;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import db.DatabaseConnection;
public class ProductDAOImpl implements ProductDAO {

    private final DatabaseConnection db;

    public ProductDAOImpl(DatabaseConnection db) {
        this.db = db;
    }

    @Override
    public void create(Product product) {
        String sql = "INSERT INTO products(sku, name, asin_amazon, category_id, min_stock, critical) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getSku());
            ps.setString(2, product.getName());
            ps.setString(3, product.getAsinAmazon());
            if (product.getCategoryId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, product.getCategoryId());
            }
            ps.setInt(5, product.getMinStock());
            ps.setBoolean(6, product.isCritical());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    product.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving product: " + e.getMessage(), e);
        }
    }

    @Override
    public Product findById(int id) {
        String sql = "SELECT p.*, c.name AS category_name FROM products p " +
                     "LEFT JOIN categories c ON c.id = p.category_id WHERE p.id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding product: " + e.getMessage(), e);
        }
    }

    @Override
    public Product findBySku(String sku) {
        String sql = "SELECT p.*, c.name AS category_name FROM products p " +
                     "LEFT JOIN categories c ON c.id = p.category_id WHERE p.sku = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding product by sku: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT p.*, c.name AS category_name FROM products p " +
                     "LEFT JOIN categories c ON c.id = p.category_id ORDER BY p.id";
        List<Product> list = new ArrayList<>();
        try (PreparedStatement ps = db.get().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing products: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public void update(Product product) {
        String sql = "UPDATE products SET sku = ?, name = ?, asin_amazon = ?, " +
                     "category_id = ?, min_stock = ?, critical = ? WHERE id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setString(1, product.getSku());
            ps.setString(2, product.getName());
            ps.setString(3, product.getAsinAmazon());
            if (product.getCategoryId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, product.getCategoryId());
            }
            ps.setInt(5, product.getMinStock());
            ps.setBoolean(6, product.isCritical());
            ps.setInt(7, product.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating product: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement ps = db.get().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting product: " + e.getMessage(), e);
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setSku(rs.getString("sku"));
        p.setName(rs.getString("name"));
        p.setAsinAmazon(rs.getString("asin_amazon"));
        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            p.setCategoryId(categoryId);
        }
        p.setCategoryName(rs.getString("category_name"));
        p.setMinStock(rs.getInt("min_stock"));
        p.setCritical(rs.getBoolean("critical"));
        return p;
    }
}
