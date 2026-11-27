package spmk.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.io.File;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public final class UiStyle {
    public static final Color NAVY = new Color(20, 42, 75);
    public static final Color BLUE = new Color(45, 105, 177);
    public static final Color SOFT_BLUE = new Color(231, 240, 251);
    public static final Color GREEN = new Color(37, 145, 105);
    public static final Color RED = new Color(190, 67, 75);
    public static final Color BG = new Color(245, 247, 250);
    public static final Color TEXT = new Color(35, 48, 66);
    public static final Color MUTED = new Color(111, 124, 143);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private UiStyle() {}

    public static JPanel gradientPanel(LayoutManager layout, Color start, Color end) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setPaint(new GradientPaint(0, 0, start, getWidth(), getHeight(), end));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel cardPanel(LayoutManager layout, int radius) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 42, 75, 12));
                g2.fillRoundRect(0, 2, getWidth() - 1, getHeight() - 3, radius, radius);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 4, radius, radius);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 4, radius, radius);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel pastelCardPanel(LayoutManager layout, int radius, Color background, Color accent) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(20, 42, 75, 12));
                g2.fillRoundRect(0, 4, getWidth() - 1, getHeight() - 5, radius, radius);
                g2.setColor(background);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 5, radius, radius);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 58));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 5, radius, radius);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel premiumCardPanel(LayoutManager layout, int radius) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(22, 48, 86, 15));
                g2.fillRoundRect(0, 7, getWidth() - 1, getHeight() - 8, radius + 2, radius + 2);
                g2.setColor(new Color(22, 48, 86, 8));
                g2.fillRoundRect(0, 3, getWidth() - 1, getHeight() - 6, radius + 2, radius + 2);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 10, radius, radius);
                g2.setColor(new Color(226, 233, 244));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 10, radius, radius);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    public static ImageIcon logoIcon(int size) {
        ImageIcon original = loadLogo("/gambar/logo_unhasy.png");
        if (original == null) original = loadLogo("gambar/logo_unhasy.png");
        if (original == null) original = loadLogo("src/gambar/logo_unhasy.png");
        if (original == null) original = loadLogo("gambar/LOGO UNHASY.png");
        if (original == null) original = loadLogo("/gambar/Logo-unhasy.png");
        if (original == null) original = loadLogo("/gambar/Logo-unhasy.webp");
        if (original == null) original = loadLogo("/Logo-unhasy.png");
        if (original == null) original = loadLogo("/Logo-unhasy.webp");
        if (original == null) original = loadLogo("gambar/Logo-unhasy.png");
        if (original == null) original = loadLogo("gambar/Logo-unhasy.webp");
        if (original == null) original = loadLogo("Logo-unhasy.png");
        if (original == null) original = loadLogo("src/gambar/Logo-unhasy.webp");
        if (original == null) original = loadLogo("src/Logo-unhasy.webp");
        if (original == null) {
            System.err.println("Logo tidak ditemukan. Pastikan src/gambar/logo_unhasy.png tersedia sebagai resource.");
            return null;
        }
        if (original.getIconWidth() <= 0 || original.getIconHeight() <= 0) {
            System.err.println("File gambar/LOGO UNHASY.png tidak dapat dibaca sebagai gambar.");
            return null;
        }
        double scale = Math.min((double) size / original.getIconWidth(),
                (double) size / original.getIconHeight());
        int width = Math.max(1, (int) Math.round(original.getIconWidth() * scale));
        int height = Math.max(1, (int) Math.round(original.getIconHeight() * scale));
        return new ImageIcon(original.getImage().getScaledInstance(width, height, java.awt.Image.SCALE_SMOOTH));
    }

    private static ImageIcon loadLogo(String path) {
        URL resource = UiStyle.class.getResource(path.startsWith("/") ? path : "/" + path);
        if (resource != null) return new ImageIcon(resource);
        File file = new File(path);
        if (!file.isFile()) return null;
        return new ImageIcon(file.getAbsolutePath());
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return roundedButton(button, BLUE, new Color(31, 84, 150), null);
    }

    public static JButton premiumPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 16));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setIcon(new ArrowIcon());
        button.setHorizontalTextPosition(SwingConstants.LEFT);
        button.setIconTextGap(12);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setBorderPainted(false);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics graphics, javax.swing.JComponent component) {
                JButton current = (JButton) component;
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color start = new Color(58, 119, 222);
                Color end = new Color(42, 91, 190);
                if (current.getModel().isPressed()) {
                    start = new Color(38, 79, 163);
                    end = new Color(31, 66, 145);
                } else if (current.getModel().isRollover()) {
                    start = new Color(70, 132, 235);
                    end = new Color(48, 99, 202);
                }
                if (!current.isEnabled()) {
                    start = new Color(173, 188, 210);
                    end = new Color(155, 173, 200);
                }
                g2.setPaint(new GradientPaint(0, 0, start, current.getWidth(), current.getHeight(), end));
                g2.fillRoundRect(0, 0, current.getWidth(), current.getHeight(), 15, 15);
                g2.dispose();
                super.paint(graphics, component);
            }
        });
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(TEXT);
        button.setBackground(new Color(242, 245, 249));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return roundedButton(button, new Color(242, 245, 249),
                new Color(226, 233, 242), null);
    }

    public static JButton dangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return roundedButton(button, new Color(194, 91, 101),
                new Color(174, 73, 84), null);
    }

    public static JButton sidebarButton(String text, boolean active) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setSelected(active);
        return roundedButton(button, new Color(26, 54, 91),
                new Color(40, 73, 116), new Color(49, 91, 145));
    }

    private static JButton roundedButton(JButton button, Color normal, Color hover, Color selected) {
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setBorderPainted(false);
        button.setBackground(normal);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics graphics, javax.swing.JComponent component) {
                JButton current = (JButton) component;
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = selected != null && current.isSelected() ? selected
                        : current.getModel().isRollover() ? hover : normal;
                if (!current.isEnabled()) fill = new Color(190, 198, 208);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, current.getWidth(), current.getHeight(), 12, 12);
                g2.dispose();
                super.paint(graphics, component);
            }
        });
        return button;
    }

    private static final class ArrowIcon implements Icon {
        @Override
        public int getIconWidth() {
            return 17;
        }

        @Override
        public int getIconHeight() {
            return 17;
        }

        @Override
        public void paintIcon(java.awt.Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.setStroke(new java.awt.BasicStroke(1.8f,
                    java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 2, y + 8, x + 13, y + 8);
            g2.drawLine(x + 9, y + 4, x + 13, y + 8);
            g2.drawLine(x + 9, y + 12, x + 13, y + 8);
            g2.dispose();
        }
    }

    public static void styleField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setForeground(TEXT);
        field.setCaretColor(BLUE);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 11, 8, 11)));
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(BODY_FONT);
        combo.setForeground(TEXT);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(3, 7, 3, 7)));
    }
}
