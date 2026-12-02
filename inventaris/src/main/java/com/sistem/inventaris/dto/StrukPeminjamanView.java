package com.sistem.inventaris.dto;

import com.sistem.inventaris.model.Peminjaman;
import java.math.BigDecimal;
import java.util.List;

public class StrukPeminjamanView {
    private final Peminjaman peminjaman;
    private final List<RincianStrukView> rincian;
    private final BigDecimal total;

    public StrukPeminjamanView(Peminjaman peminjaman, List<RincianStrukView> rincian) {
        this.peminjaman = peminjaman;
        this.rincian = rincian;
        this.total = rincian.stream().map(RincianStrukView::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Peminjaman getPeminjaman() { return peminjaman; }
    public List<RincianStrukView> getRincian() { return rincian; }
    public BigDecimal getTotal() { return total; }
}
