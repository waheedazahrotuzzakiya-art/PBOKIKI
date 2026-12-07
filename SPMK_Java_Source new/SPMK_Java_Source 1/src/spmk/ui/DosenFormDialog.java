package spmk.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class DosenFormDialog extends JDialog {
    private final JTextField namaDosen = new JTextField();
    private String hasil;

    public DosenFormDialog(JFrame parent, String namaAwal) {
        super(parent, namaAwal == null ? "Tambah Dosen" : "Ubah Data Dosen", true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        buildUi(namaAwal);
        pack();
        setMinimumSize(new Dimension(470, 260));
        setSize(Math.max(470, getWidth()), Math.max(260, getHeight()));
        setLocationRelativeTo(parent);
    }

    private void buildUi(String namaAwal) {
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(24, 26, 22, 26));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(namaAwal == null ? "Tambah Dosen" : "Ubah Data Dosen");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiStyle.NAVY);
        JLabel description = new JLabel(namaAwal == null
                ? "Masukkan nama dosen untuk menambahkannya ke direktori."
                : "Perubahan nama akan diterapkan pada jadwal yang menggunakannya.");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(UiStyle.MUTED);
        title.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        description.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(description);

        JPanel fieldPanel = new JPanel();
        fieldPanel.setOpaque(false);
        fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("Nama Dosen");
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(UiStyle.TEXT);
        UiStyle.styleField(namaDosen);
        namaDosen.setText(namaAwal == null ? "" : namaAwal);
        namaDosen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        label.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        fieldPanel.add(label);
        fieldPanel.add(Box.createVerticalStrut(7));
        namaDosen.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        fieldPanel.add(namaDosen);

        JButton cancel = UiStyle.secondaryButton("Batal");
        JButton save = UiStyle.primaryButton(namaAwal == null ? "Tambah" : "Simpan Perubahan");
        cancel.addActionListener(event -> dispose());
        save.addActionListener(event -> simpan());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(save);

        root.add(heading, BorderLayout.NORTH);
        root.add(fieldPanel, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setBorder(BorderFactory.createLineBorder(UiStyle.BORDER));
    }

    private void simpan() {
        String value = namaDosen.getText().trim();
        if (value.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dosen wajib diisi.",
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            namaDosen.requestFocusInWindow();
            return;
        }
        hasil = value;
        dispose();
    }

    public String getHasil() {
        return hasil;
    }
}
