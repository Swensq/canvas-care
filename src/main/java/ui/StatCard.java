package ui;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import java.awt.*;

public class StatCard extends JPanel {

    private final JLabel valueLabel;
    private final JLabel hintLabel;

    public StatCard(String label, String value, Ikon icon, Color accent) {
        setLayout(new BorderLayout(16, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5E7EB), 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(54, 54));
        RoundedPanel iconBox = new RoundedPanel(accent, 12);
        iconBox.setLayout(new GridBagLayout());
        iconBox.setPreferredSize(new Dimension(54, 54));
        iconBox.setMaximumSize(new Dimension(54, 54));
        iconBox.add(new JLabel(FontIcon.of(icon, 26, Color.WHITE)));
        left.add(iconBox, BorderLayout.NORTH);

        JPanel textBox = new JPanel();
        textBox.setOpaque(false);
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));

        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        labelLabel.setForeground(new Color(0x6B7280));
        labelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(new Color(0x1E3A8A));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        hintLabel = new JLabel(" ");
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(0x9CA3AF));
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textBox.add(labelLabel);
        textBox.add(Box.createVerticalStrut(2));
        textBox.add(valueLabel);
        textBox.add(Box.createVerticalStrut(2));
        textBox.add(hintLabel);

        add(left, BorderLayout.WEST);
        add(textBox, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setValueColor(Color c) {
        valueLabel.setForeground(c);
    }

    public void setValueFontSize(float size) {
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, size));
    }

    public void setHint(String text) {
        hintLabel.setText(text == null || text.isEmpty() ? " " : text);
    }

    public void setHintColor(Color c) {
        hintLabel.setForeground(c);
    }

    private static class RoundedPanel extends JPanel {
        private final Color color;
        private final int arc;
        RoundedPanel(Color color, int arc) {
            this.color = color;
            this.arc = arc;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
        }
    }
}
