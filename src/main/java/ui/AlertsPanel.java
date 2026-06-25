package ui;

import model.Alert;
import model.User;
import model.UserRole;
import service.StockService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import model.Product;
public class AlertsPanel extends JPanel {

    private final StockService stockService;
    private final User currentUser;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AlertsPanel(StockService stockService, User currentUser) {
        this.stockService = stockService;
        this.currentUser = currentUser;
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Product", "Date", "Stock", "Reason"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(22);
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel header = new JLabel("Alerts");
        header.setFont(header.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        root.add(header, BorderLayout.NORTH);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(makeButton("Refresh",         e -> loadData()));
        if (canWrite()) {
            buttons.add(makeButton("Evaluate now",    e -> evaluate()));
            buttons.add(makeButton("Mark addressed",  e -> markSelected()));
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
        for (Alert a : stockService.openAlerts()) {
            tableModel.addRow(new Object[]{
                    a.getId(), a.getProductSku(), a.getAlertDate(),
                    a.getConsolidatedStock(), a.getReason()
            });
        }
    }

    private void evaluate() {
        List<Alert> created = stockService.evaluateAlerts();
        JOptionPane.showMessageDialog(this,
                "Generated " + created.size() + " new alert(s).");
        loadData();
    }

    private void markSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        stockService.closeAlert(id);
        loadData();
    }
}
