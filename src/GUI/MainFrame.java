package GUI;

import BLL.User;
import BLL.UserRole;
import BLL.CatalogService;
import BLL.PurchasingService;
import BLL.StockService;
import BLL.UserService;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final User currentUser;
    private final UserService userService;
    private final CatalogService catalogService;
    private final PurchasingService purchasingService;
    private final StockService stockService;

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

        setTitle("Canvas & Care - Main menu (" + currentUser.getUsername()
                + " / " + currentUser.getRole() + ")");
        setSize(560, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JLabel welcome = new JLabel(
                "Welcome, " + currentUser.getUsername() + "  (" + currentUser.getRole() + ")",
                SwingConstants.CENTER);
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 16f));
        welcome.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        java.util.List<JButton> menuButtons = new java.util.ArrayList<>();
        menuButtons.add(menuButton("Products",        e -> new ProductsFrame(catalogService, currentUser).setVisible(true)));
        menuButtons.add(menuButton("Categories",      e -> new CategoriesFrame(catalogService, currentUser).setVisible(true)));
        menuButtons.add(menuButton("Purchase orders", e -> new OrdersFrame(purchasingService, catalogService, currentUser).setVisible(true)));
        menuButtons.add(menuButton("Stock",           e -> new StockFrame(stockService, currentUser).setVisible(true)));
        menuButtons.add(menuButton("Alerts",          e -> new AlertsFrame(stockService, currentUser).setVisible(true)));
        if (currentUser.getRole() == UserRole.ADMIN) {
            menuButtons.add(menuButton("Users", e -> new UsersFrame(userService).setVisible(true)));
        }

        int rows = (menuButtons.size() + 1) / 2;
        JPanel buttons = new JPanel(new GridLayout(rows, 2, 10, 10));
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        for (JButton b : menuButtons) {
            buttons.add(b);
        }

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(userService, catalogService, purchasingService, stockService)
                    .setVisible(true);
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(logoutButton);

        setLayout(new BorderLayout());
        add(welcome, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private JButton menuButton(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.addActionListener(action);
        return b;
    }
}
