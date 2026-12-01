
package com.sistem.inventaris.dto;

import java.time.LocalDate;
import java.util.Map;

public class AjukanPeminjamanRequest {

    private Integer idOrganisasi;
    private LocalDate tanggalRencanaKembali;
    private Map<Integer, Integer> daftarBarang;

    public AjukanPeminjamanRequest() {
    }

    public Integer getIdOrganisasi() {
        return idOrganisasi;
    }

    public void setIdOrganisasi(Integer idOrganisasi) {
        this.idOrganisasi = idOrganisasi;
    }

    public LocalDate getTanggalRencanaKembali() {
        return tanggalRencanaKembali;
    }

    public void setTanggalRencanaKembali(
            LocalDate tanggalRencanaKembali) {
        this.tanggalRencanaKembali = tanggalRencanaKembali;
    }

    public Map<Integer, Integer> getDaftarBarang() {
        return daftarBarang;
    }

    public void setDaftarBarang(
            Map<Integer, Integer> daftarBarang) {
        this.daftarBarang = daftarBarang;
    }
}
