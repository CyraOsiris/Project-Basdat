
package com.sistem.inventaris.model;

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
    name = "PENGEMBALIAN",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_detail_nomor_unit",
            columnNames = {"id_detail", "nomor_unit"}
        )
    }
)
public class Pengembalian {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pengembalian")
    private Integer idPengembalian;

    @ManyToOne
    @JoinColumn(name = "id_detail", nullable = false)
    private DetailPeminjaman detailPeminjaman;

    @Column(name = "nomor_unit", nullable = false)
    private Integer nomorUnit;

    @Column(name = "kondisi_kembali", nullable = false, length = 50)
    private String kondisiKembali;

    public Pengembalian() {
    }

    public Integer getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(Integer idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public DetailPeminjaman getDetailPeminjaman() {
        return detailPeminjaman;
    }

    public void setDetailPeminjaman(DetailPeminjaman detailPeminjaman) {
        this.detailPeminjaman = detailPeminjaman;
    }

    public Integer getNomorUnit() {
        return nomorUnit;
    }

    public void setNomorUnit(Integer nomorUnit) {
        this.nomorUnit = nomorUnit;
    }

    public String getKondisiKembali() {
        return kondisiKembali;
    }

    public void setKondisiKembali(String kondisiKembali) {
        this.kondisiKembali = kondisiKembali;
    }
}
