package ui;

import model.OrderLine;
import model.OrderStatus;
import model.Product;
import model.PurchaseOrder;
import model.User;
import model.UserRole;
import service.CatalogService;
import service.PurchasingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class OrdersPanel extends JPanel {

    private final PurchasingService purchasingService;
    private final CatalogService catalogService;
    private final User currentUser;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public OrdersPanel(PurchasingService purchasingService, CatalogService catalogService, User currentUser) {
        this.purchasingService = purchasingService;
        this.catalogService = catalogService;
        this.currentUser = currentUser;
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Supplier", "Date", "Expected", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(22);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel header = new JLabel("Purchase orders");
        header.setFont(header.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(makeButton("Refresh",  e -> loadData()));
        if (canWrite()) {
            buttons.add(makeButton("New",      e -> openNewOrderForm()));
        }
        buttons.add(makeButton("Details",  e -> showDetails()));
        if (canWrite()) {
            buttons.add(makeButton("Delete",   e -> deleteSelected()));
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
        for (PurchaseOrder o : purchasingService.listOrders()) {
            tableModel.addRow(new Object[]{
                    o.getId(), o.getSupplier(), o.getOrderDate(), o.getExpectedDate(), o.getStatus()
            });
        }
    }

    private PurchaseOrder selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        return purchasingService.getOrder(id);
    }

    private void showDetails() {
        PurchaseOrder o;
        try {
            o = selectedOrder();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (o == null) return;

        DefaultTableModel detail = new DefaultTableModel(
                new Object[]{"Line", "Product SKU", "Ordered", "Shipped", "Received"}, 0);
        for (OrderLine l : o.getLines()) {
            detail.addRow(new Object[]{
                    l.getId(), l.getProductSku(),
                    l.getOrderedQty(), l.getShippedQty(), l.getReceivedQty()
            });
        }
        JTable detailTable = new JTable(detail);
        detailTable.setRowHeight(22);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Order #" + o.getId()
                + " - " + o.getSupplier() + " - " + o.getStatus()), BorderLayout.NORTH);
        panel.add(new JScrollPane(detailTable), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(540, 260));

        JOptionPane.showMessageDialog(this, panel, "Order detail", JOptionPane.PLAIN_MESSAGE);
    }

    private void deleteSelected() {
        PurchaseOrder o = selectedOrder();
        if (o == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete order #" + o.getId() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            purchasingService.deleteOrder(o.getId());
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openNewOrderForm() {
        JTextField supplierField = new JTextField(18);
        JTextField expectedField = new JTextField(LocalDate.now().plusDays(30).toString(), 10);

        List<Product> products = catalogService.listProducts();
        if (products.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "There are no products. Create products first.");
            return;
        }
        JComboBox<Object> productBox = new JComboBox<>();
        for (Product p : products) productBox.addItem(p);
        JTextField qtyField = new JTextField("100", 6);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Supplier:"));          form.add(supplierField);
        form.add(new JLabel("Expected (YYYY-MM-DD):")); form.add(expectedField);
        form.add(new JSeparator());                 form.add(new JSeparator());
        form.add(new JLabel("First line product:"));form.add(productBox);
        form.add(new JLabel("Ordered qty:"));       form.add(qtyField);

        int result = JOptionPane.showConfirmDialog(this, form,
                "New purchase order", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String supplier = supplierField.getText().trim();
        if (supplier.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier is required.");
            return;
        }
        LocalDate expected;
        try {
            expected = LocalDate.parse(expectedField.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid expected date.");
            return;
        }
        int qty;
        try { qty = Integer.parseInt(qtyField.getText().trim()); }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be a number.");
            return;
        }
        Product product = (Product) productBox.getSelectedItem();

        PurchaseOrder o = new PurchaseOrder();
        o.setSupplier(supplier);
        o.setOrderDate(LocalDate.now());
        o.setExpectedDate(expected);
        o.setStatus(OrderStatus.CREATED);

        OrderLine line = new OrderLine();
        line.setProductId(product.getId());
        line.setOrderedQty(qty);
        o.addLine(line);

        try {
            purchasingService.createOrder(o);
            loadData();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
