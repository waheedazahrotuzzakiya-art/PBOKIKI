package spmk.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import javax.swing.ButtonGroup;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JToggleButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import spmk.model.Role;
import spmk.service.JadwalService;

public class LoginFrame extends JFrame {
    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_MEDIUM = new Font("Segoe UI", Font.BOLD, 13);
    private static final Color ROYAL_BLUE = new Color(48, 105, 210);

    private final JTextField usernameField = new PlaceholderTextField("Masukkan username Anda");
    private final JPasswordField passwordField = new PlaceholderPasswordField("Masukkan kata sandi");
    private final JLabel errorLabel = new JLabel(" ");
    private Role selectedRole;

    public LoginFrame() {
        setTitle("SPMK | Masuk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 700);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UiStyle.BG);

        JPanel brandPanel = new BrandPanel(new GridBagLayout());
        brandPanel.setBorder(new EmptyBorder(36, 36, 32, 36));
        GridBagConstraints brandConstraints = new GridBagConstraints();
        brandConstraints.gridx = 0;
        brandConstraints.gridy = 0;
        brandConstraints.weightx = 0.46;
        brandConstraints.weighty = 1;
        brandConstraints.fill = GridBagConstraints.BOTH;
        root.add(brandPanel, brandConstraints);
        buildBrandPanel(brandPanel);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(247, 249, 253));
        formPanel.setBorder(new EmptyBorder(28, 24, 28, 24));
        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.gridx = 1;
        formConstraints.gridy = 0;
        formConstraints.weightx = 0.54;
        formConstraints.weighty = 1;
        formConstraints.fill = GridBagConstraints.BOTH;
        root.add(formPanel, formConstraints);
        GridBagConstraints cardConstraints = new GridBagConstraints();
        cardConstraints.gridx = 0;
        cardConstraints.gridy = 0;
        cardConstraints.weightx = 1;
        cardConstraints.weighty = 1;
        cardConstraints.anchor = GridBagConstraints.CENTER;
        formPanel.add(buildLoginCard(), cardConstraints);

        setContentPane(root);
    }

    private void buildBrandPanel(JPanel panel) {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel logoBadge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(5, 18, 46, 42));
                g2.fillRoundRect(1, 5, getWidth() - 2, getHeight() - 3, 26, 26);
                g2.setColor(new Color(255, 255, 255, 245));
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 4, 26, 26);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        logoBadge.setOpaque(false);
        logoBadge.setPreferredSize(new Dimension(80, 80));
        logoBadge.setMaximumSize(new Dimension(80, 80));
        ImageIcon logo = UiStyle.logoIcon(68);
        JLabel logoLabel = new JLabel(logo);
        logoBadge.add(logoLabel);
        logoBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("SPMK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 50));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel systemName = new JLabel("SISTEM PENJADWALAN MATA KULIAH", SwingConstants.CENTER);
        systemName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        systemName.setForeground(new Color(239, 245, 255));
        systemName.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(logoBadge);
        content.add(Box.createVerticalStrut(17));
        content.add(title);
        content.add(Box.createVerticalStrut(5));
        content.add(systemName);
        content.add(Box.createVerticalStrut(24));
        content.add(new CalendarIllustration(158));
        content.add(Box.createVerticalStrut(18));
        content.add(buildInfoBadges());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(8, 0, 8, 0);
        panel.add(content, constraints);
    }

    private JPanel buildLoginCard() {
        JPanel card = UiStyle.premiumCardPanel(new BorderLayout(), 24);
        card.setBorder(new EmptyBorder(32, 40, 28, 40));
        card.setPreferredSize(new Dimension(440, 648));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel academicMark = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(232, 240, 254));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        academicMark.setOpaque(false);
        academicMark.setPreferredSize(new Dimension(48, 48));
        academicMark.setMinimumSize(new Dimension(48, 48));
        academicMark.setMaximumSize(new Dimension(48, 48));
        javax.swing.ImageIcon markLogo = UiStyle.logoIcon(32);
        if (markLogo != null) {
            academicMark.add(new JLabel(markLogo));
        } else {
            academicMark.add(new AcademicIcon());
        }
        academicMark.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Selamat Datang Kembali!");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(UiStyle.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Silakan masuk untuk mengakses sistem akademik.");
        subtitle.setFont(FONT_REGULAR);
        subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleTextField(usernameField);
        styleTextField(passwordField);
        usernameField.setToolTipText("Masukkan username");
        passwordField.setToolTipText("Masukkan password");

        content.add(academicMark);
        content.add(Box.createVerticalStrut(14));
        content.add(title);
        content.add(Box.createVerticalStrut(7));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(10));
        content.add(new AccentRule());
        content.add(Box.createVerticalStrut(13));
        addField(content, "Masuk sebagai", roleSelector());
        addField(content, "Username", roundInput(usernameField, new LineIcon(false)));

        JPanel passwordInput = roundInput(passwordField, new LineIcon(true));
        JButton toggle = new JButton("Tampilkan");
        toggle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        toggle.setForeground(ROYAL_BLUE);
        toggle.setFocusPainted(false);
        toggle.setBorder(new EmptyBorder(5, 5, 5, 3));
        toggle.setContentAreaFilled(false);
        toggle.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        toggle.setToolTipText("Tampilkan atau sembunyikan password");
        toggle.addActionListener(event -> {
            if (passwordField.getEchoChar() == 0) {
                passwordField.setEchoChar('\u2022');
                toggle.setText("Tampilkan");
            } else {
                passwordField.setEchoChar((char) 0);
                toggle.setText("Sembunyikan");
            }
        });
        passwordInput.add(toggle, BorderLayout.EAST);
        addField(content, "Password", passwordInput);

        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(UiStyle.RED);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setPreferredSize(new Dimension(300, 20));
        errorLabel.setMinimumSize(new Dimension(0, 20));
        content.add(errorLabel);
        content.add(Box.createVerticalStrut(6));

        JButton loginButton = UiStyle.premiumPrimaryButton("Masuk ke Dashboard");
        loginButton.setFont(FONT_MEDIUM);
        loginButton.setPreferredSize(new Dimension(300, 48));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(event -> login());
        content.add(loginButton);

        JLabel note = new JLabel(
                "<html><div style='text-align:center'>Login simulasi; username dan password tidak diverifikasi.<br>"
                + "Pada role Dosen, hanya jadwal dengan username yang<br>cocok yang ditampilkan.</div></html>",
                SwingConstants.CENTER);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(UiStyle.MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        note.setPreferredSize(new Dimension(340, 64));
        note.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        content.add(Box.createVerticalStrut(10));
        content.add(new SeparatorRule());
        content.add(Box.createVerticalStrut(8));
        content.add(note);

        card.add(content, BorderLayout.CENTER);
        getRootPane().setDefaultButton(loginButton);
        return card;
    }

    private void addField(JPanel parent, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(UiStyle.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        parent.add(label);
        parent.add(Box.createVerticalStrut(7));
        parent.add(field);
        parent.add(Box.createVerticalStrut(10));
    }

    private JPanel roundInput(JComponent field, LineIcon icon) {
        Color[] borderColor = {new Color(211, 224, 242)};
        JPanel input = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
                g2.setColor(borderColor[0]);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        input.setOpaque(false);
        input.setBorder(new EmptyBorder(2, 12, 2, 11));
        input.setPreferredSize(new Dimension(340, 46));
        input.setMinimumSize(new Dimension(190, 46));
        java.awt.event.FocusListener focusListener = new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) {
                borderColor[0] = ROYAL_BLUE;
                input.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                borderColor[0] = new Color(211, 224, 242);
                input.repaint();
            }
        };
        field.addFocusListener(focusListener);
        if (icon != null) {
            icon.setPreferredSize(new Dimension(20, 20));
            input.add(icon, BorderLayout.WEST);
        }
        if (field instanceof JTextField) {
            JTextField textField = (JTextField) field;
            textField.setOpaque(false);
            textField.setBorder(new EmptyBorder(8, 0, 8, 0));
            textField.setFont(FONT_REGULAR);
            textField.setForeground(UiStyle.TEXT);
            textField.setCaretColor(ROYAL_BLUE);
        }
        input.add(field, BorderLayout.CENTER);
        return input;
    }

    private JPanel roleSelector() {
        JPanel selector = new JPanel(new GridLayout(1, Role.values().length, 7, 0));
        selector.setOpaque(false);
        JToggleButton[] buttons = new JToggleButton[Role.values().length];
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < Role.values().length; i++) {
            final Role role = Role.values()[i];
            JToggleButton button = new RoleButton(role.toString(), i);
            button.setSelected(role == selectedRole);
            button.addActionListener(event -> {
                selectedRole = role;
                for (JToggleButton item : buttons) {
                    if (item != null) item.repaint();
                }
            });
            buttons[i] = button;
            group.add(button);
            selector.add(button);
        }
        selector.setPreferredSize(new Dimension(340, 45));
        selector.setMinimumSize(new Dimension(190, 45));
        selector.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        return selector;
    }

    private JPanel buildInfoBadges() {
        JPanel badges = new JPanel(new GridLayout(1, 3, 9, 0));
        badges.setOpaque(false);
        badges.setPreferredSize(new Dimension(318, 48));
        badges.setMaximumSize(new Dimension(318, 48));
        badges.add(new InfoBadge("Jadwal<br>Teratur"));
        badges.add(new InfoBadge("Akses<br>Mudah"));
        badges.add(new InfoBadge("Informasi<br>Akademik"));
        badges.setAlignmentX(Component.CENTER_ALIGNMENT);
        return badges;
    }

    private void styleTextField(JTextField field) {
        field.setFont(FONT_REGULAR);
        field.setForeground(UiStyle.TEXT);
        field.setCaretColor(ROYAL_BLUE);
    }

    private void login() {
        Role role = selectedRole;
        if (role == null) {
            errorLabel.setText("Pilih role untuk melanjutkan.");
            return;
        }
        String username = usernameField.getText().trim();
        if (username.isEmpty() || passwordField.getPassword().length == 0) {
            errorLabel.setText("Username dan password wajib diisi.");
            return;
        }
        try {
            JadwalService service = new JadwalService();
            new MainFrame(role, username, service).setVisible(true);
            dispose();
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat terhubung ke database MySQL.\n"
                    + "Periksa server, skema, dan konfigurasi JDBC.\n\n"
                    + exception.getMessage(),
                    "Koneksi Database Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class LineIcon extends JComponent {
        private final boolean lock;

        private LineIcon(boolean lock) {
            this.lock = lock;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(113, 135, 166));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(0, (getHeight() - 20) / 2 - 1);
            if (lock) {
                g2.drawRoundRect(4, 9, 12, 9, 2, 2);
                g2.drawArc(6, 3, 8, 12, 0, 180);
                g2.drawLine(10, 12, 10, 15);
            } else {
                g2.drawOval(7, 3, 7, 7);
                g2.drawArc(3, 10, 15, 11, 0, 180);
            }
            g2.dispose();
        }
    }

        private static final class PlaceholderTextField extends JTextField {
            private final String placeholder;

            private PlaceholderTextField(String placeholder) {
                this.placeholder = placeholder;
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) graphics.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(getFont());
                    g2.setColor(new Color(145, 158, 178));
                    int baseline = (getHeight() - g2.getFontMetrics().getHeight()) / 2
                            + g2.getFontMetrics().getAscent();
                    g2.drawString(placeholder, getInsets().left + 2, baseline);
                    g2.dispose();
                }
            }
        }

        private static final class PlaceholderPasswordField extends JPasswordField {
            private final String placeholder;

            private PlaceholderPasswordField(String placeholder) {
                this.placeholder = placeholder;
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (getPassword().length == 0 && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) graphics.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(getFont());
                    g2.setColor(new Color(145, 158, 178));
                    int baseline = (getHeight() - g2.getFontMetrics().getHeight()) / 2
                            + g2.getFontMetrics().getAscent();
                    g2.drawString(placeholder, getInsets().left + 2, baseline);
                    g2.dispose();
                }
            }
        }

        private static final class RoleButton extends JToggleButton {
            private RoleButton(String text, int roleIndex) {
                super(text, new RoleIcon(roleIndex));
                setFont(new Font("Segoe UI", Font.BOLD, 11));
                setForeground(UiStyle.TEXT);
                setHorizontalAlignment(SwingConstants.CENTER);
                setHorizontalTextPosition(SwingConstants.RIGHT);
                setIconTextGap(5);
                setBorder(new EmptyBorder(5, 6, 5, 6));
                setFocusPainted(false);
                setContentAreaFilled(false);
                setOpaque(false);
                setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
                setToolTipText("Masuk sebagai " + text);
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isSelected()) {
                    g2.setColor(ROYAL_BLUE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setColor(ROYAL_BLUE);
                    setForeground(Color.WHITE);
                } else {
                    g2.setColor(getModel().isRollover()
                            ? new Color(241, 245, 251) : new Color(247, 249, 252));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.setColor(new Color(229, 234, 243));
                    setForeground(new Color(104, 119, 142));
                }
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(graphics);
            }

        }

        private static final class RoleIcon implements javax.swing.Icon {
            private final int roleIndex;

            private RoleIcon(int roleIndex) {
                this.roleIndex = roleIndex;
            }

            @Override
            public int getIconWidth() {
                return 15;
            }

            @Override
            public int getIconHeight() {
                return 15;
            }

            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(component instanceof JToggleButton && ((JToggleButton) component).isSelected()
                        ? Color.WHITE : new Color(119, 136, 160));
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (roleIndex == 0) {
                    g2.drawRoundRect(x + 2, y + 3, 11, 9, 2, 2);
                    g2.drawLine(x + 5, y + 6, x + 10, y + 6);
                    g2.drawLine(x + 5, y + 9, x + 9, y + 9);
                } else if (roleIndex == 1) {
                    g2.drawLine(x + 2, y + 4, x + 7, y + 2);
                    g2.drawLine(x + 7, y + 2, x + 13, y + 4);
                    g2.drawLine(x + 2, y + 4, x + 7, y + 7);
                    g2.drawLine(x + 7, y + 7, x + 13, y + 4);
                    g2.drawLine(x + 7, y + 7, x + 7, y + 12);
                    g2.drawLine(x + 4, y + 12, x + 10, y + 12);
                } else {
                    g2.drawOval(x + 5, y + 2, 5, 5);
                    g2.drawArc(x + 2, y + 7, 11, 8, 0, 180);
                }
                g2.dispose();
            }
        }

        private static final class AcademicIcon extends JComponent {
            private AcademicIcon() {
                setPreferredSize(new Dimension(24, 24));
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ROYAL_BLUE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int center = getWidth() / 2;
                g2.drawLine(center - 10, getHeight() / 2 - 2, center, getHeight() / 2 - 7);
                g2.drawLine(center, getHeight() / 2 - 7, center + 10, getHeight() / 2 - 2);
                g2.drawLine(center - 10, getHeight() / 2 - 2, center, getHeight() / 2 + 3);
                g2.drawLine(center, getHeight() / 2 + 3, center + 10, getHeight() / 2 - 2);
                g2.drawLine(center - 6, getHeight() / 2 + 1, center - 6, getHeight() / 2 + 6);
                g2.drawLine(center + 6, getHeight() / 2 + 1, center + 6, getHeight() / 2 + 6);
                g2.drawLine(center - 6, getHeight() / 2 + 6, center + 6, getHeight() / 2 + 6);
                g2.drawLine(center + 10, getHeight() / 2 - 2, center + 10, getHeight() / 2 + 5);
                g2.dispose();
            }
        }

        private static final class AccentRule extends JPanel {
            private AccentRule() {
                setOpaque(false);
                setPreferredSize(new Dimension(64, 3));
                setMaximumSize(new Dimension(64, 3));
                setAlignmentX(Component.LEFT_ALIGNMENT);
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(102, 171, 255),
                        getWidth(), 0, new Color(56, 114, 220)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        }

        private static final class SeparatorRule extends JPanel {
            private SeparatorRule() {
                setOpaque(false);
                setPreferredSize(new Dimension(300, 1));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                setAlignmentX(Component.LEFT_ALIGNMENT);
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setColor(new Color(232, 237, 245));
                g2.drawLine(0, 0, getWidth(), 0);
                g2.dispose();
            }
        }

        private static final class InfoBadge extends JPanel {
            private InfoBadge(String text) {
                super(new BorderLayout(5, 0));
                setOpaque(false);
                setBorder(new EmptyBorder(5, 7, 5, 5));
                JLabel icon = new JLabel(new TinyCheckIcon());
                JLabel label = new JLabel("<html><div style='text-align:left'>" + text + "</div></html>");
                label.setFont(new Font("Segoe UI", Font.BOLD, 10));
                label.setForeground(new Color(229, 239, 255));
                add(icon, BorderLayout.WEST);
                add(label, BorderLayout.CENTER);
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 23));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(255, 255, 255, 37));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(graphics);
            }
        }

        private static final class TinyCheckIcon implements javax.swing.Icon {
            @Override
            public int getIconWidth() {
                return 13;
            }

            @Override
            public int getIconHeight() {
                return 13;
            }

            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(143, 199, 255));
                g2.fillOval(x, y, 13, 13);
                g2.setColor(new Color(19, 62, 120));
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 3, y + 7, x + 5, y + 9);
                g2.drawLine(x + 5, y + 9, x + 10, y + 4);
                g2.dispose();
            }
        }

        private static final class BrandPanel extends JPanel {
            private BrandPanel(java.awt.LayoutManager layout) {
                super(layout);
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                int width = getWidth();
                int height = getHeight();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(14, 35, 75),
                        width, height, new Color(43, 102, 194)));
                g2.fillRect(0, 0, width, height);

                g2.setColor(new Color(255, 255, 255, 15));
                g2.fillOval(width - 184, -105, 290, 290);
                g2.fillOval(-135, height - 220, 280, 280);
                g2.setColor(new Color(210, 230, 255, 25));
                g2.setStroke(new BasicStroke(1f));
                g2.drawOval(width - 218, -137, 355, 355);
                g2.drawOval(width - 260, -178, 440, 440);
                g2.drawArc(-170, height - 285, 380, 380, 205, 120);
                g2.drawArc(-205, height - 320, 450, 450, 205, 120);
                g2.drawLine(width - 145, 0, width, 145);
                g2.drawLine(width - 100, 0, width, 100);

                g2.setColor(new Color(225, 238, 255, 42));
                for (int row = 0; row < 5; row++) {
                    for (int col = 0; col < 6; col++) {
                        g2.fillOval(width - 104 + col * 15, 196 + row * 15, 2, 2);
                    }
                }
                g2.dispose();
                super.paintComponent(graphics);
            }
        }

    private static final class CalendarIllustration extends JPanel {
        private CalendarIllustration(int height) {
            setOpaque(false);
            setPreferredSize(new Dimension(318, height));
            setMaximumSize(new Dimension(318, height));
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            g2.setColor(new Color(255, 255, 255, 25));
            g2.fillRoundRect(0, 0, width - 1, height - 1, 22, 22);
            g2.setColor(new Color(255, 255, 255, 58));
            g2.drawRoundRect(0, 0, width - 1, height - 1, 22, 22);

            int x = 25;
            int y = 23;
            int calendarWidth = Math.min(130, width / 2 - 18);
            g2.setColor(new Color(255, 255, 255, 242));
            g2.fillRoundRect(x, y, calendarWidth, 112, 13, 13);
            g2.setColor(ROYAL_BLUE);
            g2.fillRoundRect(x, y, calendarWidth, 28, 13, 13);
            g2.fillRect(x, y + 14, calendarWidth, 14);
            g2.setColor(new Color(255, 255, 255, 220));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 29, y - 3, x + 29, y + 6);
            g2.drawLine(x + calendarWidth - 29, y - 3, x + calendarWidth - 29, y + 6);
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 4; col++) {
                    int cellX = x + 18 + col * 23;
                    int cellY = y + 43 + row * 19;
                    g2.setColor(row == 1 && col == 2 ? ROYAL_BLUE : new Color(217, 228, 244));
                    g2.fillRoundRect(cellX, cellY, 11, 8, 4, 4);
                }
            }

            int detailsX = x + calendarWidth + 27;
            int[] lineLengths = {82, 61, 93};
            Color[] markers = {
                new Color(131, 197, 255), new Color(130, 214, 181),
                new Color(255, 201, 111)
            };
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int row = 0; row < lineLengths.length; row++) {
                int lineY = y + 35 + row * 29;
                g2.setColor(markers[row]);
                g2.fillOval(detailsX, lineY - 4, 8, 8);
                g2.setColor(new Color(216, 230, 251, 220));
                g2.drawLine(detailsX + 17, lineY, detailsX + 17 + lineLengths[row], lineY);
            }
            g2.dispose();
        }
    }
}
