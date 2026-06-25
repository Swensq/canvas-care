package ui;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class InfoListCard extends JPanel {

    private final JPanel list;
    private final JLabel emptyLabel;

    public InfoListCard(String title, Ikon icon, Color accent) {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE5E7EB), 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        setLayout(new BorderLayout(0, 10));

        JLabel iconLabel = new JLabel(FontIcon.of(icon, 18, accent));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(new Color(0x1F2937));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel headLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headLeft.setOpaque(false);
        headLeft.add(iconLabel);
        headLeft.add(titleLabel);
        header.add(headLeft, BorderLayout.WEST);

        list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        emptyLabel = new JLabel("No items.");
        emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        emptyLabel.setForeground(new Color(0x9CA3AF));
        emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(header, BorderLayout.NORTH);
        add(list, BorderLayout.CENTER);
    }

    public void setItems(List<Row> rows) {
        list.removeAll();
        if (rows == null || rows.isEmpty()) {
            list.add(emptyLabel);
        } else {
            for (int i = 0; i < rows.size(); i++) {
                if (i > 0) {
                    JSeparator sep = new JSeparator();
                    sep.setForeground(new Color(0xF3F4F6));
                    list.add(sep);
                }
                list.add(buildRow(rows.get(i)));
            }
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel buildRow(Row r) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(r.title);
        title.setFont(new Font("SansSerif", Font.PLAIN, 13));
        title.setForeground(new Color(0x111827));

        JLabel sub = new JLabel(r.subtitle);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sub.setForeground(new Color(0x6B7280));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(title);
        text.add(sub);

        JLabel badge = new JLabel(r.badge);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(r.badgeColor);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        badge.setOpaque(true);
        badge.setBackground(blend(r.badgeColor, Color.WHITE, 0.88f));

        row.add(text, BorderLayout.CENTER);
        row.add(badge, BorderLayout.EAST);
        return row;
    }

    private static Color blend(Color color, Color other, float t) {
        int r = (int) (color.getRed()   * (1 - t) + other.getRed()   * t);
        int g = (int) (color.getGreen() * (1 - t) + other.getGreen() * t);
        int b = (int) (color.getBlue()  * (1 - t) + other.getBlue()  * t);
        return new Color(r, g, b);
    }

    public static class Row {
        final String title;
        final String subtitle;
        final String badge;
        final Color badgeColor;
        public Row(String title, String subtitle, String badge, Color badgeColor) {
            this.title = title;
            this.subtitle = subtitle;
            this.badge = badge;
            this.badgeColor = badgeColor;
        }
    }
}
