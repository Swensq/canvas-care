package ui;

import service.Hash;
import model.User;
import model.UserRole;
import service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UsersPanel extends JPanel {

    private final UserService userService;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public UsersPanel(UserService userService) {
        this.userService = userService;
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Username", "Email", "Role", "Active"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(22);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel header = new JLabel("Users");
        header.setFont(header.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(makeButton("Refresh", e -> loadData()));
        buttons.add(makeButton("New",     e -> openForm(null)));
        buttons.add(makeButton("Edit",    e -> editSelected()));
        buttons.add(makeButton("Delete",  e -> deleteSelected()));
        root.add(buttons, BorderLayout.SOUTH);
        setLayout(new BorderLayout());
        add(root, BorderLayout.CENTER);

        loadData();
    }

    private JButton makeButton(String text, java.awt.event.ActionListener a) {
        JButton b = new JButton(text);
        b.addActionListener(a);
        return b;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        for (User u : userService.listAll()) {
            tableModel.addRow(new Object[]{
                    u.getId(), u.getUsername(), u.getEmail(), u.getRole(),
                    u.isActive() ? "yes" : "no"
            });
        }
    }

    private User selectedUser() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        for (User u : userService.listAll()) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    private void editSelected() {
        User u = selectedUser();
        if (u != null) openForm(u);
    }

    private void deleteSelected() {
        User u = selectedUser();
        if (u == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete user '" + u.getUsername() + "'?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            userService.deleteUser(u.getId());
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(User existing) {
        boolean creating = (existing == null);

        JTextField usernameField = new JTextField(creating ? "" : existing.getUsername(), 15);
        JTextField emailField    = new JTextField(creating ? "" : existing.getEmail(), 20);
        JPasswordField passField = new JPasswordField(15);
        JComboBox<UserRole> roleBox = new JComboBox<>(UserRole.values());
        if (!creating) roleBox.setSelectedItem(existing.getRole());
        JCheckBox activeBox = new JCheckBox("Active", creating || existing.isActive());

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Username:"));   form.add(usernameField);
        form.add(new JLabel("Email:"));      form.add(emailField);
        form.add(new JLabel(creating ? "Password:" : "Password (leave empty to keep):"));
        form.add(passField);
        form.add(new JLabel("Role:"));       form.add(roleBox);
        form.add(new JLabel(""));            form.add(activeBox);

        if (!creating) {
            usernameField.setEditable(false);
        }

        int result = JOptionPane.showConfirmDialog(this, form,
                creating ? "New user" : "Edit user",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = new String(passField.getPassword());

        if (username.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and email are required.");
            return;
        }
        if (creating && password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Password is required for new users.");
            return;
        }

        try {
            if (creating) {
                userService.createUser(username, email, password, (UserRole) roleBox.getSelectedItem());
            } else {
                existing.setEmail(email);
                existing.setRole((UserRole) roleBox.getSelectedItem());
                existing.setActive(activeBox.isSelected());
                if (!password.isEmpty()) {
                    existing.setPasswordHash(Hash.sha256(password));
                }
                userService.updateUser(existing);
            }
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
