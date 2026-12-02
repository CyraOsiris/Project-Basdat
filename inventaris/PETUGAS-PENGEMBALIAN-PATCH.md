PATCH PENGEMBALIAN PETUGAS

Patch menambahkan halaman pengembalian per unit yang memakai PengembalianService yang sudah ada. Tidak mengubah struktur database dan tidak berisi application-local.properties atau hash PIN.

Pasang:
1. Backup folder inventaris.
2. Extract isi ZIP ke folder inventaris yang berisi pom.xml; replace file yang sama.
3. Restart Spring Boot dan login petugas.
4. Klik menu Pengembalian atau buka /petugas/pengembalian.

Alur: daftar peminjaman status Dipinjam; petugas pilih kondisi tiap unit (Baik, Rusak Ringan, Rusak Berat, Tidak Lengkap) lalu Catat kembali. Service yang ada menyimpan kondisi pada record pengembalian, menambah stok satu unit, dan mengubah peminjaman menjadi Selesai setelah seluruh unit kembali. API /api/pengembalian/** juga diproteksi sesi petugas.

Catatan: field kondisi_kembali menyimpan kondisi per unit. Karena kolom BARANG.kondisi adalah kondisi umum barang (bukan per-unit), patch tidak menimpa field itu untuk satu unit agar kondisi satu unit tidak salah diterapkan ke semua unit stok.
