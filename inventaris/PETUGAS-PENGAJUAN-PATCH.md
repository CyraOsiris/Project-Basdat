PATCH PENGELOLAAN PENGAJUAN PETUGAS

Isi patch:
- Menambahkan halaman /petugas/pengajuan dengan rincian barang per pengajuan.
- Menambahkan tombol Setujui & serahkan dan Tolak untuk status Diajukan.
- Menghubungkan menu Pengajuan dan tautan Kelola di dashboard ke halaman pengajuan.
- Tidak mengubah struktur database.

Cara pasang:
1. Backup folder project inventaris terlebih dahulu.
2. Ekstrak isi ZIP ini ke folder inventaris (folder yang berisi pom.xml).
3. Izinkan replace file yang sama; patch memperbarui dashboard.html dan petugas-portal.css.
4. Restart aplikasi Spring Boot.
5. Buka /petugas/pengajuan setelah login petugas.

Perilaku penting:
- Setujui & serahkan memanggil alur layanan yang sudah ada: status menjadi Dipinjam, petugas dicatat, dan stok dikurangi sesuai jumlah detail. Pastikan barang memang siap diserahkan sebelum menekan tombol.
- Tolak mengubah status menjadi Dibatalkan.
- Jika stok kurang, pengajuan tidak disetujui dan pesan error ditampilkan.
- Patch ini tidak menyertakan application-local.properties atau hash PIN.
