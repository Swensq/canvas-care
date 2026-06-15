package GUI;

import BLL.AmazonStock;
import BLL.PrepStock;
import BLL.User;
import BLL.UserRole;
import BLL.StockService;

import javax.swing.*;
import java.awt.*;

public class StockFrame extends JFrame {

    private final StockService stockService;
    private final User currentUser;

    private final JTextField productIdField  = new JTextField(6);
    private final JLabel     prepValueLabel  = new JLabel("-");
    private final JLabel     fbaValueLabel   = new JLabel("-");
    private final JLabel     fbmValueLabel   = new JLabel("-");
    private final JLabel     totalValueLabel = new JLabel("-");

    public StockFrame(StockService stockService, User currentUser) {
        this.stockService = stockService;
        this.currentUser = currentUser;

        setTitle("Stock");
        setSize(420, 320);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Product id:"));
        top.add(productIdField);
        JButton queryButton = new JButton("Show");
        queryButton.addActionListener(e -> loadStock());
        top.add(queryButton);

        JPanel grid = new JPanel(new GridLayout(0, 2, 6, 6));
        grid.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        grid.add(new JLabel("PREP:"));        grid.add(prepValueLabel);
        grid.add(new JLabel("Amazon FBA:"));  grid.add(fbaValueLabel);
        grid.add(new JLabel("Amazon FBM:"));  grid.add(fbmValueLabel);
        grid.add(new JLabel("CONSOLIDATED:")); grid.add(totalValueLabel);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (canWrite()) {
            buttons.add(makeButton("Update PREP",    e -> updatePrep()));
            buttons.add(makeButton("Update Amazon",  e -> updateAmazon()));
        }
        buttons.add(makeButton("Close",          e -> dispose()));

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private boolean canWrite() {
        return currentUser.getRole() != UserRole.AUDITOR;
    }

    private JButton makeButton(String text, java.awt.event.ActionListener a) {
        JButton b = new JButton(text);
        b.addActionListener(a);
        return b;
    }

    private int readProductId() {
        try {
            return Integer.parseInt(productIdField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a numeric product id.");
            return -1;
        }
    }

    private void loadStock() {
        int id = readProductId();
        if (id < 0) return;
        PrepStock prep  = stockService.getPrep(id);
        AmazonStock amz = stockService.getAmazon(id);
        int total = stockService.consolidated(id);
        prepValueLabel.setText(prep == null ? "0" : String.valueOf(prep.getQuantity()));
        fbaValueLabel.setText(amz  == null ? "0" : String.valueOf(amz.getFbaQty()));
        fbmValueLabel.setText(amz  == null ? "0" : String.valueOf(amz.getFbmQty()));
        totalValueLabel.setText(String.valueOf(total));
    }

    private void updatePrep() {
        int id = readProductId();
        if (id < 0) return;
        String s = JOptionPane.showInputDialog(this, "New PREP quantity:");
        if (s == null) return;
        try {
            stockService.savePrep(id, Integer.parseInt(s.trim()));
            loadStock();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantity must be a number.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateAmazon() {
        int id = readProductId();
        if (id < 0) return;
        JTextField fba = new JTextField("0", 6);
        JTextField fbm = new JTextField("0", 6);
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("FBA qty:")); p.add(fba);
        p.add(new JLabel("FBM qty:")); p.add(fbm);
        int r = JOptionPane.showConfirmDialog(this, p, "Update Amazon stock",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        try {
            stockService.saveAmazon(id,
                    Integer.parseInt(fba.getText().trim()),
                    Integer.parseInt(fbm.getText().trim()));
            loadStock();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantities must be numbers.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
