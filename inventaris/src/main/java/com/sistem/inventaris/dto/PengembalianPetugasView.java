package com.sistem.inventaris.dto;

import java.util.ArrayList;
import java.util.List;

public class PengembalianPetugasView {
    private Integer idPeminjaman;
    private String namaOrganisasi;
    private String tanggalPengajuan;
    private String tanggalRencanaKembali;
    private List<DetailView> details = new ArrayList<>();
    private int totalUnit;
    private int unitSudahKembali;

    public Integer getIdPeminjaman() { return idPeminjaman; }
    public void setIdPeminjaman(Integer idPeminjaman) { this.idPeminjaman = idPeminjaman; }
    public String getNamaOrganisasi() { return namaOrganisasi; }
    public void setNamaOrganisasi(String namaOrganisasi) { this.namaOrganisasi = namaOrganisasi; }
    public String getTanggalPengajuan() { return tanggalPengajuan; }
    public void setTanggalPengajuan(String tanggalPengajuan) { this.tanggalPengajuan = tanggalPengajuan; }
    public String getTanggalRencanaKembali() { return tanggalRencanaKembali; }
    public void setTanggalRencanaKembali(String tanggalRencanaKembali) { this.tanggalRencanaKembali = tanggalRencanaKembali; }
    public List<DetailView> getDetails() { return details; }
    public void setDetails(List<DetailView> details) { this.details = details; }
    public int getTotalUnit() { return totalUnit; }
    public void setTotalUnit(int totalUnit) { this.totalUnit = totalUnit; }
    public int getUnitSudahKembali() { return unitSudahKembali; }
    public void setUnitSudahKembali(int unitSudahKembali) { this.unitSudahKembali = unitSudahKembali; }

    public static class DetailView {
        private Integer idDetail;
        private String namaBarang;
        private String merek;
        private int jumlah;
        private List<UnitView> units = new ArrayList<>();
        public Integer getIdDetail() { return idDetail; }
        public void setIdDetail(Integer idDetail) { this.idDetail = idDetail; }
        public String getNamaBarang() { return namaBarang; }
        public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
        public String getMerek() { return merek; }
        public void setMerek(String merek) { this.merek = merek; }
        public int getJumlah() { return jumlah; }
        public void setJumlah(int jumlah) { this.jumlah = jumlah; }
        public List<UnitView> getUnits() { return units; }
        public void setUnits(List<UnitView> units) { this.units = units; }
    }

    public static class UnitView {
        private int nomorUnit;
        private boolean sudahKembali;
        private String kondisi;
        public int getNomorUnit() { return nomorUnit; }
        public void setNomorUnit(int nomorUnit) { this.nomorUnit = nomorUnit; }
        public boolean isSudahKembali() { return sudahKembali; }
        public void setSudahKembali(boolean sudahKembali) { this.sudahKembali = sudahKembali; }
        public String getKondisi() { return kondisi; }
        public void setKondisi(String kondisi) { this.kondisi = kondisi; }
    }
}
