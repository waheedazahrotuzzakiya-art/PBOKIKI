package spmk.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import spmk.model.Jadwal;

public class JadwalService implements AutoCloseable {
    private final Connection connection;
    private final List<Jadwal> daftarJadwal = new ArrayList<>();
    private final List<Integer> idsJadwal = new ArrayList<>();
    private final Set<String> daftarMataKuliah = new LinkedHashSet<>();
    private final Set<String> daftarDosen = new LinkedHashSet<>();

    public JadwalService() throws SQLException {
        connection = Database.connect();
        try {
            muatJadwal();
            muatDataMaster("mata_kuliah", daftarMataKuliah);
            muatDataMaster("dosen", daftarDosen);
        } catch (SQLException exception) {
            try {
                connection.close();
            } catch (SQLException closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
    }

    public List<Jadwal> getSemuaJadwal() {
        return Collections.unmodifiableList(daftarJadwal);
    }

    public Set<String> getMataKuliah() {
        return Collections.unmodifiableSet(daftarMataKuliah);
    }

    public Set<String> getDosen() {
        return Collections.unmodifiableSet(daftarDosen);
    }

    public String tambah(Jadwal jadwal) throws SQLException {
        String error = validasi(jadwal, -1);
        if (error != null) return error;

        String sql = "INSERT INTO jadwal (semester, mata_kuliah, nama_dosen, hari, "
                + "jam_mulai, jam_selesai, ruang, kelas) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiStatement(statement, jadwal);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("ID jadwal baru tidak dapat dibaca.");
                idsJadwal.add(keys.getInt(1));
            }
        }
        daftarJadwal.add(jadwal);
        return null;
    }

    public String ubah(int index, Jadwal jadwal) throws SQLException {
        if (index < 0 || index >= daftarJadwal.size()) return "Data jadwal tidak ditemukan.";
        String error = validasi(jadwal, index);
        if (error != null) return error;

        String sql = "UPDATE jadwal SET semester = ?, mata_kuliah = ?, nama_dosen = ?, "
                + "hari = ?, jam_mulai = ?, jam_selesai = ?, ruang = ?, kelas = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            isiStatement(statement, jadwal);
            statement.setInt(9, idsJadwal.get(index));
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Data jadwal tidak ditemukan di database.");
            }
        }
        daftarJadwal.set(index, jadwal);
        return null;
    }

    public void hapus(int index) throws SQLException {
        if (index < 0 || index >= daftarJadwal.size()) return;
        try (PreparedStatement statement =
                connection.prepareStatement("DELETE FROM jadwal WHERE id = ?")) {
            statement.setInt(1, idsJadwal.get(index));
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Data jadwal tidak ditemukan di database.");
            }
        }
        idsJadwal.remove(index);
        daftarJadwal.remove(index);
    }

    public void tambahDataMaster(boolean dataDosen, String nama) throws SQLException {
        String table = dataDosen ? "dosen" : "mata_kuliah";
        try (PreparedStatement statement =
                connection.prepareStatement("INSERT INTO " + table + " (nama) VALUES (?)")) {
            statement.setString(1, nama);
            statement.executeUpdate();
        }
        (dataDosen ? daftarDosen : daftarMataKuliah).add(nama);
    }

    public void hapusDataMaster(boolean dataDosen, String nama) throws SQLException {
        String table = dataDosen ? "dosen" : "mata_kuliah";
        try (PreparedStatement statement =
                connection.prepareStatement("DELETE FROM " + table + " WHERE nama = ?")) {
            statement.setString(1, nama);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Data master tidak ditemukan di database.");
            }
        }
        (dataDosen ? daftarDosen : daftarMataKuliah).remove(nama);
    }

    public void ubahDataMaster(boolean dataDosen, String namaLama, String namaBaru)
            throws SQLException {
        String table = dataDosen ? "dosen" : "mata_kuliah";
        String kolomJadwal = dataDosen ? "nama_dosen" : "mata_kuliah";
        Set<String> daftarMaster = dataDosen ? daftarDosen : daftarMataKuliah;
        boolean adaDiMaster = daftarMaster.contains(namaLama);
        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            if (adaDiMaster) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE " + table + " SET nama = ? WHERE nama = ?")) {
                    statement.setString(1, namaBaru);
                    statement.setString(2, namaLama);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Data master tidak ditemukan di database.");
                    }
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE jadwal SET " + kolomJadwal + " = ? WHERE " + kolomJadwal + " = ?")) {
                statement.setString(1, namaBaru);
                statement.setString(2, namaLama);
                statement.executeUpdate();
            }
            connection.commit();
        } catch (SQLException exception) {
            try {
                connection.rollback();
            } catch (SQLException rollbackException) {
                exception.addSuppressed(rollbackException);
            }
            throw exception;
        } finally {
            connection.setAutoCommit(autoCommit);
        }

        if (adaDiMaster) {
            daftarMaster.remove(namaLama);
            daftarMaster.add(namaBaru);
        }
        for (Jadwal jadwal : daftarJadwal) {
            String nama = dataDosen ? jadwal.getNamaDosen() : jadwal.getMataKuliah();
            if (nama != null && nama.equalsIgnoreCase(namaLama)) {
                if (dataDosen) jadwal.setNamaDosen(namaBaru);
                else jadwal.setMataKuliah(namaBaru);
            }
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }

    private void muatJadwal() throws SQLException {
        String sql = "SELECT id, semester, mata_kuliah, nama_dosen, hari, jam_mulai, "
                + "jam_selesai, ruang, kelas FROM jadwal ORDER BY id";
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                idsJadwal.add(result.getInt("id"));
                daftarJadwal.add(new Jadwal(
                        result.getString("semester"),
                        result.getString("mata_kuliah"),
                        result.getString("nama_dosen"),
                        result.getString("hari"),
                        result.getTime("jam_mulai").toLocalTime(),
                        result.getTime("jam_selesai").toLocalTime(),
                        result.getString("ruang"),
                        result.getString("kelas")));
            }
        }
    }

    private void muatDataMaster(String table, Set<String> tujuan) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT nama FROM " + table + " ORDER BY nama")) {
            while (result.next()) tujuan.add(result.getString("nama"));
        }
    }

    private void isiStatement(PreparedStatement statement, Jadwal jadwal) throws SQLException {
        statement.setString(1, jadwal.getSemester());
        statement.setString(2, jadwal.getMataKuliah());
        statement.setString(3, jadwal.getNamaDosen());
        statement.setString(4, jadwal.getHari());
        statement.setTime(5, Time.valueOf(jadwal.getJamMulai()));
        statement.setTime(6, Time.valueOf(jadwal.getJamSelesai()));
        statement.setString(7, jadwal.getRuang());
        statement.setString(8, jadwal.getKelas());
    }

    private String validasi(Jadwal baru, int indexDiabaikan) {
        if (baru == null) return "Data jadwal wajib diisi.";
        if (kosong(baru.getSemester()) || kosong(baru.getMataKuliah())
                || kosong(baru.getNamaDosen()) || kosong(baru.getHari())
                || kosong(baru.getRuang()) || kosong(baru.getKelas())
                || baru.getJamMulai() == null || baru.getJamSelesai() == null) {
            return "Semester, mata kuliah, dosen, hari, jam, ruang, dan kelas wajib diisi.";
        }
        if (!baru.getJamSelesai().isAfter(baru.getJamMulai())) {
            return "Jam selesai harus lebih besar daripada jam mulai.";
        }
        for (int i = 0; i < daftarJadwal.size(); i++) {
            if (i == indexDiabaikan) continue;
            Jadwal lama = daftarJadwal.get(i);
            if (baru.bentrokDengan(lama)) {
                String penyebab;
                if (sama(baru.getNamaDosen(), lama.getNamaDosen())) {
                    penyebab = "dosen " + lama.getNamaDosen();
                } else if (sama(baru.getRuang(), lama.getRuang())) {
                    penyebab = "ruang " + lama.getRuang();
                } else {
                    penyebab = "kelas " + lama.getKelas();
                }
                return "Jadwal bentrok: " + penyebab + " sudah mengajar "
                        + lama.getMataKuliah() + " pada " + lama.getHari()
                        + ", " + lama.getJamMulai() + "–" + lama.getJamSelesai() + ".";
            }
        }
        return null;
    }

    private boolean kosong(String nilai) {
        return nilai == null || nilai.trim().isEmpty();
    }

    private boolean sama(String nilai, String nilaiLain) {
        return nilai != null && nilaiLain != null
                && nilai.trim().equalsIgnoreCase(nilaiLain.trim());
    }
}
