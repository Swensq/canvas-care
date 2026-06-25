package ui;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class Sidebar extends JPanel {

    private static final Color BG          = new Color(0x1E2A3F);
    private static final Color BG_HOVER    = new Color(0x2A3852);
    private static final Color BG_ACTIVE   = Color.WHITE;
    private static final Color FG          = Color.WHITE;
    private static final Color FG_ACTIVE   = new Color(0x1E3A8A);

    private final List<NavItem> items = new ArrayList<>();
    private final Map<String, NavItem> byKey = new LinkedHashMap<>();
    private final Consumer<String> onSelect;

    public Sidebar(Consumer<String> onSelect) {
        this.onSelect = onSelect;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(22, 14, 22, 14));
        setPreferredSize(new Dimension(230, 0));

        add(buildLogo());
        add(Box.createVerticalStrut(22));
    }

    private JPanel buildLogo() {
        JPanel logo = new JPanel();
        logo.setOpaque(false);
        logo.setLayout(new BoxLayout(logo, BoxLayout.Y_AXIS));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(8, 8, 14, 8));

        JLabel name = new JLabel("Canvas & Care");
        name.setFont(new Font("SansSerif", Font.BOLD, 18));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tag = new JLabel("Inventory");
        tag.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tag.setForeground(new Color(0x9CA3AF));
        tag.setAlignmentX(Component.CENTER_ALIGNMENT);
        tag.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));

        logo.add(name);
        logo.add(tag);
        return logo;
    }

    public void addItem(String key, String label, Ikon icon) {
        NavItem item = new NavItem(key, label, icon);
        items.add(item);
        byKey.put(key, item);
        add(item);
        add(Box.createVerticalStrut(6));
    }

    public void addSpacer() {
        add(Box.createVerticalGlue());
    }

    public void select(String key) {
        for (NavItem item : items) {
            item.setActive(item.key.equals(key));
        }
    }

    private class NavItem extends JPanel {
        private final String key;
        private final JLabel labelComp;
        private final JLabel iconComp;
        private final Ikon iconKind;
        private boolean active;
        private boolean hover;

        NavItem(String key, String label, Ikon iconKind) {
            this.key = key;
            this.iconKind = iconKind;
            setLayout(new BorderLayout(12, 0));
            setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
            setBackground(BG);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            iconComp = new JLabel(FontIcon.of(iconKind, 18, FG));
            iconComp.setPreferredSize(new Dimension(22, 22));

            labelComp = new JLabel(label);
            labelComp.setFont(new Font("SansSerif", Font.PLAIN, 14));
            labelComp.setForeground(FG);

            add(iconComp, BorderLayout.WEST);
            add(labelComp, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaintBg(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaintBg(); }
                @Override public void mouseClicked(MouseEvent e) {
                    if (onSelect != null) onSelect.accept(key);
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            repaintBg();
        }

        private void repaintBg() {
            Color bg = active ? BG_ACTIVE : (hover ? BG_HOVER : BG);
            Color fg = active ? FG_ACTIVE : FG;
            setBackground(bg);
            labelComp.setForeground(fg);
            iconComp.setIcon(FontIcon.of(iconKind, 18, fg));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
        }
    }
}
