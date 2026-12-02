# Portal Petugas - Setup awal

Database tidak diubah. Portal petugas memakai tabel `PETUGAS` yang sudah ada untuk daftar nama dan ID, sementara hash PIN disimpan di konfigurasi lokal aplikasi.

## 1. Buat hash PIN untuk setiap petugas

Dari folder `inventaris`, jalankan PowerShell (PIN diminta secara tersembunyi):

```powershell
.\tools\generate-pin-hash.ps1
```

Script menghasilkan hash PIN, bukan PIN asli. Jika PowerShell membatasi script lokal, jalankan `Set-ExecutionPolicy -Scope Process Bypass` pada terminal tersebut lalu ulangi. Alternatifnya tersedia `python tools/generate-pin-hash.py` jika Python terpasang.

## 2. Atur hash pada konfigurasi lokal

Salin `application-local.example.properties` menjadi `application-local.properties`. Masukkan hash untuk setiap ID petugas, sesuai `id_petugas` di database:

```properties
petugas.pin-hash.1=pbkdf2$210000$...$...
petugas.pin-hash.2=pbkdf2$210000$...$...
```

File `application-local.properties` sudah di-ignore Git. Jangan unggah file ini atau hash PIN ke repositori publik. Jangan menggunakan PIN yang sama untuk semua petugas.

## 3. Jalankan aplikasi

```powershell
.\mvnw.cmd spring-boot:run
```

Buka `http://localhost:8080/petugas/login`. Pilih nama petugas dan masukkan PIN. Setelah berhasil, aplikasi mengarahkan ke `/petugas/dashboard`.

## Pengamanan yang ditambahkan

- Session petugas berlaku 30 menit tanpa aktivitas.
- Setelah 5 PIN salah, login ditahan 10 menit pada session tersebut.
- Halaman `/petugas/**` dan endpoint tambah/edit/simpan/hapus barang dilindungi login.
- Endpoint persetujuan dan pembatalan peminjaman memerlukan session petugas.
- `id_petugas` untuk persetujuan diambil dari session, bukan dari parameter request.

Catatan: batas percobaan saat ini berbasis session browser. Untuk deployment publik, sebaiknya ditambah pembatasan berbasis IP/akun di server dan HTTPS.
