CREATE DATABASE IF NOT EXISTS spmk_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE spmk_db;

CREATE TABLE IF NOT EXISTS mata_kuliah (
    id INT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_mata_kuliah_nama (nama)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dosen (
    id INT NOT NULL AUTO_INCREMENT,
    nama VARCHAR(150) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_dosen_nama (nama)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS jadwal (
    id INT NOT NULL AUTO_INCREMENT,
    semester VARCHAR(30) NOT NULL,
    mata_kuliah VARCHAR(150) NOT NULL,
    nama_dosen VARCHAR(150) NOT NULL,
    hari VARCHAR(20) NOT NULL,
    jam_mulai TIME NOT NULL,
    jam_selesai TIME NOT NULL,
    ruang VARCHAR(100) NOT NULL,
    kelas VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_jadwal_semester_hari (semester, hari),
    KEY idx_jadwal_dosen (nama_dosen),
    KEY idx_jadwal_mata_kuliah (mata_kuliah)
) ENGINE=InnoDB;
