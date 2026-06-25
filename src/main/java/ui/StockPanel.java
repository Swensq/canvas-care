package ui;

import model.AmazonStock;
import model.PrepStock;
import model.Product;
import model.User;
import model.UserRole;
import service.StockService;

import javax.swing.*;
import java.awt.*;

public class StockPanel extends JPanel {

    private final StockService stockService;
    private final User currentUser;

    private final JTextField productIdField  = new JTextField(6);
    private final JLabel     prepValueLabel  = new JLabel("-");
    private final JLabel     fbaValueLabel   = new JLabel("-");
    private final JLabel     fbmValueLabel   = new JLabel("-");
    private final JLabel     totalValueLabel = new JLabel("-");

    public StockPanel(StockService stockService, User currentUser) {
        this.stockService = stockService;
        this.currentUser = currentUser;
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel header = new JLabel("Stock");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 18f));

        JPanel queryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JLabel idLabel = new JLabel("Product id");
        productIdField.putClientProperty("JTextField.placeholderText", "e.g. 1");
        productIdField.setColumns(8);
        JButton queryButton = new JButton("Show");
        queryButton.addActionListener(e -> loadStock());
        queryRow.add(idLabel);
        queryRow.add(productIdField);
        queryRow.add(queryButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(header, BorderLayout.NORTH);
        top.add(queryRow, BorderLayout.SOUTH);

        JPanel valuesCard = new JPanel(new GridBagLayout());
        valuesCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5E7EB), 1, true),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)));
        valuesCard.setBackground(new Color(0xFAFAFA));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 16);
        c.anchor = GridBagConstraints.LINE_START;
        Font lblFont = new JLabel().getFont().deriveFont(13f);
        Font valFont = lblFont.deriveFont(Font.BOLD, 15f);

        addRow(valuesCard, c, 0, "PREP",        prepValueLabel, lblFont, valFont);
        addRow(valuesCard, c, 1, "Amazon FBA",  fbaValueLabel,  lblFont, valFont);
        addRow(valuesCard, c, 2, "Amazon FBM",  fbmValueLabel,  lblFont, valFont);

        JSeparator sep = new JSeparator();
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 0, 8, 0);
        valuesCard.add(sep, c);
        c.gridwidth = 1; c.fill = GridBagConstraints.NONE; c.insets = new Insets(6, 6, 6, 16);

        totalValueLabel.setFont(valFont.deriveFont(Font.BOLD, 18f));
        addRow(valuesCard, c, 4, "Consolidated", totalValueLabel, lblFont.deriveFont(Font.BOLD), totalValueLabel.getFont());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        if (canWrite()) {
            buttons.add(makeButton("Update PREP",    e -> updatePrep()));
            buttons.add(makeButton("Update Amazon",  e -> updateAmazon()));
        }
        root.add(top, BorderLayout.NORTH);
        root.add(valuesCard, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(root, BorderLayout.CENTER);
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JLabel value, Font lblFont, Font valFont) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(lblFont);
        lbl.setForeground(new Color(0x6B7280));
        value.setFont(valFont);
        c.gridx = 0; c.gridy = row; p.add(lbl, c);
        c.gridx = 1; c.gridy = row; p.add(value, c);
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
