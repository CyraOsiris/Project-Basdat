
package com.sistem.inventaris.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ORGANISASI_PEMINJAM")
public class OrganisasiPeminjam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_organisasi")
    private Integer idOrganisasi;

    @Column(name = "nama_organisasi", nullable = false, length = 100)
    private String namaOrganisasi;

    @Column(name = "jenis_organisasi", nullable = false, length = 50)
    private String jenisOrganisasi;

    @Column(name = "kontak", length = 100)
    private String kontak;

    public OrganisasiPeminjam() {
    }

    public Integer getIdOrganisasi() {
        return idOrganisasi;
    }

    public void setIdOrganisasi(Integer idOrganisasi) {
        this.idOrganisasi = idOrganisasi;
    }

    public String getNamaOrganisasi() {
        return namaOrganisasi;
    }

    public void setNamaOrganisasi(String namaOrganisasi) {
        this.namaOrganisasi = namaOrganisasi;
    }

    public String getJenisOrganisasi() {
        return jenisOrganisasi;
    }

    public void setJenisOrganisasi(String jenisOrganisasi) {
        this.jenisOrganisasi = jenisOrganisasi;
    }

    public String getKontak() {
        return kontak;
    }

    public void setKontak(String kontak) {
        this.kontak = kontak;
    }
}
