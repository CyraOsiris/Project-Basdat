package com.sistem.inventaris.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "BARANG")
public class Barang {
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_barang")
    private Integer idBarang;

    @ManyToOne
    @JoinColumn(name = "id_kategori", nullable = false)
    private KategoriBarang kategori;

    @Column(name = "nama_barang", nullable = false, length = 100)
    private String namaBarang;

    @Column(name = "merek", length = 50)
    private String merek;

    @Column(name = "tipe", length = 50)
    private String tipe;

    @Column(name = "kondisi", length = 50)
    private String kondisi;

    @Column(name = "stok", nullable = false)
    private Integer stok;

    @Column(name = "tarif_peminjaman", precision = 10, scale = 2)
    private BigDecimal tarifPeminjaman;

    public Barang() {
    }

    public Integer getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(Integer idBarang) {
        this.idBarang = idBarang;
    }

    public KategoriBarang getKategori() {
        return kategori;
    }

    public void setKategori(KategoriBarang kategori) {
        this.kategori = kategori;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getMerek() {
        return merek;
    }

    public void setMerek(String merek) {
        this.merek = merek;
    }

    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    public String getKondisi() {
        return kondisi;
    }

    public void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    public Integer getStok() {
        return stok;
    }

    public void setStok(Integer stok) {
        this.stok = stok;
    }

    public BigDecimal getTarifPeminjaman() {
        return tarifPeminjaman;
    }

    public void setTarifPeminjaman(BigDecimal tarifPeminjaman) {
        this.tarifPeminjaman = tarifPeminjaman;
    }
}
