import com.formdev.flatlaf.FlatLightLaf;

import dao.AlertDAO;
import dao.AlertDAOImpl;
import dao.CategoryDAO;
import dao.CategoryDAOImpl;
import dao.ProductDAO;
import dao.ProductDAOImpl;
import dao.PurchaseOrderDAO;
import dao.PurchaseOrderDAOImpl;
import dao.StockDAO;
import dao.StockDAOImpl;
import dao.UserDAO;
import dao.UserDAOImpl;
import db.DatabaseConfig;
import db.DatabaseConnection;
import service.CatalogService;
import service.PurchasingService;
import service.StockService;
import service.UserService;
import ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Component.accentColor", new Color(0x4A90E2));
        UIManager.put("Component.focusColor", new Color(0x4A90E2));
        UIManager.put("Table.rowHeight", 26);
        UIManager.put("Table.font", new Font("SansSerif", Font.PLAIN, 13));
        UIManager.put("TableHeader.font", new Font("SansSerif", Font.BOLD, 13));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 8);

        DatabaseConfig config = new DatabaseConfig();
        DatabaseConnection db = new DatabaseConnection(config);

        UserDAO userDAO                   = new UserDAOImpl(db);
        CategoryDAO categoryDAO           = new CategoryDAOImpl(db);
        ProductDAO productDAO             = new ProductDAOImpl(db);
        PurchaseOrderDAO purchaseOrderDAO = new PurchaseOrderDAOImpl(db);
        StockDAO stockDAO                 = new StockDAOImpl(db);
        AlertDAO alertDAO                 = new AlertDAOImpl(db);

        UserService userService             = new UserService(userDAO);
        CatalogService catalogService       = new CatalogService(productDAO, categoryDAO);
        PurchasingService purchasingService = new PurchasingService(purchaseOrderDAO);
        StockService stockService           = new StockService(stockDAO, productDAO, alertDAO);

        SwingUtilities.invokeLater(() ->
                new LoginFrame(userService, catalogService, purchasingService, stockService)
                        .setVisible(true)
        );
    }
}
