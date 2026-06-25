package ui;

import model.User;
import service.CatalogService;
import service.PurchasingService;
import service.StockService;
import service.UserService;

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
        setSize(420, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JLabel title = new JLabel("Canvas & Care");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(subtitle.getFont().deriveFont(13f));
        subtitle.setForeground(new Color(0x6B7280));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        subtitle.setBorder(BorderFactory.createEmptyBorder(2, 0, 18, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        usernameField.putClientProperty("JTextField.placeholderText", "username");
        passwordField.putClientProperty("JTextField.placeholderText", "password");
        usernameField.setPreferredSize(new Dimension(0, 34));
        passwordField.setPreferredSize(new Dimension(0, 34));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(buildField("Username", usernameField));
        form.add(Box.createVerticalStrut(12));
        form.add(buildField("Password", passwordField));

        JButton loginButton = new JButton("Login");
        loginButton.putClientProperty("JButton.buttonType", "default");
        loginButton.setBackground(new Color(0x4A90E2));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(0, 38));
        loginButton.addActionListener(e -> tryLogin());

        JPanel buttonRow = new JPanel(new BorderLayout());
        buttonRow.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        buttonRow.add(loginButton, BorderLayout.CENTER);

        getRootPane().setDefaultButton(loginButton);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(buttonRow, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel buildField(String labelText, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(12f));
        label.setForeground(new Color(0x4B5563));
        p.add(label, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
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
