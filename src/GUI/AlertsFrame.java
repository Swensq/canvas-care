package GUI;

import BLL.Alert;
import BLL.User;
import BLL.UserRole;
import BLL.StockService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AlertsFrame extends JFrame {

    private final StockService stockService;
    private final User currentUser;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AlertsFrame(StockService stockService, User currentUser) {
        this.stockService = stockService;
        this.currentUser = currentUser;

        setTitle("Alerts");
        setSize(720, 380);
        setLocationRelativeTo(null);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Product", "Date", "Stock", "Reason"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(22);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(makeButton("Refresh",         e -> loadData()));
        if (canWrite()) {
            buttons.add(makeButton("Evaluate now",    e -> evaluate()));
            buttons.add(makeButton("Mark addressed",  e -> markSelected()));
        }
        buttons.add(makeButton("Close",           e -> dispose()));
        add(buttons, BorderLayout.SOUTH);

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
