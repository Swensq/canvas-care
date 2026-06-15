package GUI;

import BLL.CatalogService;
import BLL.PurchasingService;
import BLL.StockService;
import BLL.UserService;
import DLL.AlertRepository;
import DLL.AlertRepositoryJdbc;
import DLL.CategoryRepository;
import DLL.CategoryRepositoryJdbc;
import DLL.DatabaseConfig;
import DLL.DatabaseConnection;
import DLL.ProductRepository;
import DLL.ProductRepositoryJdbc;
import DLL.PurchaseOrderRepository;
import DLL.PurchaseOrderRepositoryJdbc;
import DLL.StockRepository;
import DLL.StockRepositoryJdbc;
import DLL.UserRepository;
import DLL.UserRepositoryJdbc;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        DatabaseConfig config = new DatabaseConfig();
        DatabaseConnection db = new DatabaseConnection(config);

        UserRepository userRepository           = new UserRepositoryJdbc(db);
        CategoryRepository categoryRepository   = new CategoryRepositoryJdbc(db);
        ProductRepository productRepository     = new ProductRepositoryJdbc(db);
        PurchaseOrderRepository orderRepository = new PurchaseOrderRepositoryJdbc(db);
        StockRepository stockRepository         = new StockRepositoryJdbc(db);
        AlertRepository alertRepository         = new AlertRepositoryJdbc(db);

        UserService userService             = new UserService(userRepository);
        CatalogService catalogService       = new CatalogService(productRepository, categoryRepository);
        PurchasingService purchasingService = new PurchasingService(orderRepository);
        StockService stockService           = new StockService(stockRepository, productRepository, alertRepository);

        SwingUtilities.invokeLater(() ->
                new LoginFrame(userService, catalogService, purchasingService, stockService)
                        .setVisible(true)
        );
    }
}
