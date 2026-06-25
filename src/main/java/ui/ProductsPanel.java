package ui;

import model.Category;
import model.Product;
import model.User;
import model.UserRole;
import service.CatalogService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductsPanel extends JPanel {

    private final CatalogService catalogService;
    private final User currentUser;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ProductsPanel(CatalogService catalogService, User currentUser) {
        this.catalogService = catalogService;
        this.currentUser = currentUser;
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "SKU", "Name", "ASIN", "Category", "MinStock", "Critical"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowHeight(22);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel header = new JLabel("Products");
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

    private JButton makeButton(String text, java.awt.event.ActionListener action) {
        JButton b = new JButton(text);
        b.addActionListener(action);
        return b;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        for (Product p : catalogService.listProducts()) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getSku(),
                    p.getName(),
                    p.getAsinAmazon(),
                    p.getCategoryName(),
                    p.getMinStock(),
                    p.isCritical() ? "yes" : "no"
            });
        }
    }

    private Product selectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        for (Product p : catalogService.listProducts()) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private void editSelected() {
        Product p = selectedProduct();
        if (p != null) {
            openForm(p);
        }
    }

    private void deleteSelected() {
        Product p = selectedProduct();
        if (p == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete product '" + p.getSku() + "'?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            catalogService.deleteProduct(p.getId());
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openForm(Product existing) {
        boolean creating = (existing == null);

        JTextField skuField    = new JTextField(creating ? "" : existing.getSku(), 12);
        JTextField nameField   = new JTextField(creating ? "" : existing.getName(), 18);
        JTextField asinField   = new JTextField(creating ? "" : safe(existing.getAsinAmazon()), 12);
        JTextField minField    = new JTextField(creating ? "0" : String.valueOf(existing.getMinStock()), 6);
        JCheckBox  critField   = new JCheckBox("Critical product", !creating && existing.isCritical());

        List<Category> categories = catalogService.listCategories();
        JComboBox<Object> categoryBox = new JComboBox<>();
        categoryBox.addItem("(no category)");
        for (Category c : categories) {
            categoryBox.addItem(c);
        }
        if (!creating && existing.getCategoryId() != null) {
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getId() == existing.getCategoryId()) {
                    categoryBox.setSelectedIndex(i + 1);
                    break;
                }
            }
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("SKU:"));        form.add(skuField);
        form.add(new JLabel("Name:"));       form.add(nameField);
        form.add(new JLabel("ASIN:"));       form.add(asinField);
        form.add(new JLabel("Category:"));   form.add(categoryBox);
        form.add(new JLabel("Min stock:"));  form.add(minField);
        form.add(new JLabel(""));            form.add(critField);

        int result = JOptionPane.showConfirmDialog(this, form,
                creating ? "New product" : "Edit product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String sku = skuField.getText().trim();
        String name = nameField.getText().trim();
        if (sku.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "SKU and Name are required.");
            return;
        }
        int min;
        try {
            min = Integer.parseInt(minField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Min stock must be a number.");
            return;
        }
        Integer categoryId = null;
        Object selected = categoryBox.getSelectedItem();
        if (selected instanceof Category) {
            categoryId = ((Category) selected).getId();
        }

        try {
            if (creating) {
                Product p = new Product();
                p.setSku(sku);
                p.setName(name);
                p.setAsinAmazon(asinField.getText().trim().isEmpty() ? null : asinField.getText().trim());
                p.setCategoryId(categoryId);
                p.setMinStock(min);
                p.setCritical(critField.isSelected());
                catalogService.createProduct(p);
            } else {
                existing.setSku(sku);
                existing.setName(name);
                existing.setAsinAmazon(asinField.getText().trim().isEmpty() ? null : asinField.getText().trim());
                existing.setCategoryId(categoryId);
                existing.setMinStock(min);
                existing.setCritical(critField.isSelected());
                catalogService.updateProduct(existing);
            }
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safe(String s) { return s == null ? "" : s; }
}
