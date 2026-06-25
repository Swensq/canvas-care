package ui;

import model.User;
import model.UserRole;
import org.kordamp.ikonli.materialdesign2.MaterialDesignA;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignL;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import org.kordamp.ikonli.materialdesign2.MaterialDesignT;
import org.kordamp.ikonli.materialdesign2.MaterialDesignV;
import org.kordamp.ikonli.materialdesign2.MaterialDesignW;
import service.CatalogService;
import service.PurchasingService;
import service.StockService;
import service.UserService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final User currentUser;
    private final UserService userService;
    private final CatalogService catalogService;
    private final PurchasingService purchasingService;
    private final StockService stockService;

    private final JPanel content = new JPanel(new CardLayout());
    private final Sidebar sidebar;
    private DashboardPanel dashboardPanel;

    public MainFrame(User currentUser,
                     UserService userService,
                     CatalogService catalogService,
                     PurchasingService purchasingService,
                     StockService stockService) {
        this.currentUser = currentUser;
        this.userService = userService;
        this.catalogService = catalogService;
        this.purchasingService = purchasingService;
        this.stockService = stockService;

        setTitle("Canvas & Care - Management System");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        sidebar = new Sidebar(this::onNavigate);
        sidebar.addItem("dashboard",  "Dashboard",       MaterialDesignV.VIEW_DASHBOARD_OUTLINE);
        sidebar.addItem("products",   "Products",        MaterialDesignP.PACKAGE_VARIANT_CLOSED);
        sidebar.addItem("categories", "Categories",      MaterialDesignT.TAG_MULTIPLE_OUTLINE);
        sidebar.addItem("orders",     "Purchase orders", MaterialDesignC.CLIPBOARD_LIST_OUTLINE);
        sidebar.addItem("stock",      "Stock",           MaterialDesignW.WAREHOUSE);
        sidebar.addItem("alerts",     "Alerts",          MaterialDesignA.ALERT_OUTLINE);
        if (currentUser.getRole() == UserRole.ADMIN) {
            sidebar.addItem("users",  "Users",           MaterialDesignA.ACCOUNT_GROUP_OUTLINE);
        }
        sidebar.addSpacer();
        sidebar.addItem("logout",     "Logout",          MaterialDesignL.LOGOUT);

        buildContent();

        content.setBackground(Color.WHITE);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        sidebar.select("dashboard");
        showCard("dashboard");
    }

    private void buildContent() {
        dashboardPanel = new DashboardPanel(userService, catalogService, stockService, currentUser);
        content.add(dashboardPanel,                                                            "dashboard");
        content.add(new ProductsPanel(catalogService, currentUser),                            "products");
        content.add(new CategoriesPanel(catalogService, currentUser),                          "categories");
        content.add(new OrdersPanel(purchasingService, catalogService, currentUser),           "orders");
        content.add(new StockPanel(stockService, currentUser),                                 "stock");
        content.add(new AlertsPanel(stockService, currentUser),                                "alerts");
        if (currentUser.getRole() == UserRole.ADMIN) {
            content.add(new UsersPanel(userService),                                           "users");
        }
    }

    private void onNavigate(String key) {
        if ("logout".equals(key)) {
            dispose();
            new LoginFrame(userService, catalogService, purchasingService, stockService)
                    .setVisible(true);
            return;
        }
        sidebar.select(key);
        showCard(key);
        if ("dashboard".equals(key) && dashboardPanel != null) {
            dashboardPanel.refresh();
        }
    }

    private void showCard(String key) {
        ((CardLayout) content.getLayout()).show(content, key);
    }
}
