package com.sistem.inventaris.dto;

import com.sistem.inventaris.model.DetailPeminjaman;
import com.sistem.inventaris.model.Peminjaman;

import java.util.List;
import java.math.BigDecimal;

public class PengajuanPetugasView {
    private final Peminjaman peminjaman;
    private final List<DetailPeminjaman> details;

    public PengajuanPetugasView(
            Peminjaman peminjaman,
            List<DetailPeminjaman> details) {
        this.peminjaman = peminjaman;
        this.details = details;
    }

    public Peminjaman getPeminjaman() {
        return peminjaman;
    }

    public List<DetailPeminjaman> getDetails() {
        return details;
    }

    public BigDecimal getTotalTarif() {
        return details.stream()
                .map(detail -> detail.getTarifSatuan().multiply(
                        BigDecimal.valueOf(detail.getJumlah())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
