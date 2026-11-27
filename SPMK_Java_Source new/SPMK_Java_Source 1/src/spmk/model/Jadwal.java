package spmk.model;

import java.time.LocalTime;

public class Jadwal {
    private String semester;
    private String mataKuliah;
    private String hari;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private String ruang;
    private String namaDosen;
    private String kelas;

    public Jadwal(String semester, String mataKuliah, String hari,
                  LocalTime jamMulai, LocalTime jamSelesai, String ruang) {
        this(semester, mataKuliah, "", hari, jamMulai, jamSelesai, ruang, "");
    }

    public Jadwal(String semester, String mataKuliah, String namaDosen, String hari,
                  LocalTime jamMulai, LocalTime jamSelesai, String ruang, String kelas) {
        this.semester = semester;
        this.mataKuliah = mataKuliah;
        this.namaDosen = namaDosen;
        this.hari = hari;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.ruang = ruang;
        this.kelas = kelas;
    }

    public String getSemester() { return semester; }
    public String getMataKuliah() { return mataKuliah; }
    public String getNamaDosen() { return namaDosen; }
    public String getHari() { return hari; }
    public LocalTime getJamMulai() { return jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public String getRuang() { return ruang; }
    public String getKelas() { return kelas; }

    public void setSemester(String semester) { this.semester = semester; }
    public void setMataKuliah(String mataKuliah) { this.mataKuliah = mataKuliah; }
    public void setNamaDosen(String namaDosen) { this.namaDosen = namaDosen; }
    public void setHari(String hari) { this.hari = hari; }
    public void setJamMulai(LocalTime jamMulai) { this.jamMulai = jamMulai; }
    public void setJamSelesai(LocalTime jamSelesai) { this.jamSelesai = jamSelesai; }
    public void setRuang(String ruang) { this.ruang = ruang; }
    public void setKelas(String kelas) { this.kelas = kelas; }

    public boolean bentrokDengan(Jadwal lain) {
        if (lain == null || hari == null || lain.hari == null
                || jamMulai == null || jamSelesai == null
                || lain.jamMulai == null || lain.jamSelesai == null) {
            return false;
        }
        boolean hariSama = hari.equalsIgnoreCase(lain.hari);
        boolean sumberDayaSama = sama(ruang, lain.ruang)
                || sama(namaDosen, lain.namaDosen)
                || sama(kelas, lain.kelas);
        boolean waktuTumpangTindih =
                jamMulai.isBefore(lain.jamSelesai) &&
                jamSelesai.isAfter(lain.jamMulai);
        return hariSama && sumberDayaSama && waktuTumpangTindih;
    }

    private boolean sama(String nilai, String nilaiLain) {
        return nilai != null && nilaiLain != null && !nilai.trim().isEmpty()
                && nilai.trim().equalsIgnoreCase(nilaiLain.trim());
    }
}
