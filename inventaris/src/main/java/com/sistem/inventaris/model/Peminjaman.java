
package com.sistem.inventaris.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "PEMINJAMAN")
public class Peminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_peminjaman")
    private Integer idPeminjaman;

    @ManyToOne
    @JoinColumn(name = "id_organisasi", nullable = false)
    private OrganisasiPeminjam organisasi;

    @ManyToOne
    @JoinColumn(name = "id_petugas")
    private Petugas petugas;

    @Column(name = "tanggal_pengajuan", nullable = false)
    private LocalDate tanggalPengajuan;

    @Column(name = "tanggal_rencana_kembali", nullable = false)
    private LocalDate tanggalRencanaKembali;

    @Column(name = "tanggal_pengembalian_aktual")
    private LocalDate tanggalPengembalianAktual;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    public Peminjaman() {
    }

    public Integer getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(Integer idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public OrganisasiPeminjam getOrganisasi() {
        return organisasi;
    }

    public void setOrganisasi(OrganisasiPeminjam organisasi) {
        this.organisasi = organisasi;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public LocalDate getTanggalPengajuan() {
        return tanggalPengajuan;
    }

    public void setTanggalPengajuan(LocalDate tanggalPengajuan) {
        this.tanggalPengajuan = tanggalPengajuan;
    }

    public LocalDate getTanggalRencanaKembali() {
        return tanggalRencanaKembali;
    }

    public void setTanggalRencanaKembali(LocalDate tanggalRencanaKembali) {
        this.tanggalRencanaKembali = tanggalRencanaKembali;
    }

    public LocalDate getTanggalPengembalianAktual() {
        return tanggalPengembalianAktual;
    }

    public void setTanggalPengembalianAktual(LocalDate tanggalPengembalianAktual) {
        this.tanggalPengembalianAktual = tanggalPengembalianAktual;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
