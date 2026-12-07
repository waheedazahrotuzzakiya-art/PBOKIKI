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
    public static final Color NAVY = new Color(15, 32, 64);
    public static final Color BLUE = new Color(37, 99, 235);
    public static final Color SOFT_BLUE = new Color(232, 240, 254);
    public static final Color GREEN = new Color(22, 163, 74);
    public static final Color RED = new Color(220, 38, 38);
    public static final Color BG = new Color(246, 248, 252);
    public static final Color TEXT = new Color(15, 23, 42);
    public static final Color MUTED = new Color(100, 116, 139);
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

    /** Dulu kartu pastel berwarna-warni; kini disamakan dengan kartu putih agar konsisten. */
    public static JPanel pastelCardPanel(LayoutManager layout, int radius, Color background, Color accent) {
        return cardPanel(layout, radius);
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
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setForeground(new Color(210, 223, 242));
        button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 12));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setRolloverEnabled(true);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setSelected(active);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics graphics, javax.swing.JComponent component) {
                JButton current = (JButton) component;
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean selected = current.isSelected();
                if (selected) {
                    g2.setColor(new Color(255, 255, 255, 34));
                    g2.fillRoundRect(0, 0, current.getWidth(), current.getHeight(), 12, 12);
                    g2.setColor(new Color(125, 185, 255));
                    g2.fillRoundRect(0, current.getHeight() / 2 - 10, 4, 20, 4, 4);
                } else if (current.getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 18));
                    g2.fillRoundRect(0, 0, current.getWidth(), current.getHeight(), 12, 12);
                }
                g2.dispose();
                current.setForeground(selected ? Color.WHITE : new Color(210, 223, 242));
                super.paint(graphics, component);
            }
        });
        return button;
    }

    private static JButton roundedButton(JButton button, Color normal, Color hover, Color selected) {
        decorateWithIcon(button);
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
                BorderFactory.createEmptyBorder(3, 7, 3, 3)));
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(Graphics graphics, java.awt.Rectangle bounds, boolean hasFocus) {
                graphics.setColor(Color.WHITE);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            @SuppressWarnings("unchecked")
            public void paintCurrentValue(Graphics graphics, java.awt.Rectangle bounds, boolean hasFocus) {
                javax.swing.ListCellRenderer<Object> renderer =
                        (javax.swing.ListCellRenderer<Object>) comboBox.getRenderer();
                java.awt.Component cell = renderer.getListCellRendererComponent(
                        listBox, comboBox.getSelectedItem(), -1, false, false);
                cell.setFont(comboBox.getFont());
                cell.setForeground(comboBox.isEnabled() ? TEXT : MUTED);
                cell.setBackground(Color.WHITE);
                currentValuePane.paintComponent(graphics, cell, comboBox,
                        bounds.x, bounds.y, bounds.width, bounds.height, cell instanceof JPanel);
            }

            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics graphics) {
                        Graphics2D g2 = (Graphics2D) graphics.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(MUTED);
                        g2.setStroke(new java.awt.BasicStroke(1.6f,
                                java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setOpaque(false);
                arrow.setPreferredSize(new java.awt.Dimension(26, 20));
                return arrow;
            }
        });
        combo.setBackground(Color.WHITE);
    }

    private static void decorateWithIcon(JButton button) {
        String text = button.getText() == null ? "" : button.getText();
        int kind = -1;
        if (text.startsWith("Tambah")) kind = 0;
        else if (text.startsWith("Edit") || text.startsWith("Ubah")) kind = 1;
        else if (text.startsWith("Hapus")) kind = 2;
        else if (text.startsWith("Reset")) kind = 3;
        if (kind < 0) return;
        button.setIcon(new ActionIcon(kind));
        button.setIconTextGap(8);
        button.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
    }

    /** Ikon vektor kecil (tambah, ubah, hapus, reset) yang mengikuti warna teks tombol. */
    public static final class ActionIcon implements javax.swing.Icon {
        private final int kind;

        public ActionIcon(int kind) {
            this.kind = kind;
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }

        @Override
        public void paintIcon(java.awt.Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            g2.setColor(component.getForeground());
            g2.setStroke(new java.awt.BasicStroke(1.7f, java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            if (kind == 0) {
                g2.drawLine(7, 2, 7, 12);
                g2.drawLine(2, 7, 12, 7);
            } else if (kind == 1) {
                g2.setStroke(new java.awt.BasicStroke(2.6f, java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                g2.drawLine(4, 10, 10, 4);
                g2.setStroke(new java.awt.BasicStroke(1.4f, java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                g2.drawLine(2, 12, 6, 12);
            } else if (kind == 2) {
                g2.drawLine(2, 4, 12, 4);
                g2.drawLine(5, 4, 5, 2);
                g2.drawLine(5, 2, 9, 2);
                g2.drawLine(9, 2, 9, 4);
                g2.drawRoundRect(3, 4, 8, 8, 3, 3);
                g2.drawLine(6, 6, 6, 10);
                g2.drawLine(8, 6, 8, 10);
            } else {
                g2.drawArc(2, 2, 10, 10, 50, 270);
                g2.drawLine(10, 1, 11, 4);
                g2.drawLine(11, 4, 8, 4);
            }
            g2.dispose();
        }
    }

    /** Slim rounded scrollbars used across the whole application. */
    public static void installTheme() {
        javax.swing.UIManager.put("ScrollBarUI", "spmk.ui.UiStyle$ModernScrollBarUI");
        javax.swing.UIManager.put("ToolTip.background", Color.WHITE);
        javax.swing.UIManager.put("ToolTip.foreground", TEXT);
        javax.swing.UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    public static final class ModernScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        public static javax.swing.plaf.ComponentUI createUI(javax.swing.JComponent component) {
            return new ModernScrollBarUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            scrollbar.setOpaque(false);
        }

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(196, 206, 220);
            trackColor = new Color(0, 0, 0, 0);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return emptyButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return emptyButton();
        }

        private static JButton emptyButton() {
            JButton button = new JButton();
            java.awt.Dimension zero = new java.awt.Dimension(0, 0);
            button.setPreferredSize(zero);
            button.setMinimumSize(zero);
            button.setMaximumSize(zero);
            return button;
        }

        @Override
        public java.awt.Dimension getPreferredSize(javax.swing.JComponent component) {
            return new java.awt.Dimension(11, 11);
        }

        @Override
        protected void paintTrack(Graphics graphics, javax.swing.JComponent component, java.awt.Rectangle bounds) {
        }

        @Override
        protected void paintThumb(Graphics graphics, javax.swing.JComponent component, java.awt.Rectangle bounds) {
            if (bounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() || isDragging ? new Color(148, 163, 184) : thumbColor);
            g2.fillRoundRect(bounds.x + 2, bounds.y + 2, bounds.width - 4, bounds.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
