package GUI;

import BLL.User;
import BLL.CatalogService;
import BLL.PurchasingService;
import BLL.StockService;
import BLL.UserService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final UserService userService;
    private final CatalogService catalogService;
    private final PurchasingService purchasingService;
    private final StockService stockService;

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    public LoginFrame(UserService userService,
                      CatalogService catalogService,
                      PurchasingService purchasingService,
                      StockService stockService) {
        this.userService = userService;
        this.catalogService = catalogService;
        this.purchasingService = purchasingService;
        this.stockService = stockService;

        setTitle("Canvas & Care - Login");
        setSize(360, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.LINE_START;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Username:"), c);
        c.gridx = 1; c.gridy = 0; form.add(usernameField, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Password:"), c);
        c.gridx = 1; c.gridy = 1; form.add(passwordField, c);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> tryLogin());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(loginButton);

        getRootPane().setDefaultButton(loginButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private void tryLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter username and password.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userService.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Invalid credentials.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                return;
            }
            new MainFrame(user, userService, catalogService, purchasingService, stockService)
                    .setVisible(true);
            dispose();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error contacting the database:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
