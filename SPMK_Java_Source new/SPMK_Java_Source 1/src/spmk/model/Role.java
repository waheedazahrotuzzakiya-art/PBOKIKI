package spmk.model;

public enum Role {
    ADMIN("Admin"),
    DOSEN("Dosen"),
    MAHASISWA("Mahasiswa");

    private final String label;

    Role(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
