package spmk.ui;

import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.AbstractCellEditor;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.border.EmptyBorder;
import spmk.model.Jadwal;
import spmk.model.Role;
import spmk.service.JadwalService;

public class MainFrame extends JFrame {
    private final Role role;
    private final String username;
    private final JadwalService service;
    private final JPanel pageContainer = new JPanel(new CardLayout());
    private final List<JButton> menuButtons = new ArrayList<>();
    private final List<String> menuPages = new ArrayList<>();
    private final List<Jadwal> visibleSchedules = new ArrayList<>();
    private final Set<String> masterMataKuliah = new LinkedHashSet<>();
    private final Set<String> masterDosen = new LinkedHashSet<>();
    private final JComboBox<String> filterSemester = new JComboBox<>(new String[]{
            "Semua Semester", "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"});
    private final JComboBox<String> filterHari = new JComboBox<>(new String[]{
            "Semua Hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"});
    private final JTextField searchMatkul = new JTextField();
    private final JTextField searchDosen = new JTextField();
    private final JTextField searchRuang = new JTextField();
    private final JTextField filterKelas = new JTextField();
    private final JLabel breadcrumb = new JLabel();
    private JTable scheduleTable;
    private DefaultTableModel scheduleModel;
    private JPanel scheduleResults;
    private CardLayout scheduleResultsLayout;
    private JLabel scheduleEmptyTitle;
    private JLabel scheduleEmptyDescription;
    private String lecturerToOpen;
    private String currentPage = "dashboard";

    public MainFrame(Role role, String username, JadwalService service) {
        this.role = role == null ? Role.MAHASISWA : role;
        this.username = username == null || username.trim().isEmpty() ? "Pengguna" : username.trim();
        this.service = service;
        masterMataKuliah.addAll(service.getMataKuliah());
        masterDosen.addAll(service.getDosen());
        setTitle("SPMK | Dashboard Akademik");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUi();
        navigate("dashboard");
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG);
        root.add(createSidebar(), BorderLayout.WEST);

        JPanel workspace = new JPanel(new BorderLayout(0, 14));
        workspace.setBackground(UiStyle.BG);
        workspace.setBorder(new EmptyBorder(18, 20, 18, 20));
        workspace.add(createTopbar(), BorderLayout.NORTH);
        pageContainer.setOpaque(false);
        workspace.add(pageContainer, BorderLayout.CENTER);
        root.add(workspace, BorderLayout.CENTER);
        setContentPane(root);

        UiStyle.styleCombo(filterSemester);
        UiStyle.styleCombo(filterHari);
        UiStyle.styleField(searchMatkul);
        UiStyle.styleField(searchDosen);
        UiStyle.styleField(searchRuang);
        UiStyle.styleField(filterKelas);
        filterSemester.addActionListener(event -> refreshTable());
        filterHari.addActionListener(event -> refreshTable());
        addDocumentListener(searchMatkul, this::refreshTable);
        addDocumentListener(searchDosen, this::refreshTable);
        addDocumentListener(searchRuang, this::refreshTable);
        addDocumentListener(filterKelas, this::refreshTable);
    }

    private JPanel createProfileCard() {
        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(255, 255, 255, 28));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 12, 10, 12));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        JLabel avatar = new JLabel(initials(username), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(125, 185, 255));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        avatar.setOpaque(false);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setForeground(UiStyle.NAVY);
        avatar.setPreferredSize(new Dimension(38, 38));
        JLabel name = new JLabel(username);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(Color.WHITE);
        JLabel roleText = new JLabel("Akses " + role.toString());
        roleText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleText.setForeground(new Color(170, 192, 222));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Box.createVerticalGlue());
        text.add(name);
        text.add(Box.createVerticalStrut(1));
        text.add(roleText);
        text.add(Box.createVerticalGlue());
        card.add(avatar, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSidebar() {
        JPanel sidebar = UiStyle.gradientPanel(new BorderLayout(),
                new Color(12, 27, 58), new Color(22, 52, 104));
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(new EmptyBorder(18, 16, 14, 16));

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(0, 5, 8, 5));
        menu.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(createBrand());
        menu.add(Box.createVerticalStrut(16));
        menu.add(sectionLabel("NAVIGASI"));
        addMenuItem(menu, "Dashboard", "dashboard");
        addMenuItem(menu, "Jadwal Kuliah", "schedules");
        addMenuItem(menu, "Jadwal Dosen", "lecturers");
        if (role == Role.ADMIN) {
            menu.add(Box.createVerticalStrut(12));
            menu.add(sectionLabel("AKADEMIK"));
            addMenuItem(menu, "Data Mata Kuliah", "courses");
            addMenuItem(menu, "Data Dosen", "lecturer-data");
            menu.add(Box.createVerticalStrut(12));
            menu.add(sectionLabel("LAINNYA"));
            addMenuItem(menu, "Pengaturan", "settings");
        }

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new EmptyBorder(10, 5, 0, 5));
        JLabel roleLabel = new JLabel("AKSES  " + role.toString().toUpperCase());
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleLabel.setForeground(new Color(148, 170, 201));
        roleLabel.setHorizontalAlignment(SwingConstants.LEFT);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        roleLabel.setBorder(new EmptyBorder(0, 16, 6, 0));
        JButton logout = UiStyle.sidebarButton("Logout", false);
        logout.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        logout.setIcon(new SidebarIcon(6));
        logout.setIconTextGap(12);
        logout.setHorizontalTextPosition(SwingConstants.RIGHT);
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logout.addActionListener(event -> {
            try {
                service.close();
            } catch (SQLException exception) {
                showDatabaseError(exception);
            }
            new LoginFrame().setVisible(true);
            dispose();
        });
        bottom.add(createProfileCard());
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(logout);
        JScrollPane menuScroll = new JScrollPane(menu,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        menuScroll.setBorder(null);
        menuScroll.setOpaque(false);
        menuScroll.getViewport().setOpaque(false);
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);
        sidebar.add(menuScroll, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createBrand() {
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        JLabel logo = new JLabel(UiStyle.logoIcon(44));
        logo.setPreferredSize(new Dimension(44, 44));
        brand.add(logo);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("SPMK");
        name.setFont(new Font("Segoe UI", Font.BOLD, 22));
        name.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Academic Scheduler");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subtitle.setForeground(new Color(204, 220, 239));
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(subtitle);
        brand.add(text);
        return brand;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(new Color(148, 170, 201));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(8, 16, 6, 0));
        return label;
    }

    private void addMenuItem(JPanel menu, String text, String page) {
        JButton button = UiStyle.sidebarButton(text, false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setIcon(new SidebarIcon(sidebarIconType(page)));
        button.setIconTextGap(12);
        button.setHorizontalTextPosition(SwingConstants.RIGHT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.addActionListener(event -> navigate(page));
        menuButtons.add(button);
        menuPages.add(page);
        menu.add(button);
        menu.add(Box.createVerticalStrut(4));
    }

    private int sidebarIconType(String page) {
        if ("dashboard".equals(page)) return 0;
        if ("schedules".equals(page)) return 1;
        if ("lecturers".equals(page)) return 2;
        if ("courses".equals(page)) return 3;
        if ("lecturer-data".equals(page)) return 4;
        return 5;
    }

    private JPanel createTopbar() {
        JPanel topbar = UiStyle.cardPanel(new BorderLayout(12, 0), 16);
        topbar.setBorder(new EmptyBorder(14, 18, 14, 18));
        breadcrumb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        breadcrumb.setForeground(UiStyle.MUTED);

        JPanel profile = new JPanel(new BorderLayout(10, 0));
        profile.setOpaque(false);
        JLabel avatar = new JLabel(initials(username), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiStyle.SOFT_BLUE);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        avatar.setPreferredSize(new Dimension(38, 38));
        avatar.setOpaque(false);
        avatar.setForeground(UiStyle.BLUE);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(username);
        name.setFont(new Font("Segoe UI", Font.BOLD, 12));
        name.setForeground(UiStyle.TEXT);
        JLabel roleName = new JLabel(role.toString());
        roleName.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        roleName.setForeground(UiStyle.MUTED);
        identity.add(name);
        identity.add(Box.createVerticalStrut(2));
        identity.add(roleName);
        profile.add(avatar, BorderLayout.WEST);
        profile.add(identity, BorderLayout.CENTER);
        topbar.add(breadcrumb, BorderLayout.WEST);
        topbar.add(profile, BorderLayout.EAST);
        return topbar;
    }

    private static String initials(String value) {
        String cleaned = value == null ? "" : value.trim();
        if (cleaned.isEmpty()) return "?";
        String[] parts = cleaned.split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
    }

    private void navigate(String page) {
        if (role != Role.ADMIN && ("courses".equals(page)
                || "lecturer-data".equals(page) || "settings".equals(page))) {
            page = "dashboard";
        }
        currentPage = page;
        String title = pageTitle(page);
        breadcrumb.setText("SPMK   /   " + title);
        for (int i = 0; i < menuButtons.size(); i++) {
            menuButtons.get(i).setSelected(menuPages.get(i).equals(page));
        }

        pageContainer.removeAll();
        pageContainer.add(createPage(page), "current");
        ((CardLayout) pageContainer.getLayout()).show(pageContainer, "current");
        pageContainer.revalidate();
        pageContainer.repaint();
    }

    private String pageTitle(String page) {
        if ("schedules".equals(page)) return "Jadwal Kuliah";
        if ("lecturers".equals(page)) return "Jadwal Dosen";
        if ("courses".equals(page)) return "Data Mata Kuliah";
        if ("lecturer-data".equals(page)) return "Data Dosen";
        if ("settings".equals(page)) return "Pengaturan";
        return "Dashboard";
    }

    private JComponent createPage(String page) {
        if (role != Role.ADMIN && ("courses".equals(page)
                || "lecturer-data".equals(page) || "settings".equals(page))) {
            return createDashboardPage();
        }
        if ("schedules".equals(page)) return createSchedulePage();
        if ("lecturers".equals(page)) return createLecturerSchedulePage();
        if ("courses".equals(page)) return createCatalogPage(false);
        if ("lecturer-data".equals(page)) return createCatalogPage(true);
        if ("settings".equals(page)) return createSettingsPage();
        return createDashboardPage();
    }

    private JComponent createDashboardPage() {
        JPanel content = verticalPage();
        List<Jadwal> schedules = jadwalUntukPengguna();
        content.add(createDashboardHeader());
        content.add(Box.createVerticalStrut(14));

        Set<String> courses = new LinkedHashSet<>();
        Set<String> lecturers = new LinkedHashSet<>();
        Set<String> semesters = new LinkedHashSet<>();
        if (role != Role.DOSEN) {
            courses.addAll(masterMataKuliah);
            lecturers.addAll(masterDosen);
        }
        for (Jadwal jadwal : schedules) {
            if (jadwal.getMataKuliah() != null && !jadwal.getMataKuliah().trim().isEmpty()) {
                courses.add(jadwal.getMataKuliah());
            }
            if (jadwal.getNamaDosen() != null && !jadwal.getNamaDosen().trim().isEmpty()) {
                lecturers.add(jadwal.getNamaDosen());
            }
            if (jadwal.getSemester() != null && !jadwal.getSemester().trim().isEmpty()) {
                semesters.add(jadwal.getSemester());
            }
        }
        JPanel stats = new JPanel(new GridLayout(2, 2, 12, 12));
        stats.setOpaque(false);
        stats.add(statCard("Mata Kuliah", String.valueOf(courses.size()),
                role == Role.ADMIN ? "Data master dan jadwal" : "Mata kuliah pada jadwal",
                new Color(238, 246, 255), new Color(54, 112, 205), 0));
        stats.add(statCard("Total Jadwal", String.valueOf(schedules.size()),
                "Tersimpan di sesi ini", new Color(235, 248, 241), new Color(42, 151, 123), 1));
        stats.add(statCard("Total Dosen", String.valueOf(lecturers.size()),
                "Dosen unik pada data", new Color(244, 240, 252), new Color(105, 117, 190), 2));
        stats.add(statCard("Total Semester", String.valueOf(semesters.size()),
                "Semester dengan jadwal", new Color(255, 244, 235), new Color(190, 125, 82), 3));
        content.add(stats);
        content.add(Box.createVerticalStrut(14));

        content.add(createQuickAccessPanel());
        content.add(Box.createVerticalStrut(14));

        JPanel insights = new JPanel(new GridLayout(1, 2, 12, 0));
        insights.setOpaque(false);
        insights.add(createTodayPanel(schedules));
        insights.add(createSemesterDistribution(schedules));
        content.add(insights);
        content.add(Box.createVerticalStrut(14));

        JPanel activityRow = new JPanel(new GridLayout(1, 2, 12, 0));
        activityRow.setOpaque(false);
        activityRow.add(createRecentSchedulesPanel(schedules));
        activityRow.add(createActivityPanel());
        content.add(activityRow);
        if (role == Role.MAHASISWA) {
            content.add(Box.createVerticalStrut(10));
            content.add(studentDataNotice());
        }
        return wrapScrollable(content);
    }

    private JPanel createDashboardHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight() - 4;
                java.awt.Shape clip = new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 22, 22);
                g2.setColor(new Color(24, 48, 82, 22));
                g2.fillRoundRect(0, 4, w, h, 22, 22);
                g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(15, 32, 64), w, h, new Color(37, 99, 235)));
                g2.fill(clip);
                g2.setClip(clip);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(w - 190, -90, 280, 280);
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(w - 330, h - 90, 220, 220);
                g2.setColor(new Color(255, 255, 255, 10));
                g2.fillOval(-60, h - 60, 160, 160);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(24, 28, 30, 28));

        JPanel introduction = new JPanel();
        introduction.setOpaque(false);
        introduction.setLayout(new BoxLayout(introduction, BoxLayout.Y_AXIS));
        JLabel program = new JLabel("PROGRAM STUDI SISTEM INFORMASI");
        program.setFont(new Font("Segoe UI", Font.BOLD, 11));
        program.setForeground(new Color(166, 203, 255));
        program.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel title = new JLabel("Selamat datang, " + username);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel description = new JLabel("<html><div style='width:360px'>Ringkasan aktivitas akademik "
                + "dan pengelolaan jadwal perkuliahan Anda.</div></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(new Color(214, 226, 243));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);
        introduction.add(program);
        introduction.add(Box.createVerticalStrut(8));
        introduction.add(title);
        introduction.add(Box.createVerticalStrut(6));
        introduction.add(description);

        JPanel information = new JPanel();
        information.setOpaque(false);
        information.setLayout(new BoxLayout(information, BoxLayout.Y_AXIS));
        information.setPreferredSize(new Dimension(270, 100));
        JLabel today = new JLabel(namaHari(LocalDate.now().getDayOfWeek()) + ",  "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM yyyy", new Locale("id", "ID"))));
        today.setFont(new Font("Segoe UI", Font.BOLD, 13));
        today.setForeground(Color.WHITE);
        today.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel term = new JLabel("<html><div style='width:250px'>Tahun akademik dan semester aktif "
                + "belum diatur.</div></html>");
        term.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        term.setForeground(new Color(196, 213, 238));
        term.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel scope = new JLabel();
        scope.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        scope.setForeground(new Color(196, 213, 238));
        scope.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (role == Role.DOSEN) {
            scope.setText("<html><div style='width:250px'>Ringkasan hanya mencakup jadwal dengan nama "
                    + "dosen yang cocok dengan username login.</div></html>");
        } else if (role == Role.MAHASISWA) {
            scope.setText("<html><div style='width:250px'>Semester dan kelas belum tersedia di profil "
                    + "demo; jadwal belum dapat dipersonalisasi.</div></html>");
        } else {
            scope.setText("<html><div style='width:250px'>Data tersimpan sementara selama sesi aplikasi.</div></html>");
        }
        information.add(today);
        information.add(Box.createVerticalStrut(8));
        information.add(term);
        information.add(Box.createVerticalStrut(4));
        information.add(scope);
        header.add(introduction, BorderLayout.CENTER);
        header.add(information, BorderLayout.EAST);
        return header;
    }

    private JPanel createQuickAccessPanel() {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);
        section.add(sectionHeading("Akses Cepat", "Pintasan ke halaman dan fungsi yang sering digunakan."),
                BorderLayout.NORTH);
        JPanel actions = new JPanel(new GridLayout(2, 2, 10, 10));
        actions.setOpaque(false);
        if (role == Role.ADMIN) {
            actions.add(quickAction("Tambah Jadwal", "Buat entri jadwal perkuliahan",
                    0, () -> tambahJadwal()));
            actions.add(quickAction("Data Mata Kuliah", "Kelola katalog mata kuliah",
                    1, () -> navigate("courses")));
            actions.add(quickAction("Data Dosen", "Kelola daftar dosen",
                    2, () -> navigate("lecturer-data")));
            actions.add(quickAction("Cari Jadwal", "Filter jadwal berdasarkan semester atau hari",
                    3, () -> navigate("schedules")));
        } else {
            actions.add(quickAction("Jadwal Kuliah", "Lihat jadwal yang tersedia untuk akun Anda",
                    0, () -> navigate("schedules")));
            actions.add(quickAction("Jadwal Hari Ini", "Tampilkan jadwal pada hari ini",
                    1, () -> {
                        filterHari.setSelectedItem(namaHari(LocalDate.now().getDayOfWeek()));
                        navigate("schedules");
                    }));
            actions.add(quickAction("Jadwal Dosen", "Telusuri jadwal berdasarkan dosen",
                    2, () -> navigate("lecturers")));
            actions.add(quickAction("Cari Jadwal", "Gunakan filter mata kuliah dan semester",
                    3, () -> navigate("schedules")));
        }
        section.add(actions, BorderLayout.CENTER);
        return section;
    }

    private JPanel sectionHeading(String title, String subtitle) {
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.BOLD, 16));
        name.setForeground(UiStyle.TEXT);
        JLabel description = new JLabel(subtitle);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        description.setForeground(UiStyle.MUTED);
        heading.add(name);
        heading.add(Box.createVerticalStrut(3));
        heading.add(description);
        return heading;
    }

    private JPanel iconBadge(int iconType, boolean circle, int box, int iconSize) {
        return iconBadge(iconType, circle, box, iconSize, null);
    }

    private JPanel iconBadge(int iconType, boolean circle, int box, int iconSize, Color tint) {
        final Color fill = tint == null ? UiStyle.SOFT_BLUE
                : new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), 34);
        final Color glyph = tint == null ? UiStyle.BLUE : tint;
        JPanel badge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fill);
                if (circle) {
                    g2.fillOval(0, 0, getWidth(), getHeight());
                } else {
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                }
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(box, box));
        badge.setMinimumSize(new Dimension(box, box));
        badge.add(new JLabel(new DashboardIcon(iconType, glyph, iconSize)));
        return badge;
    }

    private JButton quickAction(String title, String description, int icon, final Runnable action) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = getModel().isRollover();
                g2.setColor(new Color(24, 48, 82, hover ? 18 : 10));
                g2.fillRoundRect(0, 3, getWidth() - 1, getHeight() - 4, 16, 16);
                g2.setColor(hover ? new Color(239, 246, 255) : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 4, 16, 16);
                g2.setColor(hover ? new Color(147, 181, 238) : UiStyle.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 4, 16, 16);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setLayout(new BorderLayout(14, 0));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 16, 14, 16));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(240, 78));
        button.getAccessibleContext().setAccessibleName(title);
        button.setToolTipText(title + ": " + description);
        JPanel iconHolder = new JPanel(new GridBagLayout());
        iconHolder.setOpaque(false);
        iconHolder.add(iconBadge(icon, false, 44, 20));
        button.add(iconHolder, BorderLayout.WEST);
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(UiStyle.TEXT);
        JLabel detail = new JLabel("<html><div style='width:210px'>" + description + "</div></html>");
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detail.setForeground(UiStyle.MUTED);
        labels.add(Box.createVerticalGlue());
        labels.add(name);
        labels.add(Box.createVerticalStrut(3));
        labels.add(detail);
        labels.add(Box.createVerticalGlue());
        button.add(labels, BorderLayout.CENTER);
        button.addActionListener(event -> action.run());
        return button;
    }

    private JPanel statCard(String title, String value, String caption,
            Color background, Color accent, int iconType) {
        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 4), 16);
        card.setBorder(new EmptyBorder(14, 18, 18, 14));
        card.setPreferredSize(new Dimension(220, 134));
        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        name.setForeground(UiStyle.MUTED);
        JLabel number = new JLabel(value);
        number.setFont(new Font("Segoe UI", Font.BOLD, 28));
        number.setForeground(UiStyle.NAVY);
        number.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel note = new JLabel(caption);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(UiStyle.MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(name, BorderLayout.CENTER);
        top.add(iconBadge(iconType, true, 36, 17, accent), BorderLayout.EAST);
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        labels.add(number);
        labels.add(Box.createVerticalStrut(1));
        labels.add(note);
        card.add(top, BorderLayout.NORTH);
        card.add(labels, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTodayPanel(List<Jadwal> schedules) {
        List<Jadwal> todaySchedules = new ArrayList<>();
        String today = namaHari(LocalDate.now().getDayOfWeek());
        for (Jadwal jadwal : schedules) {
            if (today.equalsIgnoreCase(jadwal.getHari())) todaySchedules.add(jadwal);
        }
        Collections.sort(todaySchedules, Comparator.comparing(Jadwal::getJamMulai));

        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 12), 17);
        card.setBorder(new EmptyBorder(17, 18, 16, 18));
        card.add(sectionHeading("Jadwal Hari Ini", today + "  |  "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM yyyy", new Locale("id", "ID")))),
                BorderLayout.NORTH);
        if (todaySchedules.isEmpty()) {
            card.add(dashboardEmptyState("Belum ada jadwal hari ini",
                    "Jadwal perkuliahan untuk " + today + " belum tersedia."), BorderLayout.CENTER);
        } else {
            JPanel rows = new JPanel();
            rows.setOpaque(false);
            rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
            for (Jadwal jadwal : todaySchedules) rows.add(dashboardScheduleLine(jadwal));
            JScrollPane scroll = new JScrollPane(rows);
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setPreferredSize(new Dimension(0, 196));
            card.add(scroll, BorderLayout.CENTER);
        }
        return card;
    }

    private JPanel createSemesterDistribution(List<Jadwal> schedules) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (int semester = 1; semester <= 8; semester++) {
            counts.put("Semester " + semester, 0);
        }
        for (Jadwal jadwal : schedules) {
            String semester = jadwal.getSemester();
            if (counts.containsKey(semester)) counts.put(semester, counts.get(semester) + 1);
        }
        int max = 0;
        for (Integer count : counts.values()) max = Math.max(max, count);

        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 12), 17);
        card.setBorder(new EmptyBorder(17, 18, 16, 18));
        card.add(sectionHeading("Distribusi Semester", "Jumlah jadwal tersimpan per semester."),
                BorderLayout.NORTH);
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        Color[] barColors = { new Color(79, 133, 236) };
        int index = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(3, 0, 3, 0));
            JLabel name = new JLabel(entry.getKey());
            name.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            name.setForeground(UiStyle.MUTED);
            JLabel count = new JLabel(String.valueOf(entry.getValue()), SwingConstants.RIGHT);
            count.setFont(new Font("Segoe UI", Font.BOLD, 10));
            count.setForeground(UiStyle.TEXT);
            row.add(name, BorderLayout.WEST);
            row.add(new DistributionBar(entry.getValue(), max,
                    barColors[index % barColors.length]), BorderLayout.CENTER);
            row.add(count, BorderLayout.EAST);
            rows.add(row);
            index++;
        }
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private JPanel createRecentSchedulesPanel(List<Jadwal> schedules) {
        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 12), 17);
        card.setBorder(new EmptyBorder(17, 18, 16, 18));
        card.add(sectionHeading("Jadwal Terbaru", "Entri terakhir yang ditambahkan pada sesi ini."),
                BorderLayout.NORTH);
        if (schedules.isEmpty()) {
            card.add(dashboardEmptyState("Belum ada jadwal tersimpan",
                    "Jadwal yang ditambahkan akan tampil di sini."), BorderLayout.CENTER);
            return card;
        }
        List<Jadwal> latest = new ArrayList<>(schedules);
        Collections.reverse(latest);
        if (latest.size() > 5) latest = new ArrayList<>(latest.subList(0, 5));
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        for (Jadwal jadwal : latest) rows.add(dashboardScheduleLine(jadwal));
        JScrollPane scroll = new JScrollPane(rows);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(0, 196));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel dashboardScheduleLine(Jadwal jadwal) {
        JPanel row = new JPanel(new BorderLayout(10, 4));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(237, 241, 247)),
                new EmptyBorder(9, 2, 9, 2)));
        JPanel details = new JPanel();
        details.setOpaque(false);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        JLabel course = new JLabel(jadwal.getMataKuliah());
        course.setFont(new Font("Segoe UI", Font.BOLD, 12));
        course.setForeground(UiStyle.TEXT);
        JLabel lecturer = new JLabel("Dosen: " + jadwal.getNamaDosen());
        lecturer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lecturer.setForeground(UiStyle.MUTED);
        JLabel classInfo = new JLabel(jadwal.getSemester() + "  |  Kelas " + jadwal.getKelas());
        classInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        classInfo.setForeground(UiStyle.MUTED);
        details.add(course);
        details.add(Box.createVerticalStrut(3));
        details.add(lecturer);
        details.add(Box.createVerticalStrut(2));
        details.add(classInfo);

        JPanel timeAndRoom = new JPanel();
        timeAndRoom.setOpaque(false);
        timeAndRoom.setLayout(new BoxLayout(timeAndRoom, BoxLayout.Y_AXIS));
        JLabel time = new JLabel(timeRange(jadwal), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiStyle.SOFT_BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        time.setOpaque(false);
        time.setBorder(new EmptyBorder(3, 10, 3, 10));
        time.setAlignmentX(Component.RIGHT_ALIGNMENT);
        time.setFont(new Font("Segoe UI", Font.BOLD, 11));
        time.setForeground(UiStyle.BLUE);
        JLabel room = new JLabel(jadwal.getHari() + "  |  " + jadwal.getRuang());
        room.setAlignmentX(Component.RIGHT_ALIGNMENT);
        room.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        room.setForeground(UiStyle.MUTED);
        timeAndRoom.add(time);
        timeAndRoom.add(Box.createVerticalStrut(4));
        timeAndRoom.add(room);
        row.add(details, BorderLayout.CENTER);
        row.add(timeAndRoom, BorderLayout.EAST);
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                showDetail(jadwal);
            }
        });
        return row;
    }

    private JPanel createActivityPanel() {
        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 12), 17);
        card.setBorder(new EmptyBorder(17, 18, 16, 18));
        card.add(sectionHeading("Aktivitas Sistem", "Riwayat perubahan jadwal."),
                BorderLayout.NORTH);
        card.add(dashboardEmptyState("Belum ada aktivitas tercatat",
                "Simulasi ini belum menyimpan log tambah, ubah, atau hapus jadwal."),
                BorderLayout.CENTER);
        return card;
    }

    private JPanel dashboardEmptyState(String title, String description) {
        JPanel empty = new JPanel();
        empty.setOpaque(false);
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        JPanel icon = iconBadge(4, true, 62, 28, null);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        icon.setMaximumSize(new Dimension(62, 62));
        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 11));
        heading.setForeground(UiStyle.TEXT);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel detail = new JLabel("<html><div style='text-align:center;width:220px'>"
                + description + "</div></html>", SwingConstants.CENTER);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        detail.setForeground(UiStyle.MUTED);
        detail.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(Box.createVerticalGlue());
        empty.add(icon);
        empty.add(Box.createVerticalStrut(8));
        empty.add(heading);
        empty.add(Box.createVerticalStrut(4));
        empty.add(detail);
        empty.add(Box.createVerticalGlue());
        return empty;
    }

    private JPanel studentDataNotice() {
        JPanel notice = UiStyle.cardPanel(new BorderLayout(12, 0), 14);
        notice.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel icon = new JLabel(new DashboardIcon(4, UiStyle.BLUE, 20));
        JLabel message = new JLabel("<html>Jadwal mahasiswa belum bisa difilter berdasarkan semester dan "
                + "kelas karena profil demo hanya menyimpan username. Daftar jadwal umum tetap dapat "
                + "ditelusuri melalui menu Jadwal Kuliah.</html>");
        message.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        message.setForeground(UiStyle.MUTED);
        notice.add(icon, BorderLayout.WEST);
        notice.add(message, BorderLayout.CENTER);
        return notice;
    }

    private JPanel createScheduleSummary(String title, List<Jadwal> jadwalList) {
        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 13), 16);
        card.setBorder(new EmptyBorder(18, 18, 16, 18));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setForeground(UiStyle.TEXT);
        card.add(heading, BorderLayout.NORTH);
        if (jadwalList.isEmpty()) {
            card.add(emptyState("Belum ada jadwal untuk ditampilkan."), BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel();
            list.setOpaque(false);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            for (Jadwal jadwal : jadwalList) list.add(scheduleLine(jadwal));
            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(null);
            scroll.setPreferredSize(new Dimension(0, 190));
            scroll.getViewport().setOpaque(false);
            scroll.setOpaque(false);
            card.add(scroll, BorderLayout.CENTER);
        }
        return card;
    }

    private JPanel scheduleLine(final Jadwal jadwal) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 1, 10, 1));
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel course = new JLabel(jadwal.getMataKuliah());
        course.setFont(new Font("Segoe UI", Font.BOLD, 12));
        course.setForeground(UiStyle.TEXT);
        JLabel detail = new JLabel(jadwal.getHari() + "  " + timeRange(jadwal)
                + "  |  " + jadwal.getNamaDosen());
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        detail.setForeground(UiStyle.MUTED);
        labels.add(course);
        labels.add(Box.createVerticalStrut(5));
        labels.add(detail);
        JLabel room = new JLabel(jadwal.getRuang());
        room.setFont(new Font("Segoe UI", Font.BOLD, 10));
        room.setForeground(UiStyle.BLUE);
        row.add(labels, BorderLayout.CENTER);
        row.add(room, BorderLayout.EAST);
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                showDetail(jadwal);
            }
        });
        return row;
    }

    private List<Jadwal> jadwalHariIni() {
        String today = namaHari(LocalDate.now().getDayOfWeek());
        List<Jadwal> result = new ArrayList<>();
        for (Jadwal jadwal : jadwalUntukPengguna()) {
            if (today.equalsIgnoreCase(jadwal.getHari())) result.add(jadwal);
        }
        Collections.sort(result, Comparator.comparing(Jadwal::getJamMulai));
        return result;
    }

    private List<Jadwal> jadwalTerbaru() {
        List<Jadwal> result = jadwalUntukPengguna();
        Collections.reverse(result);
        if (result.size() > 6) return new ArrayList<>(result.subList(0, 6));
        return result;
    }

    private JComponent createSchedulePage() {
        JPanel page = verticalPage();
        page.add(pageHeading("Jadwal Perkuliahan",
                "Kelola jadwal mata kuliah dan temukan informasi perkuliahan dengan mudah."));
        page.add(Box.createVerticalStrut(12));

        List<Jadwal> schedules = jadwalUntukPengguna();
        page.add(createScheduleStatistics(schedules));
        page.add(Box.createVerticalStrut(14));

        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 14), 17);
        card.setBorder(new EmptyBorder(18, 18, 17, 18));
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel cardTitle = new JLabel("Filter dan Kelola Jadwal");
        cardTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        cardTitle.setForeground(UiStyle.TEXT);
        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));
        titleWrap.add(cardTitle);
        JLabel note = new JLabel("Gabungkan filter untuk menemukan jadwal yang sesuai.");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(UiStyle.MUTED);
        titleWrap.add(Box.createVerticalStrut(4));
        titleWrap.add(note);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        actions.setOpaque(false);
        JButton reset = UiStyle.secondaryButton("Reset Filter");
        reset.addActionListener(event -> resetScheduleFilters());
        actions.add(reset);
        if (role == Role.ADMIN) {
            JButton add = UiStyle.primaryButton("Tambah Jadwal");
            JButton edit = UiStyle.secondaryButton("Edit Jadwal");
            JButton delete = UiStyle.dangerButton("Hapus Jadwal");
            add.addActionListener(event -> tambahJadwal());
            edit.addActionListener(event -> editJadwal());
            delete.addActionListener(event -> hapusJadwal());
            actions.add(add);
            actions.add(edit);
            actions.add(delete);
        }
        titleWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleWrap);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(Box.createVerticalStrut(9));
        header.add(actions);

        JPanel filters = new JPanel(new GridBagLayout());
        filters.setOpaque(false);
        addFilter(filters, labeledControl("Semester", filterSemester), 0, 0);
        addFilter(filters, labeledControl("Hari", filterHari), 1, 0);
        addFilter(filters, labeledControl("Cari mata kuliah", searchMatkul), 2, 0);
        addFilter(filters, labeledControl("Cari dosen", searchDosen), 0, 1);
        addFilter(filters, labeledControl("Cari ruang", searchRuang), 1, 1);
        addFilter(filters, labeledControl("Filter kelas", filterKelas), 2, 1);

        JPanel top = new JPanel(new BorderLayout(0, 13));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(filters, BorderLayout.CENTER);

        scheduleModel = new DefaultTableModel(new String[]{"No", "Semester", "Mata Kuliah",
            "Dosen", "Hari", "Jam Mulai", "Jam Selesai", "Ruang", "Kelas", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 9; }
        };
        scheduleTable = new JTable(scheduleModel);
        styleTable(scheduleTable);
        scheduleTable.setRowHeight(44);
        scheduleTable.setSelectionBackground(new Color(214, 228, 247));
        scheduleTable.setAutoCreateRowSorter(true);
        setColumnWidths(scheduleTable, new int[]{38, 100, 200, 170, 76, 68, 72, 66, 70, 62});
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.getColumnModel().getColumn(9).setCellRenderer(new TableActionRenderer());
        scheduleTable.getColumnModel().getColumn(9).setCellEditor(new TableDetailEditor());
        scheduleTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int row = scheduleTable.rowAtPoint(event.getPoint());
                if (row < 0) return;
                int column = scheduleTable.columnAtPoint(event.getPoint());
                if (column != 9 && (event.getClickCount() > 1 || column == 3)) {
                    Jadwal selected = getSelectedSchedule(row);
                    if (selected != null) showDetail(selected);
                }
            }
        });
        JScrollPane tableScroll = new JScrollPane(scheduleTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setPreferredSize(new Dimension(0, 320));
        tableScroll.setMinimumSize(new Dimension(0, 200));
        scheduleResultsLayout = new CardLayout();
        scheduleResults = new JPanel(scheduleResultsLayout);
        scheduleResults.setOpaque(false);
        scheduleResults.add(tableScroll, "table");
        scheduleResults.add(scheduleEmptyState(), "empty");
        card.add(top, BorderLayout.NORTH);
        card.add(scheduleResults, BorderLayout.CENTER);
        page.add(card);
        refreshTable();
        return wrapScrollable(page);
    }

    private JPanel createScheduleStatistics(List<Jadwal> schedules) {
        Set<String> courses = new LinkedHashSet<>();
        Set<String> lecturers = new LinkedHashSet<>();
        Set<String> semesters = new LinkedHashSet<>();
        if (role == Role.ADMIN) {
            courses.addAll(masterMataKuliah);
            lecturers.addAll(masterDosen);
        }
        for (Jadwal jadwal : schedules) {
            if (jadwal.getMataKuliah() != null && !jadwal.getMataKuliah().trim().isEmpty()) {
                courses.add(jadwal.getMataKuliah());
            }
            if (jadwal.getNamaDosen() != null && !jadwal.getNamaDosen().trim().isEmpty()) {
                lecturers.add(jadwal.getNamaDosen());
            }
            if (jadwal.getSemester() != null && !jadwal.getSemester().trim().isEmpty()) {
                semesters.add(jadwal.getSemester());
            }
        }
        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 10));
        stats.setOpaque(false);
        stats.add(statCard("Total Jadwal", String.valueOf(schedules.size()),
                "Data tersimpan di sesi", new Color(235, 248, 241), new Color(42, 151, 123), 1));
        stats.add(statCard("Total Mata Kuliah", String.valueOf(courses.size()),
                role == Role.ADMIN ? "Data pada jadwal dan katalog" : "Mata kuliah pada jadwal",
                new Color(238, 246, 255), new Color(54, 112, 205), 0));
        stats.add(statCard("Total Dosen", String.valueOf(lecturers.size()),
                "Nama dosen unik", new Color(244, 240, 252), new Color(105, 117, 190), 2));
        stats.add(statCard("Total Semester", String.valueOf(semesters.size()),
                "Semester dengan jadwal", new Color(255, 244, 235), new Color(190, 125, 82), 3));
        return stats;
    }

    private JPanel scheduleEmptyState() {
        JPanel empty = new JPanel();
        empty.setOpaque(false);
        empty.setBorder(new EmptyBorder(20, 12, 20, 12));
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        JPanel icon = iconBadge(1, true, 76, 34, null);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        icon.setMaximumSize(new Dimension(76, 76));
        scheduleEmptyTitle = new JLabel("", SwingConstants.CENTER);
        scheduleEmptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        scheduleEmptyTitle.setForeground(UiStyle.TEXT);
        scheduleEmptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        scheduleEmptyDescription = new JLabel("", SwingConstants.CENTER);
        scheduleEmptyDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        scheduleEmptyDescription.setForeground(UiStyle.MUTED);
        scheduleEmptyDescription.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(Box.createVerticalGlue());
        empty.add(icon);
        empty.add(Box.createVerticalStrut(10));
        empty.add(scheduleEmptyTitle);
        empty.add(Box.createVerticalStrut(5));
        empty.add(scheduleEmptyDescription);
        empty.add(Box.createVerticalGlue());
        return empty;
    }

    private void resetScheduleFilters() {
        filterSemester.setSelectedIndex(0);
        filterHari.setSelectedIndex(0);
        searchMatkul.setText("");
        searchDosen.setText("");
        searchRuang.setText("");
        filterKelas.setText("");
        refreshTable();
    }

    private JComponent createLecturerSchedulePage() {
        JPanel page = verticalPage();
        List<Jadwal> schedules = jadwalUntukPengguna();
        Set<String> lecturerNames = new LinkedHashSet<>();
        if (role == Role.ADMIN) lecturerNames.addAll(masterDosen);
        if (role == Role.DOSEN) lecturerNames.add(username);
        for (Jadwal jadwal : schedules) {
            if (jadwal.getNamaDosen() != null && !jadwal.getNamaDosen().trim().isEmpty()) {
                lecturerNames.add(jadwal.getNamaDosen().trim());
            }
        }
        List<String> sortedLecturers = new ArrayList<>(lecturerNames);
        Collections.sort(sortedLecturers, String.CASE_INSENSITIVE_ORDER);

        page.add(pageHeading("Jadwal Dosen",
                "Temukan dosen dan lihat jadwal perkuliahan yang mereka ampu."));
        page.add(Box.createVerticalStrut(12));

        JPanel statistics = new JPanel(new GridLayout(1, 2, 10, 10));
        statistics.setOpaque(false);
        statistics.add(statCard("Total Dosen", String.valueOf(lecturerNames.size()),
                "Dosen pada katalog dan jadwal", new Color(238, 246, 255), new Color(54, 112, 205), 2));
        statistics.add(statCard("Total Jadwal Mengajar", String.valueOf(schedules.size()),
                "Jadwal pada data aktif", new Color(235, 248, 241), new Color(42, 151, 123), 1));
        page.add(statistics);
        page.add(Box.createVerticalStrut(14));

        CardLayout viewLayout = new CardLayout();
        JPanel views = new JPanel(viewLayout);
        views.setOpaque(false);
        JPanel listView = new JPanel(new BorderLayout(0, 14));
        listView.setOpaque(false);
        JPanel detailView = new JPanel();
        detailView.setOpaque(false);
        detailView.setLayout(new BoxLayout(detailView, BoxLayout.Y_AXIS));
        views.add(listView, "list");
        views.add(detailView, "detail");

        JTextField search = new JTextField();
        UiStyle.styleField(search);
        search.setToolTipText("Ketik nama dosen untuk mencari");
        JComboBox<String> directorySemester = new JComboBox<>(new String[]{
            "Semua Semester", "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"});
        JComboBox<String> directoryHari = new JComboBox<>(new String[]{
            "Semua Hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"});
        UiStyle.styleCombo(directorySemester);
        UiStyle.styleCombo(directoryHari);
        JButton resetSearch = UiStyle.secondaryButton("Reset Filter");
        JPanel directoryFilters = new JPanel(new GridBagLayout());
        directoryFilters.setOpaque(false);
        addFilter(directoryFilters, labeledControl("Cari dosen", search), 0, 0);
        addFilter(directoryFilters, labeledControl("Hari", directoryHari), 1, 0);
        addFilter(directoryFilters, labeledControl("Semester", directorySemester), 2, 0);
        JPanel directoryResetCell = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 18));
        directoryResetCell.setOpaque(false);
        directoryResetCell.add(resetSearch);
        addFilter(directoryFilters, directoryResetCell, 3, 0);
        JPanel filterCard = UiStyle.cardPanel(new BorderLayout(), 14);
        filterCard.setBorder(new EmptyBorder(12, 14, 8, 6));
        filterCard.add(directoryFilters, BorderLayout.CENTER);

        JList<String> managementSelection = new JList<>();
        managementSelection.setListData(sortedLecturers.toArray(new String[0]));
        JPanel managementButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        managementButtons.setOpaque(false);
        if (role == Role.ADMIN) {
            JButton add = UiStyle.primaryButton("Tambah Dosen");
            JButton edit = UiStyle.secondaryButton("Edit Dosen");
            JButton remove = UiStyle.dangerButton("Hapus Dosen");
            add.addActionListener(event -> tambahDataMaster(true, managementSelection));
            edit.addActionListener(event -> ubahDataMaster(true, managementSelection));
            remove.addActionListener(event -> hapusDataMaster(true, managementSelection));
            managementButtons.add(add);
            managementButtons.add(edit);
            managementButtons.add(remove);
        }

        JLabel listTitle = new JLabel("Daftar Dosen");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        listTitle.setForeground(UiStyle.TEXT);
        JLabel listDescription = new JLabel("Klik nama dosen atau tombol Lihat Jadwal untuk melihat mata kuliah dan jadwalnya.");
        listDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        listDescription.setForeground(UiStyle.MUTED);
        JPanel listHeading = new JPanel(new BorderLayout(10, 0));
        listHeading.setOpaque(false);
        JPanel listHeadingText = new JPanel();
        listHeadingText.setOpaque(false);
        listHeadingText.setLayout(new BoxLayout(listHeadingText, BoxLayout.Y_AXIS));
        listHeadingText.add(listTitle);
        listHeadingText.add(Box.createVerticalStrut(4));
        listHeadingText.add(listDescription);
        listHeading.add(listHeadingText, BorderLayout.WEST);

        JPanel listHeader = new JPanel(new BorderLayout(0, 12));
        listHeader.setOpaque(false);
        listHeader.add(listHeading, BorderLayout.NORTH);
        listHeader.add(filterCard, BorderLayout.CENTER);
        if (role == Role.ADMIN) listHeader.add(managementButtons, BorderLayout.SOUTH);

        JPanel lecturerCards = new JPanel(new GridLayout(0, 2, 12, 12));
        lecturerCards.setOpaque(false);
        JScrollPane lecturerScroll = new JScrollPane(lecturerCards,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        lecturerScroll.setBorder(null);
        lecturerScroll.setOpaque(false);
        lecturerScroll.getViewport().setOpaque(false);
        lecturerScroll.getVerticalScrollBar().setUnitIncrement(16);
        lecturerScroll.setPreferredSize(new Dimension(0, 340));
        CardLayout listResultsLayout = new CardLayout();
        JPanel listResults = new JPanel(listResultsLayout);
        listResults.setOpaque(false);
        listResults.add(lecturerScroll, "cards");
        JPanel listEmpty = new JPanel();
        listEmpty.setOpaque(false);
        listEmpty.setLayout(new BoxLayout(listEmpty, BoxLayout.Y_AXIS));
        JLabel listEmptyIcon = new JLabel(new DashboardIcon(4, new Color(126, 157, 202), 30));
        listEmptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel listEmptyTitle = new JLabel("", SwingConstants.CENTER);
        listEmptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        listEmptyTitle.setForeground(UiStyle.TEXT);
        listEmptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel listEmptyDescription = new JLabel("", SwingConstants.CENTER);
        listEmptyDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        listEmptyDescription.setForeground(UiStyle.MUTED);
        listEmptyDescription.setAlignmentX(Component.CENTER_ALIGNMENT);
        listEmpty.add(Box.createVerticalGlue());
        listEmpty.add(listEmptyIcon);
        listEmpty.add(Box.createVerticalStrut(10));
        listEmpty.add(listEmptyTitle);
        listEmpty.add(Box.createVerticalStrut(5));
        listEmpty.add(listEmptyDescription);
        listEmpty.add(Box.createVerticalGlue());
        listResults.add(listEmpty, "empty");

        JPanel listCard = UiStyle.cardPanel(new BorderLayout(0, 14), 17);
        listCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        listCard.add(listHeader, BorderLayout.NORTH);
        listCard.add(listResults, BorderLayout.CENTER);
        listView.add(listCard, BorderLayout.CENTER);

        String[] selectedLecturer = {null};
        JLabel detailName = new JLabel();
        detailName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        detailName.setForeground(UiStyle.TEXT);
        JLabel detailProfile = new JLabel("Mata kuliah dan jadwal perkuliahan yang diampu");
        detailProfile.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detailProfile.setForeground(UiStyle.MUTED);
        JLabel detailSummary = new JLabel();
        detailSummary.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailSummary.setForeground(UiStyle.MUTED);
        JTextArea courseSummary = new JTextArea(2, 30);
        courseSummary.setEditable(false);
        courseSummary.setLineWrap(true);
        courseSummary.setWrapStyleWord(true);
        courseSummary.setOpaque(false);
        courseSummary.setFont(UiStyle.BODY_FONT);
        courseSummary.setForeground(UiStyle.TEXT);
        JLabel semesterSummary = new JLabel();
        semesterSummary.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        semesterSummary.setForeground(UiStyle.MUTED);
        JPanel summaryCard = UiStyle.cardPanel(new BorderLayout(12, 0), 16);
        summaryCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        summaryCard.add(detailSummary, BorderLayout.NORTH);
        JPanel summaryDetails = new JPanel();
        summaryDetails.setOpaque(false);
        summaryDetails.setLayout(new BoxLayout(summaryDetails, BoxLayout.Y_AXIS));
        summaryDetails.add(courseSummary);
        summaryDetails.add(Box.createVerticalStrut(5));
        summaryDetails.add(semesterSummary);
        summaryCard.add(summaryDetails, BorderLayout.CENTER);

        JButton back = UiStyle.secondaryButton("Kembali ke Daftar Dosen");
        JPanel detailHeading = new JPanel(new BorderLayout(12, 0));
        detailHeading.setOpaque(false);
        JPanel detailHeadingText = new JPanel();
        detailHeadingText.setOpaque(false);
        detailHeadingText.setLayout(new BoxLayout(detailHeadingText, BoxLayout.Y_AXIS));
        detailHeadingText.add(detailName);
        detailHeadingText.add(Box.createVerticalStrut(4));
        detailHeadingText.add(detailProfile);
        detailHeading.add(detailHeadingText, BorderLayout.CENTER);
        detailHeading.add(back, BorderLayout.EAST);

        JComboBox<String> detailSemester = new JComboBox<>(new String[]{
            "Semua Semester", "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"});
        JComboBox<String> detailHari = new JComboBox<>(new String[]{
            "Semua Hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"});
        JTextField detailCourse = new JTextField();
        JTextField detailRoom = new JTextField();
        JTextField detailClass = new JTextField();
        UiStyle.styleCombo(detailSemester);
        UiStyle.styleCombo(detailHari);
        UiStyle.styleField(detailCourse);
        UiStyle.styleField(detailRoom);
        UiStyle.styleField(detailClass);
        detailCourse.setToolTipText("Cari mata kuliah");
        detailRoom.setToolTipText("Cari ruang");
        detailClass.setToolTipText("Cari kelas");

        JPanel detailFilters = new JPanel(new GridBagLayout());
        detailFilters.setOpaque(false);
        addFilter(detailFilters, labeledControl("Semester", detailSemester), 0, 0);
        addFilter(detailFilters, labeledControl("Hari", detailHari), 1, 0);
        addFilter(detailFilters, labeledControl("Mata Kuliah", detailCourse), 2, 0);
        addFilter(detailFilters, labeledControl("Ruang", detailRoom), 0, 1);
        addFilter(detailFilters, labeledControl("Kelas", detailClass), 1, 1);
        JButton resetFilters = UiStyle.secondaryButton("Reset Filter");
        JPanel resetFilterCell = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        resetFilterCell.setOpaque(false);
        resetFilterCell.add(resetFilters);
        addFilter(detailFilters, resetFilterCell, 2, 1);

        DefaultTableModel detailModel = new DefaultTableModel(new String[]{"No.", "Mata Kuliah",
            "Semester", "Hari", "Jam Mulai", "Jam Selesai", "Ruang", "Kelas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable detailTable = new JTable(detailModel);
        styleTable(detailTable);
        detailTable.setAutoCreateRowSorter(true);
        detailTable.setRowHeight(40);
        setColumnWidths(detailTable, new int[]{45, 170, 90, 80, 95, 95, 90, 80});
        JScrollPane detailScroll = new JScrollPane(detailTable);
        detailScroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));
        detailScroll.getViewport().setBackground(Color.WHITE);
        detailScroll.setPreferredSize(new Dimension(0, 290));
        detailScroll.setMinimumSize(new Dimension(0, 190));
        detailScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        detailScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        CardLayout detailResultsLayout = new CardLayout();
        JPanel detailResults = new JPanel(detailResultsLayout);
        detailResults.setOpaque(false);
        detailResults.add(detailScroll, "table");
        JPanel detailEmpty = new JPanel();
        detailEmpty.setOpaque(false);
        detailEmpty.setLayout(new BoxLayout(detailEmpty, BoxLayout.Y_AXIS));
        JLabel detailEmptyIcon = new JLabel(new DashboardIcon(1, new Color(126, 157, 202), 30));
        detailEmptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel detailEmptyTitle = new JLabel("", SwingConstants.CENTER);
        detailEmptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        detailEmptyTitle.setForeground(UiStyle.TEXT);
        detailEmptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel detailEmptyDescription = new JLabel("", SwingConstants.CENTER);
        detailEmptyDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detailEmptyDescription.setForeground(UiStyle.MUTED);
        detailEmptyDescription.setAlignmentX(Component.CENTER_ALIGNMENT);
        detailEmpty.add(Box.createVerticalGlue());
        detailEmpty.add(detailEmptyIcon);
        detailEmpty.add(Box.createVerticalStrut(10));
        detailEmpty.add(detailEmptyTitle);
        detailEmpty.add(Box.createVerticalStrut(5));
        detailEmpty.add(detailEmptyDescription);
        detailEmpty.add(Box.createVerticalGlue());
        detailResults.add(detailEmpty, "empty");

        JPanel detailCard = UiStyle.cardPanel(new BorderLayout(0, 14), 17);
        detailCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        JPanel detailTop = new JPanel(new BorderLayout(0, 13));
        detailTop.setOpaque(false);
        detailTop.add(summaryCard, BorderLayout.NORTH);
        detailTop.add(detailFilters, BorderLayout.CENTER);
        detailCard.add(detailTop, BorderLayout.NORTH);
        detailCard.add(detailResults, BorderLayout.CENTER);
        detailView.add(detailHeading);
        detailView.add(Box.createVerticalStrut(12));
        detailView.add(detailCard);

        Runnable refreshDetail = () -> {
            String name = selectedLecturer[0];
            detailName.setText(name == null ? "Jadwal Mengajar Dosen" : name);
            detailModel.setRowCount(0);
            Set<String> taughtCourses = new LinkedHashSet<>();
            Set<String> taughtSemesters = new LinkedHashSet<>();
            int totalForLecturer = 0;
            int visibleRows = 0;
            String semester = (String) detailSemester.getSelectedItem();
            String day = (String) detailHari.getSelectedItem();
            String courseQuery = detailCourse.getText().trim();
            String roomQuery = detailRoom.getText().trim();
            String classQuery = detailClass.getText().trim();
            for (Jadwal jadwal : schedules) {
                if (name == null || jadwal.getNamaDosen() == null
                        || !name.equalsIgnoreCase(jadwal.getNamaDosen())) continue;
                totalForLecturer++;
                if (jadwal.getMataKuliah() != null) taughtCourses.add(jadwal.getMataKuliah());
                if (jadwal.getSemester() != null) taughtSemesters.add(jadwal.getSemester());
                if (!"Semua Semester".equals(semester) && !semester.equals(jadwal.getSemester())) continue;
                if (!"Semua Hari".equals(day) && !day.equalsIgnoreCase(jadwal.getHari())) continue;
                if (!contains(jadwal.getMataKuliah(), courseQuery.toLowerCase(Locale.ROOT))
                        || !contains(jadwal.getRuang(), roomQuery.toLowerCase(Locale.ROOT))
                        || !contains(jadwal.getKelas(), classQuery.toLowerCase(Locale.ROOT))) continue;
                detailModel.addRow(new Object[]{++visibleRows, jadwal.getMataKuliah(),
                    jadwal.getSemester(), jadwal.getHari(), jadwal.getJamMulai(),
                    jadwal.getJamSelesai(), jadwal.getRuang(), jadwal.getKelas()});
            }
            detailSummary.setText(totalForLecturer + " jadwal mengajar  |  "
                    + taughtCourses.size() + " mata kuliah  |  "
                    + taughtSemesters.size() + " semester aktif");
            courseSummary.setText("Mata kuliah: " + (taughtCourses.isEmpty()
                    ? "Belum ada mata kuliah pada jadwal."
                    : String.join(", ", taughtCourses)));
            semesterSummary.setText("Semester yang diajar: " + (taughtSemesters.isEmpty()
                    ? "-" : String.join(", ", taughtSemesters)));
            if (visibleRows == 0) {
                boolean hasSchedule = totalForLecturer > 0;
                detailEmptyTitle.setText(hasSchedule
                        ? "Jadwal Tidak Ditemukan" : "Belum Ada Jadwal Mengajar");
                detailEmptyDescription.setText(hasSchedule
                        ? "Tidak ada jadwal yang cocok dengan filter yang dipilih."
                        : "Jadwal dosen terpilih akan tampil setelah jadwal perkuliahan ditambahkan.");
                detailResultsLayout.show(detailResults, "empty");
            } else {
                detailResultsLayout.show(detailResults, "table");
            }
        };

        Runnable refreshLecturers = () -> {
            lecturerCards.removeAll();
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            String selectedDay = (String) directoryHari.getSelectedItem();
            String selectedSemester = (String) directorySemester.getSelectedItem();
            List<String> shown = new ArrayList<>();
            for (String name : sortedLecturers) {
                if (!contains(name, query)) continue;
                boolean matchesSchedule = "Semua Hari".equals(selectedDay)
                        && "Semua Semester".equals(selectedSemester);
                for (Jadwal jadwal : schedules) {
                    if (jadwal.getNamaDosen() == null
                            || !name.equalsIgnoreCase(jadwal.getNamaDosen())) continue;
                    if (!"Semua Hari".equals(selectedDay)
                            && !selectedDay.equalsIgnoreCase(jadwal.getHari())) continue;
                    if (!"Semua Semester".equals(selectedSemester)
                            && !selectedSemester.equals(jadwal.getSemester())) continue;
                    matchesSchedule = true;
                    break;
                }
                if (matchesSchedule) shown.add(name);
            }
            managementSelection.setListData(sortedLecturers.toArray(new String[0]));
            for (int index = 0; index < shown.size(); index++) {
                String name = shown.get(index);
                final String lecturerName = name;
                lecturerCards.add(createLecturerCard(lecturerName, schedules, index, () -> {
                    managementSelection.setSelectedValue(lecturerName, true);
                    selectedLecturer[0] = lecturerName;
                    refreshDetail.run();
                    viewLayout.show(views, "detail");
                }));
            }
            if (shown.isEmpty()) {
                boolean hasLecturers = !sortedLecturers.isEmpty();
                boolean hasActiveFilters = !query.isEmpty()
                        || !"Semua Hari".equals(selectedDay)
                        || !"Semua Semester".equals(selectedSemester);
                listEmptyTitle.setText(hasLecturers ? "Dosen Tidak Ditemukan" : "Belum Ada Data Dosen");
                listEmptyDescription.setText(!hasLecturers
                        ? "Data dosen akan tampil setelah tersedia pada katalog atau jadwal."
                        : hasActiveFilters
                            ? "Tidak ada dosen yang cocok. Sesuaikan pencarian atau filter."
                            : "Data dosen belum tersedia pada katalog atau jadwal.");
                listResultsLayout.show(listResults, "empty");
            } else {
                listResultsLayout.show(listResults, "cards");
            }
            lecturerCards.revalidate();
            lecturerCards.repaint();
        };

        back.addActionListener(event -> viewLayout.show(views, "list"));
        resetSearch.addActionListener(event -> {
            search.setText("");
            directoryHari.setSelectedIndex(0);
            directorySemester.setSelectedIndex(0);
            refreshLecturers.run();
        });
        addDocumentListener(search, refreshLecturers);
        directoryHari.addActionListener(event -> refreshLecturers.run());
        directorySemester.addActionListener(event -> refreshLecturers.run());
        detailSemester.addActionListener(event -> refreshDetail.run());
        detailHari.addActionListener(event -> refreshDetail.run());
        addDocumentListener(detailCourse, refreshDetail);
        addDocumentListener(detailRoom, refreshDetail);
        addDocumentListener(detailClass, refreshDetail);
        resetFilters.addActionListener(event -> {
            detailSemester.setSelectedIndex(0);
            detailHari.setSelectedIndex(0);
            detailCourse.setText("");
            detailRoom.setText("");
            detailClass.setText("");
            refreshDetail.run();
        });

        page.add(views);
        refreshLecturers.run();
        if (lecturerToOpen != null) {
            selectedLecturer[0] = lecturerToOpen;
            lecturerToOpen = null;
            refreshDetail.run();
            viewLayout.show(views, "detail");
        }
        return wrapScrollable(page);
    }

    private JPanel createLecturerCard(String lecturerName, List<Jadwal> schedules,
            int index, Runnable openDetail) {
        Color[] backgrounds = {new Color(238, 246, 255), new Color(244, 240, 252),
            new Color(235, 248, 241), new Color(255, 244, 235)};
        Color[] accents = {new Color(54, 112, 205), new Color(105, 117, 190),
            new Color(42, 151, 123), new Color(190, 125, 82)};
        Set<String> courses = new LinkedHashSet<>();
        Set<String> semesters = new LinkedHashSet<>();
        int scheduleCount = 0;
        for (Jadwal jadwal : schedules) {
            if (jadwal.getNamaDosen() == null
                    || !lecturerName.equalsIgnoreCase(jadwal.getNamaDosen())) continue;
            scheduleCount++;
            if (jadwal.getMataKuliah() != null) courses.add(jadwal.getMataKuliah());
            if (jadwal.getSemester() != null) semesters.add(jadwal.getSemester());
        }

        JPanel card = UiStyle.pastelCardPanel(new BorderLayout(12, 0), 16,
                backgrounds[index % backgrounds.length], accents[index % accents.length]);
        card.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel name = new JLabel(lecturerName);
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(UiStyle.NAVY);
        name.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        name.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) { openDetail.run(); }
        });
        JPanel information = new JPanel();
        information.setOpaque(false);
        information.setLayout(new BoxLayout(information, BoxLayout.Y_AXIS));
        information.add(name);
        information.add(Box.createVerticalStrut(7));
        JPanel countChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        countChips.setOpaque(false);
        countChips.setAlignmentX(Component.LEFT_ALIGNMENT);
        countChips.add(chip(courses.size() + " mata kuliah", PILL_PALETTE[0]));
        countChips.add(Box.createHorizontalStrut(6));
        countChips.add(chip(scheduleCount + " jadwal", PILL_PALETTE[1]));
        JPanel semesterChips = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        semesterChips.setOpaque(false);
        semesterChips.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (semesters.isEmpty()) {
            JLabel none = new JLabel("Belum ada semester");
            none.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            none.setForeground(UiStyle.MUTED);
            semesterChips.add(none);
        } else {
            for (String semester : semesters) {
                semesterChips.add(chip(semester, pillColors("Semester", semester)));
                semesterChips.add(Box.createHorizontalStrut(6));
            }
        }
        information.add(countChips);
        information.add(Box.createVerticalStrut(6));
        information.add(semesterChips);
        JButton view = UiStyle.secondaryButton("Lihat Jadwal");
        view.addActionListener(event -> openDetail.run());
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(information, BorderLayout.CENTER);
        content.add(view, BorderLayout.SOUTH);
        JPanel avatarHolder = new JPanel(new GridBagLayout());
        avatarHolder.setOpaque(false);
        GridBagConstraints avatarConstraints = new GridBagConstraints();
        avatarConstraints.anchor = GridBagConstraints.NORTH;
        avatarConstraints.weighty = 1;
        avatarHolder.add(new LecturerAvatar(initials(lecturerName), UiStyle.BLUE), avatarConstraints);
        card.add(avatarHolder, BorderLayout.WEST);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private static final class LecturerAvatar extends JComponent {
        private final String initials;
        private final Color background;

        private LecturerAvatar(String initials, Color background) {
            this.initials = initials;
            this.background = background;
            setPreferredSize(new Dimension(46, 46));
            setMinimumSize(new Dimension(46, 46));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(background.getRed(), background.getGreen(),
                    background.getBlue(), 42));
            g2.fillOval(1, 1, getWidth() - 3, getHeight() - 3);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(background);
            int textWidth = g2.getFontMetrics().stringWidth(initials);
            int baseline = (getHeight() - g2.getFontMetrics().getHeight()) / 2
                    + g2.getFontMetrics().getAscent();
            g2.drawString(initials, (getWidth() - textWidth) / 2, baseline);
            g2.dispose();
        }
    }

    private static final class LecturerNameRenderer extends JPanel implements TableCellRenderer {
        private final JLabel name = new JLabel();
        private final Color[] accents = {
            new Color(54, 112, 205), new Color(105, 117, 190),
            new Color(42, 151, 123), new Color(190, 125, 82)
        };

        private LecturerNameRenderer() {
            super(new BorderLayout(11, 0));
            setOpaque(true);
            name.setFont(new Font("Segoe UI", Font.BOLD, 12));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            String lecturerName = value == null ? "" : value.toString();
            removeAll();
            int accentIndex = Math.floorMod(lecturerName.hashCode(), accents.length);
            add(new LecturerAvatar(initials(lecturerName), accents[accentIndex]), BorderLayout.WEST);
            name.setText(lecturerName);
            name.setForeground(selected ? table.getSelectionForeground() : UiStyle.NAVY);
            add(name, BorderLayout.CENTER);
            setBackground(selected ? table.getSelectionBackground()
                    : row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
            setBorder(new EmptyBorder(0, 10, 0, 8));
            return this;
        }
    }

    private JComponent createCatalogPage(final boolean lecturerCatalog) {
        return lecturerCatalog ? createLecturerCatalogPage() : createCourseCatalogPage();
    }

    private JComponent createLecturerCatalogPage() {
        JPanel page = verticalPage();
        page.add(pageHeading("Data Dosen",
                "Kelola direktori dosen dan lihat keterkaitan mereka dengan jadwal mengajar."));
        page.add(Box.createVerticalStrut(12));

        List<String> lecturers = new ArrayList<>();
        Set<String> normalizedNames = new LinkedHashSet<>();
        for (String name : masterDosen) {
            if (name != null && !name.trim().isEmpty()
                    && normalizedNames.add(name.trim().toLowerCase(Locale.ROOT))) {
                lecturers.add(name.trim());
            }
        }
        for (Jadwal jadwal : service.getSemuaJadwal()) {
            String name = jadwal.getNamaDosen();
            if (name != null && !name.trim().isEmpty()
                    && normalizedNames.add(name.trim().toLowerCase(Locale.ROOT))) {
                lecturers.add(name.trim());
            }
        }
        Collections.sort(lecturers, String.CASE_INSENSITIVE_ORDER);

        JPanel statistics = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statistics.setOpaque(false);
        statistics.add(statCard("Total Dosen", String.valueOf(lecturers.size()),
                "Katalog dan jadwal aktif", new Color(238, 246, 255),
                new Color(54, 112, 205), 2));
        page.add(statistics);
        page.add(Box.createVerticalStrut(14));

        JLabel directoryTitle = new JLabel("Direktori Dosen");
        directoryTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        directoryTitle.setForeground(UiStyle.TEXT);
        JLabel directoryDescription = new JLabel(
                "Pilih dosen untuk melihat jadwal mengajar yang terkait.");
        directoryDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        directoryDescription.setForeground(UiStyle.MUTED);
        JPanel titleText = new JPanel();
        titleText.setOpaque(false);
        titleText.setLayout(new BoxLayout(titleText, BoxLayout.Y_AXIS));
        titleText.add(directoryTitle);
        titleText.add(Box.createVerticalStrut(4));
        titleText.add(directoryDescription);

        JList<String> selectionList = new JList<>();
        selectionList.setListData(lecturers.toArray(new String[0]));
        JTextField search = new JTextField();
        search.setToolTipText("Cari nama dosen");
        UiStyle.styleField(search);
        JButton reset = UiStyle.secondaryButton("Reset");
        JPanel filters = new JPanel(new GridBagLayout());
        filters.setOpaque(false);
        addFilter(filters, labeledControl("Cari nama dosen", search), 0, 0);
        JPanel resetCell = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 18));
        resetCell.setOpaque(false);
        resetCell.add(reset);
        addFilter(filters, resetCell, 1, 0);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        actions.setOpaque(false);
        JButton add = UiStyle.primaryButton("Tambah Dosen");
        JButton edit = UiStyle.secondaryButton("Ubah Data");
        JButton remove = UiStyle.dangerButton("Hapus Data");
        actions.add(add);
        actions.add(edit);
        actions.add(remove);

        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(titleText, BorderLayout.NORTH);
        header.add(filters, BorderLayout.CENTER);
        header.add(actions, BorderLayout.SOUTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{
            "No", "Nama Dosen", "Jumlah Jadwal Mengajar", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(56);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setColumnWidths(table, new int[]{55, 390, 190, 130});
        table.getColumnModel().getColumn(1).setCellRenderer(new LecturerNameRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new TableActionRenderer());

        JPanel empty = new JPanel();
        empty.setOpaque(false);
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        JLabel emptyIcon = new JLabel(new DashboardIcon(4, new Color(112, 151, 202), 34));
        emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emptyTitle = new JLabel("", SwingConstants.CENTER);
        emptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emptyTitle.setForeground(UiStyle.TEXT);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emptyDescription = new JLabel("", SwingConstants.CENTER);
        emptyDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        emptyDescription.setForeground(UiStyle.MUTED);
        emptyDescription.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(Box.createVerticalGlue());
        empty.add(emptyIcon);
        empty.add(Box.createVerticalStrut(10));
        empty.add(emptyTitle);
        empty.add(Box.createVerticalStrut(5));
        empty.add(emptyDescription);
        empty.add(Box.createVerticalGlue());

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setPreferredSize(new Dimension(0, 360));
        CardLayout resultsLayout = new CardLayout();
        JPanel results = new JPanel(resultsLayout);
        results.setOpaque(false);
        results.add(tableScroll, "table");
        results.add(empty, "empty");

        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 14), 17);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.add(header, BorderLayout.NORTH);
        card.add(results, BorderLayout.CENTER);
        page.add(card);

        Runnable refresh = () -> {
            model.setRowCount(0);
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            int visible = 0;
            for (String name : lecturers) {
                if (!contains(name, query)) continue;
                int scheduleCount = 0;
                for (Jadwal jadwal : service.getSemuaJadwal()) {
                    if (jadwal.getNamaDosen() != null
                            && name.equalsIgnoreCase(jadwal.getNamaDosen())) {
                        scheduleCount++;
                    }
                }
                model.addRow(new Object[]{++visible, name, scheduleCount, "Lihat Jadwal"});
            }
            if (visible == 0) {
                boolean hasLecturers = !lecturers.isEmpty();
                emptyTitle.setText(hasLecturers ? "Dosen Tidak Ditemukan" : "Belum Ada Data Dosen");
                emptyDescription.setText(hasLecturers
                        ? "Coba ubah kata pencarian nama dosen."
                        : "Data dosen akan tampil setelah tersedia pada katalog atau jadwal.");
                resultsLayout.show(results, "empty");
            } else {
                resultsLayout.show(results, "table");
            }
        };

        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            String selected = getSelectedLecturerName(table);
            if (selected != null) selectionList.setSelectedValue(selected, true);
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());
                if (row < 0 || column == 3 || event.getClickCount() > 1) {
                    if (row < 0) return;
                    openLecturerSchedule(getSelectedLecturerName(table));
                }
            }
        });
        add.addActionListener(event -> tambahDataMaster(true, selectionList));
        edit.addActionListener(event -> {
            if (getSelectedLecturerName(table) == null) {
                showWarning("Pilih dosen yang ingin diubah.", "Data belum dipilih");
                return;
            }
            ubahDataMaster(true, selectionList);
        });
        remove.addActionListener(event -> {
            if (getSelectedLecturerName(table) == null) {
                showWarning("Pilih dosen yang ingin dihapus.", "Data belum dipilih");
                return;
            }
            hapusDataMaster(true, selectionList);
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { refresh.run(); }
            @Override public void removeUpdate(DocumentEvent event) { refresh.run(); }
            @Override public void changedUpdate(DocumentEvent event) { refresh.run(); }
        });
        reset.addActionListener(event -> {
            search.setText("");
            refresh.run();
        });
        refresh.run();
        return wrapScrollable(page);
    }

    private String getSelectedLecturerName(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        Object value = table.getModel().getValueAt(modelRow, 1);
        return value == null ? null : value.toString();
    }

    private void openLecturerSchedule(String name) {
        if (name == null) return;
        lecturerToOpen = name;
        navigate("lecturers");
    }

    private JComponent createCourseCatalogPage() {
        JPanel page = verticalPage();
        page.add(pageHeading("Data Mata Kuliah",
                "Kelola katalog mata kuliah dan lihat keterkaitannya dengan jadwal perkuliahan."));
        page.add(Box.createVerticalStrut(12));

        List<String> courses = new ArrayList<>();
        Set<String> normalizedCourses = new LinkedHashSet<>();
        for (String course : masterMataKuliah) {
            if (course != null && !course.trim().isEmpty()
                    && normalizedCourses.add(course.trim().toLowerCase(Locale.ROOT))) {
                courses.add(course.trim());
            }
        }
        for (Jadwal jadwal : service.getSemuaJadwal()) {
            String course = jadwal.getMataKuliah();
            if (course != null && !course.trim().isEmpty()
                    && normalizedCourses.add(course.trim().toLowerCase(Locale.ROOT))) {
                courses.add(course.trim());
            }
        }
        Collections.sort(courses, String.CASE_INSENSITIVE_ORDER);

        JPanel statistics = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statistics.setOpaque(false);
        statistics.add(statCard("Total Mata Kuliah", String.valueOf(courses.size()),
                "Katalog dan jadwal aktif", new Color(238, 246, 255),
                new Color(54, 112, 205), 0));
        page.add(statistics);
        page.add(Box.createVerticalStrut(14));

        JLabel catalogTitle = new JLabel("Daftar Mata Kuliah");
        catalogTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        catalogTitle.setForeground(UiStyle.TEXT);
        JLabel catalogDescription = new JLabel("Data katalog digabung dengan mata kuliah yang tercantum pada jadwal.");
        catalogDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        catalogDescription.setForeground(UiStyle.MUTED);
        JPanel titleText = new JPanel();
        titleText.setOpaque(false);
        titleText.setLayout(new BoxLayout(titleText, BoxLayout.Y_AXIS));
        titleText.add(catalogTitle);
        titleText.add(Box.createVerticalStrut(4));
        titleText.add(catalogDescription);

        JList<String> selectionList = new JList<>();
        selectionList.setListData(courses.toArray(new String[0]));
        JTextField search = new JTextField();
        search.setToolTipText("Cari nama mata kuliah");
        UiStyle.styleField(search);
        JComboBox<String> semesterFilter = new JComboBox<>(new String[]{
            "Semua Semester", "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"});
        UiStyle.styleCombo(semesterFilter);
        JButton reset = UiStyle.secondaryButton("Reset");

        JPanel filters = new JPanel(new GridBagLayout());
        filters.setOpaque(false);
        addFilter(filters, labeledControl("Cari mata kuliah", search), 0, 0);
        addFilter(filters, labeledControl("Semester", semesterFilter), 1, 0);
        JPanel resetCell = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 18));
        resetCell.setOpaque(false);
        resetCell.add(reset);
        addFilter(filters, resetCell, 2, 0);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        actions.setOpaque(false);
        JButton add = UiStyle.primaryButton("Tambah Data");
        JButton edit = UiStyle.secondaryButton("Ubah Data");
        JButton remove = UiStyle.dangerButton("Hapus Data");
        actions.add(add);
        actions.add(edit);
        actions.add(remove);

        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(titleText, BorderLayout.NORTH);
        header.add(filters, BorderLayout.CENTER);
        header.add(actions, BorderLayout.SOUTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{
            "No", "Nama Mata Kuliah", "Semester", "Jumlah Jadwal", "Aksi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(44);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setColumnWidths(table, new int[]{55, 280, 190, 130, 125});
        table.getColumnModel().getColumn(4).setCellRenderer(new TableActionRenderer());

        JPanel empty = new JPanel();
        empty.setOpaque(false);
        empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
        JLabel emptyIcon = new JLabel(new DashboardIcon(0, new Color(112, 151, 202), 34));
        emptyIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emptyTitle = new JLabel("", SwingConstants.CENTER);
        emptyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emptyTitle.setForeground(UiStyle.TEXT);
        emptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel emptyDescription = new JLabel("", SwingConstants.CENTER);
        emptyDescription.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        emptyDescription.setForeground(UiStyle.MUTED);
        emptyDescription.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(Box.createVerticalGlue());
        empty.add(emptyIcon);
        empty.add(Box.createVerticalStrut(10));
        empty.add(emptyTitle);
        empty.add(Box.createVerticalStrut(5));
        empty.add(emptyDescription);
        empty.add(Box.createVerticalGlue());

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setPreferredSize(new Dimension(0, 360));
        CardLayout resultsLayout = new CardLayout();
        JPanel results = new JPanel(resultsLayout);
        results.setOpaque(false);
        results.add(tableScroll, "table");
        results.add(empty, "empty");

        JPanel card = UiStyle.cardPanel(new BorderLayout(0, 14), 17);
        card.setBorder(new EmptyBorder(18, 18, 18, 18));
        card.add(header, BorderLayout.NORTH);
        card.add(results, BorderLayout.CENTER);
        page.add(card);

        Runnable refresh = () -> {
            model.setRowCount(0);
            String query = search.getText().trim().toLowerCase(Locale.ROOT);
            String selectedSemester = (String) semesterFilter.getSelectedItem();
            int visible = 0;
            for (String course : courses) {
                if (!contains(course, query)) continue;
                Set<String> semesters = new LinkedHashSet<>();
                int scheduleCount = 0;
                boolean matchesSemester = "Semua Semester".equals(selectedSemester);
                for (Jadwal jadwal : service.getSemuaJadwal()) {
                    if (jadwal.getMataKuliah() == null
                            || !course.equalsIgnoreCase(jadwal.getMataKuliah())) continue;
                    scheduleCount++;
                    if (jadwal.getSemester() != null && !jadwal.getSemester().trim().isEmpty()) {
                        semesters.add(jadwal.getSemester());
                    }
                    if (selectedSemester.equals(jadwal.getSemester())) matchesSemester = true;
                }
                if (!matchesSemester) continue;
                String semesterText = semesters.isEmpty() ? "-" : String.join(", ", semesters);
                model.addRow(new Object[]{++visible, course, semesterText, scheduleCount, "Lihat Jadwal"});
            }
            if (visible == 0) {
                boolean hasCatalogData = !courses.isEmpty();
                emptyTitle.setText(hasCatalogData ? "Mata Kuliah Tidak Ditemukan" : "Belum Ada Mata Kuliah");
                emptyDescription.setText(hasCatalogData
                        ? "Coba ubah pencarian atau semester yang dipilih."
                        : "Tambahkan mata kuliah atau buat jadwal untuk mulai mengisi katalog.");
                resultsLayout.show(results, "empty");
            } else {
                resultsLayout.show(results, "table");
            }
        };

        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            String selected = getSelectedCatalogCourse(table);
            if (selected != null) selectionList.setSelectedValue(selected, true);
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());
                if (row < 0 || column != 4) return;
                String selected = getSelectedCatalogCourse(table);
                if (selected == null) return;
                filterSemester.setSelectedIndex(0);
                filterHari.setSelectedIndex(0);
                searchDosen.setText("");
                searchRuang.setText("");
                filterKelas.setText("");
                searchMatkul.setText(selected);
                navigate("schedules");
            }
        });
        add.addActionListener(event -> tambahDataMaster(false, selectionList));
        edit.addActionListener(event -> {
            if (getSelectedCatalogCourse(table) == null) {
                showWarning("Pilih mata kuliah yang ingin diubah.", "Data belum dipilih");
                return;
            }
            ubahDataMaster(false, selectionList);
        });
        remove.addActionListener(event -> {
            if (getSelectedCatalogCourse(table) == null) {
                showWarning("Pilih mata kuliah yang ingin dihapus.", "Data belum dipilih");
                return;
            }
            hapusDataMaster(false, selectionList);
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { refresh.run(); }
            @Override public void removeUpdate(DocumentEvent event) { refresh.run(); }
            @Override public void changedUpdate(DocumentEvent event) { refresh.run(); }
        });
        semesterFilter.addActionListener(event -> refresh.run());
        reset.addActionListener(event -> {
            search.setText("");
            semesterFilter.setSelectedIndex(0);
            refresh.run();
        });
        refresh.run();
        return wrapScrollable(page);
    }

    private String getSelectedCatalogCourse(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        Object value = table.getModel().getValueAt(modelRow, 1);
        return value == null ? null : value.toString();
    }

    private void tambahDataMaster(boolean lecturerData, JList<String> list) {
        String value;
        if (lecturerData) {
            DosenFormDialog dialog = new DosenFormDialog(this, null);
            dialog.setVisible(true);
            value = dialog.getHasil();
        } else {
            MataKuliahFormDialog dialog = new MataKuliahFormDialog(this, null);
            dialog.setVisible(true);
            value = dialog.getHasil();
        }
        if (value == null) return;
        value = value.trim();
        if (value.isEmpty()) {
            showWarning("Nama data wajib diisi.", "Data belum lengkap");
            return;
        }
        Set<String> master = lecturerData ? masterDosen : masterMataKuliah;
        for (int i = 0; i < list.getModel().getSize(); i++) {
            if (list.getModel().getElementAt(i).equalsIgnoreCase(value)) {
                showWarning("Data tersebut sudah terdaftar.", "Data duplikat");
                return;
            }
        }
        try {
            service.tambahDataMaster(lecturerData, value);
        } catch (SQLException exception) {
            showDatabaseError(exception);
            return;
        }
        master.add(value);
        navigate(currentPage);
    }

    private void hapusDataMaster(boolean lecturerData, JList<String> list) {
        String selected = list.getSelectedValue();
        if (selected == null) {
            showWarning("Pilih data yang ingin dihapus.", "Data belum dipilih");
            return;
        }
        for (Jadwal jadwal : service.getSemuaJadwal()) {
            String usedValue = lecturerData ? jadwal.getNamaDosen() : jadwal.getMataKuliah();
            if (selected.equalsIgnoreCase(usedValue)) {
                showWarning("Data ini masih digunakan oleh jadwal. Hapus atau ubah jadwal terkait terlebih dahulu.",
                        "Data sedang digunakan");
                return;
            }
        }
        Set<String> master = lecturerData ? masterDosen : masterMataKuliah;
        if (!master.contains(selected)) {
            showWarning("Data tidak ditemukan pada daftar master.", "Data tidak ditemukan");
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Hapus " + (lecturerData ? "dosen " : "mata kuliah ") + selected + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmation != JOptionPane.YES_OPTION) return;
        try {
            service.hapusDataMaster(lecturerData, selected);
        } catch (SQLException exception) {
            showDatabaseError(exception);
            return;
        }
        master.remove(selected);
        navigate(currentPage);
    }

    private void ubahDataMaster(boolean lecturerData, JList<String> list) {
        String selected = list.getSelectedValue();
        if (selected == null) {
            showWarning("Pilih data yang ingin diubah.", "Data belum dipilih");
            return;
        }
        if (lecturerData) {
            ubahDosen(selected, list);
        } else {
            ubahMataKuliah(selected, list);
        }
    }

    private void ubahDosen(String selected, JList<String> list) {
        DosenFormDialog dialog = new DosenFormDialog(this, selected);
        dialog.setVisible(true);
        String updated = dialog.getHasil();
        if (updated == null) return;

        for (int i = 0; i < list.getModel().getSize(); i++) {
            String value = list.getModel().getElementAt(i);
            if (!value.equalsIgnoreCase(selected) && value.equalsIgnoreCase(updated)) {
                showWarning("Nama dosen tersebut sudah terdaftar.", "Data duplikat");
                return;
            }
        }

        int linkedSchedules = 0;
        for (Jadwal jadwal : service.getSemuaJadwal()) {
            if (jadwal.getNamaDosen() != null
                    && selected.equalsIgnoreCase(jadwal.getNamaDosen())) {
                linkedSchedules++;
            }
        }
        if (linkedSchedules > 0) {
            int confirmation = JOptionPane.showConfirmDialog(this,
                    "Ubah nama dosen menjadi \"" + updated + "\" dan perbarui "
                            + linkedSchedules + " jadwal terkait?",
                    "Konfirmasi Perubahan Data Dosen",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirmation != JOptionPane.YES_OPTION) return;
        }

        boolean wasMaster = masterDosen.contains(selected);
        try {
            service.ubahDataMaster(true, selected, updated);
        } catch (SQLException exception) {
            showDatabaseError(exception);
            return;
        }
        if (wasMaster) {
            masterDosen.remove(selected);
            masterDosen.add(updated);
        }
        navigate(currentPage);
    }

    private void ubahMataKuliah(String selected, JList<String> list) {
        MataKuliahFormDialog dialog = new MataKuliahFormDialog(this, selected);
        dialog.setVisible(true);
        String updated = dialog.getHasil();
        if (updated == null) return;

        for (int i = 0; i < list.getModel().getSize(); i++) {
            String value = list.getModel().getElementAt(i);
            if (!value.equalsIgnoreCase(selected) && value.equalsIgnoreCase(updated)) {
                showWarning("Mata kuliah dengan nama tersebut sudah terdaftar.",
                        "Data duplikat");
                return;
            }
        }

        int linkedSchedules = 0;
        for (Jadwal jadwal : service.getSemuaJadwal()) {
            if (jadwal.getMataKuliah() != null
                    && selected.equalsIgnoreCase(jadwal.getMataKuliah())) {
                linkedSchedules++;
            }
        }
        if (linkedSchedules > 0) {
            int confirmation = JOptionPane.showConfirmDialog(this,
                    "Ubah nama mata kuliah menjadi \"" + updated + "\" dan perbarui "
                            + linkedSchedules + " jadwal terkait?",
                    "Konfirmasi Perubahan Mata Kuliah",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirmation != JOptionPane.YES_OPTION) return;
        }

        boolean wasMaster = masterMataKuliah.contains(selected);
        try {
            service.ubahDataMaster(false, selected, updated);
        } catch (SQLException exception) {
            showDatabaseError(exception);
            return;
        }
        if (wasMaster) {
            masterMataKuliah.remove(selected);
            masterMataKuliah.add(updated);
        }
        navigate(currentPage);
    }


    private JComponent createSettingsPage() {
        JPanel page = verticalPage();
        page.add(pageHeading("Pengaturan",
                "Informasi aplikasi, sesi pengguna, dan status penyimpanan data."));
        page.add(Box.createVerticalStrut(15));

        JPanel cards = new JPanel(new GridLayout(2, 2, 12, 12));
        cards.setOpaque(false);
        JPanel applicationInfo = new JPanel(new GridLayout(0, 1, 0, 9));
        applicationInfo.setOpaque(false);
        applicationInfo.add(settingsValueRow("Nama aplikasi", "SPMK"));
        applicationInfo.add(settingsValueRow("Sistem", "Sistem Penjadwalan Mata Kuliah"));
        applicationInfo.add(settingsValueRow("Program studi", "Sistem Informasi"));
        applicationInfo.add(settingsValueRow("Versi", "Tidak ditetapkan"));
        cards.add(settingsCard("Informasi Aplikasi", "Identitas aplikasi",
                3, new Color(238, 246, 255), new Color(54, 112, 205), applicationInfo));

        JPanel userInfo = new JPanel(new GridLayout(0, 1, 0, 9));
        userInfo.setOpaque(false);
        userInfo.add(settingsValueRow("Username", username));
        userInfo.add(settingsValueRow("Role aktif",
                settingsBadge(role.toString(), new Color(231, 240, 251), new Color(42, 91, 150))));
        userInfo.add(settingsValueRow("Status login",
                settingsBadge("Sesi aktif", new Color(231, 245, 237), new Color(39, 123, 91))));
        userInfo.add(settingsValueRow("Metode", "Login simulasi"));
        cards.add(settingsCard("Informasi Pengguna", "Sesi aplikasi saat ini",
                2, new Color(244, 240, 252), new Color(105, 117, 190), userInfo));

        JPanel storageInfo = new JPanel(new GridLayout(0, 1, 0, 9));
        storageInfo.setOpaque(false);
        storageInfo.add(settingsValueRow("Jenis", "MySQL (JDBC)"));
        storageInfo.add(settingsValueRow("Status",
                settingsBadge("Terhubung", new Color(231, 245, 237), new Color(39, 123, 91))));
        storageInfo.add(settingsValueRow("Masa simpan", "Data tersimpan di database MySQL."));
        cards.add(settingsCard("Penyimpanan", "Status data aplikasi",
                4, new Color(235, 248, 241), new Color(42, 151, 123), storageInfo));

        JPanel databaseInfo = new JPanel(new GridLayout(0, 1, 0, 9));
        databaseInfo.setOpaque(false);
        databaseInfo.add(settingsValueRow("Koneksi",
                settingsBadge("Terhubung", new Color(231, 245, 237), new Color(39, 123, 91))));
        databaseInfo.add(settingsValueRow("Keterangan", "Koneksi langsung ke server MySQL menggunakan JDBC."));
        databaseInfo.add(settingsValueRow("Autentikasi", "Username dan role tidak diverifikasi ke server."));
        cards.add(settingsCard("Status Database", "Informasi koneksi",
                1, new Color(255, 244, 235), new Color(190, 125, 82), databaseInfo));
        page.add(cards);
        page.add(Box.createVerticalStrut(14));

        JPanel about = UiStyle.cardPanel(new BorderLayout(16, 0), 17);
        about.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel aboutIcon = new JLabel(new DashboardIcon(0, UiStyle.BLUE, 34));
        about.add(aboutIcon, BorderLayout.WEST);
        JPanel aboutContent = new JPanel();
        aboutContent.setOpaque(false);
        aboutContent.setLayout(new BoxLayout(aboutContent, BoxLayout.Y_AXIS));
        JLabel aboutTitle = new JLabel("Tentang Aplikasi");
        aboutTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        aboutTitle.setForeground(UiStyle.TEXT);
        JLabel aboutDescription = new JLabel(
                "<html><div style='width:470px'>SPMK adalah aplikasi desktop berbasis Java Swing "
                + "untuk membantu pengelolaan jadwal perkuliahan Program Studi Sistem Informasi. "
                + "Katalog dosen dan mata kuliah ditampilkan dari data master serta jadwal yang "
                + "dimasukkan selama sesi aplikasi.</div></html>");
        aboutDescription.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        aboutDescription.setForeground(UiStyle.MUTED);
        aboutContent.add(aboutTitle);
        aboutContent.add(Box.createVerticalStrut(6));
        aboutContent.add(aboutDescription);
        about.add(aboutContent, BorderLayout.CENTER);
        page.add(about);
        return wrapScrollable(page);
    }

    private JPanel settingsCard(String title, String subtitle, int iconType,
            Color background, Color accent, JPanel details) {
        JPanel card = UiStyle.pastelCardPanel(new BorderLayout(0, 12), 16, background, accent);
        card.setBorder(new EmptyBorder(15, 16, 15, 16));
        JPanel heading = new JPanel(new BorderLayout(11, 0));
        heading.setOpaque(false);
        JPanel icon = new JPanel(new GridBagLayout());
        icon.setOpaque(true);
        icon.setBackground(UiStyle.SOFT_BLUE);
        icon.setPreferredSize(new Dimension(38, 38));
        icon.add(new JLabel(new DashboardIcon(iconType, UiStyle.BLUE, 20)));
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(UiStyle.TEXT);
        JLabel hint = new JLabel(subtitle);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        hint.setForeground(UiStyle.MUTED);
        labels.add(name);
        labels.add(Box.createVerticalStrut(3));
        labels.add(hint);
        heading.setOpaque(false);
        heading.add(icon, BorderLayout.WEST);
        heading.add(labels, BorderLayout.CENTER);
        card.add(heading, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(300, 204));
        return card;
    }

    private JPanel settingsValueRow(String key, String value) {
        JLabel text = new JLabel(value);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        text.setForeground(UiStyle.TEXT);
        return settingsValueRow(key, text);
    }

    private JPanel settingsValueRow(String key, JComponent value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JLabel label = new JLabel(key);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(UiStyle.MUTED);
        label.setPreferredSize(new Dimension(80, 22));
        row.add(label, BorderLayout.WEST);
        row.add(value, BorderLayout.CENTER);
        return row;
    }

    private JLabel settingsBadge(String value, Color background, Color foreground) {
        JLabel badge = new JLabel(value, SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(foreground);
        badge.setBackground(background);
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(4, 8, 4, 8));
        return badge;
    }

    private JPanel pageHeading(String title, String description) {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight() - 4;
                java.awt.Shape clip = new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, 20, 20);
                g2.setColor(new Color(24, 48, 82, 22));
                g2.fillRoundRect(0, 4, w, h, 20, 20);
                g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(15, 32, 64), w, h, new Color(37, 99, 235)));
                g2.fill(clip);
                g2.setClip(clip);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillOval(w - 150, -80, 230, 230);
                g2.setColor(new Color(255, 255, 255, 13));
                g2.fillOval(w - 290, h - 70, 170, 170);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(18, 24, 22, 24));
        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(Color.WHITE);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel(description);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(206, 221, 243));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        labels.add(heading);
        labels.add(Box.createVerticalStrut(4));
        labels.add(subtitle);
        banner.add(labels, BorderLayout.WEST);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, banner.getPreferredSize().height));
        return banner;
    }

    private JPanel verticalPage() {
        JPanel page = new VerticalPage();
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(3, 2, 6, 2));
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        return page;
    }

    private static final class SidebarIcon implements javax.swing.Icon {
        private final int type;

        private SidebarIcon(int type) {
            this.type = type;
        }

        @Override
        public int getIconWidth() {
            return 20;
        }

        @Override
        public int getIconHeight() {
            return 20;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.translate(x, y);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (type == 0) {
                g2.drawLine(2, 9, 10, 2);
                g2.drawLine(10, 2, 18, 9);
                g2.drawLine(4, 8, 4, 18);
                g2.drawLine(16, 8, 16, 18);
                g2.drawLine(4, 18, 16, 18);
                g2.drawRect(8, 12, 4, 6);
            } else if (type == 1) {
                g2.drawRoundRect(2, 3, 16, 15, 3, 3);
                g2.drawLine(2, 8, 18, 8);
                g2.drawLine(6, 2, 6, 5);
                g2.drawLine(14, 2, 14, 5);
                g2.fillOval(6, 11, 2, 2);
                g2.fillOval(11, 11, 2, 2);
            } else if (type == 2) {
                g2.drawOval(2, 2, 16, 16);
                g2.drawLine(10, 5, 10, 10);
                g2.drawLine(10, 10, 14, 12);
            } else if (type == 3) {
                g2.drawLine(10, 4, 10, 17);
                g2.drawLine(10, 6, 3, 4);
                g2.drawLine(3, 4, 3, 16);
                g2.drawLine(3, 16, 10, 18);
                g2.drawLine(10, 6, 17, 4);
                g2.drawLine(17, 4, 17, 16);
                g2.drawLine(17, 16, 10, 18);
                g2.drawLine(5, 8, 8, 9);
                g2.drawLine(12, 9, 15, 8);
            } else if (type == 4) {
                g2.drawOval(7, 2, 6, 6);
                g2.drawArc(3, 9, 14, 10, 0, 180);
            } else if (type == 5) {
                g2.drawOval(6, 6, 8, 8);
                g2.drawOval(8, 8, 4, 4);
                for (int angle = 0; angle < 8; angle++) {
                    double radians = Math.PI * angle / 4.0;
                    int innerX = 10 + (int) Math.round(5 * Math.cos(radians));
                    int innerY = 10 + (int) Math.round(5 * Math.sin(radians));
                    int outerX = 10 + (int) Math.round(8 * Math.cos(radians));
                    int outerY = 10 + (int) Math.round(8 * Math.sin(radians));
                    g2.drawLine(innerX, innerY, outerX, outerY);
                }
            } else {
                g2.drawRoundRect(2, 2, 11, 16, 2, 2);
                g2.drawLine(8, 10, 18, 10);
                g2.drawLine(14, 6, 18, 10);
                g2.drawLine(14, 14, 18, 10);
            }
            g2.dispose();
        }
    }

    private static final class DashboardIcon implements javax.swing.Icon {
        private final int type;
        private final Color color;
        private final int size;

        private DashboardIcon(int type) {
            this(type, UiStyle.BLUE, 18);
        }

        private DashboardIcon(int type, Color color, int size) {
            this.type = type;
            this.color = color;
            this.size = size;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int scale = Math.max(1, size / 20);
            int ox = x + (size - 20 * scale) / 2;
            int oy = y + (size - 20 * scale) / 2;
            if (type == 0) {
                g2.drawRoundRect(ox + 2 * scale, oy + 3 * scale, 7 * scale, 14 * scale, 2 * scale, 2 * scale);
                g2.drawRoundRect(ox + 11 * scale, oy + 3 * scale, 7 * scale, 14 * scale, 2 * scale, 2 * scale);
                g2.drawLine(ox + 4 * scale, oy + 7 * scale, ox + 7 * scale, oy + 7 * scale);
                g2.drawLine(ox + 13 * scale, oy + 7 * scale, ox + 16 * scale, oy + 7 * scale);
            } else if (type == 1) {
                g2.drawRoundRect(ox + 2 * scale, oy + 3 * scale, 16 * scale, 15 * scale,
                        3 * scale, 3 * scale);
                g2.drawLine(ox + 2 * scale, oy + 8 * scale, ox + 18 * scale, oy + 8 * scale);
                g2.drawLine(ox + 7 * scale, oy + 2 * scale, ox + 7 * scale, oy + 5 * scale);
                g2.drawLine(ox + 13 * scale, oy + 2 * scale, ox + 13 * scale, oy + 5 * scale);
                g2.fillOval(ox + 6 * scale, oy + 11 * scale, 2 * scale, 2 * scale);
                g2.fillOval(ox + 11 * scale, oy + 11 * scale, 2 * scale, 2 * scale);
            } else if (type == 2) {
                g2.drawOval(ox + 7 * scale, oy + 2 * scale, 6 * scale, 6 * scale);
                g2.drawArc(ox + 3 * scale, oy + 9 * scale, 14 * scale, 10 * scale, 0, 180);
            } else if (type == 3) {
                for (int row = 0; row < 2; row++) {
                    for (int column = 0; column < 2; column++) {
                        g2.drawRoundRect(ox + (3 + column * 8) * scale,
                                oy + (3 + row * 8) * scale, 5 * scale, 5 * scale, 2, 2);
                    }
                }
            } else {
                g2.drawRoundRect(ox + 3 * scale, oy + 2 * scale, 14 * scale, 16 * scale,
                        3 * scale, 3 * scale);
                g2.drawLine(ox + 6 * scale, oy + 7 * scale, ox + 14 * scale, oy + 7 * scale);
                g2.drawLine(ox + 6 * scale, oy + 11 * scale, ox + 10 * scale, oy + 11 * scale);
                g2.drawLine(ox + 6 * scale, oy + 14 * scale, ox + 12 * scale, oy + 14 * scale);
            }
            g2.dispose();
        }
    }

    private static final class DistributionBar extends JComponent {
        private final int value;
        private final int maximum;
        private final Color color;

        private DistributionBar(int value, int maximum, Color color) {
            this.value = value;
            this.maximum = maximum;
            this.color = color;
            setOpaque(false);
            setPreferredSize(new Dimension(120, 14));
            setMinimumSize(new Dimension(45, 14));
            setToolTipText(value + (value == 1 ? " jadwal" : " jadwal"));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = Math.max(0, getWidth() - 1);
            int height = Math.max(1, getHeight() - 4);
            int y = (getHeight() - height) / 2;
            g2.setColor(new Color(235, 240, 247));
            g2.fillRoundRect(0, y, width, height, height, height);
            if (maximum > 0 && value > 0 && width > 0) {
                int fillWidth = Math.max(5, (int) Math.round((double) width * value / maximum));
                g2.setColor(color);
                g2.fillRoundRect(0, y, Math.min(width, fillWidth), height, height, height);
            }
            g2.dispose();
        }
    }

    private static class VerticalPage extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(18, visibleRect.height - 18);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private JScrollPane wrapScrollable(JPanel content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private void addFilter(JPanel panel, JComponent component, int x, int y) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 8, 8);
        panel.add(component, constraints);
    }

    private JPanel labeledControl(String label, JComponent input) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(UiStyle.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        input.setPreferredSize(new Dimension(input.getPreferredSize().width, 36));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        wrapper.add(title);
        wrapper.add(Box.createVerticalStrut(5));
        wrapper.add(input);
        return wrapper;
    }

    private JPanel emptyState(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JLabel label = new JLabel("<html><div style='text-align:center'>" + message
                + "<br><br>Data jadwal belum tersedia.</div></html>", SwingConstants.CENTER);
        label.setForeground(UiStyle.MUTED);
        label.setFont(UiStyle.BODY_FONT);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void refreshTable() {
        if (scheduleModel == null) return;
        scheduleModel.setRowCount(0);
        visibleSchedules.clear();
        String semester = (String) filterSemester.getSelectedItem();
        String hari = (String) filterHari.getSelectedItem();
        String course = searchMatkul.getText().trim().toLowerCase(Locale.ROOT);
        String lecturer = searchDosen.getText().trim().toLowerCase(Locale.ROOT);
        String room = searchRuang.getText().trim().toLowerCase(Locale.ROOT);
        String section = filterKelas.getText().trim().toLowerCase(Locale.ROOT);
        for (Jadwal jadwal : jadwalUntukPengguna()) {
            if (!"Semua Semester".equals(semester) && !semester.equals(jadwal.getSemester())) continue;
            if (!"Semua Hari".equals(hari) && !hari.equalsIgnoreCase(jadwal.getHari())) continue;
            if (!contains(jadwal.getMataKuliah(), course)
                    || !contains(jadwal.getNamaDosen(), lecturer)
                    || !contains(jadwal.getRuang(), room)
                    || !contains(jadwal.getKelas(), section)) continue;
            visibleSchedules.add(jadwal);
            scheduleModel.addRow(new Object[]{visibleSchedules.size(), jadwal.getSemester(),
                jadwal.getMataKuliah(), jadwal.getNamaDosen(), jadwal.getHari(),
                jadwal.getJamMulai(), jadwal.getJamSelesai(), jadwal.getRuang(), jadwal.getKelas(), "Detail"});
        }
        if (scheduleResults != null && scheduleResultsLayout != null) {
            if (visibleSchedules.isEmpty()) {
                if (jadwalUntukPengguna().isEmpty()) {
                    scheduleEmptyTitle.setText("Belum Ada Jadwal Perkuliahan");
                    scheduleEmptyDescription.setText("<html><div style='text-align:center;width:340px'>"
                            + "Silakan tambahkan jadwal untuk mulai mengelola perkuliahan.</div></html>");
                } else {
                    scheduleEmptyTitle.setText("Jadwal Tidak Ditemukan");
                    scheduleEmptyDescription.setText("<html><div style='text-align:center;width:340px'>"
                            + "Tidak ada jadwal yang cocok dengan filter. Sesuaikan pencarian atau reset filter.</div></html>");
                }
                scheduleResultsLayout.show(scheduleResults, "empty");
            } else {
                scheduleResultsLayout.show(scheduleResults, "table");
            }
        }
    }

    private void styleTable(JTable table) {
        table.setRowHeight(39);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setFont(UiStyle.BODY_FONT);
        table.setForeground(UiStyle.TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(UiStyle.SOFT_BLUE);
        table.setSelectionForeground(UiStyle.NAVY);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(238, 242, 247));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        final Color headerBackground = new Color(241, 245, 249);
        final Color headerForeground = new Color(71, 85, 105);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setBackground(headerBackground);
        table.getTableHeader().setForeground(headerForeground);
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiStyle.BORDER));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            {
                setOpaque(true);
                setBackground(headerBackground);
                setForeground(headerForeground);
                setFont(new Font("Segoe UI", Font.BOLD, 11));
                setHorizontalAlignment(SwingConstants.CENTER);
                setBorder(new EmptyBorder(0, 8, 0, 8));
            }

            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setBackground(headerBackground);
                setForeground(headerForeground);
                return this;
            }
        });
        final int[] hoveredRow = {-1};
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                if (row != hoveredRow[0]) {
                    int oldRow = hoveredRow[0];
                    hoveredRow[0] = row;
                    if (oldRow >= 0) table.repaint(0, oldRow * table.getRowHeight(),
                            table.getWidth(), table.getRowHeight());
                    if (row >= 0) table.repaint(0, row * table.getRowHeight(),
                            table.getWidth(), table.getRowHeight());
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent event) {
                int oldRow = hoveredRow[0];
                hoveredRow[0] = -1;
                if (oldRow >= 0) table.repaint(0, oldRow * table.getRowHeight(),
                        table.getWidth(), table.getRowHeight());
            }
        });
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                Component cell = super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 8));
                setToolTipText(value == null || value.toString().isEmpty() ? null : value.toString());
                String columnName = source.getModel().getColumnName(
                        source.convertColumnIndexToModel(column));
                boolean centered = "No".equalsIgnoreCase(columnName)
                        || "No.".equalsIgnoreCase(columnName)
                        || "Semester".equalsIgnoreCase(columnName)
                        || "Hari".equalsIgnoreCase(columnName)
                        || "Jam Mulai".equalsIgnoreCase(columnName)
                        || "Jam Selesai".equalsIgnoreCase(columnName)
                        || "Ruang".equalsIgnoreCase(columnName)
                        || "Kelas".equalsIgnoreCase(columnName)
                        || "Aksi".equalsIgnoreCase(columnName);
                setHorizontalAlignment(centered ? SwingConstants.CENTER : SwingConstants.LEFT);
                if (!selected) {
                    setBackground(row == hoveredRow[0] ? new Color(233, 242, 255)
                            : row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
                }
                return cell;
            }
        };
        final PillLabel pill = new PillLabel();
        javax.swing.table.TableCellRenderer pillRenderer = new javax.swing.table.TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focused, int row, int column) {
                String text = value == null ? "" : value.toString();
                String columnName = source.getModel().getColumnName(source.convertColumnIndexToModel(column));
                Color rowColor = selected ? source.getSelectionBackground()
                        : row == hoveredRow[0] ? new Color(233, 242, 255)
                        : row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253);
                pill.update(text, rowColor, pillColors(columnName, text));
                return pill;
            }
        };
        for (int column = 0; column < table.getColumnCount(); column++) {
            String name = table.getModel().getColumnName(table.convertColumnIndexToModel(column));
            boolean badge = "Semester".equalsIgnoreCase(name) || "Hari".equalsIgnoreCase(name)
                    || "Kelas".equalsIgnoreCase(name);
            table.getColumnModel().getColumn(column).setCellRenderer(badge ? pillRenderer : renderer);
        }
    }

    private static final Color[][] PILL_PALETTE = {
        {new Color(219, 234, 254), new Color(29, 78, 216)},
        {new Color(209, 250, 229), new Color(4, 120, 87)},
        {new Color(237, 233, 254), new Color(109, 40, 217)},
        {new Color(254, 243, 199), new Color(180, 83, 9)},
        {new Color(255, 228, 230), new Color(190, 18, 60)},
        {new Color(226, 232, 240), new Color(51, 65, 85)}
    };

    private static Color[] pillColors(String columnName, String text) {
        if ("Hari".equalsIgnoreCase(columnName)) {
            String day = text.toLowerCase(Locale.ROOT);
            if (day.startsWith("senin")) return PILL_PALETTE[0];
            if (day.startsWith("selasa")) return PILL_PALETTE[1];
            if (day.startsWith("rabu")) return PILL_PALETTE[2];
            if (day.startsWith("kamis")) return PILL_PALETTE[3];
            if (day.startsWith("jumat")) return PILL_PALETTE[4];
            return PILL_PALETTE[5];
        }
        if ("Semester".equalsIgnoreCase(columnName)) {
            int number = 0;
            for (char ch : text.toCharArray()) {
                if (Character.isDigit(ch)) number = number * 10 + (ch - '0');
            }
            return PILL_PALETTE[Math.max(0, number - 1) % 4];
        }
        return PILL_PALETTE[5];
    }

    private JLabel chip(String text, Color[] colors) {
        PillLabel label = new PillLabel();
        label.update(text, null, colors);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** Label berbentuk kapsul berwarna untuk sel tabel dan kartu. */
    private static final class PillLabel extends JLabel {
        private Color rowColor;
        private Color fill = PILL_PALETTE[5][0];
        private Color ink = PILL_PALETTE[5][1];
        private boolean padded;

        private PillLabel() {
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setOpaque(false);
        }

        private void update(String text, Color rowColor, Color[] colors) {
            setText(text);
            this.rowColor = rowColor;
            this.fill = colors[0];
            this.ink = colors[1];
            this.padded = rowColor == null;
        }

        @Override
        public Dimension getPreferredSize() {
            java.awt.FontMetrics metrics = getFontMetrics(getFont());
            return new Dimension(metrics.stringWidth(getText()) + 22, padded ? 22 : 28);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (rowColor != null) {
                g2.setColor(rowColor);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            java.awt.FontMetrics metrics = g2.getFontMetrics(getFont());
            int pillWidth = Math.min(getWidth() - 8, metrics.stringWidth(getText()) + 22);
            int pillHeight = padded ? getHeight() : 24;
            int x = padded ? 0 : (getWidth() - pillWidth) / 2;
            int y = (getHeight() - pillHeight) / 2;
            g2.setColor(fill);
            g2.fillRoundRect(x, y, pillWidth, pillHeight, pillHeight, pillHeight);
            g2.setColor(ink);
            g2.setFont(getFont());
            String shown = getText();
            int textX = x + (pillWidth - metrics.stringWidth(shown)) / 2;
            int textY = y + (pillHeight + metrics.getAscent() - metrics.getDescent()) / 2;
            g2.drawString(shown, textX, textY);
            g2.dispose();
        }
    }

    private void setColumnWidths(JTable table, int[] widths) {
        for (int column = 0; column < widths.length && column < table.getColumnCount(); column++) {
            javax.swing.table.TableColumn tableColumn = table.getColumnModel().getColumn(column);
            tableColumn.setPreferredWidth(widths[column]);
            if (widths[column] >= 140) {
                tableColumn.setMinWidth(90);
            } else {
                tableColumn.setMinWidth(widths[column]);
                tableColumn.setMaxWidth(widths[column] + 40);
            }
        }
    }

    private void tambahJadwal() {
        JadwalFormDialog dialog = new JadwalFormDialog(this, null);
        dialog.setVisible(true);
        if (dialog.getHasil() == null) return;
        String error;
        try {
            error = service.tambah(dialog.getHasil());
        } catch (SQLException exception) {
            showDatabaseError(exception);
            return;
        }
        if (error != null) {
            showWarning(error, "Jadwal tidak dapat disimpan");
            return;
        }
        navigate(currentPage);
    }

    private void editJadwal() {
        Jadwal selected = getSelectedSchedule(scheduleTable == null ? -1 : scheduleTable.getSelectedRow());
        if (selected == null) {
            showWarning("Pilih jadwal yang ingin diedit.", "Jadwal belum dipilih");
            return;
        }
        int index = service.getSemuaJadwal().indexOf(selected);
        if (index < 0) {
            showWarning("Data jadwal tidak ditemukan. Perbarui daftar lalu coba lagi.", "Data tidak ditemukan");
            refreshTable();
            return;
        }
        JadwalFormDialog dialog = new JadwalFormDialog(this, selected);
        dialog.setVisible(true);
        if (dialog.getHasil() == null) return;
        String error;
        try {
            error = service.ubah(index, dialog.getHasil());
        } catch (SQLException exception) {
            showDatabaseError(exception);
            return;
        }
        if (error != null) {
            showWarning(error, "Jadwal tidak dapat diperbarui");
            return;
        }
        navigate(currentPage);
    }

    private void hapusJadwal() {
        Jadwal selected = getSelectedSchedule(scheduleTable == null ? -1 : scheduleTable.getSelectedRow());
        if (selected == null) {
            showWarning("Pilih jadwal yang ingin dihapus.", "Jadwal belum dipilih");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus jadwal " + selected.getMataKuliah() + "?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        int index = service.getSemuaJadwal().indexOf(selected);
        if (index < 0) {
            showWarning("Data jadwal tidak ditemukan. Daftar tidak berubah.", "Data tidak ditemukan");
            refreshTable();
            return;
        }
        try {
            service.hapus(index);
        } catch (SQLException exception) {
            showDatabaseError(exception);
            return;
        }
        navigate(currentPage);
    }

    private Jadwal getSelectedSchedule(int row) {
        if (scheduleTable != null && row >= 0 && row < scheduleTable.getRowCount()) {
            row = scheduleTable.convertRowIndexToModel(row);
        }
        if (row < 0 || row >= visibleSchedules.size()) return null;
        return visibleSchedules.get(row);
    }

    private static final class TableActionRenderer extends JButton implements TableCellRenderer {
        private TableActionRenderer() {
            setText("Detail");
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(UiStyle.BLUE);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            setFocusPainted(false);
            setOpaque(true);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            setText(value == null ? "Detail" : value.toString());
            setBackground(selected ? table.getSelectionBackground()
                    : row % 2 == 0 ? Color.WHITE : new Color(248, 250, 253));
            return this;
        }
    }

    private static final class ScheduleBadgeRenderer extends DefaultTableCellRenderer {
        private final boolean semesterBadge;

        private ScheduleBadgeRenderer(boolean semesterBadge) {
            this.semesterBadge = semesterBadge;
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorder(new EmptyBorder(0, 6, 0, 6));
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            if (selected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else if (semesterBadge) {
                int colorIndex = 0;
                if (value != null) {
                    for (int semester = 1; semester <= 8; semester++) {
                        if (("Semester " + semester).equals(value.toString())) {
                            colorIndex = (semester - 1) % 4;
                            break;
                        }
                    }
                }
                Color[] backgrounds = {
                    new Color(231, 240, 251), new Color(235, 247, 241),
                    new Color(243, 239, 251), new Color(255, 244, 232)
                };
                Color[] foregrounds = {
                    new Color(42, 91, 150), new Color(39, 123, 91),
                    new Color(101, 80, 151), new Color(155, 100, 50)
                };
                setBackground(backgrounds[colorIndex]);
                setForeground(foregrounds[colorIndex]);
            } else {
                setBackground(new Color(235, 243, 253));
                setForeground(new Color(47, 91, 143));
            }
            return this;
        }
    }

    private final class TableDetailEditor extends AbstractCellEditor implements TableCellEditor {
        private final JButton button = UiStyle.secondaryButton("Detail");
        private Jadwal selected;

        private TableDetailEditor() {
            button.setFont(new Font("Segoe UI", Font.BOLD, 10));
            button.addActionListener(event -> {
                Jadwal detail = selected;
                fireEditingStopped();
                if (detail != null) showDetail(detail);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean selectedCell, int row, int column) {
            int modelRow = table.convertRowIndexToModel(row);
            selected = modelRow >= 0 && modelRow < visibleSchedules.size()
                    ? visibleSchedules.get(modelRow) : null;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Detail";
        }
    }

    private void showDetail(Jadwal jadwal) {
        JPanel details = new JPanel(new GridLayout(0, 1, 0, 7));
        details.setBorder(new EmptyBorder(9, 7, 7, 7));
        addDetail(details, "Nama dosen", jadwal.getNamaDosen());
        addDetail(details, "Mata kuliah", jadwal.getMataKuliah());
        addDetail(details, "Semester", jadwal.getSemester());
        addDetail(details, "Hari", jadwal.getHari());
        addDetail(details, "Jam mengajar", timeRange(jadwal));
        addDetail(details, "Ruang", jadwal.getRuang());
        addDetail(details, "Kelas", jadwal.getKelas());
        JOptionPane.showMessageDialog(this, details, "Detail Jadwal", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addDetail(JPanel panel, String label, String value) {
        JLabel line = new JLabel(label + ":  " + value);
        line.setFont(UiStyle.BODY_FONT);
        line.setForeground(UiStyle.TEXT);
        panel.add(line);
    }

    private void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    private void showDatabaseError(SQLException exception) {
        JOptionPane.showMessageDialog(this,
                "Operasi database gagal:\n" + exception.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }

    private String timeRange(Jadwal jadwal) {
        return jadwal.getJamMulai() + " - " + jadwal.getJamSelesai();
    }

    private boolean contains(String value, String query) {
        return query.isEmpty() || value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private List<Jadwal> jadwalUntukPengguna() {
        List<Jadwal> result = new ArrayList<>();
        for (Jadwal jadwal : service.getSemuaJadwal()) {
            if (role != Role.DOSEN || jadwal.getNamaDosen() != null
                    && jadwal.getNamaDosen().equalsIgnoreCase(username)) {
                result.add(jadwal);
            }
        }
        return result;
    }

    private String namaHari(DayOfWeek day) {
        switch (day) {
            case MONDAY: return "Senin";
            case TUESDAY: return "Selasa";
            case WEDNESDAY: return "Rabu";
            case THURSDAY: return "Kamis";
            case FRIDAY: return "Jumat";
            case SATURDAY: return "Sabtu";
            default: return "Minggu";
        }
    }

    private void addDocumentListener(JTextField field, final Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { action.run(); }
            @Override public void removeUpdate(DocumentEvent event) { action.run(); }
            @Override public void changedUpdate(DocumentEvent event) { action.run(); }
        });
    }
}
