SPMK - SISTEM PENJADWALAN MATA KULIAH

TEKNOLOGI DAN STRUKTUR
- Aplikasi desktop Java Swing/AWT, kompatibel dengan JDK 8 atau lebih baru.
- Struktur sumber: src/spmk/ dengan package model, service, dan ui.
- Logo UNHASY tersedia sebagai resource di src/gambar/logo_unhasy.png.
- Build dan driver MySQL Connector/J dikelola melalui Maven (pom.xml).
- Jalankan aplikasi dari folder project dengan: mvn compile exec:java

FITUR
- Login simulasi dengan pilihan Admin, Dosen, dan Mahasiswa.
- Dashboard ringkasan mata kuliah, jadwal, dosen, dan semester.
- Menu Dashboard, Jadwal Kuliah, Jadwal Dosen, Data Mata Kuliah,
  Data Dosen, Pengaturan, dan Logout.
- Filter jadwal semester 1-8, hari Senin-Sabtu, mata kuliah, dosen, dan kelas.
- Admin dapat menambah, mengedit, dan menghapus jadwal; role lain hanya melihat.
- Admin dapat mengelola data master mata kuliah dan dosen.
- Katalog dan jadwal disimpan di MySQL dan tetap tersedia setelah aplikasi ditutup.
- Validasi bentrok dosen, ruang, kelas, serta rentang waktu.

PENGGUNAAN DEMO
Pilih role, lalu isi username dan password. Login semua role adalah simulasi:
username dan password wajib diisi, tetapi tidak dicocokkan atau diverifikasi
terhadap akun terdaftar/database. Pada role Dosen, jadwal yang ditampilkan
dibatasi ke nama dosen yang cocok dengan username.

DATABASE MYSQL DAN PHPMYADMIN
1. Pastikan server MySQL berjalan (misalnya melalui XAMPP) dan buka phpMyAdmin.
2. Di phpMyAdmin, pilih Import dan impor file database.sql. File ini membuat
   database spmk_db beserta tabel mata_kuliah, dosen, dan jadwal.
3. JDBC menghubungkan aplikasi langsung ke server MySQL; phpMyAdmin hanya
   digunakan untuk administrasi database dan bukan endpoint JDBC.
4. Nilai koneksi default:
   jdbc:mysql://localhost:3306/spmk_db?useSSL=false&serverTimezone=Asia/Jakarta,
   username root, password kosong. Sesuaikan lewat environment variables:
   SPMK_DB_URL, SPMK_DB_USER, dan SPMK_DB_PASSWORD.
5. Jalankan mvn compile exec:java. Maven akan mengambil MySQL Connector/J.

Contoh PowerShell jika MySQL memakai password:
  $env:SPMK_DB_USER = "root"
  $env:SPMK_DB_PASSWORD = "password-MySQL-Anda"
  mvn compile exec:java

KEAMANAN
Login masih simulasi dan role hanya membatasi tampilan, bukan autentikasi atau
keamanan untuk deployment. Untuk penggunaan nyata, gunakan akun database dengan
hak akses minimum, bukan akun root.
