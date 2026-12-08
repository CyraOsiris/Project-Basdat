
-- =====================================================
-- PROJECT BASIS DATA
-- SISTEM INVENTARIS DAN PEMINJAMAN BARANG HMJ TI
-- =====================================================

-- 1. MEMBUAT DATABASE
CREATE DATABASE IF NOT EXISTS inventaris_hmj_ti;

-- Mengaktifkan database
USE inventaris_hmj_ti;


-- =====================================================
-- 2. TABEL MASTER
-- =====================================================

-- TABEL KATEGORI_BARANG
CREATE TABLE KATEGORI_BARANG (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(100) NOT NULL
);


-- TABEL BARANG
CREATE TABLE BARANG (
    id_barang INT AUTO_INCREMENT PRIMARY KEY,
    id_kategori INT NOT NULL,
    nama_barang VARCHAR(100) NOT NULL,
    merek VARCHAR(50),
    tipe VARCHAR(50),
    kondisi VARCHAR(50),
    stok INT NOT NULL,
    tarif_peminjaman DECIMAL(10,2),

    CONSTRAINT fk_barang_kategori
        FOREIGN KEY (id_kategori)
        REFERENCES KATEGORI_BARANG(id_kategori)
);


-- TABEL ORGANISASI_PEMINJAM
CREATE TABLE ORGANISASI_PEMINJAM (
    id_organisasi INT AUTO_INCREMENT PRIMARY KEY,
    nama_organisasi VARCHAR(100) NOT NULL,
    jenis_organisasi VARCHAR(50) NOT NULL,
    kontak VARCHAR(100)
);


-- TABEL PETUGAS
CREATE TABLE PETUGAS (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    nama_petugas VARCHAR(100) NOT NULL,
    jabatan VARCHAR(50),
    kontak VARCHAR(100)
);


-- =====================================================
-- 3. TABEL TRANSAKSI
-- =====================================================

-- TABEL PEMINJAMAN
CREATE TABLE PEMINJAMAN (
    id_peminjaman INT AUTO_INCREMENT PRIMARY KEY,
    id_organisasi INT NOT NULL,
    id_petugas INT NULL,
    tanggal_pengajuan DATE NOT NULL,
    tanggal_rencana_kembali DATE NOT NULL,
    tanggal_pengembalian_aktual DATE NULL,
    status VARCHAR(20) NOT NULL,

    CONSTRAINT fk_peminjaman_organisasi
        FOREIGN KEY (id_organisasi)
        REFERENCES ORGANISASI_PEMINJAM(id_organisasi),

    CONSTRAINT fk_peminjaman_petugas
        FOREIGN KEY (id_petugas)
        REFERENCES PETUGAS(id_petugas)
);


-- TABEL DETAIL_PEMINJAMAN
CREATE TABLE DETAIL_PEMINJAMAN (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman INT NOT NULL,
    id_barang INT NOT NULL,
    jumlah INT NOT NULL,
    tarif_satuan DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_detail_peminjaman
        FOREIGN KEY (id_peminjaman)
        REFERENCES PEMINJAMAN(id_peminjaman),

    CONSTRAINT fk_detail_barang
        FOREIGN KEY (id_barang)
        REFERENCES BARANG(id_barang),

    CONSTRAINT uq_peminjaman_barang
        UNIQUE (id_peminjaman, id_barang)
);


-- TABEL PENGEMBALIAN
CREATE TABLE PENGEMBALIAN (
    id_pengembalian INT AUTO_INCREMENT PRIMARY KEY,
    id_detail INT NOT NULL,
    nomor_unit INT NOT NULL,
    kondisi_kembali VARCHAR(50) NOT NULL,

    CONSTRAINT fk_pengembalian_detail
        FOREIGN KEY (id_detail)
        REFERENCES DETAIL_PEMINJAMAN(id_detail),

    CONSTRAINT uq_detail_nomor_unit
        UNIQUE (id_detail, nomor_unit)
);


-- TABEL DENDA
CREATE TABLE DENDA (
    id_denda INT AUTO_INCREMENT PRIMARY KEY,
    id_peminjaman INT NOT NULL,
    jumlah_hari_terlambat INT NOT NULL,
    jumlah_unit INT NOT NULL,
    tarif_denda_per_unit DECIMAL(10,2) NOT NULL,
    total_denda DECIMAL(10,2) NOT NULL,
    status_pembayaran VARCHAR(20)
        NOT NULL DEFAULT 'Belum Dibayar',
    tanggal_pembayaran DATE NULL,

    CONSTRAINT fk_denda_peminjaman
        FOREIGN KEY (id_peminjaman)
        REFERENCES PEMINJAMAN(id_peminjaman),

    CONSTRAINT uq_denda_peminjaman
        UNIQUE (id_peminjaman)
);


-- =====================================================
-- 4. PEMERIKSAAN DATABASE
-- =====================================================

-- Menampilkan database aktif
SELECT DATABASE();

-- Menampilkan seluruh tabel
SHOW TABLES;
