
package com.sistem.inventaris.model;

import java.math.BigDecimal;
import java.time.LocalDate;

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
    name = "DENDA",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_denda_peminjaman",
            columnNames = {"id_peminjaman"}
        )
    }
)
public class Denda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_denda")
    private Integer idDenda;

    @ManyToOne
    @JoinColumn(name = "id_peminjaman", nullable = false)
    private Peminjaman peminjaman;

    @Column(name = "jumlah_hari_terlambat", nullable = false)
    private Integer jumlahHariTerlambat;

    @Column(name = "jumlah_unit", nullable = false)
    private Integer jumlahUnit;

    @Column(name = "tarif_denda_per_unit", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifDendaPerUnit;

    @Column(name = "total_denda", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalDenda;

    @Column(
        name = "status_pembayaran",
        nullable = false,
        length = 20
    )
    private String statusPembayaran = "Belum Dibayar";

    @Column(name = "tanggal_pembayaran")
    private LocalDate tanggalPembayaran;

    public Denda() {
    }

    public Integer getIdDenda() {
        return idDenda;
    }

    public void setIdDenda(Integer idDenda) {
        this.idDenda = idDenda;
    }

    public Peminjaman getPeminjaman() {
        return peminjaman;
    }

    public void setPeminjaman(Peminjaman peminjaman) {
        this.peminjaman = peminjaman;
    }

    public Integer getJumlahHariTerlambat() {
        return jumlahHariTerlambat;
    }

    public void setJumlahHariTerlambat(Integer jumlahHariTerlambat) {
        this.jumlahHariTerlambat = jumlahHariTerlambat;
    }

    public Integer getJumlahUnit() {
        return jumlahUnit;
    }

    public void setJumlahUnit(Integer jumlahUnit) {
        this.jumlahUnit = jumlahUnit;
    }

    public BigDecimal getTarifDendaPerUnit() {
        return tarifDendaPerUnit;
    }

    public void setTarifDendaPerUnit(BigDecimal tarifDendaPerUnit) {
        this.tarifDendaPerUnit = tarifDendaPerUnit;
    }

    public BigDecimal getTotalDenda() {
        return totalDenda;
    }

    public void setTotalDenda(BigDecimal totalDenda) {
        this.totalDenda = totalDenda;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }

    public LocalDate getTanggalPembayaran() {
        return tanggalPembayaran;
    }

    public void setTanggalPembayaran(LocalDate tanggalPembayaran) {
        this.tanggalPembayaran = tanggalPembayaran;
    }
}
