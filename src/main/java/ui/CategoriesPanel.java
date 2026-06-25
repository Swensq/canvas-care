package ui;

import model.Category;
import model.User;
import model.UserRole;
import service.CatalogService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CategoriesPanel extends JPanel {

    private final CatalogService catalogService;
    private final User currentUser;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public CategoriesPanel(CatalogService catalogService, User currentUser) {
        this.catalogService = catalogService;
        this.currentUser = currentUser;
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Description"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(22);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel header = new JLabel("Categories");
        header.setFont(header.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(makeButton("Refresh", e -> loadData()));
        if (canWrite()) {
            buttons.add(makeButton("New",     e -> openForm(null)));
            buttons.add(makeButton("Edit",    e -> editSelected()));
            buttons.add(makeButton("Delete",  e -> deleteSelected()));
        }
        root.add(buttons, BorderLayout.SOUTH);
        setLayout(new BorderLayout());
        add(root, BorderLayout.CENTER);

        loadData();
    }

    private boolean canWrite() {
        return currentUser.getRole() != UserRole.AUDITOR;
    }

    private JButton makeButton(String text, java.awt.event.ActionListener a) {
        JButton b = new JButton(text);
        b.addActionListener(a);
        return b;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        for (Category c : catalogService.listCategories()) {
            tableModel.addRow(new Object[]{c.getId(), c.getName(), c.getDescription()});
        }
    }

    private Category selectedCategory() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        for (Category c : catalogService.listCategories()) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    private void editSelected() {
        Category c = selectedCategory();
        if (c != null) openForm(c);
    }

    private void deleteSelected() {
        Category c = selectedCategory();
        if (c == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete category '" + c.getName() + "'?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            catalogService.deleteCategory(c.getId());
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(Category existing) {
        boolean creating = (existing == null);

        JTextField nameField = new JTextField(creating ? "" : existing.getName(), 20);
        JTextField descField = new JTextField(creating ? "" : safe(existing.getDescription()), 30);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Name:"));         form.add(nameField);
        form.add(new JLabel("Description:"));  form.add(descField);

        int result = JOptionPane.showConfirmDialog(this, form,
                creating ? "New category" : "Edit category",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.");
            return;
        }

        try {
            if (creating) {
                catalogService.createCategory(name, descField.getText().trim());
            } else {
                existing.setName(name);
                existing.setDescription(descField.getText().trim());
                catalogService.updateCategory(existing);
            }
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safe(String s) { return s == null ? "" : s; }
}
