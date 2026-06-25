package ui;

import model.Alert;
import model.Product;
import model.User;
import org.kordamp.ikonli.materialdesign2.MaterialDesignA;
import org.kordamp.ikonli.materialdesign2.MaterialDesignB;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import service.CatalogService;
import service.StockService;
import service.UserService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private final UserService userService;
    private final CatalogService catalogService;
    private final StockService stockService;
    private final User currentUser;

    private final StatCard usersCard;
    private final StatCard productsCard;
    private final StatCard alertsCard;
    private final StatCard dbCard;

    private final InfoListCard alertsList;
    private final InfoListCard lowStockList;

    private final JLabel updatedLabel;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy   HH:mm", Locale.ENGLISH);

    private static final Color BLUE   = new Color(0x4A90E2);
    private static final Color VIOLET = new Color(0x7C3AED);
    private static final Color GREEN  = new Color(0x16A34A);
    private static final Color RED    = new Color(0xDC2626);
    private static final Color AMBER  = new Color(0xF59E0B);

    public DashboardPanel(UserService userService,
                          CatalogService catalogService,
                          StockService stockService,
                          User currentUser) {
        this.userService = userService;
        this.catalogService = catalogService;
        this.stockService = stockService;
        this.currentUser = currentUser;

        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(28, 36, 24, 36));
        setLayout(new BorderLayout(0, 18));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        usersCard    = new StatCard("Total Users",     "0",         MaterialDesignA.ACCOUNT_GROUP_OUTLINE, BLUE);
        productsCard = new StatCard("Total Products",  "0",         MaterialDesignP.PACKAGE_VARIANT_CLOSED, VIOLET);
        alertsCard   = new StatCard("Open Alerts",     "0",         MaterialDesignB.BELL_OUTLINE,           AMBER);
        dbCard       = new StatCard("Database Status", "Connected", MaterialDesignD.DATABASE_CHECK_OUTLINE, GREEN);
        dbCard.setValueColor(GREEN);
        dbCard.setValueFontSize(20f);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 16));
        statsRow.setOpaque(false);
        statsRow.add(usersCard);
        statsRow.add(productsCard);
        statsRow.add(alertsCard);
        statsRow.add(dbCard);
        alertsList   = new InfoListCard("Open alerts",        MaterialDesignA.ALERT_OUTLINE,   AMBER);
        lowStockList = new InfoListCard("Low stock products", MaterialDesignP.PACKAGE_DOWN,    RED);

        JPanel listsRow = new JPanel(new GridLayout(1, 2, 16, 16));
        listsRow.setOpaque(false);
        listsRow.add(alertsList);
        listsRow.add(lowStockList);

        center.add(statsRow, BorderLayout.NORTH);
        center.add(listsRow, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);

        updatedLabel = new JLabel(" ");
        updatedLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        updatedLabel.setForeground(new Color(0x9CA3AF));
        updatedLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        add(updatedLabel, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(0x111827));

        JLabel sub = new JLabel("Welcome back, " + currentUser.getUsername()
                + "  ·  " + currentUser.getRole());
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(new Color(0x6B7280));
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        left.add(title);
        left.add(sub);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    public void refresh() {
        List<User> users = safeList(userService::listAll);
        long activeUsers = users.stream().filter(User::isActive).count();
        usersCard.setValue(String.valueOf(users.size()));
        usersCard.setHint(activeUsers + " active");

        List<Product> products = safeList(catalogService::listProducts);
        long critical = products.stream().filter(Product::isCritical).count();
        productsCard.setValue(String.valueOf(products.size()));
        productsCard.setHint(critical + " marked critical");

        List<Alert> openAlerts = safeList(stockService::openAlerts);
        alertsCard.setValue(String.valueOf(openAlerts.size()));
        alertsCard.setHint(openAlerts.isEmpty() ? "All clear" : "Needs attention");
        alertsCard.setHintColor(openAlerts.isEmpty() ? GREEN : AMBER);

        dbCard.setValue("Connected");
        dbCard.setHint("MySQL · JDBC");
        List<InfoListCard.Row> alertRows = new ArrayList<>();
        for (int i = 0; i < Math.min(openAlerts.size(), 5); i++) {
            Alert a = openAlerts.get(i);
            alertRows.add(new InfoListCard.Row(
                    a.getProductSku() == null ? ("product #" + a.getProductId()) : a.getProductSku(),
                    a.getReason() + "  ·  stock: " + a.getConsolidatedStock(),
                    "open",
                    AMBER));
        }
        alertsList.setItems(alertRows);

        List<InfoListCard.Row> lowRows = new ArrayList<>();
        for (Product p : products) {
            int total;
            try {
                total = stockService.consolidated(p.getId());
            } catch (Exception e) {
                continue;
            }
            if (total < p.getMinStock()) {
                lowRows.add(new InfoListCard.Row(
                        p.getSku() + "  ·  " + p.getName(),
                        "stock " + total + " / min " + p.getMinStock(),
                        p.isCritical() ? "critical" : "low",
                        p.isCritical() ? RED : AMBER));
            }
            if (lowRows.size() >= 5) break;
        }
        lowStockList.setItems(lowRows);

        updatedLabel.setText("Last update:  " + LocalDateTime.now().format(FMT));
    }

    private <T> List<T> safeList(java.util.function.Supplier<List<T>> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
