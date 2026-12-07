package spmk.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import spmk.model.Jadwal;

public class JadwalFormDialog extends JDialog {
    private final JComboBox<String> semester = new JComboBox<>(new String[]{
            "Pilih semester", "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"});
    private final JTextField matkul = new JTextField();
    private final JTextField dosen = new JTextField();
    private final JComboBox<String> hari = new JComboBox<>(new String[]{
            "Pilih hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"});
    private final JTextField mulai = new JTextField("08:00");
    private final JTextField selesai = new JTextField("09:40");
    private final JTextField ruang = new JTextField();
    private final JTextField kelas = new JTextField();
    private Jadwal hasil;

    public JadwalFormDialog(JFrame parent, Jadwal data) {
        super(parent, data == null ? "Tambah Jadwal" : "Edit Jadwal", true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(560, 480));
        buildUi();
        if (data != null) isiData(data);
        pack();
        setSize(Math.max(620, getWidth()), Math.max(500, getHeight()));
        setLocationRelativeTo(parent);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(25, 28, 22, 28));
        JPanel headingPanel = new JPanel();
        headingPanel.setOpaque(false);
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel("Informasi Jadwal Kuliah");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(UiStyle.NAVY);
        heading.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        JLabel description = new JLabel("Lengkapi data di bawah ini, lalu simpan jadwalnya.");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(UiStyle.MUTED);
        description.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(6));
        headingPanel.add(description);

        JPanel grid = new JPanel(new GridLayout(4, 2, 16, 15));
        grid.setOpaque(false);
        addField(grid, "Semester", semester);
        addField(grid, "Mata Kuliah", matkul);
        addField(grid, "Nama Dosen", dosen);
        addField(grid, "Hari", hari);
        addField(grid, "Jam Mulai (HH:mm)", mulai);
        addField(grid, "Jam Selesai (HH:mm)", selesai);
        addField(grid, "Ruang", ruang);
        addField(grid, "Kelas", kelas);

        UiStyle.styleCombo(semester);
        UiStyle.styleCombo(hari);
        UiStyle.styleField(matkul);
        UiStyle.styleField(dosen);
        UiStyle.styleField(mulai);
        UiStyle.styleField(selesai);
        UiStyle.styleField(ruang);
        UiStyle.styleField(kelas);

        JButton cancel = UiStyle.secondaryButton("Batal");
        JButton save = UiStyle.primaryButton("Simpan Jadwal");
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> simpan());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(save);
        root.add(headingPanel, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addField(JPanel panel, String label, JComponent component) {
        JPanel wrapper = new JPanel();
        wrapper.setOpaque(false);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(label);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(UiStyle.TEXT);
        title.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        component.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        wrapper.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        wrapper.add(title);
        wrapper.add(Box.createVerticalStrut(7));
        wrapper.add(component);
        panel.add(wrapper);
    }

    private void isiData(Jadwal jadwal) {
        semester.setSelectedItem(jadwal.getSemester());
        matkul.setText(jadwal.getMataKuliah());
        dosen.setText(jadwal.getNamaDosen());
        hari.setSelectedItem(jadwal.getHari());
        ruang.setText(jadwal.getRuang());
        kelas.setText(jadwal.getKelas());
        mulai.setText(jadwal.getJamMulai().toString());
        selesai.setText(jadwal.getJamSelesai().toString());
    }

    private void simpan() {
        if (semester.getSelectedIndex() == 0 || hari.getSelectedIndex() == 0
                || kosong(matkul.getText()) || kosong(dosen.getText())
                || kosong(ruang.getText()) || kosong(kelas.getText())) {
            JOptionPane.showMessageDialog(this, "Semua data jadwal wajib diisi.",
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime start = LocalTime.parse(mulai.getText().trim(), format);
            LocalTime end = LocalTime.parse(selesai.getText().trim(), format);
            if (!end.isAfter(start)) {
                JOptionPane.showMessageDialog(this, "Jam selesai harus lebih besar daripada jam mulai.",
                        "Rentang waktu tidak valid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            hasil = new Jadwal(semester.getSelectedItem().toString(), matkul.getText().trim(),
                    dosen.getText().trim(), hari.getSelectedItem().toString(), start, end,
                    ruang.getText().trim(), kelas.getText().trim());
            dispose();
        } catch (DateTimeParseException exception) {
            JOptionPane.showMessageDialog(this, "Format jam harus HH:mm, contoh 08:00.",
                    "Format waktu tidak valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private boolean kosong(String value) {
        return value == null || value.trim().isEmpty();
    }

    public Jadwal getHasil() {
        return hasil;
    }
}
