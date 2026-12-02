package com.sistem.inventaris.dto;

import com.sistem.inventaris.model.DetailPeminjaman;
import java.math.BigDecimal;

public class RincianStrukView {
    private final DetailPeminjaman detail;
    private final BigDecimal subtotal;

    public RincianStrukView(DetailPeminjaman detail) {
        this.detail = detail;
        this.subtotal = detail.getTarifSatuan().multiply(BigDecimal.valueOf(detail.getJumlah()));
    }

    public DetailPeminjaman getDetail() { return detail; }
    public BigDecimal getSubtotal() { return subtotal; }
}
