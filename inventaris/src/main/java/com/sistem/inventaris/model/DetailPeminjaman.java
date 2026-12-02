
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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "DETAIL_PEMINJAMAN",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_peminjaman_barang",
            columnNames = {"id_peminjaman", "id_barang"}
        )
    }
)
public class DetailPeminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail")
    private Integer idDetail;

    @ManyToOne
    @JoinColumn(name = "id_peminjaman", nullable = false)
    private Peminjaman peminjaman;

    @ManyToOne
    @JoinColumn(name = "id_barang", nullable = false)
    private Barang barang;

    @Column(name = "jumlah", nullable = false)
    private Integer jumlah;

    @Column(name = "tarif_satuan", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifSatuan;

    public DetailPeminjaman() {
    }

    public Integer getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(Integer idDetail) {
        this.idDetail = idDetail;
    }

    public Peminjaman getPeminjaman() {
        return peminjaman;
    }

    public void setPeminjaman(Peminjaman peminjaman) {
        this.peminjaman = peminjaman;
    }

    public Barang getBarang() {
        return barang;
    }

    public void setBarang(Barang barang) {
        this.barang = barang;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public BigDecimal getTarifSatuan() {
        return tarifSatuan;
    }

    public void setTarifSatuan(BigDecimal tarifSatuan) {
        this.tarifSatuan = tarifSatuan;
    }

    // Nilai turunan untuk tampilan; bukan kolom database.
    public BigDecimal getSubtotalTarif() {
        return tarifSatuan == null || jumlah == null
                ? BigDecimal.ZERO
                : tarifSatuan.multiply(BigDecimal.valueOf(jumlah));
    }
}
