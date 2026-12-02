# Sistem Inventaris dan Peminjaman HMJ TI

Aplikasi web untuk mengelola inventaris barang serta proses pengajuan, persetujuan, dan pengembalian barang pada HMJ Teknik Informatika. Proyek ini dikembangkan sebagai tugas kelompok mata kuliah Basis Data.

## Fitur

- Menampilkan dan mengelola data barang inventaris.
- Mengelola kategori barang.
- Mengelola data organisasi peminjam.
- Mengajukan peminjaman barang beserta jumlah dan tanggal rencana pengembalian.
- Mengelola pengajuan peminjaman melalui portal petugas.
- Mencatat pengembalian barang per unit dan kondisi saat dikembalikan.
- Menghitung denda peminjaman.
- Menampilkan struk peminjaman.
- Login petugas menggunakan PIN.

## Teknologi

- Java 25
- Spring Boot 4.2.0
- Spring MVC
- Spring Data JPA / Hibernate
- Thymeleaf
- MySQL
- Maven Wrapper

## Struktur Proyek

```text
Project-Basdat/
└── inventaris/
    ├── src/main/java/com/sistem/inventaris/
    │   ├── config/       # Konfigurasi aplikasi dan autentikasi petugas
    │   ├── controller/   # Controller web dan REST API
    │   ├── dto/          # Data Transfer Object
    │   ├── model/        # Entity database
    │   ├── repository/   # Akses data melalui Spring Data JPA
    │   └── service/      # Logika bisnis aplikasi
    ├── src/main/resources/
    │   ├── templates/    # Halaman Thymeleaf
    │   ├── static/       # CSS, JavaScript, dan gambar
    │   └── application.properties
    ├── pom.xml
    └── mvnw.cmd
```

## Persiapan

Pastikan perangkat telah memiliki:

- JDK 25 atau versi yang kompatibel dengan konfigurasi proyek.
- MySQL Server.
- Git (jika meng-clone repository).

### 1. Siapkan database

Buat database MySQL dengan nama:

```sql
CREATE DATABASE inventaris_hmj_ti;
```

Pastikan tabel-tabel yang dibutuhkan aplikasi sudah dibuat sesuai rancangan database proyek. Hibernate dikonfigurasi dengan `ddl-auto=none`, sehingga aplikasi tidak membuat tabel secara otomatis.

### 2. Konfigurasi koneksi database

Konfigurasi default aplikasi menggunakan:

```text
DB_URL=jdbc:mysql://localhost:3306/inventaris_hmj_ti
DB_USERNAME=inventaris_app
DB_PASSWORD=<password database>
```

Atur environment variable tersebut sesuai konfigurasi MySQL lokal. Jangan memasukkan password database ke repository.

Jika menggunakan konfigurasi lokal, sesuaikan `inventaris/src/main/resources/application.properties` atau gunakan environment variable `DB_URL`, `DB_USERNAME`, dan `DB_PASSWORD`.

### 3. Konfigurasi PIN petugas

Portal petugas menggunakan hash PIN yang disimpan pada file konfigurasi lokal, bukan PIN dalam bentuk teks biasa.

1. Dari folder `inventaris`, salin `application-local.example.properties` menjadi `application-local.properties`.
2. Buat hash PIN petugas menggunakan script yang tersedia:

   ```powershell
   .\tools\generate-pin-hash.ps1
   ```

   Alternatif jika Python tersedia:

   ```bash
   python tools/generate-pin-hash.py
   ```

3. Masukkan hash ke `application-local.properties` sesuai `id_petugas` pada database:

   ```properties
   petugas.pin-hash.1=<hash-pin-petugas>
   ```

Jangan commit atau membagikan `application-local.properties` maupun hash PIN.

## Menjalankan Aplikasi

Buka terminal pada folder `inventaris`, yaitu folder yang memiliki `pom.xml`, lalu jalankan:

```powershell
.\mvnw.cmd spring-boot:run
```

Aplikasi berjalan secara default pada:

```text
http://localhost:8080
```

Portal login petugas:

```text
http://localhost:8080/petugas/login
```

## REST API

Base URL lokal: `http://localhost:8080`

### Organisasi Peminjam

| Method | Endpoint | Keterangan |
|---|---|---|
| GET | `/api/organisasi-peminjam` | Menampilkan seluruh organisasi; dapat menggunakan query `keyword` |
| GET | `/api/organisasi-peminjam/{id}` | Mengambil organisasi berdasarkan ID |
| POST | `/api/organisasi-peminjam` | Menambahkan organisasi |
| PUT | `/api/organisasi-peminjam/{id}` | Memperbarui organisasi |
| DELETE | `/api/organisasi-peminjam/{id}` | Menghapus organisasi |

### Detail Peminjaman

| Method | Endpoint | Keterangan |
|---|---|---|
| GET | `/api/detail-peminjaman` | Menampilkan seluruh detail peminjaman |
| GET | `/api/detail-peminjaman/peminjaman/{idPeminjaman}` | Detail berdasarkan ID peminjaman |
| GET | `/api/detail-peminjaman/barang/{idBarang}` | Detail berdasarkan ID barang |
| GET | `/api/detail-peminjaman/{idDetail}` | Mengambil detail berdasarkan ID detail |

### Peminjaman

| Method | Endpoint | Keterangan |
|---|---|---|
| POST | `/api/peminjaman/ajukan` | Mengajukan peminjaman |
| POST | `/api/peminjaman/{id}/setujui` | Menyetujui pengajuan; memerlukan sesi petugas |
| POST | `/api/peminjaman/{id}/batalkan` | Membatalkan pengajuan; memerlukan sesi petugas |

Contoh body pengajuan:

```json
{
  "idOrganisasi": 1,
  "tanggalRencanaKembali": "2026-12-20",
  "daftarBarang": {
    "1": 2,
    "2": 1
  }
}
```

`daftarBarang` berisi pasangan ID barang dan jumlah unit yang diajukan.

### Pengembalian dan Denda

| Method | Endpoint | Keterangan |
|---|---|---|
| POST | `/api/pengembalian/unit` | Mencatat pengembalian satu unit; memerlukan sesi petugas |
| POST | `/api/denda/peminjaman/{idPeminjaman}/hitung` | Menghitung denda peminjaman |

Contoh body pengembalian satu unit:

```json
{
  "idDetail": 1,
  "nomorUnit": 1,
  "kondisiKembali": "Baik"
}
```

Endpoint halaman barang dan kategori menggunakan route web/Thymeleaf, bukan endpoint REST `/api/barang` atau `/api/kategori`.

## Pengujian API

API dapat diuji menggunakan Postman atau aplikasi sejenis. Pastikan aplikasi Spring Boot sedang berjalan dan database telah berisi data yang diperlukan.

Contoh pengujian awal:

```http
GET http://localhost:8080/api/organisasi-peminjam
GET http://localhost:8080/api/detail-peminjaman
```

Respons `200 OK` dengan array kosong (`[]`) berarti endpoint berhasil diakses tetapi belum memiliki data yang dikembalikan.

## Keamanan

- Jangan menyimpan password database, PIN, atau hash PIN di Git.
- Gunakan konfigurasi lokal atau environment variable untuk kredensial.
- Portal petugas menggunakan sesi login dan PIN yang disimpan dalam bentuk hash.
- Untuk deployment, gunakan HTTPS dan konfigurasi keamanan server yang sesuai.

## Anggota Kelompok

- Cyra Osiris
- Vansky
- Monkey D Desta

---

Proyek tugas kelompok Basis Data.
